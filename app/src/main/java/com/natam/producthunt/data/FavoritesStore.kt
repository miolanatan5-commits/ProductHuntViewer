package com.natam.producthunt.data

import android.content.Context

/**
 * Favoritos salvos localmente, sem backend: só os IDs dos posts.
 * SharedPreferences comum (não criptografado) porque um ID de post
 * público não é segredo — o token sensível continua no TokenStore.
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

    companion object {
        private const val PREFS_NAME = "product_hunt_favorites"
        private const val KEY_IDS = "favorite_post_ids"
    }
}
