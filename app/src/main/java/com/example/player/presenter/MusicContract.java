package com.example.player.presenter;

import com.example.player.Model.Musica;
import java.util.List;

public interface MusicContract {

    // A View (MainActivity) precisa implementar estes métodos para que o Presenter possa chamá-los
    interface View {
        void showMusicInfo(String title, String artist);
        void updatePlayPauseButton(boolean isPlaying);
        void updateSeekBar(int currentPosition, int duration);
        void updateShuffleButton(boolean isActive);
        void updateRepeatButton(boolean isActive);
        void showPlaylist(List<Musica> musicList);

        // --- MÉTODOS PARA ANIMAÇÃO DA CAPA ---
        void startAlbumArtRotation();
        void stopAlbumArtRotation();
        void resetAlbumArtRotation(); // <-- MÉTODO ADICIONADO AQUI
    }

    // O Presenter precisa implementar estes métodos para que a View possa chamá-los
    interface Presenter {
        void bind();
        void unbind();
        void loadMusic();
        void onPlayPauseClicked();
        void onNextClicked();
        void onPreviousClicked();
        void onShuffleClicked();
        void onRepeatClicked();
        void onSeekBarProgressChanged(int progress, boolean fromUser);
        void onMusicSelected(Musica musica);

        boolean isPlaying();
    }
}
