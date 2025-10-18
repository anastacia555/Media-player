package com.example.player.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;import android.app.PendingIntent;
import android.app.Service;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Binder;
import android.os.Build;
import android.os.IBinder;
import android.support.v4.media.MediaMetadataCompat;
import android.support.v4.media.session.MediaSessionCompat;
import android.support.v4.media.session.PlaybackStateCompat;
import android.util.Log;

import androidx.core.app.NotificationCompat;
import androidx.media.session.MediaButtonReceiver;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;

import com.example.player.Model.Musica;
import com.example.player.R;
import com.example.player.view.MainActivity;

import java.util.ArrayList;
import java.util.List;

public class MusicService extends Service {

    private static final String TAG = "MusicService";
    private final IBinder binder = new MusicBinder();
    private ExoPlayer player;
    private MediaSessionCompat mediaSession;
    private List<Musica> playlist = new ArrayList<>();
    private int currentTrackIndex = -1;
    private boolean isShuffle = false;
    private boolean isRepeat = false;
    private MusicServiceListener listener;

    private static final String CHANNEL_ID = "MusicPlayerChannel";
    private static final int NOTIFICATION_ID = 1;

    public static void startServiceWithPlaylist(Context context, ArrayList<Musica> playlist, Musica startSong) {
        Intent serviceIntent = new Intent(context, MusicService.class);
        serviceIntent.putParcelableArrayListExtra("playlist", playlist);
        serviceIntent.putExtra("start_song_uri", startSong.getUri().toString());
        context.startService(serviceIntent);
    }

    public interface MusicServiceListener {
        void onTrackChanged(Musica musica);
        void onPlaybackStateChanged(boolean isPlaying);
    }

