package com.natam.producthunt.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.natam.producthunt.R
import com.natam.producthunt.data.ApiResult

/**
 * Resolve um erro da API para o texto localizado que o usuário vê.
 * A API (sem Context) devolve só uma chave estável + detalhe; a tradução
 * acontece aqui, na interface, no idioma do sistema — por isso os erros
 * também mudam de idioma junto com o resto do app.
 * Mensagens vindas do servidor GraphQL (chave "server") já chegam em
 * inglês e são exibidas como vieram.
 */
@Composable
fun apiErrorText(error: ApiResult.Error): String = when (error.key) {
    "no_token" -> stringResource(R.string.err_no_token)
    "invalid_token" -> stringResource(R.string.err_invalid_token)
    "invalid_token_short" -> stringResource(R.string.err_invalid_token_short)
    "http_error" -> stringResource(R.string.err_http, error.detail ?: "?")
    "unknown_error" -> stringResource(R.string.err_unknown)
    "connection_failed" -> stringResource(
        R.string.err_connection,
        error.detail ?: stringResource(R.string.err_check_internet)
    )
    "unexpected_error" -> stringResource(R.string.err_unexpected, error.detail ?: "")
    "parse_response" -> stringResource(R.string.err_parse_response, error.detail ?: "")
    "parse_post" -> stringResource(R.string.err_parse_post, error.detail ?: "")
    "parse_topics" -> stringResource(R.string.err_parse_topics, error.detail ?: "")
    "enter_token" -> stringResource(R.string.err_enter_token)
    "server" -> error.detail ?: stringResource(R.string.err_unknown)
    else -> error.detail ?: stringResource(R.string.err_unknown)
}
