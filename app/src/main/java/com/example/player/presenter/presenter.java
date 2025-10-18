package com.example.player.presenter;

import android.app.Application;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;
import android.os.IBinder;
import android.provider.MediaStore;
import android.util.Log;

import com.example.player.Model.Musica;
import com.example.player.data.Playlist;
import com.example.player.data.PlaylistRepository;
import com.example.player.service.MusicService;

import java.util.ArrayList;
import java.util.List;

public class presenter implements MusicContract.Presenter, MusicService.MusicServiceListener {

    private static final String TAG = "Presenter";
    private final MusicContract.View view;
    private final Context context;
    private MusicService musicService;
    private boolean isBound = false;
    private final Handler seekBarHandler = new Handler();
    private List<Musica> pendingPlaylist = null;

    private final PlaylistRepository playlistRepository;

    public presenter(MusicContract.View view, Context context) {
        this.view = view;
        this.context = context;
        this.playlistRepository = new PlaylistRepository((Application) context.getApplicationContext());
    }

    private final ServiceConnection serviceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            MusicService.MusicBinder binder = (MusicService.MusicBinder) service;
            musicService = binder.getService();
            musicService.setListener(presenter.this);
            isBound = true;
            Log.d(TAG, "MusicService Conectado");

            if (pendingPlaylist != null) {
                musicService.setPlaylist(pendingPlaylist);
                pendingPlaylist = null; // Limpa após o uso
            }
            updateUI();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            if (musicService != null) {
                musicService.setListener(null);
            }
            musicService = null;
            isBound = false;
            Log.d(TAG, "MusicService Desconectado");
        }
    };

    @Override
    public void bind() {
        Intent intent = new Intent(context, MusicService.class);
        context.startService(intent);
        context.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE);
    }

    @Override
    public void unbind() {
        if (isBound) {
            stopSeekBarUpdater();
            context.unbindService(serviceConnection);
            isBound = false;
        }
    }

    @Override
    public void loadMusic() {
        List<Musica> musicList = new ArrayList<>();
        Uri collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
        String[] projection = {
                MediaStore.Audio.Media.TITLE,
                MediaStore.Audio.Media.ARTIST,
                MediaStore.Audio.Media.DURATION,
                MediaStore.Audio.Media.DATA
        };
        String selection = MediaStore.Audio.Media.IS_MUSIC + "!= 0";
        String sortOrder = MediaStore.Audio.Media.TITLE + " ASC";

        try (Cursor cursor = context.getContentResolver().query(collection, projection, selection, null, sortOrder)) {
            if (cursor != null) {
                int titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE);
                int artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST);
                int durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION);
                int dataColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA);

                while (cursor.moveToNext()) {
                    String title = cursor.getString(titleColumn);
                    String artist = cursor.getString(artistColumn);
                    long duration = cursor.getLong(durationColumn);
                    String data = cursor.getString(dataColumn);
                    Uri uri = Uri.parse(data);
                    musicList.add(new Musica(title, artist, uri, duration));
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Erro ao carregar músicas", e);
        }

        view.showPlaylist(musicList);

        if (isBound && musicService != null) {
            musicService.setPlaylist(musicList);
        } else {
            pendingPlaylist = musicList;
        }
    }

    public void updatePlaylistInView(List<Musica> newPlaylist) {
        if (view != null) {
            view.showPlaylist(newPlaylist);
        }
        if (isBound && musicService != null) {
            musicService.setPlaylist(newPlaylist);
        } else {
            pendingPlaylist = newPlaylist;
        }
    }

    public void updatePlaylistAndPlay(List<Musica> newPlaylist, Musica startSong) {
        if (view != null) {
            view.showPlaylist(newPlaylist);
        }
        if (isBound && musicService != null) {
            musicService.setPlaylistAndPlay(newPlaylist, startSong);
        } else {
            pendingPlaylist = newPlaylist;
        }
    }

    @Override
    public void onPlayPauseClicked() {
        if (!isBound || musicService == null) return;
        musicService.togglePlayPause();
    }

    @Override
    public void onNextClicked() {
        if (!isBound || musicService == null) return;
        musicService.playNext();
    }

    @Override
    public void onPreviousClicked() {
        if (!isBound || musicService == null) return;
        musicService.playPrevious();
    }

    @Override
    public void onShuffleClicked() {
        if (!isBound || musicService == null) return;
        boolean isShuffle = musicService.toggleShuffle();
        view.updateShuffleButton(isShuffle);
    }

    @Override
    public void onRepeatClicked() {
        if (!isBound || musicService == null) return;
        boolean isRepeat = musicService.toggleRepeat();
        view.updateRepeatButton(isRepeat);
    }

    @Override
    public void onSeekBarProgressChanged(int progress, boolean fromUser) {
        if (isBound && musicService != null && fromUser) {
            musicService.seekTo(progress);
        }
    }

    @Override
    public void onMusicSelected(Musica musica) {
        if (!isBound || musicService == null) return;
        musicService.playSong(musica);
    }

    @Override
    public boolean isPlaying() {
        if (isBound && musicService != null) {
            return musicService.isPlaying();
        }
        return false;
    }

    private void updateUI() {
        if (!isBound || view == null || musicService == null) return;
        onPlaybackStateChanged(musicService.isPlaying());
        onTrackChanged(musicService.getCurrentTrack());
        view.updateShuffleButton(musicService.isShuffleActive());
        view.updateRepeatButton(musicService.isRepeatActive());
    }

    // ========================================================
    // ====== MUDANÇA PRINCIPAL FEITA AQUI ====================
    // ========================================================
    @Override
    public void onTrackChanged(Musica musica) {
        if (view == null) return;

        if (musica != null) {
            // Atualiza as informações da música na UI
            view.showMusicInfo(musica.getTitulo(), musica.getArtista());

            // Garante que a animação está sendo gerenciada
            if (isBound && musicService != null && musicService.isPlaying()) {
                // Se uma nova faixa começou e o player está tocando,
                // reseta a animação e a inicia novamente.
                view.resetAlbumArtRotation();
                view.startAlbumArtRotation();
            }
        } else {
            // Caso em que a playlist termina ou há um erro
            view.showMusicInfo("Sem música", "Selecione uma faixa");
            view.resetAlbumArtRotation(); // Garante que a capa pare e zere a rotação
        }
    }

    @Override
    public void onPlaybackStateChanged(boolean isPlaying) {
        if (view != null) {
            view.updatePlayPauseButton(isPlaying);
            if (isPlaying) {
                // Apenas inicia/retoma a animação. O reset é feito no onTrackChanged.
                view.startAlbumArtRotation();
                startSeekBarUpdater();
            } else {
                view.stopAlbumArtRotation();
                stopSeekBarUpdater();
            }
        }
    }

    private final Runnable seekBarUpdateRunnable = new Runnable() {
        @Override
        public void run() {
            if (isBound && musicService != null && musicService.isPlaying()) {
                view.updateSeekBar(musicService.getCurrentPosition(), musicService.getDuration());
                seekBarHandler.postDelayed(this, 1000);
            }
        }
    };

    private void startSeekBarUpdater() {
        stopSeekBarUpdater();
        seekBarHandler.post(seekBarUpdateRunnable);
    }

    private void stopSeekBarUpdater() {
        seekBarHandler.removeCallbacks(seekBarUpdateRunnable);
    }

    public List<Playlist> getPlaylistsForDialog() {
        return playlistRepository.getAllPlaylistsList();
    }

    public void addSongToPlaylist(Musica musica, Playlist playlist) {
        if (playlistRepository != null && musica != null && playlist != null) {
            playlistRepository.addSongToPlaylist(musica, playlist);
        }
    }

    public Musica getCurrentMusic() {
        if (isBound && musicService != null) {
            return musicService.getCurrentTrack();
        }
        return null;
    }
}
