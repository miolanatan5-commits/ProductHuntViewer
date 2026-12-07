package com.natam.producthunt.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.natam.producthunt.R
import com.natam.producthunt.data.DateUtils
import com.natam.producthunt.data.FeaturedFilter
import com.natam.producthunt.data.PlatformFilter
import com.natam.producthunt.data.PostFilters
import com.natam.producthunt.data.PostsOrder
import com.natam.producthunt.data.Topic

/**
 * Painel com todos os filtros suportados pela query `posts` da API v2:
 * order, featured, topic, postedAfter, postedBefore, url, twitterUrl —
 * mais o seletor de plataforma (que resolve pro tópico certo via busca na
 * própria API) e o interruptor "somente hoje" (calcula o intervalo do dia
 * no fuso do aparelho e converte pro formato ISO 8601/UTC que a API espera).
 * Textos via stringResource: o painel muda de idioma com o sistema.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterSheet(
    currentFilters: PostFilters,
    availableTopics: List<Topic>,
    loadingTopics: Boolean,
    onSearchTopics: (String) -> Unit,
    onApply: (PostFilters) -> Unit,
    onDismiss: () -> Unit
) {
    var order by remember { mutableStateOf(currentFilters.order) }
    var featured by remember { mutableStateOf(currentFilters.featured) }
    var topicSlug by remember { mutableStateOf(currentFilters.topicSlug.orEmpty()) }
    var postedAfter by remember { mutableStateOf(currentFilters.postedAfter.orEmpty()) }
    var postedBefore by remember { mutableStateOf(currentFilters.postedBefore.orEmpty()) }
    var url by remember { mutableStateOf(currentFilters.url.orEmpty()) }
    var twitterUrl by remember { mutableStateOf(currentFilters.twitterUrl.orEmpty()) }
    var showAdvanced by remember { mutableStateOf(false) }
    var selectedPlatform by remember { mutableStateOf(currentFilters.platform) }
    var onlyToday by remember { mutableStateOf(currentFilters.onlyToday) }

    LaunchedEffect(topicSlug) {
        if (topicSlug.length >= 2) onSearchTopics(topicSlug)
    }

    // Resolve dinamicamente o slug do tópico da plataforma escolhida, buscando
    // na própria API (evita depender de um slug fixo que pode mudar).
    // Só casa por slug exato ou nome exato: o `contains` antigo podia casar
    // um tópico errado (ex: "Web Design" para o chip Web) e aplicar o filtro
    // errado sem nenhum aviso.
    LaunchedEffect(selectedPlatform, availableTopics) {
        val platform = selectedPlatform
        if (platform != null) {
            val expectedSlug = platform.searchTerm.replace(" ", "-")
            val match = availableTopics.firstOrNull {
                it.slug.equals(expectedSlug, ignoreCase = true) ||
                    it.slug.equals(platform.fallbackSlug, ignoreCase = true) ||
                    it.name.equals(platform.label, ignoreCase = true)
            }
            topicSlug = match?.slug ?: platform.fallbackSlug
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
                .navigationBarsPadding()
        ) {
            Text(
                stringResource(R.string.filter_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.semantics { heading() }
            )
            Spacer(Modifier.height(16.dp))

            Text(stringResource(R.string.filter_platform), style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PlatformFilter.entries.forEach { option ->
                    FilterChip(
                        selected = selectedPlatform == option,
                        onClick = {
                            if (selectedPlatform == option) {
                                selectedPlatform = null
                                topicSlug = ""
                            } else {
                                selectedPlatform = option
                                onSearchTopics(option.searchTerm)
                            }
                        },
                        label = { Text(option.label) }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            // Linha única com toggle: o rótulo "Somente hoje" e o interruptor
            // são um só item acessível — o TalkBack anuncia o nome ao focar,
            // em vez de um interruptor sem nome.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .toggleable(
                        value = onlyToday,
                        role = Role.Switch,
                        onValueChange = { checked ->
                            onlyToday = checked
                            if (checked) {
                                val (start, end) = DateUtils.todayRangeIso()
                                postedAfter = start
                                postedBefore = end
                            } else {
                                postedAfter = ""
                                postedBefore = ""
                            }
                        }
                    )
                    .semantics(mergeDescendants = true) {},
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.filter_today), style = MaterialTheme.typography.labelMedium)
                    Text(
                        stringResource(R.string.filter_today_desc),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                Switch(
                    checked = onlyToday,
                    onCheckedChange = null
                )
            }

            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.filter_sort), style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PostsOrder.entries.forEach { option ->
                    FilterChip(
                        selected = order == option,
                        onClick = { order = option },
                        label = { Text(stringResource(option.labelRes)) }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.filter_featured), style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FeaturedFilter.entries.forEach { option ->
                    FilterChip(
                        selected = featured == option,
                        onClick = { featured = option },
                        label = { Text(stringResource(option.labelRes)) }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.filter_topic), style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = topicSlug,
                onValueChange = {
                    topicSlug = it
                    selectedPlatform = null // digitar manualmente desmarca o chip de plataforma
                },
                label = { Text(stringResource(R.string.filter_topic_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (availableTopics.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(availableTopics) { topic ->
                        SuggestionChip(
                            onClick = {
                                topicSlug = topic.slug
                                selectedPlatform = null
                            },
                            label = { Text(topic.name) }
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Divider()
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = { showAdvanced = !showAdvanced }) {
                Text(
                    stringResource(
                        if (showAdvanced) R.string.filter_hide_advanced else R.string.filter_show_advanced
                    )
                )
            }

            if (showAdvanced) {
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(
                        if (onlyToday) R.string.filter_dates_auto else R.string.filter_dates_format
                    ),
                    style = MaterialTheme.typography.labelMedium
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = postedAfter,
                    onValueChange = { postedAfter = it },
                    label = { Text(stringResource(R.string.filter_posted_after)) },
                    singleLine = true,
                    enabled = !onlyToday,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = postedBefore,
                    onValueChange = { postedBefore = it },
                    label = { Text(stringResource(R.string.filter_posted_before)) },
                    singleLine = true,
                    enabled = !onlyToday,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text(stringResource(R.string.filter_url)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = twitterUrl,
                    onValueChange = { twitterUrl = it },
                    label = { Text(stringResource(R.string.filter_twitter_url)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextButton(
                    onClick = {
                        order = PostsOrder.RANKING
                        featured = FeaturedFilter.ANY
                        topicSlug = ""
                        postedAfter = ""
                        postedBefore = ""
                        url = ""
                        twitterUrl = ""
                        selectedPlatform = null
                        onlyToday = false
                    },
                    modifier = Modifier.weight(1f)
                ) { Text(stringResource(R.string.filter_clear)) }

                Button(
                    onClick = {
                        onApply(
                            PostFilters(
                                order = order,
                                featured = featured,
                                topicSlug = topicSlug.trim().ifBlank { null },
                                postedAfter = postedAfter.trim().ifBlank { null },
                                postedBefore = postedBefore.trim().ifBlank { null },
                                url = url.trim().ifBlank { null },
                                twitterUrl = twitterUrl.trim().ifBlank { null },
                                platform = selectedPlatform,
                                onlyToday = onlyToday
                            )
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) { Text(stringResource(R.string.filter_apply)) }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
