package com.example.notebookroom.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;


import com.example.notebookroom.room.entity.Note;
import com.example.notebookroom.room.repository.NoteRepository;
import com.example.notebookroom.utility.AM_PM;


import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;


public class FragmentAddNoteViewModel extends ViewModel {

    // Days
    //private final String[] days = new String[] { "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday" };
    private AM_PM amPm = new AM_PM(Integer.parseInt(new Date().toString().substring(11, 13)));
    private String time = amPm.getAMPMHour() + new Date().toString().substring(13, 16) + " " + amPm.getAMPM();

    // Initialization
    private NoteRepository noteRepository;
    public void setRepository(NoteRepository noteRepository){
        this.noteRepository = noteRepository;
    }
    // Note List
    private MutableLiveData<List<Note>> noteList;
    public LiveData<List<Note>> getNoteListLiveData(){ // Get noteList LiveData
        if (noteList == null) {
            noteList = new MutableLiveData<>();
            loadAllNoteData();
        }
        return this.noteList;
    }
    public void setNoteList(List<Note> noteList){ // Set
        this.noteList.setValue(noteList);
    }
    public void postNoteList(List<Note> noteList){ // Post
        this.noteList.postValue(noteList);
    }
    // Get All Notes
    public void loadAllNoteData(){ noteRepository.getAllNotes(this::postNoteList); }

    // Note Date
    private MutableLiveData<String> noteDate;
    public LiveData<String> getNoteDate(){ // Get Note Date Live Data
        if (noteDate == null){
            noteDate = new MutableLiveData<>();
            loadDate();
        }
        return this.noteDate;
    }
    public void setNoteDate(String noteDate){ // Set
        this.noteDate.setValue(noteDate);
    }
    public void postNoteDate(String noteDate){ // Post
        this.noteDate.postValue(noteDate);
    }
    public void loadDate(){
        postNoteDate(Calendar.getInstance().get(Calendar.YEAR) +
                "-" + (Calendar.getInstance().get(Calendar.MONTH) + 1) +
                "-" + Calendar.getInstance().get(Calendar.DAY_OF_MONTH) + " " + time);
    }

    // Number of total Items
    private MutableLiveData<Long> totalItems;
    public LiveData<Long> getTotalItems(){
        if (totalItems == null){
            totalItems = new MutableLiveData<>(0L);
        }
        return totalItems;
    }
    public void setTotalItems(Long totalItems){
        this.totalItems.setValue(totalItems);
    }
    public void postTotalItems(Long totalItems){
        this.totalItems.postValue(totalItems);
    }


    // Add One Note
    public void addNote(Note note){
        noteRepository.addNote(note, feedBack -> {
            setSelectedNote(feedBack);
            getNoteListLiveData().getValue().add(feedBack);
            if (onNoteAdded != null) onNoteAdded.onAdd();
        });
    }

    // Delete One Note
    public void deleteNote(Note note){
        noteRepository.deleteOneNote(note, deleteOneNoteFeedback -> {
            if (onNoteDeleted != null && deleteOneNoteFeedback){
                onNoteDeleted.onDelete();
                getNoteListLiveData().getValue().remove(note);
            } else if (!deleteOneNoteFeedback){
                onFailedToDeleteNote.onFail();
            }
        });
    }

    // Delete All Notes
    public void deleteAllNotes(){
        noteRepository.deleteAllNotes(deleteAllNotesFeedback -> {
            if (deleteAllNotesFeedback && onAllNotesDeleted != null){
                postNoteList(new ArrayList<>());
                onAllNotesDeleted.onDelete();
            } else if (onFailToDeleteAllNotes != null){
                onFailToDeleteAllNotes.onFail();
            }
        });
    }

    // Update Note
    public void updateNote(Note note){
        noteRepository.updateNote(note, updateNoteFeedback -> {
            if (onNoteUpdated != null && updateNoteFeedback){
                getNoteListLiveData().getValue().get(getSelectedPosition()).setNoteText(note.getNoteText());
                if (onNoteUpdated != null) onNoteUpdated.onUpdate();
            } else if (onFailedToUpdateNote != null) {
                onFailedToUpdateNote.onFail();
            }
        });
    }

