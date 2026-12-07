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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.natam.producthunt.R
import com.natam.producthunt.data.ApiResult
import com.natam.producthunt.data.Post
import com.natam.producthunt.ui.apiErrorText

/**
 * Lista principal.
 *
 * ACESSIBILIDADE — por que cada controle tem contentDescription explícito
 * via Modifier.semantics (v1.3.1): na v1.3 os botões "Produto anterior" /
 * "Próximo produto" e o chip "Um por vez" dependiam só do Text filho, e
 * no Samsung do Natan o TalkBack anunciou "botão" sem nome — o texto do
 * filho não chegou ao nó acessível do controle. Agora o rótulo está no
 * próprio nó do controle (semantics + Role.Button / Role.Checkbox), sem
 * depender do filho. Nenhum contentDescription em campo de texto aqui:
 * não há campos de texto editáveis nesta tela.
 *
 * v1.3.2 — o cartão (PostCard): na v1.3.1 o clique + a descrição foram
 * parar numa Column INTERNA, dentro de um Card que era só contêiner
 * visual. Resultado no A31 do Natan: o TalkBack nunca encontrava o
 * produto — só os dois botões grandes. O clique e a descrição têm que
 * viver no nó MAIS EXTERNO do cartão, num único nó clicável (o próprio
 * Card, via Card(onClick)), sem nenhum outro clicável aninhado. O botão
 * de favorito é IRMÃO do Card (não filho), para o mergeDescendants do
 * Card não engoli-lo — por isso ele fica sobreposto no canto do cartão
 * dentro de um Box, e não dentro do Card.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostsScreen(
    posts: List<Post>,
    isLoading: Boolean,
    errorMessage: ApiResult.Error?,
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
    val errorText = errorMessage?.let { apiErrorText(it) }
    val refreshDesc = stringResource(R.string.cd_refresh)
    val showAllDesc = stringResource(R.string.cd_show_all)
    val showFavoritesDesc = stringResource(R.string.cd_show_favorites)
    val filtersDesc = stringResource(R.string.cd_filters)
    val signOutDesc = stringResource(R.string.cd_sign_out)
    val prevPageDesc = stringResource(R.string.cd_prev_page)
    val nextPageDesc = stringResource(R.string.cd_next_page)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            if (showFavoritesOnly) stringResource(R.string.title_favorites) else "Product Hunt",
                            modifier = Modifier.semantics { heading() }
                        )
                        val countText = if (showFavoritesOnly) {
                            if (favoriteIds.isNotEmpty()) {
                                stringResource(R.string.count_favorites, favoriteIds.size)
                            } else null
                        } else if (totalCount > 0) {
                            stringResource(R.string.count_launches, totalCount)
                        } else if (posts.isNotEmpty()) {
                            stringResource(R.string.count_on_page, posts.size)
                        } else null
                        if (countText != null) {
                            Text(countText, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = onRefresh,
                        enabled = !isLoading,
                        modifier = Modifier.semantics { contentDescription = refreshDesc }
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null)
                    }
                    IconButton(
                        onClick = onToggleShowFavorites,
                        modifier = Modifier.semantics {
                            contentDescription = if (showFavoritesOnly) showAllDesc else showFavoritesDesc
                        }
                    ) {
                        Icon(Icons.Filled.Star, contentDescription = null)
                    }
                    IconButton(
                        onClick = onOpenFilters,
                        modifier = Modifier.semantics { contentDescription = filtersDesc }
                    ) {
                        Icon(Icons.Filled.FilterList, contentDescription = null)
                    }
                    IconButton(
                        onClick = onSignOut,
                        modifier = Modifier.semantics { contentDescription = signOutDesc }
                    ) {
                        Icon(Icons.Filled.Logout, contentDescription = null)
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
                        IconButton(
                            onClick = onPreviousPage,
                            enabled = hasPreviousPage && !isLoading,
                            modifier = Modifier.semantics { contentDescription = prevPageDesc }
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                        }
                        Text(
                            stringResource(R.string.page_number, pageNumber),
                            style = MaterialTheme.typography.labelMedium
                        )
                        IconButton(
                            onClick = onNextPage,
                            enabled = hasNextPage && !isLoading,
                            modifier = Modifier.semantics { contentDescription = nextPageDesc }
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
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
            val todayDesc = stringResource(
                if (onlyToday) R.string.cd_today_on else R.string.cd_today_off
            )
            val favoritesDesc = stringResource(
                if (showFavoritesOnly) R.string.cd_favorites_on else R.string.cd_favorites_off
            )
            val oneAtATimeDesc = stringResource(
                if (oneAtATime) R.string.cd_one_at_a_time_on else R.string.cd_one_at_a_time_off
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = onlyToday,
                    onClick = onToggleToday,
                    label = { Text(stringResource(R.string.chip_today)) },
                    modifier = Modifier.semantics(mergeDescendants = true) {
                        contentDescription = todayDesc
                        role = Role.Checkbox
                    }
                )
                FilterChip(
                    selected = showFavoritesOnly,
                    onClick = onToggleShowFavorites,
                    label = { Text(stringResource(R.string.chip_favorites)) },
                    modifier = Modifier.semantics(mergeDescendants = true) {
                        contentDescription = favoritesDesc
                        role = Role.Checkbox
                    }
                )
                FilterChip(
                    selected = oneAtATime,
                    onClick = onToggleOneAtATime,
                    label = { Text(stringResource(R.string.chip_one_at_a_time)) },
                    modifier = Modifier.semantics(mergeDescendants = true) {
                        contentDescription = oneAtATimeDesc
                        role = Role.Checkbox
                    }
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
                            Text(stringResource(R.string.loading_launches))
                        }
                    }
                    errorText != null && posts.isEmpty() -> {
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(24.dp)
                                .semantics { liveRegion = LiveRegionMode.Polite },
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(errorText, textAlign = TextAlign.Center)
                            Spacer(Modifier.height(12.dp))
                            androidx.compose.material3.TextButton(onClick = onRefresh) {
                                Text(stringResource(R.string.retry))
                            }
                        }
                    }
                    posts.isEmpty() -> {
                        Text(
                            if (showFavoritesOnly) {
                                stringResource(R.string.empty_favorites)
                            } else {
                                stringResource(R.string.empty_no_results)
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
                            // rolagem. O indicador de posição tem
                            // contentDescription explícito + liveRegion
                            // educada: o TalkBack anuncia "Produto 3 de 20"
                            // a cada troca, e o foco não precisa sair dos
                            // botões grandes de navegação.
                            val current = singlePost
                            val positionText = stringResource(
                                R.string.single_position,
                                singleIndex + 1, posts.size, pageNumber
                            )
                            val prevProductDesc = stringResource(R.string.btn_prev_product)
                            val nextProductDesc = stringResource(R.string.btn_next_product)
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    positionText,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.semantics {
                                        contentDescription = positionText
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
                                            .semantics {
                                                contentDescription = prevProductDesc
                                                role = Role.Button
                                            }
                                    ) {
                                        Text(prevProductDesc)
                                    }
                                    Button(
                                        onClick = onNextSingle,
                                        enabled = hasNextSingle && !isLoading,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(56.dp)
                                            .semantics {
                                                contentDescription = nextProductDesc
                                                role = Role.Button
                                            }
                                    ) {
                                        Text(nextProductDesc)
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
        stringResource(R.string.card_topics, post.topics.joinToString(", "))
    } else ""
    val cardDescription =
        "${post.name}. ${post.tagline}. " +
            stringResource(R.string.votes_comments, post.votesCount, post.commentsCount) +
            ".$topicsText " +
            stringResource(R.string.card_tap_details)
    val favoriteDesc = if (isFavorite) {
        stringResource(R.string.cd_remove_favorite, post.name)
    } else {
        stringResource(R.string.cd_add_favorite, post.name)
    }

    // UM SÓ nó clicável por cartão, e ele é o MAIS EXTERNO: o próprio
    // Card, via Card(onClick). A descrição completa vive nesse mesmo nó
    // (semantics + mergeDescendants + Role.Button). Não há nenhum outro
    // clickable dentro do cartão — na v1.3.1 o clique estava numa Column
    // interna e o TalkBack nunca encontrava o produto no A31.
    // O botão de favorito é IRMÃO do Card (dentro do Box, por cima do
    // canto superior direito), nunca filho dele: se estivesse dentro do
    // Card, o mergeDescendants o engoliria e ele sumiria do TalkBack.
    // O texto tem padding à direita para não passar por baixo da estrela.
    // Sem miniatura, o cartão é só texto — continua lá do mesmo jeito.
    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        Card(
            onClick = onOpen,
            modifier = Modifier
                .fillMaxWidth()
                .semantics(mergeDescendants = true) {
                    contentDescription = cardDescription
                    role = Role.Button
                }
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
                // Coluna de texto PLANA: sem clickable, sem semantics
                // próprio — os textos são fundidos no nó do Card.
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 40.dp)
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
                    Text(stringResource(R.string.votes_comments, post.votesCount, post.commentsCount))
                }
            }
        }
        IconButton(
            onClick = onToggleFavorite,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp)
                .semantics { contentDescription = favoriteDesc }
        ) {
            Icon(
                if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                contentDescription = null
            )
        }
    }
}
