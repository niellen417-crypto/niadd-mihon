# Niadd para Mihon — pacote de compilação

Este pacote contém um primeiro projeto de fonte para `https://br.niadd.com` e um workflow do GitHub Actions que baixa o ambiente de extensões Keiyoushi, cria o módulo `pt/niadd` e tenta compilar um APK de depuração.

## O que está incluído

- `source/Niadd.kt`: implementação inicial usando a API `KeiSource` / extensions-lib 1.6.
- `.github/workflows/build-apk.yml`: workflow de compilação em nuvem.

## Como gerar o APK pelo celular (sem Termux/AndroidIDE)

1. No navegador do celular, entre em https://github.com e crie uma conta ou entre na sua conta.
2. Crie um repositório novo chamado `niadd-mihon` e deixe-o **Public** (o GitHub Actions gratuito funciona para repositórios públicos).
3. Extraia este ZIP no celular.
4. No repositório GitHub, use **Add file → Upload files** e envie o conteúdo extraído, mantendo a estrutura de pastas. Envie também a pasta oculta `.github` (se o seletor de arquivos esconder pastas ocultas, ative a opção para mostrar arquivos ocultos ou crie o workflow pelo editor web).
5. Faça o commit dos arquivos na branch `main`.
6. Abra a aba **Actions** do repositório. Se aparecer uma mensagem para habilitar Actions, habilite.
7. Selecione **Build Niadd APK** e toque em **Run workflow**.
8. Quando terminar, abra a execução concluída. Na parte inferior, em **Artifacts**, baixe `Niadd-Mihon-APK`.
9. Extraia o artefato baixado e instale o APK no Android. Autorize a instalação pelo navegador/gerenciador de arquivos se o Android solicitar.

## Avisos importantes

- Este é um primeiro rascunho de integração, não um APK já compilado. O workflow precisa executar com sucesso para gerar o arquivo.
- A estrutura do site Niadd foi observada em páginas públicas, mas os seletores de busca, catálogo, detalhes e imagens podem precisar de correções. O workflow não testa o comportamento dentro do Mihon.
- A extensão usa a API moderna do repositório Keiyoushi (`KeiSource`, libVersion 1.6). Não há garantia de compatibilidade com toda versão antiga/fork do Mihon; a instalação e abertura devem ser verificadas no seu `0.20.4`.
- APK de depuração é assinado com chave de depuração do runner. Se você recompilar em outra execução, a assinatura pode mudar e o Android pode exigir desinstalar a versão anterior antes de instalar a nova.
- O Mihon alerta que extensões de terceiros têm acesso amplo ao aplicativo. Instale apenas código que você confia.