    // On Add Interface
    private OnNoteAdded onNoteAdded;
    private OnFailedToAddNote onFailedToAddNote;
    public interface OnNoteAdded{
        void onAdd();
    }
    public interface OnFailedToAddNote{
        void onFail();
    }
    public void setOnNoteAdded(OnNoteAdded onNoteAdded){
        this.onNoteAdded = onNoteAdded;
    }
    public void setOnFailedToAddNote(OnFailedToAddNote onFailedToAddNote){
        this.onFailedToAddNote = onFailedToAddNote;
    }

    // On Delete Interface
    private OnNoteDeleted onNoteDeleted;
    private OnFailedToDeleteNote onFailedToDeleteNote;
    public interface OnNoteDeleted{
        void onDelete();
    }
    public interface OnFailedToDeleteNote{
        void onFail();
    }
    public void setOnNoteDeleted(OnNoteDeleted onNoteDeleted){
        this.onNoteDeleted = onNoteDeleted;
    }
    public void setOnFailedToDeleteNote(OnFailedToDeleteNote onFailedToDeleteNote){
        this.onFailedToDeleteNote = onFailedToDeleteNote;
    }

    // On Delete All Interface
    private OnAllNotesDeleted onAllNotesDeleted;
    private OnFailToDeleteAllNotes onFailToDeleteAllNotes;
    public interface OnAllNotesDeleted{
        void onDelete();
    }
    public interface OnFailToDeleteAllNotes{
        void onFail();
    }
    public void setOnFailToDeleteAllNotes(OnFailToDeleteAllNotes onFailToDeleteAllNotes) {
        this.onFailToDeleteAllNotes = onFailToDeleteAllNotes;
    }
    public void setOnAllNotesDeleted(OnAllNotesDeleted onAllNotesDeleted) {
        this.onAllNotesDeleted = onAllNotesDeleted;
    }

    // On Update Interface
    private OnNoteUpdated onNoteUpdated;
    private OnFailedToUpdateNote onFailedToUpdateNote;
    public interface OnNoteUpdated{
        void onUpdate();
    }
    public interface OnFailedToUpdateNote{
        void onFail();
    }
    public void setOnNoteUpdated(OnNoteUpdated onNoteUpdated){
        this.onNoteUpdated = onNoteUpdated;
    }
    public void setOnFailedToUpdateNote(OnFailedToUpdateNote onFailedToUpdateNote){
        this.onFailedToUpdateNote = onFailedToUpdateNote;
    }


    // SELECTED DATA
    // Data
    private Note selectedNote;
    public Note getSelectedNote() {
        return selectedNote;
    }
    public void setSelectedNote(Note selectedNote) {
        this.selectedNote = selectedNote;
    }
    // Position
    private int selectedPosition;
    public int getSelectedPosition() {
        return selectedPosition;
    }
    public void setSelectedPosition(int selectedPosition) {
        this.selectedPosition = selectedPosition;
    }

    // Show Note Alert
    // Visibility
    private MutableLiveData<Boolean> showNoteAlertDialogueVisibility;
    public LiveData<Boolean> getShowNoteAlertDialogueVisibility(){
        if (showNoteAlertDialogueVisibility == null){
            showNoteAlertDialogueVisibility = new MutableLiveData<>(false);
        }
        return this.showNoteAlertDialogueVisibility;
    }
    public void setShowNoteAlertDialogueVisibility(Boolean visibility){ // Set
        this.showNoteAlertDialogueVisibility.setValue(visibility);
    }
    public void postShowNoteAlertDialogueVisibility(Boolean visibility){ // Post
        this.showNoteAlertDialogueVisibility.postValue(visibility);
    }

    // UPDATE NOTE
    // Update Note Alert
    private String updatingText = "";
    public String getUpdatingText() {
        return updatingText;
    }
    public void setUpdatingText(String updatingText) {
        this.updatingText = updatingText;
    }
    // Visibility
    private MutableLiveData<Boolean> updateAlertDialogueVisibility;
    public LiveData<Boolean> getUpdateNoteAlertDialogueVisibility(){
        if (updateAlertDialogueVisibility == null){
            updateAlertDialogueVisibility = new MutableLiveData<>(false);
        }
        return this.updateAlertDialogueVisibility;
    }
    public void setUpdateNoteAlertDialogueVisibility(Boolean visibility){ // Set
        this.updateAlertDialogueVisibility.setValue(visibility);
    }
    public void postUpdateNoteAlertDialogueVisibility(Boolean visibility){ // Post
        this.updateAlertDialogueVisibility.postValue(visibility);
    }

}
