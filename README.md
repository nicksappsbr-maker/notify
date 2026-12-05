# Espelho de notificações

Notificações do celular no navegador do PC, via ntfy.sh, criptografadas com AES-256-GCM.

## Instalação
1. Crie um repositório no GitHub e envie todo o conteúdo desta pasta, incluindo `.github`.
2. Em **Actions > APK**, aguarde o build e baixe o artefato `espelho-apk`. Descompacte e instale o APK.
3. Em **Settings > Pages**, escolha "Deploy from a branch", branch `main`, pasta `/docs`.
4. No app: permita o acesso, escolha os apps, envie o código para o PC e ajuste a bateria.
5. Abra a página no PC, cole o código, clique em Conectar e permita as notificações.
6. No app, toque em "Enviar teste".

## Se algo não funcionar
- Android 13+ com APK instalado manualmente pode bloquear o acesso às notificações
  ("configuração restrita"). Em Informações do app > menu de três pontos > "Permitir configurações restritas".
- Em Ajustes de bateria, deixe o Espelho sem restrição.
- No PC, confira se o sistema permite notificações do navegador e se o modo foco está desligado.

## Limitações
- A página precisa estar aberta. O que chegar com ela fechada não aparece.
- O ntfy.sh público tem limite de mensagens por dia.
- O ntfy.sh não lê o conteúdo, mas vê horários, tamanho das mensagens e IPs.
- O código dá acesso às notificações: não compartilhe. Ele fica salvo no navegador;
  em PC compartilhado, use "Esquecer código".
- Cada build de debug do Actions pode ter outra assinatura. Para atualizar, desinstale
  o app antigo (um novo código será gerado).
- Para publicar na Play Store, configure assinatura de release e revise a política de dados.
