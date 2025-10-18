# Music Player for Android

![Player Screenshot](https://i.imgur.com/link_para_sua_screenshot.png)
*(Sugestão: Tire uma screenshot do app funcionando, faça o upload em um site como [Imgur](https://imgur.com/upload) e cole o link aqui)*

Um player de música nativo para Android, construído com uma arquitetura moderna e limpa (MVP), focado em performance, estabilidade e funcionalidades essenciais para uma experiência de áudio de alta qualidade.

---

## 📋 Índice

- [Sobre o Projeto](#-sobre-o-projeto)
- [✨ Funcionalidades](#-funcionalidades)
- [🛠️ Tecnologias e Arquitetura](#️-tecnologias-e-arquitetura)
    - [Arquitetura MVP](#arquitetura-mvp)
    - [Principais Bibliotecas](#principais-bibliotecas)
- [⚙️ Como Compilar e Executar](#️-como-compilar-e-executar)
- [🏗️ Estrutura do Projeto](#️-estrutura-do-projeto)
- [📝 Desafios e Soluções](#-desafios-e-soluções)
- [🚀 Próximos Passos](#-próximos-passos)
- [✒️ Autor](#️-autor)

---

## 📌 Sobre o Projeto

Este projeto foi desenvolvido como uma solução completa para reprodução de áudio local em dispositivos Android. O objetivo era criar um aplicativo que não apenas funcionasse, mas que fosse construído sobre uma base de código organizada, escalável e de fácil manutenção, utilizando as melhores práticas de desenvolvimento Android.

O aplicativo permite que os usuários acessem todas as músicas armazenadas em seu dispositivo, organizem-nas em playlists personalizadas e controlem a reprodução através de uma interface intuitiva e de um serviço de áudio robusto que continua funcionando em segundo plano.

---

## ✨ Funcionalidades

-   ▶️ **Reprodução de Áudio em Segundo Plano:** Utiliza um `Foreground Service` para garantir que a música não pare quando o aplicativo é minimizado ou a tela é desligada.
-   🎶 **Carregamento Automático:** Escaneia o armazenamento do dispositivo para encontrar e listar todos os arquivos de áudio compatíveis.
-   📋 **Gerenciamento de Playlists:**
    -   Criação de novas playlists.
    -   Adição de músicas a playlists existentes.
    -   Visualização e remoção de músicas de uma playlist.
    -   Persistência de dados com o banco de dados **Room**.
-   🎛️ **Controles de Reprodução Avançados:**
    -   Play, Pause, Próxima e Anterior.
    -   Modo Aleatório (Shuffle).
    -   Modo Repetir (Repeat).
    -   Barra de progresso (SeekBar) interativa.
-   🔔 **Notificação com Controles:** Uma notificação customizada com botões de controle permite gerenciar a música diretamente da central de notificações ou da tela de bloqueio.
-   🎤 **Reconhecimento de Música (Shazam-like):** Integração com a API do Shazam para identificar músicas que estão tocando no ambiente (requer permissão de microfone).
-   🎨 **Interface Moderna e Animada:**
    -   Animação de rotação da capa do álbum durante a reprodução.
    -   Uso de `RecyclerView` para exibição eficiente de longas listas de músicas.
    -   Design limpo e responsivo.

---

## 🛠️ Tecnologias e Arquitetura

O projeto foi estruturado seguindo o padrão de arquitetura **Model-View-Presenter (MVP)** para garantir uma separação clara de responsabilidades.

### Arquitetura MVP

-   **Model:** Camada de dados. Representada pelas classes em `data/` (Room, Repository) e `Model/` (`Musica.java`), responsáveis por buscar e gerenciar os dados (músicas e playlists).
-   **View:** Camada de UI. Representada pelas `Activities` (`MainActivity`, `PlaylistDetailsActivity`), responsáveis apenas por exibir os dados na tela e capturar as interações do usuário, delegando toda a lógica para o Presenter.
-   **Presenter:** O cérebro da aplicação. Orquestra a comunicação entre a View e o Model. Recebe os eventos da View (ex: "botão de play clicado"), processa a lógica e comanda as atualizações na View e as ações no Model/Service.
-   **Service (`MusicService`):** Um componente desacoplado que gerencia o `ExoPlayer` e a lógica de reprodução. O Presenter se conecta a este serviço para controlar o áudio.

### Principais Bibliotecas

-   **ExoPlayer (Media3):** A biblioteca recomendada pelo Google para reprodução de mídia, oferecendo mais flexibilidade e controle do que o `MediaPlayer` tradicional.
-   **Android Room:** Parte do Android Jetpack, usada para criar e gerenciar um banco de dados SQLite local de forma robusta e com menos código boilerplate.
-   **RecyclerView:** Para exibir listas de músicas e playlists de forma eficiente.
-   **AndroidX Libraries:** Conjunto de bibliotecas que formam a base do desenvolvimento moderno para Android.

---

## ⚙️ Como Compilar e Executar

1.  **Clone o Repositório:**
    