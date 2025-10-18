package com.example.player.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.example.player.R;
import com.example.player.data.Playlist;

import java.util.ArrayList;
import java.util.List;

public class PlaylistAdapter extends RecyclerView.Adapter<PlaylistAdapter.PlaylistViewHolder> {

    private List<Playlist> playlists = new ArrayList<>();
    private final OnPlaylistClickListener listener;

    /**
     * Interface atualizada para lidar com múltiplos eventos de clique.
     */
    public interface OnPlaylistClickListener {
        void onPlaylistClick(Playlist playlist); // Clique no item para abrir
        void onPlaylistMenuClick(View view, Playlist playlist); // Clique no menu para opções
    }

    public PlaylistAdapter(OnPlaylistClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public PlaylistViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Usa o layout 'item_playlist.xml' que agora tem o botão de menu.
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_playlist, parent, false);
        return new PlaylistViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull PlaylistViewHolder holder, int position) {
        Playlist currentPlaylist = playlists.get(position);
        holder.bind(currentPlaylist, listener); // Passa o listener para o bind
    }

    @Override
    public int getItemCount() {
        return playlists.size();
    }

    public void setPlaylists(List<Playlist> playlists) {
        this.playlists = playlists;
        notifyDataSetChanged();
    }

    /**
     * ViewHolder atualizado para encontrar e configurar o botão de menu.
     */
    static class PlaylistViewHolder extends RecyclerView.ViewHolder {
        private final TextView textViewName;
        private final ConstraintLayout container; // O container principal clicável
        private final ImageButton menuButton; // O novo botão de menu (3 pontos)

        public PlaylistViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewName = itemView.findViewById(R.id.text_playlist_name);
            container = itemView.findViewById(R.id.playlist_item_container);
            menuButton = itemView.findViewById(R.id.button_playlist_menu);
        }

        public void bind(final Playlist playlist, final OnPlaylistClickListener listener) {
            textViewName.setText(playlist.getName());

            // Listener para o clique no item inteiro (abre a playlist)
            container.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onPlaylistClick(playlist);
                }
            });

            // Listener para o clique apenas no botão de menu (abre as opções)
            menuButton.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onPlaylistMenuClick(v, playlist);
                }
            });
        }
    }
}
