package com.example.player.view;

import android.Manifest;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.player.Model.Musica;
import com.example.player.R;
import com.example.player.data.Playlist;
import com.example.player.presenter.MusicContract;
import com.example.player.presenter.presenter;
import com.example.player.service.AudioRecognizer;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity implements MusicContract.View, MusicAdapter.OnMusicClickListener, MusicAdapter.OnMusicOptionsClickListener {

    private static final String TAG = "MainActivity";

    private TextView textTitulo, textArtista, currentTime, totalTime;
    private SeekBar seekBar;
    private ImageButton btnPlay, btnNext, btnPrevious, btnShuffle, btnRepeat;
    private ImageView albumCover;
    private RecyclerView recyclerView;
    private ImageButton btnSeta, btnMenu, btnShazamToolbar;
    private MusicAdapter musicAdapter;
    private MusicContract.Presenter presenter;

    private List<Musica> fullDeviceMusicList = new ArrayList<>();

    private ObjectAnimator coverAnimator;
    private AudioRecognizer audioRecognizer;
    private boolean wasPlayingBeforeRecognition = false;

    private final ActivityResultLauncher<String> requestRecordAudioLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    startShazamRecognition();
                } else {
                    Toast.makeText(this, "Permissão de áudio é necessária.", Toast.LENGTH_LONG).show();
                }
            });

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) presenter.loadMusic();
                else Toast.makeText(this, "Permissão de leitura necessária.", Toast.LENGTH_LONG).show();
            });

    private final ActivityResultLauncher<Intent> musicListLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == AppCompatActivity.RESULT_OK && result.getData() != null) {
                    String selectedMusicUriString = result.getData().getStringExtra("selected_music_uri");
                    if (selectedMusicUriString != null) {
                        Uri selectedMusicUri = Uri.parse(selectedMusicUriString);
                        Musica selectedMusic = findMusicByUri(fullDeviceMusicList, selectedMusicUri);
                        if (selectedMusic != null) {
                            Log.d(TAG, "Retornando da MusicListActivity, restaurando a lista completa.");
                            ((presenter) presenter).updatePlaylistAndPlay(fullDeviceMusicList, selectedMusic);
                        }
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.main_toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        initViews();
        setupCoverAnimator();

        presenter = new presenter(this, this);
        presenter.bind();
        setupRecyclerView();
        setClickListeners();
        checkPermissionsAndLoadMusic();

        handlePlaylistIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handlePlaylistIntent(intent);
    }

    // ========================================================
    // ============ CORREÇÃO CRUCIAL APLICADA AQUI ============
    // ========================================================
    private void handlePlaylistIntent(Intent intent) {
        if (intent != null && intent.hasExtra("NEW_PLAYLIST_UI")) {
            ArrayList<Musica> newPlaylist = intent.getParcelableArrayListExtra("NEW_PLAYLIST_UI");
            String startSongUriString = intent.getStringExtra("START_SONG_URI");

            if (newPlaylist != null && !newPlaylist.isEmpty()) {
                Log.d(TAG, "handlePlaylistIntent: Recebida nova playlist com " + newPlaylist.size() + " músicas.");

                Musica startSong = null;
                // Se recebemos a URI da música para começar, vamos encontrá-la na lista.
                if (startSongUriString != null) {
                    Uri startSongUri = Uri.parse(startSongUriString);
                    startSong = findMusicByUri(newPlaylist, startSongUri);
                    Log.d(TAG, "Música para iniciar encontrada: " + (startSong != null ? startSong.getTitulo() : "Nenhuma"));
                }

                // Se não encontramos a música (ou se nenhuma URI foi passada),
                // usamos a primeira da lista como padrão.
                if (startSong == null) {
                    startSong = newPlaylist.get(0);
                    Log.d(TAG, "Nenhuma música específica encontrada, iniciando com a primeira da playlist.");
                }

                // Comanda o presenter para atualizar a playlist e tocar a música correta.
                ((presenter) presenter).updatePlaylistAndPlay(newPlaylist, startSong);
            }
            // Limpa os extras do intent para não serem processados novamente
            intent.removeExtra("NEW_PLAYLIST_UI");
            intent.removeExtra("START_SONG_URI");
        }
    }

    private void initViews() {
        textTitulo = findViewById(R.id.texttitulo);
        textArtista = findViewById(R.id.text_artista);
        currentTime = findViewById(R.id.current_time);
        totalTime = findViewById(R.id.total_time);
        seekBar = findViewById(R.id.seek_bar);
        btnPlay = findViewById(R.id.btn_play_icon);
        btnNext = findViewById(R.id.btn_next_icon);
        btnPrevious = findViewById(R.id.btn_previous_icon);
        btnShuffle = findViewById(R.id.btn_shuffle_icon);
        btnRepeat = findViewById(R.id.btn_repeat_icon);
        albumCover = findViewById(R.id.album_cover);
        recyclerView = findViewById(R.id.recycler_view_songs);
        textTitulo.setSelected(true);

        btnSeta = findViewById(R.id.btn_seta);
        btnMenu = findViewById(R.id.btn_menu);
        btnShazamToolbar = findViewById(R.id.btn_shazam_toolbar);

        albumCover.setImageResource(R.drawable.nota_musical);
    }

    private void setClickListeners() {
        btnPlay.setOnClickListener(v -> presenter.onPlayPauseClicked());
        btnNext.setOnClickListener(v -> presenter.onNextClicked());
        btnPrevious.setOnClickListener(v -> presenter.onPreviousClicked());
        btnShuffle.setOnClickListener(v -> presenter.onShuffleClicked());
        btnRepeat.setOnClickListener(v -> presenter.onRepeatClicked());
        btnSeta.setOnClickListener(v -> openMusicListActivity());

        btnMenu.setOnClickListener(this::showOptionsMenu);

        btnShazamToolbar.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                startShazamRecognition();
            } else {
                requestRecordAudioLauncher.launch(Manifest.permission.RECORD_AUDIO);
            }
        });

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) presenter.onSeekBarProgressChanged(progress, true);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    private void showOptionsMenu(View view) {
        PopupMenu popupMenu = new PopupMenu(this, view);
        popupMenu.getMenuInflater().inflate(R.menu.main_options_menu, popupMenu.getMenu());

        popupMenu.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_playlists) {
                Intent intent = new Intent(MainActivity.this, PlaylistActivity.class);
                startActivity(intent);
                return true;
            }
            return false;
        });

        popupMenu.show();
    }

    private void setupCoverAnimator() {
        coverAnimator = ObjectAnimator.ofFloat(albumCover, "rotation", 0f, 360f);
        coverAnimator.setDuration(20000); // 20 segundos por rotação
        coverAnimator.setRepeatCount(ObjectAnimator.INFINITE);
        coverAnimator.setRepeatMode(ObjectAnimator.RESTART);
        coverAnimator.setInterpolator(new LinearInterpolator());
    }

    @Override
    public void startAlbumArtRotation() {
        if (coverAnimator == null) return;
        if (coverAnimator.isRunning()) return;
        if (coverAnimator.isPaused()) {
            coverAnimator.resume();
        } else {
            coverAnimator.start();
        }
    }

    @Override
    public void stopAlbumArtRotation() {
        if (coverAnimator != null && coverAnimator.isRunning()) {
            coverAnimator.pause();
        }
    }

    @Override
    public void resetAlbumArtRotation() {
        if (coverAnimator != null) {
            coverAnimator.cancel();
            albumCover.setRotation(0f);
        }
    }

    @Override
    public void showPlaylist(List<Musica> musicList) {
        if (fullDeviceMusicList.isEmpty() && musicList != null) {
            fullDeviceMusicList.addAll(musicList);
        }
        if (musicAdapter != null) {
            musicAdapter.setMusicList(musicList);
        }
    }

    @Override
    public void showMusicInfo(String title, String artist) {
        textTitulo.setText(title);
        textArtista.setText(artist);
        Musica currentMusic = ((presenter) presenter).getCurrentMusic();
        if (musicAdapter != null) {
            Uri currentUri = (currentMusic != null) ? currentMusic.getUri() : null;
            musicAdapter.setCurrentlyPlayingSong(currentUri);
        }
    }

    @Override
    public void updatePlayPauseButton(boolean isPlaying) {
        btnPlay.setImageResource(isPlaying ? R.drawable.pausa : R.drawable.botao_play_ponta_de_seta);
    }

    @Override
    public void updateSeekBar(int currentPosition, int duration) {
        if (duration <= 0) return;
        seekBar.setMax(duration);
        seekBar.setProgress(currentPosition);
        currentTime.setText(formatDuration(currentPosition));
        totalTime.setText(formatDuration(duration));
    }

    @Override
    public void updateShuffleButton(boolean isActive) {
        btnShuffle.setAlpha(isActive ? 1.0f : 0.5f);
    }

    @Override
    public void updateRepeatButton(boolean isActive) {
        btnRepeat.setAlpha(isActive ? 1.0f : 0.5f);
    }

    private void setupRecyclerView() {
        musicAdapter = new MusicAdapter(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(musicAdapter);
    }

    private void startShazamRecognition() {
        if (audioRecognizer != null && audioRecognizer.isProcessing()) {
            Toast.makeText(this, "Reconhecimento já em andamento...", Toast.LENGTH_SHORT).show();
            return;
        }
        if (presenter.isPlaying()) {
            wasPlayingBeforeRecognition = true;
            presenter.onPlayPauseClicked();
            Log.d(TAG, "Música pausada para o reconhecimento.");
        } else {
            wasPlayingBeforeRecognition = false;
        }
        Toast.makeText(this, "Ouvindo...", Toast.LENGTH_SHORT).show();
        audioRecognizer = new AudioRecognizer(this, new AudioRecognizer.RecognitionListener() {
            @Override
            public void onResult(String title, String artist) {
                runOnUiThread(() -> {
                    new AlertDialog.Builder(MainActivity.this)
                            .setTitle("Música Reconhecida")
                            .setMessage("Título: " + title + "\nArtista: " + artist)
                            .setPositiveButton("OK", null)
                            .setOnDismissListener(dialog -> resumePlaybackIfNeeded())
                            .show();
                });
            }
            @Override
            public void onError(String message) {
                runOnUiThread(() -> {
                    Toast.makeText(MainActivity.this, "Não foi possível reconhecer. " + message, Toast.LENGTH_LONG).show();
                    resumePlaybackIfNeeded();
                });
            }
        });
        audioRecognizer.startRecognition();
    }

    private void resumePlaybackIfNeeded() {
        if (wasPlayingBeforeRecognition) {
            presenter.onPlayPauseClicked();
            Log.d(TAG, "Retomando a música após o reconhecimento.");
            wasPlayingBeforeRecognition = false;
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (audioRecognizer != null) {
            audioRecognizer.stopRecognition();
            runOnUiThread(this::resumePlaybackIfNeeded);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        presenter.unbind();
        if (audioRecognizer != null) {
            audioRecognizer.release();
        }
    }

    private void openMusicListActivity() {
        Intent intent = new Intent(this, MusicListActivity.class);
        intent.putParcelableArrayListExtra("musicList", new ArrayList<>(fullDeviceMusicList));
        Musica currentMusic = ((presenter) presenter).getCurrentMusic();
        if (currentMusic != null) {
            intent.putExtra("CURRENTLY_PLAYING_URI", currentMusic.getUri().toString());
        }
        musicListLauncher.launch(intent);
    }

    private Musica findMusicByUri(List<Musica> musicList, Uri uri) {
        if (uri == null || musicList == null) return null;
        for (Musica music : musicList) {
            if (uri.equals(music.getUri())) {
                return music;
            }
        }
        return null;
    }

    @Override
    public void onMusicClick(Musica musica) {
        presenter.onMusicSelected(musica);
    }

    @Override
    public void onAddToPlaylistClick(Musica musica) {
        presenter localPresenter = (presenter) this.presenter;
        List<Playlist> playlists = localPresenter.getPlaylistsForDialog();

        if (playlists == null || playlists.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle("Adicionar à playlist")
                    .setMessage("Nenhuma playlist foi criada ainda.")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }
        String[] playlistNames = playlists.stream().map(Playlist::getName).toArray(String[]::new);
        new AlertDialog.Builder(this)
                .setTitle("Adicionar '" + musica.getTitulo() + "' a:")
                .setItems(playlistNames, (dialog, which) -> {
                    Playlist selectedPlaylist = playlists.get(which);
                    localPresenter.addSongToPlaylist(musica, selectedPlaylist);
                    Toast.makeText(this, "Adicionado a '" + selectedPlaylist.getName() + "'", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    public void onDetailsClick(Musica musica) {
        new AlertDialog.Builder(this)
                .setTitle("Detalhes da Música")
                .setMessage("Título: " + musica.getTitulo() +
                        "\nArtista: " + musica.getArtista() +
                        "\nDuração: " + formatDuration(musica.getDuration()))
                .setPositiveButton("OK", null)
                .show();
    }

    @Override
    public void onRemoveFromPlaylistClick(Musica musica) { /* Não faz nada aqui */ }

    private void checkPermissionsAndLoadMusic() {
        String permission = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) ?
                Manifest.permission.READ_MEDIA_AUDIO : Manifest.permission.READ_EXTERNAL_STORAGE;

        if (ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) {
            presenter.loadMusic();
        } else {
            requestPermissionLauncher.launch(permission);
        }
    }

    private String formatDuration(long millis) {
        if (millis < 0) millis = 0;
        long minutes = TimeUnit.MILLISECONDS.toMinutes(millis);
        long seconds = TimeUnit.MILLISECONDS.toSeconds(millis) - TimeUnit.MINUTES.toSeconds(minutes);
        return String.format(Locale.getDefault(), "%d:%02d", minutes, seconds);
    }
}
