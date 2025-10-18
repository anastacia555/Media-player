package com.example.player.data;

import android.app.Application;import androidx.lifecycle.LiveData;

import com.example.player.Model.Musica;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class PlaylistRepository {

    private final PlaylistDao playlistDao;
    private final ExecutorService databaseWriteExecutor = Executors.newSingleThreadExecutor();
    private final LiveData<List<Playlist>> allPlaylists;

    public PlaylistRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        this.playlistDao = db.playlistDao();
        this.allPlaylists = playlistDao.getAllPlaylists();
    }

    public void createPlaylist(Playlist playlist) {
        databaseWriteExecutor.execute(() -> {
            playlistDao.createPlaylist(playlist);
        });
    }

    public LiveData<List<Playlist>> getAllPlaylists() {
        return allPlaylists;
    }

    public List<Playlist> getAllPlaylistsList() {
        Future<List<Playlist>> future = databaseWriteExecutor.submit(playlistDao::getAllPlaylistsList);
        try {
            return future.get();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public void addSongToPlaylist(Musica musica, Playlist playlist) {
        databaseWriteExecutor.execute(() -> {
            Song song = new Song(musica.getTitulo(), musica.getArtista(), musica.getUri().toString(), musica.getDuration());
            playlistDao.addSong(song);
            Song songFromDb = playlistDao.findSongByPath(song.path);
            if (songFromDb != null) {
                PlaylistSongCrossRef crossRef = new PlaylistSongCrossRef(playlist.id, songFromDb.id);
                playlistDao.addSongToPlaylist(crossRef);
            }
        });
    }

    public LiveData<PlaylistWithSongs> getPlaylistWithSongs(int playlistId) {
        return playlistDao.getPlaylistWithSongs(playlistId);
    }

    public void removeSongFromPlaylist(String songPath, int playlistId) {
        databaseWriteExecutor.execute(() -> {
            playlistDao.removeSongFromPlaylist(songPath, playlistId);
        });
    }

    // ========================================================
    // ====== MÉTODO DE EXCLUSÃO ADICIONADO AQUI ================
    // ========================================================
    /**
     * Expõe um método para deletar uma playlist.
     * A operação é executada em uma thread de background.
     * @param playlist A playlist a ser deletada.
     */
    public void deletePlaylist(Playlist playlist) {
        databaseWriteExecutor.execute(() -> {
            playlistDao.delete(playlist);
        });
    }
}
