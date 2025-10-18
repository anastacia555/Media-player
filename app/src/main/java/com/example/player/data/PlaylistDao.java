package com.example.player.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete; // Importação necessária
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import java.util.List;

@Dao
public interface PlaylistDao {

    @Insert
    void createPlaylist(Playlist playlist);

    @Query("SELECT * FROM playlists ORDER BY nome ASC")
    List<Playlist> getAllPlaylistsList();

    @Query("SELECT * FROM playlists ORDER BY nome ASC")
    LiveData<List<Playlist>> getAllPlaylists();

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void addSong(Song song);

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void addSongToPlaylist(PlaylistSongCrossRef crossRef);

    @Query("SELECT * FROM songs WHERE path = :path LIMIT 1")
    Song findSongByPath(String path);

    @Transaction
    @Query("SELECT * FROM playlists WHERE id = :playlistId")
    LiveData<PlaylistWithSongs> getPlaylistWithSongs(int playlistId);

    @Query("DELETE FROM playlist_song_join WHERE song_id = (SELECT id FROM songs WHERE path = :songPath) AND playlist_id = :playlistId")
    void removeSongFromPlaylist(String songPath, int playlistId);

    // ========================================================
    // ====== MÉTODO DE EXCLUSÃO ADICIONADO AQUI ================
    // ========================================================
    /**
     * Deleta uma playlist do banco de dados.
     * A anotação @Delete cuida da lógica de exclusão baseada na chave primária do objeto.
     */
    @Delete
    void delete(Playlist playlist);
}
