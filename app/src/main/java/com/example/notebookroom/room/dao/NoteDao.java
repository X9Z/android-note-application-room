package com.example.notebookroom.room.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;


import com.example.notebookroom.room.entity.Note;

import java.util.List;

@Dao
public interface NoteDao {
    // CREATE
    @Insert
    long insert(Note note);

    // READ (all)
    @Query("SELECT * FROM Note")
    List<Note> getAllNotes();

    // READ (by id)
    @Query("SELECT * FROM Note WHERE id = :id")
    Note getNoteById(long id);

    // UPDATE
    @Update
    int update(Note note);

    @Delete
    int delete(Note note);

    @Query("DELETE FROM Note")
    int deleteAll();
}
