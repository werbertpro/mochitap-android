# Mochi Tap

Gato branco original que flutua sobre outros apps e mexe as patas no ritmo da digitação. Não é o personagem do meme: desenho, nome e código são próprios.

O texto digitado não é lido, não é salvo e não sai do celular. Não há servidor.

## O que o app faz

- Janela flutuante transparente (`SYSTEM_ALERT_WINDOW`), arrastável, com tamanho, opacidade e posição salvos.
- Patas alternadas, digitação rápida, repouso e reações (feliz, sono, surpresa, amor, festa, toque).
- Serviço em primeiro plano só enquanto o gato está na tela. Parado, o desenho baixa para cerca de 12 fps.
- Acessibilidade **opcional**. Sem ela, teclado físico e virtual de outros apps não chegam neste processo. O botão "Testar patinha" funciona sempre.
- Peles: branco, cinza, calico, noite.

## Limitações reais

- Android não entrega teclas de Gboard, SwiftKey ou USB para um app comum. O caminho oficial é o serviço de acessibilidade, e o usuário precisa ligá-lo à mão.
- O serviço pede filtro de teclas. Ele devolve `false` (não consome a tecla) e ignora eventos de senha. Mesmo assim, só ative se concordar com essa permissão.
- Em Xiaomi, Oppo, Vivo e similares, a sobreposição pode pedir um passo extra nas configurações do fabricante.
- minSdk 29 (Android 10), targetSdk 35.

## Compilar no GitHub e baixar o APK

O repositório já tem `.github/workflows/build-apk.yml`. No push para `main`, o Actions gera `app-debug.apk`.

1. Crie um repositório vazio no GitHub (sem README).
2. No computador, com [GitHub CLI](https://cli.github.com/) já autenticado (`gh auth login`):

```bash
unzip MochiTap-Android.zip -d MochiTap
cd MochiTap
git init
git add .
git commit -m "Mochi Tap Android"
git branch -M main
gh repo create mochitap-android --public --source=. --remote=origin --push
```

Sem `gh`, troque a última linha por:

```bash
git remote add origin https://github.com/SEU_USUARIO/mochitap-android.git
git push -u origin main
```

3. Abra **Actions** no repositório, espere o job **Build APK** ficar verde.
4. Baixe o artefato **MochiTap-debug**. Dentro está o APK.
5. No celular: Ajustes, instalar apps desconhecidos para o app de arquivos, e abra o APK.

Não envie o ZIP como um único arquivo pela página "Upload files". O GitHub não extrai ZIP de código, e o Actions não compila isso.

## Instalar

1. Abra o app e toque em **Ativar gato**. Aceite desenhar sobre outros apps.
2. Aceite a notificação (Android 13+).
3. Opcional: **Ativar leitura de teclas**, ligue Mochi Tap e autorize o filtro de teclas.
4. Arraste o gato. Tamanho, velocidade, opacidade e pele ficam no aparelho (DataStore).

## Assinatura release

O APK do Actions é de debug, instalável para teste. Para a Play Store, gere um keystore seu e não coloque a senha no repositório:

```bash
keytool -genkeypair -v -keystore mochitap.keystore -alias mochitap -keyalg RSA -keysize 2048 -validity 10000
```