    public class MusicBinder extends Binder {
        public MusicService getService() {
            return MusicService.this;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        player = new ExoPlayer.Builder(this).build();
        setupMediaSession();
        player.addListener(new Player.Listener() {
            @Override
            public void onPlaybackStateChanged(int playbackState) {
                if (playbackState == Player.STATE_ENDED) {
                    playNext();
                }
                updatePlaybackState();
            }

            @Override
            public void onIsPlayingChanged(boolean isPlaying) {
                if (listener != null) {
                    listener.onPlaybackStateChanged(isPlaying);
                }
                updatePlaybackState();
                updateNotification();
            }
        });
    }

    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    // ========== CORREÇÃO 2: onStartCommand usa a nova lógica unificada ==========
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) {
            String action = intent.getAction();

            // Verifica se é um comando para iniciar com uma nova playlist
            if (intent.hasExtra("playlist") && intent.hasExtra("start_song_uri")) {
                List<Musica> newPlaylist = intent.getParcelableArrayListExtra("playlist");
                String uriString = intent.getStringExtra("start_song_uri");
                Musica startSong = null;

                if (newPlaylist != null) {
                    // Encontra o objeto Musica correspondente na nova playlist
                    for (Musica song : newPlaylist) {
                        if (song.getUri().toString().equals(uriString)) {
                            startSong = song;
                            break;
                        }
                    }
                }

                if (startSong != null) {
                    // USA O NOSSO NOVO MÉTODO UNIFICADO!
                    setPlaylistAndPlay(newPlaylist, startSong);
                }

            } else if (action != null) {
                // Lógica para lidar com cliques nos botões da notificação
                MediaButtonReceiver.handleIntent(mediaSession, intent);
            }
        }
        return START_STICKY;
    }
    // =========================================================================

    private void setupMediaSession() {
        ComponentName mediaButtonReceiver = new ComponentName(this, MediaButtonReceiver.class);
        mediaSession = new MediaSessionCompat(this, "MusicService", mediaButtonReceiver, null);

        mediaSession.setCallback(new MediaSessionCompat.Callback() {
            @Override public void onPlay() { togglePlayPause(); }
            @Override public void onPause() { togglePlayPause(); }
            @Override public void onSkipToNext() { playNext(); }
            @Override public void onSkipToPrevious() { playPrevious(); }
            @Override public void onSeekTo(long pos) { player.seekTo(pos); }
        });
        mediaSession.setActive(true);
    }

    private void playCurrentTrack() {
        if (playlist.isEmpty() || currentTrackIndex < 0 || currentTrackIndex >= playlist.size()) {
            Log.w(TAG, "playCurrentTrack falhou: playlist vazia ou índice inválido.");
            return;
        }

        Musica track = playlist.get(currentTrackIndex);
        player.setMediaItem(MediaItem.fromUri(track.getUri()));
        player.prepare();
        player.play();

        if (listener != null) listener.onTrackChanged(track);
        updateMetadata(track);
        startForeground(NOTIFICATION_ID, buildNotification());
    }

    // ========== CORREÇÃO 1: Novo método unificado ==========
    /**
     * Define uma nova playlist e começa a tocar uma música específica dessa lista.
     * Esta é a forma mais segura de iniciar a reprodução de uma nova fila.
     */
    public void setPlaylistAndPlay(List<Musica> newPlaylist, Musica startSong) {
        Log.d(TAG, "Definindo nova playlist com " + newPlaylist.size() + " músicas. Tocando: " + startSong.getTitulo());
        // 1. Define a nova playlist.
        this.playlist = new ArrayList<>(newPlaylist);

        // 2. Encontra o índice da música a ser tocada DENTRO da nova lista.
        this.currentTrackIndex = this.playlist.indexOf(startSong);

        if (this.currentTrackIndex != -1) {
            // 3. Se a música foi encontrada, toca.
            playCurrentTrack();
        } else if (!this.playlist.isEmpty()) {
            // 4. Fallback: se a música não foi encontrada, toca a primeira da nova playlist.
            Log.w(TAG, "Música de início não encontrada na playlist. Tocando a primeira.");
            this.currentTrackIndex = 0;
            playCurrentTrack();
        }
    }
    // ========================================================

    public void playSong(Musica musica) {
        currentTrackIndex = playlist.indexOf(musica);
        if (currentTrackIndex != -1) {
            playCurrentTrack();
        } else {
            Log.w(TAG, "playSong falhou: música '" + musica.getTitulo() + "' não encontrada na playlist atual.");
        }
    }

    public void togglePlayPause() {
        if (player.getPlaybackState() == Player.STATE_IDLE || player.getPlaybackState() == Player.STATE_ENDED) {
            playCurrentTrack();
        } else if (player.isPlaying()) {
            player.pause();
        } else {
            player.play();
        }
    }

    public void playNext() {
        if (playlist.isEmpty()) return;

        if (isRepeat) {
            player.seekTo(0);
            player.play();
            return;
        }

        if (isShuffle) {
            currentTrackIndex = (int) (Math.random() * playlist.size());
        } else {
            currentTrackIndex = (currentTrackIndex + 1) % playlist.size();
        }

        playCurrentTrack();
    }

    public void playPrevious() {
        if (playlist.isEmpty()) return;
        currentTrackIndex = (currentTrackIndex > 0) ? currentTrackIndex - 1 : playlist.size() - 1;
        playCurrentTrack();
    }

    private Notification buildNotification() {
        createNotificationChannel();
        Musica currentTrack = getCurrentTrack();

        int playPauseIcon = player.isPlaying() ? R.drawable.pausa : R.drawable.botao_play_ponta_de_seta;
        String playPauseText = player.isPlaying() ? "Pause" : "Play";

        Intent intent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle(currentTrack != null ? currentTrack.getTitulo() : "Music Player")
                .setContentText(currentTrack != null ? currentTrack.getArtista() : "...")
                .setSmallIcon(R.drawable.nota_musical)
                .setContentIntent(pendingIntent)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setOngoing(player.isPlaying())
                .addAction(R.drawable.anterior, "Previous", MediaButtonReceiver.buildMediaButtonPendingIntent(this, PlaybackStateCompat.ACTION_SKIP_TO_PREVIOUS))
                .addAction(playPauseIcon, playPauseText, MediaButtonReceiver.buildMediaButtonPendingIntent(this, PlaybackStateCompat.ACTION_PLAY_PAUSE))
                .addAction(R.drawable.proximo, "Next", MediaButtonReceiver.buildMediaButtonPendingIntent(this, PlaybackStateCompat.ACTION_SKIP_TO_NEXT))
                .setStyle(new androidx.media.app.NotificationCompat.MediaStyle()
                        .setMediaSession(mediaSession.getSessionToken())
                        .setShowActionsInCompactView(0, 1, 2))
                .build();
    }

    private void updateNotification() {
        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify(NOTIFICATION_ID, buildNotification());
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "Music Player Controls", NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
    }

    private void updateMetadata(Musica track) {
        if (track == null) return;
        MediaMetadataCompat.Builder metadataBuilder = new MediaMetadataCompat.Builder()
                .putString(MediaMetadataCompat.METADATA_KEY_TITLE, track.getTitulo())
                .putString(MediaMetadataCompat.METADATA_KEY_ARTIST, track.getArtista())
                .putLong(MediaMetadataCompat.METADATA_KEY_DURATION, track.getDuration());
        mediaSession.setMetadata(metadataBuilder.build());
    }

    private void updatePlaybackState() {
        long actions = PlaybackStateCompat.ACTION_PLAY | PlaybackStateCompat.ACTION_PAUSE | PlaybackStateCompat.ACTION_PLAY_PAUSE |
                PlaybackStateCompat.ACTION_SKIP_TO_NEXT | PlaybackStateCompat.ACTION_SKIP_TO_PREVIOUS | PlaybackStateCompat.ACTION_SEEK_TO;
        int state = player.isPlaying() ? PlaybackStateCompat.STATE_PLAYING : PlaybackStateCompat.STATE_PAUSED;

        PlaybackStateCompat.Builder stateBuilder = new PlaybackStateCompat.Builder()
                .setActions(actions)
                .setState(state, player.getCurrentPosition(), 1.0f);
        mediaSession.setPlaybackState(stateBuilder.build());
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mediaSession != null) {
            mediaSession.release();
        }
        if (player != null) {
            player.release();
        }
    }

    public void setListener(MusicServiceListener listener) { this.listener = listener; }
    public void setPlaylist(List<Musica> newPlaylist) { this.playlist = new ArrayList<>(newPlaylist); }
    public boolean isPlaying() { return player != null && player.isPlaying(); }
    public int getDuration() { return player != null ? (int) player.getDuration() : 0; }
    public int getCurrentPosition() { return player != null ? (int) player.getCurrentPosition() : 0; }
    public Musica getCurrentTrack() { return (currentTrackIndex != -1 && !playlist.isEmpty() && currentTrackIndex < playlist.size()) ? playlist.get(currentTrackIndex) : null; }
    public void seekTo(int position) { if (player != null) player.seekTo(position); }
    public boolean toggleShuffle() { isShuffle = !isShuffle; return isShuffle; }
    public boolean toggleRepeat() { isRepeat = !isRepeat; return isRepeat; }
    public boolean isShuffleActive() { return isShuffle; }
    public boolean isRepeatActive() { return isRepeat; }
}
