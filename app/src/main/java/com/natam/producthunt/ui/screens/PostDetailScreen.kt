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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.natam.producthunt.data.Post

/**
 * Detalhes de um lançamento dentro do app (melhoria 2).
 * Antes, tocar num post abria direto o navegador.
 * Sem contentDescription em campo de texto aqui: não há campos de texto
 * nesta tela; a miniatura é decorativa (contentDescription = null).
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalhes") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar para a lista"
                        )
                    }
                },
                actions = {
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

            val stats = "${post.votesCount} votos, ${post.commentsCount} comentários"
            Text(stats, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                "Publicado em ${post.createdAt}",
                style = MaterialTheme.typography.bodyMedium
            )
            if (post.featuredAt != null) {
                Text(
                    "Em destaque em ${post.featuredAt}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            if (post.topics.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    "Tópicos",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semantics { heading() }
                )
                Text(post.topics.joinToString(" • "))
            }

            if (post.makers.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    "Criado por",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semantics { heading() }
                )
                Text(post.makers.joinToString(", "))
            }

            Spacer(Modifier.height(12.dp))
            Text(
                "Descrição",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                post.description.ifBlank { "Sem descrição." },
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onToggleFavorite,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isFavorite) "Remover dos favoritos" else "Favoritar")
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { uriHandler.openUri(post.url) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.OpenInBrowser, contentDescription = null)
                Text(" Abrir no Product Hunt")
            }
            if (post.website != null) {
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { uriHandler.openUri(post.website) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.OpenInBrowser, contentDescription = null)
                    Text(" Abrir site do produto")
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Voltar para a lista") }
        }
    }
}
