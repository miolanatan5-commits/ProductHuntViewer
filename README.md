# Product Hunt Viewer — v1.3

Android app (Kotlin + Jetpack Compose) para navegar e filtrar lançamentos
do Product Hunt pela API GraphQL v2, com acessibilidade TalkBack.

## O que mudou na v1.3 — modo "Um por vez"

- Novo chip **"Um por vez"** na tela principal, ao lado de "Só hoje" e
  "Favoritos": a lista some e aparece **só um produto por vez**, grande,
  com o mesmo cartão acessível de antes (tocar abre os detalhes).
- Botões grandes **"Produto anterior"** e **"Próximo produto"** (56 dp de
  altura, nomes claros para o TalkBack). O anterior fica desativado no
  primeiro produto; no último produto da página, o próximo busca a
  próxima página da API automaticamente, em vez de travar.
- Indicador **"Produto X de Y · Página N"** com liveRegion educada: o
  TalkBack anuncia a posição a cada troca, sem exigir rolagem com dois
  dedos. Motivo: no Samsung do Natan, com muitos itens na tela o resto
  sumia e era preciso rolar com dois dedos para voltar.
- A preferência fica salva e o modo continua ligado ao reabrir o app.
- Funciona com os filtros "Só hoje" e "Favoritos": a navegação é só
  dentro da lista filtrada atual; ao trocar de filtro ou atualizar, volta
  ao primeiro produto. A lista normal continua igual com o modo desligado.

## O que mudou na v1.2.1 (correções da revisão do PR #2)

- Lista não trava mais carregando para sempre ao trocar o filtro durante
  um carregamento (a busca antiga é cancelada e a nova sempre começa).
- Favoritos sobrevivem ao reinício: além dos IDs, os dados completos dos
  posts favoritos são persistidos; IDs sem dados são buscados pela API.
- Interruptor "Somente hoje" com rótulo conectado ao TalkBack.
- Voltar na tela de detalhes volta para a lista (não sai do app).
- `signOut()` invalida respostas em voo.
- Wrapper do Gradle regenerado com `distributionSha256Sum` e
  `validateDistributionUrl=true`; `.gitignore` com `*.jks` de volta.
- Contador do modo Favoritos mostra a contagem de favoritos; slug de
  tópico resolvido por slug/nome exato; campo do token com `private set`.

## O que mudou na v1.2

1. **Primeiro uso / token:** guia passo a passo dentro do app para criar
   o developer token em producthunt.com/v2/oauth/applications, botão que
   abre a página, validação do token e botão "Mostrar token". Não há login
   OAuth automático: o OAuth do Product Hunt exige uma aplicação registrada
   com client_id — não existe client_id público para embutir, e embutir
   segredo seria inseguro. O token continua salvo criptografado só no aparelho.
2. **Tela de detalhes in-app:** tocar num lançamento abre os detalhes
   dentro do app (descrição completa, site, makers, tópicos, votos,
   comentários, data) com botões "Abrir no Product Hunt", "Abrir site do
   produto", "Favoritar" e "Voltar".
3. **Acessibilidade TalkBack:** cada cartão é um único item acessível
   (nome, tagline, votos, comentários, tópicos), miniatura decorativa fora
   da navegação do leitor de tela, headings, botão Atualizar na tela
   principal e feedback acessível para carregando/erro/vazio. Nenhum
   `contentDescription` em campo de texto: o label é o nome acessível.
4. **Pacote e limpeza:** pacote `com.natam.producthunt` (antes
   `com.example.producthunt`), versionCode 3, versionName 1.2, `.gitignore`
   cobrindo chaves e pastas de build.
5. **Favoritos e "Só hoje":** favoritos salvos localmente (IDs e dados
   dos posts em SharedPreferences, sem backend), botão favoritar na lista
   e nos detalhes, filtro de favoritos e chip rápido "Só hoje".

## Como obter o token

No app: toque em "Abrir página para criar o token", entre na conta do
Product Hunt, crie uma aplicação, copie só o **Developer Token** (não o
Client ID/Secret), cole no campo e toque em Entrar.

## Build

```sh
./gradlew assembleRelease   # precisa de release.properties + release.keystore na raiz (nunca subir ao GitHub)
./gradlew assembleDebug
```

`release.properties` e `*.keystore` estão no `.gitignore` e nunca devem
entrar no repositório nem no ZIP público do código-fonte.
