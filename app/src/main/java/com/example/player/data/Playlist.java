package com.example.player.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "playlists")
public class Playlist {

    @PrimaryKey(autoGenerate = true)
    public int id;

    // A variável que guarda o nome está aqui.
    // Mesmo que seja pública, criar um getter é a melhor prática.
    public String nome;

    // Construtor
    public Playlist(String nome) {
        this.nome = nome;
    }

    // --- ADICIONE ESTE MÉTODO ---
    // Ele permite que outras classes acessem o nome da playlist de forma segura.
    public String getName() {
        return this.nome;
    }
}
