package com.example.player.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.player.Model.Musica;
import com.example.player.R;
import com.example.player.data.PlaylistRepository;
import com.example.player.data.Song;
// A importação do MusicService não é mais necessária nesta classe.

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class PlaylistDetailsActivity extends AppCompatActivity implements MusicAdapter.OnMusicClickListener, MusicAdapter.OnMusicOptionsClickListener {

    private RecyclerView recyclerView;
    private MusicAdapter musicAdapter;
    private TextView emptyTextView;
    private PlaylistRepository playlistRepository;
    private List<Musica> currentPlaylistSongs = new ArrayList<>();
    private int playlistId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_playlist_details);

        Intent intent = getIntent();
        playlistId = intent.getIntExtra("PLAYLIST_ID", -1);
        String playlistName = intent.getStringExtra("PLAYLIST_NAME");

        if (playlistId == -1) {
            Toast.makeText(this, "Erro: ID da Playlist inválido", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Toolbar toolbar = findViewById(R.id.toolbar_playlist_details);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(playlistName);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        emptyTextView = findViewById(R.id.text_empty_playlist_details);
        recyclerView = findViewById(R.id.recycler_view_playlist_songs);

        musicAdapter = new MusicAdapter(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(musicAdapter);

        playlistRepository = new PlaylistRepository(getApplication());

        playlistRepository.getPlaylistWithSongs(playlistId).observe(this, playlistWithSongs -> {
            if (playlistWithSongs != null && playlistWithSongs.songs != null && !playlistWithSongs.songs.isEmpty()) {
                currentPlaylistSongs = convertSongsToMusicas(playlistWithSongs.songs);
                musicAdapter.setMusicList(currentPlaylistSongs);
                recyclerView.setVisibility(View.VISIBLE);
                emptyTextView.setVisibility(View.GONE);
            } else {
                currentPlaylistSongs.clear();
                musicAdapter.setMusicList(new ArrayList<>());
                recyclerView.setVisibility(View.GONE);
                emptyTextView.setVisibility(View.VISIBLE);
            }
        });
    }

    private List<Musica> convertSongsToMusicas(List<Song> songs) {
        List<Musica> musicas = new ArrayList<>();
        for (Song song : songs) {
            musicas.add(new Musica(song.title, song.artist, android.net.Uri.parse(song.path), song.duration));
        }
        return musicas;
    }

    // ========================================================
    // ============ CORREÇÃO CRUCIAL APLICADA AQUI ============
    // ========================================================
    @Override
    public void onMusicClick(Musica musica) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);

        // 1. Envia a lista completa de músicas da playlist.
        intent.putParcelableArrayListExtra("NEW_PLAYLIST_UI", new ArrayList<>(currentPlaylistSongs));

        // 2. ENVIA A URI DA MÚSICA ESPECÍFICA QUE O USUÁRIO CLICOU.
        intent.putExtra("START_SONG_URI", musica.getUri().toString());

        startActivity(intent);
        finish();
    }

    // O resto da classe (menus de contexto, etc.)
    @Override
    public void onAddToPlaylistClick(Musica musica) {
        // Esta funcionalidade não foi implementada aqui, o que está correto.
    }

    @Override
    public void onRemoveFromPlaylistClick(Musica musica) {
        if (playlistId == -1) {
            Toast.makeText(this, "Erro ao encontrar a playlist.", Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Remover Música")
                .setMessage("Tem certeza que deseja remover '" + musica.getTitulo() + "' desta playlist?")
                .setPositiveButton("Remover", (dialog, which) -> {
                    playlistRepository.removeSongFromPlaylist(musica.getUri().toString(), playlistId);
                    Toast.makeText(this, "Música removida", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    public void onDetailsClick(Musica musica) {
        new AlertDialog.Builder(this)
                .setTitle("Detalhes da Música")
                .setMessage("Título: " + musica.getTitulo() + "\nArtista: " + musica.getArtista() +
                        "\nDuração: " + formatDuration(musica.getDuration()))
                .setPositiveButton("OK", null)
                .show();
    }

    private String formatDuration(long millis) {
        if (millis < 0) millis = 0;
        long minutes = TimeUnit.MILLISECONDS.toMinutes(millis);
        long seconds = TimeUnit.MILLISECONDS.toSeconds(millis) - TimeUnit.MINUTES.toSeconds(minutes);
        return String.format(Locale.getDefault(), "%d:%02d", minutes, seconds);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}

