package com.natam.producthunt.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.natam.producthunt.R
import com.natam.producthunt.data.Post

/**
 * Detalhes de um lançamento dentro do app (melhoria 2).
 * Antes, tocar num post abria direto o navegador.
 * Sem contentDescription em campo de texto aqui: não há campos de texto
 * nesta tela; a miniatura é decorativa (contentDescription = null).
 * Os botões de ícone têm o rótulo no próprio IconButton, não só no Icon.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostDetailScreen(
    post: Post,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onBack: () -> Unit
) {
    val uriHandler = LocalUriHandler.current
    val backDesc = stringResource(R.string.cd_back_to_list)
    val favoriteDesc = if (isFavorite) {
        stringResource(R.string.cd_remove_favorite, post.name)
    } else {
        stringResource(R.string.cd_add_favorite, post.name)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.detail_title)) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.semantics { contentDescription = backDesc }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
                actions = {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.semantics { contentDescription = favoriteDesc }
                    ) {
                        Icon(
                            if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = null
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            if (post.thumbnailUrl != null) {
                AsyncImage(
                    model = post.thumbnailUrl,
                    contentDescription = null, // decorativa: o nome já é o título
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
            }

            Text(
                post.name,
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.semantics { heading() }
            )
            Spacer(Modifier.height(6.dp))
            Text(post.tagline, style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(12.dp))

            Text(
                stringResource(R.string.votes_comments, post.votesCount, post.commentsCount),
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(R.string.detail_published, post.createdAt),
                style = MaterialTheme.typography.bodyMedium
            )
            if (post.featuredAt != null) {
                Text(
                    stringResource(R.string.detail_featured, post.featuredAt),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            if (post.topics.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    stringResource(R.string.detail_topics),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semantics { heading() }
                )
                Text(post.topics.joinToString(" • "))
            }

            if (post.makers.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    stringResource(R.string.detail_makers),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semantics { heading() }
                )
                Text(post.makers.joinToString(", "))
            }

            Spacer(Modifier.height(12.dp))
            Text(
                stringResource(R.string.detail_description),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                post.description.ifBlank { stringResource(R.string.detail_no_description) },
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onToggleFavorite,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    stringResource(
                        if (isFavorite) R.string.detail_remove_favorite else R.string.detail_favorite
                    )
                )
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { uriHandler.openUri(post.url) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.OpenInBrowser, contentDescription = null)
                Text(stringResource(R.string.detail_open_ph))
            }
            if (post.website != null) {
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { uriHandler.openUri(post.website) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.OpenInBrowser, contentDescription = null)
                    Text(stringResource(R.string.detail_open_site))
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) { Text(stringResource(R.string.cd_back_to_list)) }
        }
    }
}
