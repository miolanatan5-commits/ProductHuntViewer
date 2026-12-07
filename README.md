# Product Hunt Viewer — v1.3.2

Android app (Kotlin + Jetpack Compose) para navegar e filtrar lançamentos
do Product Hunt pela API GraphQL v2, com acessibilidade TalkBack.

## O que mudou na v1.3.2 — cartão do produto no "Um por vez" corrigido

- **Cartão do produto aparecendo no TalkBack (relato do Natan na v1.3.1):**
  o chip "Um por vez" já estava rotulado certinho, mas o produto não
  aparecia: o TalkBack só encontrava os botões de anterior/próximo.
  Causa: na v1.3.1 o clique + a descrição do cartão foram parar numa
  Column INTERNA, dentro de um Card que era só contêiner visual — esse
  nó interno nunca entrou na ordem de foco do TalkBack no A31. Agora o
  cartão tem UM SÓ nó clicável, e ele é o mais externo: o próprio Card,
  via `Card(onClick)`, com `contentDescription` completa (nome, tagline,
  votos, comentários, tópicos, "Toque para ver os detalhes") e
  Role.Button no mesmo nó. Não há mais nenhum clickable aninhado dentro
  do cartão. O botão de favorito virou IRMÃO do Card (sobreposto no
  canto, dentro de um Box), para o mergeDescendants do Card não
  engoli-lo — continua item separado, com rótulo próprio. O cartão
  aparece também sem miniatura (só texto). O indicador "Produto X de Y"
  e os botões Anterior/Próximo não mudaram — já estavam rotulados.

## O que mudou na v1.3.1 — rótulos do TalkBack corrigidos + inglês

- **Rótulos do modo "Um por vez" corrigidos (relato do Natan na v1.3):**
  o chip "Um por vez", os botões "Produto anterior" / "Próximo produto"
  e o cartão do produto anunciavam só "botão" no TalkBack. Causa: os
  botões dependiam só do Text filho, e a descrição do cartão vivia numa
  Column interna, dentro de um Card clicável — o TalkBack focava o Card
  ("botão") e nunca alcançava a descrição do filho. Agora cada controle
  tem `contentDescription` explícito no próprio nó (semantics +
  Role.Button / Role.Checkbox), com o estado ligado/desligado anunciado
  nos chips, e o clique + a descrição do cartão estão no mesmo nó (a
  coluna de texto), com o botão de favorito como item separado. O
  indicador "Produto X de Y · Página N" também tem contentDescription
  explícito + liveRegion.
- **Tradução para o inglês:** todos os textos da interface foram para
  `res/values/strings.xml` (português) e `res/values-en/strings.xml`
  (inglês), e o app segue o idioma do sistema Android. Os erros da API
  também traduzem (a API devolve uma chave estável e a interface resolve
  para o texto localizado). Nomes de produtos, descrições e tópicos vindos
  da API não são traduzidos. Datas no formato ISO da API continuam como
  vêm do servidor.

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
