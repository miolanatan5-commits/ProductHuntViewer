# Product Hunt Viewer — v1.2

Android app (Kotlin + Jetpack Compose) para navegar e filtrar lançamentos
do Product Hunt pela API GraphQL v2, com acessibilidade TalkBack.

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
5. **Favoritos e "Só hoje":** favoritos salvos localmente (IDs em
   SharedPreferences, sem backend), botão favoritar na lista e nos
   detalhes, filtro de favoritos e chip rápido "Só hoje".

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
