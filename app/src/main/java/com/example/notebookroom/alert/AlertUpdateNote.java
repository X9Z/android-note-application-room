package com.example.notebookroom.alert;


import android.annotation.SuppressLint;
import android.app.Activity;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.ViewGroup;

import androidx.appcompat.app.AlertDialog;


import com.example.notebookroom.databinding.AlertUpdateNoteBinding;
import com.example.notebookroom.room.entity.Note;

import java.lang.ref.WeakReference;


public class AlertUpdateNote {
    private AlertDialog alertDialog;
    private AlertDialog.Builder builder;
    private ViewGroup viewGroup;
    private AlertUpdateNoteBinding bind;
    private Boolean cancelable;
    private Note note;

    // Interfaces
    private CloseByUser closeByUser;
    private OnUpdateRequest onUpdateRequest;
    private OnTextChange onTextChange;
    private OnRetrieveText onRetrieveText;

    // Constructor
    public AlertUpdateNote(Boolean cancelable, ViewGroup viewGroup) {
        this.viewGroup = viewGroup;
        this.cancelable = cancelable;
    }


    // Set Interfaces
    public void setCloseByUser(CloseByUser closeByUser) {
        this.closeByUser = closeByUser;
    }
    public void setOnUpdateRequest(OnUpdateRequest onUpdateRequest) {
        this.onUpdateRequest = onUpdateRequest;
    }
    public void setOnTextChange(OnTextChange onTextChange) {
        this.onTextChange = onTextChange;
    }
    public void setOnRetrieveText(OnRetrieveText onRetrieveText) {
        this.onRetrieveText = onRetrieveText;
    }

    // build alert
    @SuppressLint("ClickableViewAccessibility")
    public void build(WeakReference<Activity> weakActivity, Note note) {
        this.builder = new AlertDialog.Builder(weakActivity.get());
        this.builder.setCancelable(this.cancelable);
        this.bind = AlertUpdateNoteBinding.inflate(weakActivity.get().getLayoutInflater(), viewGroup, false);


        this.bind.noteDate.setText("Date -> " + note.getNoteDate());
        this.bind.noteText.setText(note.getNoteText());

        this.bind.noteText.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                if (onTextChange != null) onTextChange.onTextChange(s.toString());
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }
        });

        // Cancel Button
        this.bind.cancel.setOnClickListener(v -> {
            if (closeByUser != null){closeByUser.onClosedByUser();}
            alertDialog.dismiss();
        });

        // Update Button
        this.bind.update.setOnClickListener(v -> {
            Note update = new Note(note.getId(), note.getNoteDate(), bind.noteText.getText().toString().trim());
            if (onUpdateRequest != null){onUpdateRequest.onUpdateRequest(update);}
            if (closeByUser != null){closeByUser.onClosedByUser();}
            alertDialog.dismiss();
        });


        this.builder.setView(bind.getRoot());
        this.alertDialog = this.builder.create();

        alertDialog.setOnKeyListener((dialogInterface, keyCode, keyEvent) -> {
            if (keyCode == KeyEvent.KEYCODE_BACK && keyEvent.getAction() == KeyEvent.ACTION_UP) {
                // Back button was pressed
                if (closeByUser != null){closeByUser.onClosedByUser();}
                alertDialog.dismiss();
                return true;
            }
            return false;
        });

        // Update Editable from ViewModel
        if (onRetrieveText != null && !onRetrieveText.onRetrieveText().isEmpty()) this.bind.noteText.setText(onRetrieveText.onRetrieveText());

        alertDialog.setCanceledOnTouchOutside(false);
    }

    // show alert
    public AlertUpdateNote show(){
        if (this.alertDialog != null){
            this.alertDialog.show();
            return this;
        } else return null;
    }

    // Get AlertDialogue
    public AlertDialog getAlert(){
        return this.alertDialog;
    }

    // Interfaces
    public interface CloseByUser{ // Close By User
        void onClosedByUser();
    }
    public interface OnUpdateRequest{
        void onUpdateRequest(Note note);
    }
    public interface OnTextChange{
        void onTextChange(String text);
    }
    public interface OnRetrieveText{
        String onRetrieveText();
    }
}

