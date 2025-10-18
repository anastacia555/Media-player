package com.example.player.view;

// IMPORT CORRIGIDO: de 'Model' para 'model'
import com.example.player.Model.Musica;

import java.util.List;

public interface Contrato {
    interface View {
        void mostrarPlay();
        void mostrarPause();
        void mostrarStop();
        void mensagemErro(String mensagem);
        void informacaoMusica(String titulo, String artista);
        void updatePlayButton(boolean isPlaying);
        void updateSeekBar();
    }

    interface Presenter {
        void togglePlayPause();
        void next();
        void previous();
        void seekTo(int progress);
        void mudancaMusica(Musica musica);
        int getDuration();
        int getCurrentPosition();
        boolean isPlaying();
        void setShuffle(boolean shuffle);
        void setRepeat(boolean repeat);
        List<Musica> getPlaylist();
        void setPlaylist(List<Musica> playlist);
        Musica getCurrentMusic();
    }
}
