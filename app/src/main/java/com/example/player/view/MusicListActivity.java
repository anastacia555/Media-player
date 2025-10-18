package com.example.player.view;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.player.R;
import com.example.player.Model.Musica;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class MusicListActivity extends AppCompatActivity implements MusicAdapter.OnMusicClickListener, MusicAdapter.OnMusicOptionsClickListener {

    private RecyclerView recyclerView;
    private MusicAdapter musicAdapter;
    private List<Musica> fullMusicList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_music_list);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setTitle("Todas as Músicas");
        }

        recyclerView = findViewById(R.id.recycler_view_music_list);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        List<Musica> receivedList = getIntent().getParcelableArrayListExtra("musicList");
        if (receivedList != null) {
            fullMusicList.addAll(receivedList);
        }

        musicAdapter = new MusicAdapter(this);
        musicAdapter.setMusicList(fullMusicList);
        recyclerView.setAdapter(musicAdapter);

        String currentlyPlayingUriString = getIntent().getStringExtra("CURRENTLY_PLAYING_URI");
        if (currentlyPlayingUriString != null) {
            Uri currentlyPlayingUri = Uri.parse(currentlyPlayingUriString);
            musicAdapter.setCurrentlyPlayingSong(currentlyPlayingUri);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.search_menu, menu);

        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();
        searchView.setQueryHint("Pesquisar música...");

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterMusicList(newText);
                return true;
            }
        });

        return true;
    }

    private void filterMusicList(String query) {
        String lowerCaseQuery = query.toLowerCase();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            List<Musica> filteredList = fullMusicList.stream()
                    .filter(musica -> musica.getTitulo().toLowerCase().contains(lowerCaseQuery)
                            || musica.getArtista().toLowerCase().contains(lowerCaseQuery))
                    .collect(Collectors.toList());
            musicAdapter.setMusicList(filteredList);
        } else {
            List<Musica> filteredList = new ArrayList<>();
            for (Musica musica : fullMusicList) {
                if (musica.getTitulo().toLowerCase().contains(lowerCaseQuery)
                        || musica.getArtista().toLowerCase().contains(lowerCaseQuery)) {
                    filteredList.add(musica);
                }
            }
            musicAdapter.setMusicList(filteredList);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    @Override
    public void onMusicClick(Musica musica) {
        Intent resultIntent = new Intent();
        resultIntent.putExtra("selected_music_uri", musica.getUri().toString());
        setResult(RESULT_OK, resultIntent);
        finish();
    }

    @Override
    public void onAddToPlaylistClick(Musica musica) {
        // A MainActivity é quem lida com a lógica de adicionar a uma playlist.
        // Se quisesse implementar aqui, teria que passar a lista de playlists para esta tela
        // e replicar a lógica do diálogo. Por enquanto, um Toast é suficiente.
        Toast.makeText(this, "Use esta opção na tela principal.", Toast.LENGTH_SHORT).show();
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
    public void onRemoveFromPlaylistClick(Musica musica) {
        // Não faz nada na MusicListActivity.
    }

    private String formatDuration(long millis) {
        long minutes = TimeUnit.MILLISECONDS.toMinutes(millis);
        long seconds = TimeUnit.MILLISECONDS.toSeconds(millis) % 60;
        return String.format(Locale.getDefault(), "%d:%02d", minutes, seconds);
    }
}
