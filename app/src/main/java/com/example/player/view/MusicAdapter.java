package com.example.player.view;

import android.content.Context;
import android.graphics.drawable.AnimatedVectorDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.player.R;
import com.example.player.Model.Musica;
import java.util.ArrayList;
import java.util.List;

public class MusicAdapter extends RecyclerView.Adapter<MusicAdapter.MusicViewHolder> {

    private List<Musica> musicList = new ArrayList<>();
    private final Context context;
    private final OnMusicClickListener musicClickListener;
    private final OnMusicOptionsClickListener optionsClickListener;
    private Uri currentlyPlayingUri = null;

    public MusicAdapter(Context context) {
        this.context = context;
        this.musicClickListener = (OnMusicClickListener) context;
        this.optionsClickListener = (OnMusicOptionsClickListener) context;
    }

    public void setCurrentlyPlayingSong(Uri songUri) {
        this.currentlyPlayingUri = songUri;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MusicViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_music, parent, false);
        return new MusicViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MusicViewHolder holder, int position) {
        Musica musica = musicList.get(position);
        boolean isCurrentlyPlaying = musica.getUri().equals(currentlyPlayingUri);
        holder.bind(musica, isCurrentlyPlaying);
    }

    @Override
    public int getItemCount() {
        return musicList.size();
    }

    public void setMusicList(List<Musica> musicList) {
        this.musicList = musicList;
        notifyDataSetChanged();
    }

    public interface OnMusicClickListener {
        void onMusicClick(Musica musica);
    }

    public interface OnMusicOptionsClickListener {
        void onAddToPlaylistClick(Musica musica);
        void onRemoveFromPlaylistClick(Musica musica);
        void onDetailsClick(Musica musica);
    }

    class MusicViewHolder extends RecyclerView.ViewHolder {
        private final TextView textTitle;
        private final TextView textArtist;
        private final ImageButton buttonMenu;
        private final ImageView icon;
        private final ImageView playingIndicator;

        public MusicViewHolder(@NonNull View itemView) {
            super(itemView);
            textTitle = itemView.findViewById(R.id.text_music_title);
            textArtist = itemView.findViewById(R.id.text_music_artist);
            buttonMenu = itemView.findViewById(R.id.button_item_menu);
            icon = itemView.findViewById(R.id.image_music_icon);
            playingIndicator = itemView.findViewById(R.id.playing_indicator);
        }

        public void bind(final Musica musica, boolean isPlaying) {
            textTitle.setText(musica.getTitulo());
            textArtist.setText(musica.getArtista());

            if (isPlaying) {
                textTitle.setTextColor(ContextCompat.getColor(context, R.color.accent_green));
                icon.setVisibility(View.GONE);
                playingIndicator.setVisibility(View.VISIBLE);
                Drawable drawable = playingIndicator.getDrawable();
                if (drawable instanceof AnimatedVectorDrawable) {
                    ((AnimatedVectorDrawable) drawable).start();
                }
            } else {
                textTitle.setTextColor(ContextCompat.getColor(context, R.color.text_primary));
                icon.setVisibility(View.VISIBLE);
                playingIndicator.setVisibility(View.GONE);
                Drawable drawable = playingIndicator.getDrawable();
                if (drawable instanceof AnimatedVectorDrawable) {
                    ((AnimatedVectorDrawable) drawable).stop();
                }
            }

            itemView.setOnClickListener(v -> {
                if (musicClickListener != null) {
                    musicClickListener.onMusicClick(musica);
                }
            });

            buttonMenu.setOnClickListener(this::showPopupMenu);
        }

        private void showPopupMenu(View view) {
            PopupMenu popupMenu = new PopupMenu(view.getContext(), view);
            Musica musica = musicList.get(getAdapterPosition());

            if (context instanceof PlaylistDetailsActivity) {
                popupMenu.inflate(R.menu.playlist_details_item_menu);
            } else {
                popupMenu.inflate(R.menu.music_item_menu);
            }

            popupMenu.setOnMenuItemClickListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.action_add_to_playlist) {
                    if (optionsClickListener != null) {
                        optionsClickListener.onAddToPlaylistClick(musica);
                    }
                    return true;
                } else if (itemId == R.id.action_remove_from_playlist) {
                    if (optionsClickListener != null) {
                        optionsClickListener.onRemoveFromPlaylistClick(musica);
                    }
                    return true;
                } else if (itemId == R.id.action_details) {
                    if (optionsClickListener != null) {
                        optionsClickListener.onDetailsClick(musica);
                    }
                    return true;
                }
                return false;
            });
            popupMenu.show();
        }
    }
}
