package com.example.notebookroom.alert;


import android.annotation.SuppressLint;
import android.app.Activity;
import android.view.KeyEvent;
import android.view.ViewGroup;

import androidx.appcompat.app.AlertDialog;


import com.example.notebookroom.databinding.AlertShowNoteBinding;
import com.example.notebookroom.room.entity.Note;

import java.lang.ref.WeakReference;


public class AlertShowNote {
    private AlertDialog alertDialog;
    private AlertDialog.Builder builder;
    private ViewGroup viewGroup;
    private AlertShowNoteBinding bind;
    private Boolean cancelable;
    private Note note;

    // Interfaces
    private CloseByUser closeByUser;

    // Constructor
    public AlertShowNote(Boolean cancelable, ViewGroup viewGroup) {
        this.viewGroup = viewGroup;
        this.cancelable = cancelable;
    }


    // Set Interfaces
    public void setCloseByUser(CloseByUser closeByUser) {
        this.closeByUser = closeByUser;
    }

    // build alert
    @SuppressLint("ClickableViewAccessibility")
    public void build(WeakReference<Activity> weakActivity, Note note) {
        this.builder = new AlertDialog.Builder(weakActivity.get());
        this.builder.setCancelable(this.cancelable);
        this.bind = AlertShowNoteBinding.inflate(weakActivity.get().getLayoutInflater(), viewGroup, false);


        this.bind.noteDate.setText("Date -> " + note.getNoteDate());
        this.bind.noteText.setText("Note -> " + note.getNoteText());

        // Configure Yes Button
        this.bind.ok.setOnClickListener(v -> {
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
        alertDialog.setCanceledOnTouchOutside(false);
    }

    // show alert
    public AlertShowNote show(){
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
}

