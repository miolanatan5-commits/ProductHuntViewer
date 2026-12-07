package com.natam.producthunt.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.natam.producthunt.data.ApiResult
import com.natam.producthunt.data.DateUtils
import com.natam.producthunt.data.FavoritesStore
import com.natam.producthunt.data.PostFilters
import com.natam.producthunt.data.Post
import com.natam.producthunt.data.PostsPage
import com.natam.producthunt.data.ProductHuntApi
import com.natam.producthunt.data.SettingsStore
import com.natam.producthunt.data.TokenStore
import com.natam.producthunt.data.Topic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainViewModel(
    private val tokenStore: TokenStore,
    private val api: ProductHuntApi,
    private val favoritesStore: FavoritesStore,
    private val settingsStore: SettingsStore
) : ViewModel() {

    var hasToken by mutableStateOf(tokenStore.hasToken())
        private set

    var tokenFieldValue by mutableStateOf("")
        private set

    /** Único jeito de mudar o campo do token de fora do ViewModel. */
    fun onTokenFieldChange(value: String) {
        tokenFieldValue = value
    }

    var tokenError by mutableStateOf<ApiResult.Error?>(null)
        private set
    var validatingToken by mutableStateOf(false)
        private set

    var isLoading by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<ApiResult.Error?>(null)
        private set
    var totalCount by mutableStateOf(0)
        private set

    var filters by mutableStateOf(PostFilters())
        private set

    // Favoritos (melhoria 5): IDs salvos localmente + dados completos dos
    // posts persistidos, para a tela de favoritos funcionar depois de
    // reiniciar o app — antes só os IDs sobreviviam e a lista aparecia vazia.
    var favoriteIds by mutableStateOf(favoritesStore.getFavoriteIds())
        private set
    var showFavoritesOnly by mutableStateOf(false)
        private set
    private val favoritePostsById = mutableMapOf<String, Post>().apply {
        favoritesStore.getFavoritePosts().forEach { put(it.id, it) }
    }
    /** Quantos favoritos existem (usado no contador do modo Favoritos). */
    val favoriteCount: Int
        get() = favoriteIds.size

    fun toggleFavorite(post: Post) {
        favoriteIds = favoritesStore.toggle(post.id)
        if (favoriteIds.contains(post.id)) {
            favoritePostsById[post.id] = post
            favoritesStore.savePost(post)
        } else {
            favoritePostsById.remove(post.id)
            favoritesStore.removePost(post.id)
        }
    }

    fun isFavorite(postId: String): Boolean = favoriteIds.contains(postId)

    fun toggleShowFavorites() {
        showFavoritesOnly = !showFavoritesOnly
        singleIndex = 0
        if (showFavoritesOnly) restoreMissingFavorites()
    }

    // --- Modo "Um por vez": um só produto na tela, com Anterior/Próximo.
    // Pedido do Natan: com muitos itens na lista, no Samsung dele o resto
    // some da tela e ele precisa rolar com dois dedos para voltar. Aqui
    // não há rolagem: trocar de produto troca o cartão inteiro, e o
    // indicador de posição ("Produto 3 de 20") é anunciado pelo TalkBack.
    // A preferência é salva e restaurada ao abrir o app.
    var oneAtATime by mutableStateOf(settingsStore.isOneAtATime())
        private set

    private var singleIndex by mutableIntStateOf(0)

    /** Índice do produto atual dentro da lista filtrada, sempre válido. */
    val currentSingleIndex: Int
        get() = singleIndex.coerceIn(0, (posts.size - 1).coerceAtLeast(0))

    /** O produto exibido no modo "Um por vez" (null se a lista está vazia). */
    val currentSinglePost: Post?
        get() = posts.getOrNull(currentSingleIndex)

    /** Dá para ir para o produto anterior (nesta página ou na anterior). */
    val hasPreviousSingle: Boolean
        get() = currentSingleIndex > 0 || hasPreviousPage

    /** Dá para ir para o próximo produto (nesta página ou buscando a próxima). */
    val hasNextSingle: Boolean
        get() = currentSingleIndex < posts.size - 1 || hasNextPage

    fun toggleOneAtATime() {
        oneAtATime = !oneAtATime
        settingsStore.setOneAtATime(oneAtATime)
        singleIndex = 0
    }

    fun goToNextSingle() {
        if (isLoading) return
        if (currentSingleIndex < posts.size - 1) {
            singleIndex = currentSingleIndex + 1
        } else if (hasNextPage) {
            // Fim da página: busca a próxima página da API (ou usa o cache)
            // em vez de travar; ao chegar, o índice volta para o 1º produto.
            goToNextPage()
        }
    }

    fun goToPreviousSingle() {
        if (isLoading) return
        if (currentSingleIndex > 0) {
            singleIndex = currentSingleIndex - 1
        } else if (hasPreviousPage) {
            // Volta para a página anterior e para no ÚLTIMO produto dela.
            goToPreviousPage()
            singleIndex = (posts.size - 1).coerceAtLeast(0)
        }
    }

    /**
     * Recupera os dados dos favoritos cujos IDs estão salvos mas cujos posts
     * não estão no cache (ex: favoritos de uma versão antiga, que só salvava
     * os IDs). Busca cada um pela API; os que não voltarem simplesmente
     * continuam fora da lista.
     */
    private fun restoreMissingFavorites() {
        val missing = favoriteIds.filter { !favoritePostsById.containsKey(it) }
        if (missing.isEmpty()) return
        viewModelScope.launch {
            missing.forEach { id ->
                val result = withContext(Dispatchers.IO) { api.fetchPostById(id) }
                if (result is ApiResult.Success) {
                    favoritePostsById[id] = result.data
                    favoritesStore.savePost(result.data)
                }
            }
        }
    }

    /** Liga/desliga o filtro "Só hoje" (postedAfter/Before do dia atual). */
    fun toggleToday() {
        if (filters.onlyToday) {
            applyFilters(filters.copy(onlyToday = false, postedAfter = null, postedBefore = null))
        } else {
            val (start, end) = DateUtils.todayRangeIso()
            applyFilters(filters.copy(onlyToday = true, postedAfter = start, postedBefore = end))
        }
    }

    var availableTopics by mutableStateOf<List<Topic>>(emptyList())
        private set
    var loadingTopics by mutableStateOf(false)
        private set

    // --- Paginacao por paginas: cada pagina e cacheada ao ser buscada,
    // entao "Anterior" nunca refaz chamada de rede, so troca o indice. ---
    private val pageCache = mutableListOf<PostsPage>()
    var currentPageIndex by mutableStateOf(0)
        private set

    val posts: List<Post>
        get() {
            if (showFavoritesOnly) {
                return favoriteIds.mapNotNull { favoritePostsById[it] }
            }
            return pageCache.getOrNull(currentPageIndex)?.posts.orEmpty()
        }

    val hasNextPage: Boolean
        get() = pageCache.getOrNull(currentPageIndex)?.hasNextPage ?: false

    val hasPreviousPage: Boolean
        get() = currentPageIndex > 0

    val pageNumber: Int
        get() = currentPageIndex + 1

    fun submitToken() {
        val token = tokenFieldValue.trim()
        if (token.isBlank()) {
            tokenError = ApiResult.Error("enter_token")
            return
        }
        validatingToken = true
        tokenError = null
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { api.validateToken(token) }
            validatingToken = false
            when (result) {
                is ApiResult.Success -> {
                    tokenStore.saveToken(token)
                    hasToken = true
                    tokenFieldValue = ""
                    resetAndLoad()
                }
                is ApiResult.Error -> tokenError = result
            }
        }
    }

    fun signOut() {
        // Invalida qualquer resposta em voo: sem isso ela poderia ser
        // aplicada ao cache depois do logout (mesmo bug da troca de filtro).
        requestGeneration++
        fetchJob?.cancel()
        fetchJob = null
        isLoading = false
        tokenStore.clearToken()
        hasToken = false
        pageCache.clear()
        currentPageIndex = 0
        singleIndex = 0
    }

    // Contador de "geracao" da paginacao: toda vez que resetAndLoad() roda (troca de
    // filtro, primeiro carregamento), incrementa. Uma resposta de rede que chega depois
    // de um reset (ex: usuario trocou o filtro enquanto a pagina anterior ainda estava
    // carregando) e da geracao antiga e descartada, em vez de ser gravada por cima do
    // cache ja limpo - isso que causava a pagina mostrar so 1 item ou o total errado.
    private var requestGeneration = 0

    // Trabalho de busca em voo: cancelado quando um novo reset começa, para
    // a requisicao nova nunca ficar bloqueada pela antiga.
    private var fetchJob: Job? = null

    /** Reinicia a paginacao do zero (usado ao aplicar filtros ou no primeiro carregamento). */
    fun resetAndLoad() {
        requestGeneration++
        pageCache.clear()
        currentPageIndex = 0
        singleIndex = 0
        errorMessage = null
        fetchPage(afterCursor = null, targetIndex = 0, generation = requestGeneration)
    }

    fun goToNextPage() {
        if (!hasNextPage || isLoading) return
        val nextIndex = currentPageIndex + 1
        if (nextIndex < pageCache.size) {
            // ja buscada antes (ex: usuario voltou e avancou de novo) - sem chamada de rede
            currentPageIndex = nextIndex
            singleIndex = 0
            return
        }
        val cursor = pageCache.getOrNull(currentPageIndex)?.endCursor
        fetchPage(afterCursor = cursor, targetIndex = nextIndex, generation = requestGeneration)
    }

    fun goToPreviousPage() {
        if (!hasPreviousPage || isLoading) return
        currentPageIndex -= 1
    }

    private fun fetchPage(afterCursor: String?, targetIndex: Int, generation: Int) {
        // Cancela a busca anterior em voo: sem isso o `if (isLoading) return`
        // antigo bloqueava a requisicao nova e, como a resposta antiga era
        // descartada pela geracao antes de resetar isLoading, a lista ficava
        // carregando para sempre. Agora a nova requisicao sempre começa.
        fetchJob?.cancel()
        isLoading = true
        errorMessage = null
        fetchJob = viewModelScope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    api.fetchPosts(filters, afterCursor)
                }
                // Se um novo reset (troca de filtro) aconteceu enquanto essa chamada
                // estava em voo, essa resposta e antiga: ignora e nao mexe no cache atual.
                if (generation != requestGeneration) return@launch
                when (result) {
                    is ApiResult.Success -> {
                        val page = result.data
                        page.posts.forEach {
                            favoritePostsById[it.id] = it
                            if (favoriteIds.contains(it.id)) favoritesStore.savePost(it)
                        }
                        if (targetIndex < pageCache.size) {
                            pageCache[targetIndex] = page
                        } else {
                            pageCache.add(page)
                        }
                        currentPageIndex = targetIndex
                        // No modo "Um por vez", página nova começa no 1º produto.
                        singleIndex = 0
                        totalCount = page.totalCount
                    }
                    is ApiResult.Error -> {
                        errorMessage = result
                        if (result.isAuthError) signOut()
                    }
                }
            } finally {
                // Só a busca da geração atual pode apagar o "carregando": a
                // busca antiga, cancelada por um reset, não pode desligar o
                // indicador da busca nova.
                if (generation == requestGeneration) isLoading = false
            }
        }
    }

    fun applyFilters(newFilters: PostFilters) {
        filters = newFilters
        resetAndLoad()
    }

    fun searchTopics(query: String) {
        loadingTopics = true
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { api.fetchTopics(query) }
            loadingTopics = false
            if (result is ApiResult.Success) {
                availableTopics = result.data
            }
        }
    }
}
