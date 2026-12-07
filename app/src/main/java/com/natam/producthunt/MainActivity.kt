package com.natam.producthunt

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.natam.producthunt.data.FavoritesStore
import com.natam.producthunt.data.Post
import com.natam.producthunt.data.ProductHuntApi
import com.natam.producthunt.data.SettingsStore
import com.natam.producthunt.data.TokenStore
import com.natam.producthunt.ui.MainViewModel
import com.natam.producthunt.ui.MainViewModelFactory
import com.natam.producthunt.ui.screens.FilterSheet
import com.natam.producthunt.ui.screens.PostsScreen
import com.natam.producthunt.ui.screens.PostDetailScreen
import com.natam.producthunt.ui.screens.TokenScreen
import com.natam.producthunt.ui.theme.ProductHuntTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ProductHuntTheme {
                // A criação do TokenStore (Android Keystore/Tink) fica protegida
                // por try-catch: se falhar por qualquer motivo no aparelho, o app
                // mostra uma tela de erro com botão de tentar de novo em vez de
                // fechar sozinho sem explicação.
                var retryKey by remember { mutableIntStateOf(0) }
                val initResult = remember(retryKey) {
                    runCatching {
                        val store = TokenStore(applicationContext)
                        val favorites = FavoritesStore(applicationContext)
                        val settings = SettingsStore(applicationContext)
                        InitDeps(store, ProductHuntApi(store), favorites, settings)
                    }
                }

                initResult.fold(
                    onSuccess = { deps ->
                        val viewModel: MainViewModel = viewModel(
                            factory = MainViewModelFactory(
                                deps.tokenStore, deps.api, deps.favorites, deps.settings
                            )
                        )
                        ProductHuntApp(viewModel)
                    },
                    onFailure = { error ->
                        InitErrorScreen(
                            message = error.message ?: error.javaClass.simpleName,
                            onRetry = { retryKey++ }
                        )
                    }
                )
            }
        }
    }
}

private data class InitDeps(
    val tokenStore: TokenStore,
    val api: ProductHuntApi,
    val favorites: FavoritesStore,
    val settings: SettingsStore
)

@Composable
private fun InitErrorScreen(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(stringResource(R.string.init_error_title), style = MaterialTheme.typography.titleLarge)
        androidx.compose.foundation.layout.Spacer(Modifier.padding(8.dp))
        Text(
            stringResource(R.string.init_error_body, message),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        androidx.compose.foundation.layout.Spacer(Modifier.padding(12.dp))
        Button(onClick = onRetry) {
            Text(stringResource(R.string.retry))
        }
    }
}

@Composable
fun ProductHuntApp(viewModel: MainViewModel) {
    var showFilters by remember { mutableStateOf(false) }
    var selectedPost by remember { mutableStateOf<Post?>(null) }

    androidx.compose.runtime.LaunchedEffect(viewModel.hasToken) {
        if (viewModel.hasToken && viewModel.posts.isEmpty() && !viewModel.isLoading) {
            viewModel.resetAndLoad()
        }
    }

    if (!viewModel.hasToken) {
        TokenScreen(
            tokenValue = viewModel.tokenFieldValue,
            onTokenChange = { viewModel.onTokenFieldChange(it) },
            onSubmit = { viewModel.submitToken() },
            isValidating = viewModel.validatingToken,
            errorMessage = viewModel.tokenError
        )
    } else if (selectedPost != null) {
        // Voltar na tela de detalhes volta para a lista, em vez de sair do app.
        BackHandler { selectedPost = null }
        val post = selectedPost!!
        PostDetailScreen(
            post = post,
            isFavorite = viewModel.isFavorite(post.id),
            onToggleFavorite = { viewModel.toggleFavorite(post) },
            onBack = { selectedPost = null }
        )
    } else {
        PostsScreen(
            posts = viewModel.posts,
            isLoading = viewModel.isLoading,
            errorMessage = viewModel.errorMessage,
            totalCount = viewModel.totalCount,
            pageNumber = viewModel.pageNumber,
            hasNextPage = viewModel.hasNextPage,
            hasPreviousPage = viewModel.hasPreviousPage,
            onlyToday = viewModel.filters.onlyToday,
            showFavoritesOnly = viewModel.showFavoritesOnly,
            favoriteIds = viewModel.favoriteIds,
            oneAtATime = viewModel.oneAtATime,
            singlePost = viewModel.currentSinglePost,
            singleIndex = viewModel.currentSingleIndex,
            hasPreviousSingle = viewModel.hasPreviousSingle,
            hasNextSingle = viewModel.hasNextSingle,
            onToggleOneAtATime = { viewModel.toggleOneAtATime() },
            onNextSingle = { viewModel.goToNextSingle() },
            onPreviousSingle = { viewModel.goToPreviousSingle() },
            onNextPage = { viewModel.goToNextPage() },
            onPreviousPage = { viewModel.goToPreviousPage() },
            onOpenFilters = { showFilters = true },
            onSignOut = { viewModel.signOut() },
            onRefresh = { viewModel.resetAndLoad() },
            onToggleToday = { viewModel.toggleToday() },
            onToggleShowFavorites = { viewModel.toggleShowFavorites() },
            onToggleFavorite = { viewModel.toggleFavorite(it) },
            onOpenDetail = { selectedPost = it }
        )

        if (showFilters) {
            FilterSheet(
                currentFilters = viewModel.filters,
                availableTopics = viewModel.availableTopics,
                loadingTopics = viewModel.loadingTopics,
                onSearchTopics = { viewModel.searchTopics(it) },
                onApply = {
                    viewModel.applyFilters(it)
                    showFilters = false
                },
                onDismiss = { showFilters = false }
            )
        }
    }
}
