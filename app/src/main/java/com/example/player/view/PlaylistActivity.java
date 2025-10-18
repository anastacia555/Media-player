package com.example.player.view;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.player.R;
import com.example.player.data.Playlist;
import com.example.player.data.PlaylistRepository;

public class PlaylistActivity extends AppCompatActivity implements PlaylistAdapter.OnPlaylistClickListener {

    private RecyclerView recyclerViewPlaylists;
    private PlaylistRepository playlistRepository;
    private PlaylistAdapter playlistAdapter;
    private TextView emptyTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_playlist);

        Toolbar toolbar = findViewById(R.id.playlist_toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Minhas Playlists");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        recyclerViewPlaylists = findViewById(R.id.recycler_view_playlists);
        emptyTextView = findViewById(R.id.text_empty_playlists);
        recyclerViewPlaylists.setLayoutManager(new LinearLayoutManager(this));

        // A activity (this) é passada como listener para o adapter
        playlistAdapter = new PlaylistAdapter(this);
        recyclerViewPlaylists.setAdapter(playlistAdapter);

        playlistRepository = new PlaylistRepository(getApplication());

        playlistRepository.getAllPlaylists().observe(this, playlists -> {
            playlistAdapter.setPlaylists(playlists);
            if (playlists == null || playlists.isEmpty()) {
                recyclerViewPlaylists.setVisibility(View.GONE);
                emptyTextView.setVisibility(View.VISIBLE);
            } else {
                recyclerViewPlaylists.setVisibility(View.VISIBLE);
                emptyTextView.setVisibility(View.GONE);
            }
        });

        TextView buttonCreatePlaylist = findViewById(R.id.button_create_playlist);
        buttonCreatePlaylist.setOnClickListener(view -> showCreatePlaylistDialog());
    }

    private void showCreatePlaylistDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Criar Nova Playlist");

        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        input.setHint("Nome da playlist");
        input.setPadding(48, 24, 48, 24);
        builder.setView(input);

        builder.setPositiveButton("Criar", (dialog, which) -> {
            String playlistName = input.getText().toString().trim();
            if (!playlistName.isEmpty()) {
                playlistRepository.createPlaylist(new Playlist(playlistName));
                Toast.makeText(this, "Playlist '" + playlistName + "' criada.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "O nome não pode ser vazio.", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    /**
     * Chamado quando o corpo de um item de playlist é clicado.
     */
    @Override
    public void onPlaylistClick(Playlist playlist) {
        Intent intent = new Intent(this, PlaylistDetailsActivity.class);
        intent.putExtra("PLAYLIST_ID", playlist.id);
        intent.putExtra("PLAYLIST_NAME", playlist.getName());
        startActivity(intent);
    }

    /**
     * Chamado quando o botão de menu (3 pontos) de um item de playlist é clicado.
     */
    @Override
    public void onPlaylistMenuClick(View view, Playlist playlist) {
        // Cria um PopupMenu ancorado na view que foi clicada (o próprio botão de menu)
        PopupMenu popup = new PopupMenu(this, view);
        popup.getMenuInflater().inflate(R.menu.playlist_item_menu, popup.getMenu());

        // Define a ação para os cliques nos itens do menu
        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_delete_playlist) {
                // Mostra um diálogo de confirmação antes de apagar
                new AlertDialog.Builder(this)
                        .setTitle("Apagar Playlist")
                        .setMessage("Tem certeza de que deseja apagar a playlist '" + playlist.getName() + "'?")
                        .setPositiveButton("Apagar", (dialog, which) -> {
                            // Se o usuário confirmar, chama o método para deletar
                            playlistRepository.deletePlaylist(playlist);
                            Toast.makeText(this, "Playlist '" + playlist.getName() + "' apagada.", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Cancelar", null)
                        .show();
                return true;
            }
            return false;
        });

        // Mostra o menu
        popup.show();
    }


    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
