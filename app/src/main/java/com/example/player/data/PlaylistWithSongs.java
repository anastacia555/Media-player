package com.example.player.data;

import androidx.room.Embedded;
import androidx.room.Junction;
import androidx.room.Relation;
import java.util.List;

public class PlaylistWithSongs {

    @Embedded
    public Playlist playlist;

    @Relation(
            parentColumn = "id", // Chave primária da classe Playlist
            entityColumn = "id", // Chave primária da classe Song
            associateBy = @Junction(
                    value = PlaylistSongCrossRef.class, // A tabela de junção
                    parentColumn = "playlist_id",     // Coluna na junção que aponta para Playlist
                    entityColumn = "song_id"          // Coluna na junção que aponta para Song
            )
    )
    public List<Song> songs;
}
