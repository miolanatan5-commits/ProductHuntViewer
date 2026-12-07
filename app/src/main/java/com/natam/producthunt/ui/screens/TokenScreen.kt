package com.natam.producthunt.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.natam.producthunt.R
import com.natam.producthunt.data.ApiResult
import com.natam.producthunt.ui.apiErrorText

/**
 * Primeiro uso (melhoria 1): guia passo a passo para criar o developer
 * token, em vez de só pedir para colar um token sem explicar.
 *
 * Por que não há login OAuth automático aqui: o OAuth do Product Hunt
 * exige uma aplicação registrada com client_id (e redirect URI) — não
 * existe um client_id público para embutir, e embutir um segredo no app
 * seria inseguro. Por isso o fluxo é: o usuário cria a aplicação dele
 * no site (grátis, 2 minutos), copia só o Developer Token e cola aqui.
 * O token continua sendo validado pela API antes de entrar, e fica
 * salvo criptografado só neste aparelho.
 *
 * Acessibilidade: nenhum contentDescription em OutlinedTextField — o
 * label "Developer token" é o nome acessível do campo (o mesmo padrão
 * corrigido no cliente de e-mail).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TokenScreen(
    tokenValue: String,
    onTokenChange: (String) -> Unit,
    onSubmit: () -> Unit,
    isValidating: Boolean,
    errorMessage: ApiResult.Error?
) {
    val uriHandler = LocalUriHandler.current
    var showToken by remember { mutableStateOf(false) }
    val applicationsUrl = "https://www.producthunt.com/v2/oauth/applications"
    val errorText = errorMessage?.let { apiErrorText(it) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.semantics { heading() }
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.token_intro),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.token_how_to),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { heading() }
        )
        Spacer(Modifier.height(8.dp))
        val steps = listOf(
            stringResource(R.string.token_step1),
            stringResource(R.string.token_step2),
            stringResource(R.string.token_step3),
            stringResource(R.string.token_step4),
            stringResource(R.string.token_step5)
        )
        steps.forEach { step ->
            Text(
                text = step,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
        }

        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = { uriHandler.openUri(applicationsUrl) },
            modifier = Modifier.fillMaxWidth()
        ) { Text(stringResource(R.string.token_open_page)) }

        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = tokenValue,
            onValueChange = onTokenChange,
            label = { Text(stringResource(R.string.token_field_label)) },
            singleLine = true,
            visualTransformation = if (showToken) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            isError = errorMessage != null,
            supportingText = { errorText?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth()
        )
        TextButton(onClick = { showToken = !showToken }) {
            Text(
                stringResource(
                    if (showToken) R.string.token_hide else R.string.token_show
                )
            )
        }

        Spacer(Modifier.height(8.dp))
        Button(
            onClick = onSubmit,
            enabled = !isValidating,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isValidating) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp))
            } else {
                Text(stringResource(R.string.token_enter))
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.token_note),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
    }
}
