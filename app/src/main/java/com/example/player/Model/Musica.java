package com.example.player.Model;

import android.net.Uri;
import android.os.Parcel;
import android.os.Parcelable;

public class Musica implements Parcelable {
    private final String titulo;
    private final String artista;
    private final Uri uri;
    private final long duration;

    public Musica(String titulo, String artista, Uri uri, long duration) {
        this.titulo = titulo;
        this.artista = artista;
        this.uri = uri;
        this.duration = duration;
    }

    protected Musica(Parcel in) {
        titulo = in.readString();
        artista = in.readString();
        uri = in.readParcelable(Uri.class.getClassLoader());
        duration = in.readLong();
    }

    public static final Creator<Musica> CREATOR = new Creator<Musica>() {
        @Override
        public Musica createFromParcel(Parcel in) {
            return new Musica(in);
        }

        @Override
        public Musica[] newArray(int size) {
            return new Musica[size];
        }
    };

    public String getTitulo() { return titulo; }
    public String getArtista() { return artista; }
    public Uri getUri() { return uri; }
    public long getDuration() { return duration; }

    @Override
    public int describeContents() { return 0; }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(titulo);
        dest.writeString(artista);
        dest.writeParcelable(uri, flags);
        dest.writeLong(duration);
    }
}
