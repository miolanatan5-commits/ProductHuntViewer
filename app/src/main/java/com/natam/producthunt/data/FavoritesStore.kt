package com.natam.producthunt.data

import android.content.Context
import org.json.JSONObject

/**
 * Favoritos salvos localmente, sem backend.
 *
 * Além dos IDs, os dados completos de cada post favorito são persistidos
 * (JSON em SharedPreferences), para a tela de favoritos funcionar depois
 * de reiniciar o app — antes só os IDs sobreviviam e a lista de favoritos
 * aparecia vazia até o feed carregar o post de novo.
 * Um ID de post público não é segredo — o token sensível continua no TokenStore.
 */
class FavoritesStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getFavoriteIds(): Set<String> =
        prefs.getStringSet(KEY_IDS, emptySet())?.toSet().orEmpty()

    fun isFavorite(postId: String): Boolean = getFavoriteIds().contains(postId)

    fun setFavorite(postId: String, favorite: Boolean): Set<String> {
        val updated = getFavoriteIds().toMutableSet()
        if (favorite) updated.add(postId) else updated.remove(postId)
        prefs.edit().putStringSet(KEY_IDS, updated).apply()
        return updated
    }

    fun toggle(postId: String): Set<String> = setFavorite(postId, !isFavorite(postId))

    /** Salva os dados completos de um post favorito (para sobreviver ao reinício). */
    fun savePost(post: Post) {
        val posts = getFavoritePostsMap().toMutableMap()
        posts[post.id] = post
        persistPosts(posts)
    }

    /** Remove os dados salvos de um post que deixou de ser favorito. */
    fun removePost(postId: String) {
        val posts = getFavoritePostsMap().toMutableMap()
        if (posts.remove(postId) != null) persistPosts(posts)
    }

    /** Todos os posts favoritos com dados salvos (vazio se nenhum). */
    fun getFavoritePosts(): List<Post> = getFavoritePostsMap().values.toList()

    private fun getFavoritePostsMap(): Map<String, Post> {
        val raw = prefs.getString(KEY_POSTS, null) ?: return emptyMap()
        return try {
            val json = JSONObject(raw)
            val result = mutableMapOf<String, Post>()
            val keys = json.keys()
            while (keys.hasNext()) {
                val id = keys.next()
                postFromJson(json.getJSONObject(id))?.let { result[id] = it }
            }
            result
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun persistPosts(posts: Map<String, Post>) {
        val json = JSONObject()
        posts.forEach { (id, post) -> json.put(id, postToJson(post)) }
        prefs.edit().putString(KEY_POSTS, json.toString()).apply()
    }

    private fun postToJson(post: Post): JSONObject = JSONObject().apply {
        put("id", post.id)
        put("name", post.name)
        put("tagline", post.tagline)
        put("description", post.description)
        put("votesCount", post.votesCount)
        put("commentsCount", post.commentsCount)
        put("url", post.url)
        put("website", post.website)
        put("createdAt", post.createdAt)
        put("featuredAt", post.featuredAt)
        put("thumbnailUrl", post.thumbnailUrl)
        put("topics", org.json.JSONArray(post.topics))
        put("makers", org.json.JSONArray(post.makers))
    }

    private fun postFromJson(json: JSONObject): Post? = try {
        Post(
            id = json.getString("id"),
            name = json.optString("name"),
            tagline = json.optString("tagline"),
            description = json.optString("description"),
            votesCount = json.optInt("votesCount"),
            commentsCount = json.optInt("commentsCount"),
            url = json.optString("url"),
            website = json.optString("website").takeIf { it.isNotBlank() },
            createdAt = json.optString("createdAt"),
            featuredAt = json.optString("featuredAt").takeIf { it.isNotBlank() },
            thumbnailUrl = json.optString("thumbnailUrl").takeIf { it.isNotBlank() },
            topics = json.optJSONArray("topics")?.let { arr ->
                (0 until arr.length()).map { arr.optString(it) }
            }.orEmpty(),
            makers = json.optJSONArray("makers")?.let { arr ->
                (0 until arr.length()).map { arr.optString(it) }
            }.orEmpty()
        )
    } catch (_: Exception) {
        null
    }

    companion object {
        private const val PREFS_NAME = "product_hunt_favorites"
        private const val KEY_IDS = "favorite_post_ids"
        private const val KEY_POSTS = "favorite_posts_json"
    }
}
