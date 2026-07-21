package com.example.notebookroom.room.database;

import android.content.Context;

import androidx.room.Room;
import androidx.room.RoomDatabase;


import com.example.notebookroom.room.dao.NoteDao;
import com.example.notebookroom.room.entity.Note;

import java.lang.ref.WeakReference;

@androidx.room.Database(entities = {Note.class}, version = 1, exportSchema = false)
public abstract class  Database extends RoomDatabase {

    public abstract NoteDao noteDao();


    private static volatile Database instance;

    protected Database() {}

    public static Database getInstance(Context context) {
        if (instance == null) {
            synchronized(Database.class) {
                if (instance == null){
                    instance = Room.databaseBuilder(new WeakReference<>(context).get().getApplicationContext(), Database.class, "database")
                            .fallbackToDestructiveMigration(false)
                            .build();
                }
            }
        }
        return instance;
    }
}
