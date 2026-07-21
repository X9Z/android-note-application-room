package com.example.notebookroom.utility;

import android.text.Editable;
import android.text.TextWatcher;

public class TextChangeListener implements TextWatcher {
    public TextChangeListener(TextChangeCallback textChangeCallback){
        this.textChangeCallback = textChangeCallback;
    }

    @Override
    public void afterTextChanged(Editable s) {
        if (textChangeCallback != null){
            textChangeCallback.onTextChange(s.toString());
        }
    }

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {

    }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {

    }

    public interface TextChangeCallback{ void onTextChange(String text);}
    private TextChangeCallback textChangeCallback;
}
