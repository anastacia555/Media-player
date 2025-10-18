package com.example.player.data;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// ======================= INÍCIO DA CORREÇÃO =======================
// Adicionamos PlaylistSongCrossRef.class à lista de entidades.
// Também aumentamos a versão do banco de dados para forçar o Room a reconstruir a estrutura.
@Database(entities = {Playlist.class, Song.class, PlaylistSongCrossRef.class}, version = 2, exportSchema = false)
// ======================== FIM DA CORREÇÃO =========================
public abstract class AppDatabase extends RoomDatabase {

    public abstract PlaylistDao playlistDao();

    private static volatile AppDatabase INSTANCE;
    private static final int NUMBER_OF_THREADS = 4;
    static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "player_database")
                            // ======================= INÍCIO DA CORREÇÃO =======================
                            // Adicionamos esta linha para lidar com a mudança de versão.
                            // Ela apaga o banco de dados antigo e cria um novo com a tabela que faltava.
                            // ATENÇÃO: Isso apaga todos os dados salvos (playlists e músicas).
                            // Em um app de produção, usaríamos uma migração, mas para desenvolvimento, isto é mais simples e rápido.
                            .fallbackToDestructiveMigration()
                            // ======================== FIM DA CORREÇÃO =========================
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
