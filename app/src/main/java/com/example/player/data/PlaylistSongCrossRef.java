package com.example.player.data;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;

/**
 * Esta classe representa a tabela de junção (relação Muitos-para-Muitos)
 * entre a tabela de Playlists e a tabela de Músicas (Songs).
 *
 * @Entity define o nome da tabela e suas propriedades.
 *   - tableName: O nome exato da tabela no banco de dados SQLite.
 *   - primaryKeys: Define uma chave primária composta, garantindo que a mesma música
 *     não possa ser adicionada à mesma playlist mais de uma vez.
 *   - foreignKeys: Define as relações com as outras tabelas. Garante a integridade dos dados.
 *     - onDelete = ForeignKey.CASCADE: Se uma playlist ou uma música for deletada,
 *       a referência correspondente nesta tabela também será deletada automaticamente.
 *   - indices: Otimiza as buscas baseadas na coluna song_id.
 */
@Entity(
        tableName = "playlist_song_join",
        primaryKeys = {"playlist_id", "song_id"},
        foreignKeys = {
                @ForeignKey(
                        entity = Playlist.class,
                        parentColumns = "id",
                        childColumns = "playlist_id",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = Song.class,
                        parentColumns = "id",
                        childColumns = "song_id",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {@Index(value = "song_id")}
)
public class PlaylistSongCrossRef {

    @NonNull
    @ColumnInfo(name = "playlist_id")
    public int playlistId;

    @NonNull
    @ColumnInfo(name = "song_id")
    public int songId;

    // Construtor é útil para criar instâncias da junção
    public PlaylistSongCrossRef(int playlistId, int songId) {
        this.playlistId = playlistId;
        this.songId = songId;
    }
}
