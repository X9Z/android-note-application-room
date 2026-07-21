package com.example.notebookroom.room.repository;

import android.content.Context;

import com.example.notebookroom.room.dao.NoteDao;
import com.example.notebookroom.room.database.Database;
import com.example.notebookroom.room.entity.Note;


import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class NoteRepository {
    private Executor executor = Executors.newSingleThreadExecutor();
    private final NoteDao noteDao;
    // Private instance
    private static NoteRepository instance;
    // Private constructor
    private NoteRepository(Context context){
        noteDao = Database.getInstance(context).noteDao();
    }
    // Instantiation of the object
    public static NoteRepository getInstance(Context context) {
        if (instance == null) {
            synchronized(NoteRepository.class) {
                if (instance == null) {
                    instance = new NoteRepository(new WeakReference<>(context).get().getApplicationContext());
                }
            }
        }
        return instance;
    }

    // CallBacks
    public interface GetAllNotesCallback{  void getAllNotes(List<Note> allNotes); }
    public interface AddNoteCallback{ void addNoteFeedback(Note feedback); }
    public interface DeleteOneNoteCallback{ void deleteOneNoteFeedback(Boolean deleteOneNoteFeedback); }
    public interface DeleteAllNotesCallback{ void deleteALlNotesFeedback(boolean deleteAllNotesFeedback); }
    public interface UpdateNoteCallBack{ void updateNoteFeedback(Boolean updateNoteFeedback); }

    // Get all notes
    public void getAllNotes(GetAllNotesCallback getAllNotesCallback){
        executor.execute(() -> {
            if (getAllNotesCallback != null){
                getAllNotesCallback.getAllNotes(noteDao.getAllNotes());
            }
        });
    }

    // Add one note
    public void addNote(Note note, AddNoteCallback addNoteCallback){
        executor.execute(() -> {
            if (addNoteCallback != null){
                long id = noteDao.insert(note);
                if (id > -1){
                    note.setId(id);
                    addNoteCallback.addNoteFeedback(note);
                }
            }
        });
    }

    // Update note
    public void updateNote(Note note, UpdateNoteCallBack updateNoteCallBack){
        executor.execute(() -> {
            if (updateNoteCallBack != null){
                updateNoteCallBack.updateNoteFeedback(noteDao.update(note) > 0);
            }
        });
    }

    // Delete one note
    public void deleteOneNote(Note note, DeleteOneNoteCallback deleteOneNoteCallBack){
        note.setId(-1L);
        executor.execute(() -> {
            if (deleteOneNoteCallBack != null){
                deleteOneNoteCallBack.deleteOneNoteFeedback(noteDao.delete(note) > 0);
            }
        });
    }

    // Delete all notes
    public void deleteAllNotes(DeleteAllNotesCallback deleteAllNotesCallback){
        executor.execute(() -> {
            if (deleteAllNotesCallback != null){
                deleteAllNotesCallback.deleteALlNotesFeedback(noteDao.deleteAll() > 0);
            }
        });
    }

}