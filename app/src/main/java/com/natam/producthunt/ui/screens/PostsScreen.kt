package com.natam.producthunt.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.natam.producthunt.data.Post

/**
 * Lista principal (melhorias 3 e 5).
 * - Cada cartão é um único item acessível: a coluna de texto é fundida
 *   numa só descrição (nome, tagline, votos, comentários, tópicos) e a
 *   miniatura é decorativa (contentDescription = null).
 * - Botão Atualizar na barra superior (antes só existia na tela de erro).
 * - Chips rápidos "Só hoje" e "Favoritos" bem visíveis, mais o chip
 *   "Um por vez": no modo "Um por vez" só um produto aparece por vez,
 *   com indicador "Produto X de Y" e botões grandes "Produto anterior" /
 *   "Próximo produto" — sem rolagem, para o TalkBack não perder itens.
 * - Tocar no cartão abre os detalhes dentro do app; o botão de estrela
 *   favorita fica separado, com nome acessível próprio.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostsScreen(
    posts: List<Post>,
    isLoading: Boolean,
    errorMessage: String?,
    totalCount: Int,
    pageNumber: Int,
    hasNextPage: Boolean,
    hasPreviousPage: Boolean,
    onlyToday: Boolean,
    showFavoritesOnly: Boolean,
    favoriteIds: Set<String>,
    oneAtATime: Boolean,
    singlePost: Post?,
    singleIndex: Int,
    hasPreviousSingle: Boolean,
    hasNextSingle: Boolean,
    onToggleOneAtATime: () -> Unit,
    onNextSingle: () -> Unit,
    onPreviousSingle: () -> Unit,
    onNextPage: () -> Unit,
    onPreviousPage: () -> Unit,
    onOpenFilters: () -> Unit,
    onSignOut: () -> Unit,
    onRefresh: () -> Unit,
    onToggleToday: () -> Unit,
    onToggleShowFavorites: () -> Unit,
    onToggleFavorite: (Post) -> Unit,
    onOpenDetail: (Post) -> Unit
) {
    val listState = rememberLazyListState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            if (showFavoritesOnly) "Favoritos" else "Product Hunt",
                            modifier = Modifier.semantics { heading() }
                        )
                        val countText = if (showFavoritesOnly) {
                            // No modo Favoritos o contador é de favoritos,
                            // não o total do feed.
                            if (favoriteIds.isNotEmpty()) {
                                "${favoriteIds.size} favoritos"
                            } else null
                        } else if (totalCount > 0) {
                            "$totalCount lançamentos"
                        } else if (posts.isNotEmpty()) {
                            "${posts.size} nesta página"
                        } else null
                        if (countText != null) {
                            Text(countText, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onRefresh, enabled = !isLoading) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Atualizar lista")
                    }
                    IconButton(onClick = onToggleShowFavorites) {
                        Icon(
                            Icons.Filled.Star,
                            contentDescription = if (showFavoritesOnly) {
                                "Mostrar todos os lançamentos"
                            } else {
                                "Mostrar só os favoritos"
                            }
                        )
                    }
                    IconButton(onClick = onOpenFilters) {
                        Icon(Icons.Filled.FilterList, contentDescription = "Filtros")
                    }
                    IconButton(onClick = onSignOut) {
                        Icon(Icons.Filled.Logout, contentDescription = "Sair, trocar token")
                    }
                }
            )
        },
        bottomBar = {
            // No modo "Um por vez" a paginação por página some: a navegação
            // é feita só pelos botões grandes "Produto anterior / Próximo
            // produto", para não haver duas navegações competindo.
            if (!oneAtATime) {
                BottomAppBar {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onPreviousPage, enabled = hasPreviousPage && !isLoading) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Página anterior")
                    }
                    Text("Página $pageNumber", style = MaterialTheme.typography.labelMedium)
                    IconButton(onClick = onNextPage, enabled = hasNextPage && !isLoading) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Próxima página")
                    }
                }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = onlyToday,
                    onClick = onToggleToday,
                    label = { Text("Só hoje") }
                )
                FilterChip(
                    selected = showFavoritesOnly,
                    onClick = onToggleShowFavorites,
                    label = { Text("Favoritos") }
                )
                FilterChip(
                    selected = oneAtATime,
                    onClick = onToggleOneAtATime,
                    label = { Text("Um por vez") }
                )
            }
            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    isLoading && posts.isEmpty() -> {
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .semantics { liveRegion = LiveRegionMode.Polite },
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator()
                            Spacer(Modifier.height(12.dp))
                            Text("Carregando lançamentos…")
                        }
                    }
                    errorMessage != null && posts.isEmpty() -> {
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(24.dp)
                                .semantics { liveRegion = LiveRegionMode.Polite },
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(errorMessage, textAlign = TextAlign.Center)
                            Spacer(Modifier.height(12.dp))
                            androidx.compose.material3.TextButton(onClick = onRefresh) {
                                Text("Tentar novamente")
                            }
                        }
                    }
                    posts.isEmpty() -> {
                        Text(
                            if (showFavoritesOnly) {
                                "Você ainda não favoritou nenhum lançamento."
                            } else {
                                "Nenhum lançamento encontrado com esses filtros."
                            },
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(24.dp)
                                .semantics { liveRegion = LiveRegionMode.Polite },
                            textAlign = TextAlign.Center
                        )
                    }
                    else -> {
                        if (oneAtATime && singlePost != null) {
                            // Modo "Um por vez": só um cartão na tela, sem
                            // rolagem. O indicador de posição tem liveRegion
                            // educada: o TalkBack anuncia "Produto 3 de 20"
                            // a cada troca, e o foco não precisa sair dos
                            // botões grandes de navegação.
                            val current = singlePost
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    "Produto ${singleIndex + 1} de ${posts.size} · Página $pageNumber",
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.semantics {
                                        liveRegion = LiveRegionMode.Polite
                                    }
                                )
                                PostCard(
                                    post = current,
                                    isFavorite = favoriteIds.contains(current.id),
                                    onOpen = { onOpenDetail(current) },
                                    onToggleFavorite = { onToggleFavorite(current) }
                                )
                                Spacer(Modifier.weight(1f))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Button(
                                        onClick = onPreviousSingle,
                                        enabled = hasPreviousSingle && !isLoading,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(56.dp)
                                    ) {
                                        Text("Produto anterior")
                                    }
                                    Button(
                                        onClick = onNextSingle,
                                        enabled = hasNextSingle && !isLoading,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(56.dp)
                                    ) {
                                        Text("Próximo produto")
                                    }
                                }
                                if (isLoading) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        CircularProgressIndicator(modifier = Modifier.size(28.dp))
                                    }
                                }
                            }
                        } else {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(posts, key = { it.id }) { post ->
                                    val isFavorite = favoriteIds.contains(post.id)
                                    PostCard(
                                        post = post,
                                        isFavorite = isFavorite,
                                        onOpen = { onOpenDetail(post) },
                                        onToggleFavorite = { onToggleFavorite(post) }
                                    )
                                }
                            }
                        }
                    }
                }
                if (isLoading && posts.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(28.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun PostCard(
    post: Post,
    isFavorite: Boolean,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val topicsText = if (post.topics.isNotEmpty()) {
        " Tópicos: ${post.topics.joinToString(", ")}."
    } else ""
    val cardDescription =
        "${post.name}. ${post.tagline}. ${post.votesCount} votos, " +
            "${post.commentsCount} comentários.$topicsText " +
            "Toque para ver os detalhes."

    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onOpen
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            if (post.thumbnailUrl != null) {
                AsyncImage(
                    model = post.thumbnailUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .size(56.dp)
                        .padding(end = 12.dp)
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clearAndSetSemantics { contentDescription = cardDescription }
            ) {
                Text(post.name, style = MaterialTheme.typography.titleLarge)
                Text(post.tagline, style = MaterialTheme.typography.bodyLarge)
                if (post.topics.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        post.topics.joinToString(" • "),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text("${post.votesCount} votos, ${post.commentsCount} comentários")
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = if (isFavorite) {
                        "Remover ${post.name} dos favoritos"
                    } else {
                        "Favoritar ${post.name}"
                    }
                )
            }
        }
    }
}
