package com.example.player.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "songs")
public class Song {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String title;
    public String artist;
    public String path; // URI da música como String
    public long duration;

    // O construtor está correto aqui: (title, artist, path, duration)
    public Song(String title, String artist, String path, long duration) {
        this.title = title;
        this.artist = artist;
        this.path = path;
        this.duration = duration;
    }
}
