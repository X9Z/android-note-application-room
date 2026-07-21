package com.example.notebookroom.adapter;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;


import com.example.notebookroom.databinding.FragmentAllNoteRecyclerListViewAdapterBinding;
import com.example.notebookroom.room.entity.Note;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

public class FragmentAllNoteRecyclerViewAdapter extends RecyclerView.Adapter<FragmentAllNoteRecyclerViewAdapter.ViewHolder> {
    private ItemClickConfiguration itemClickConfiguration;
    private List<Note> items = new ArrayList<>();
    private final WeakReference<Context> weakContext;
    private final WeakReference<Activity> weakActivity;
    private Integer position = 0;
    private Integer itemClickCount = 0;

    // Custom Constructor
    public FragmentAllNoteRecyclerViewAdapter(WeakReference<Activity> weakActivity, WeakReference<Context> weakContext){
        this.weakContext = weakContext;
        this.weakActivity = weakActivity;
    }

    // Set Items
    public void setItems(List<Note> items) {
        this.items = new ArrayList<>(items);
    }

    // Add Items
    public void addItem(Note note){
        this.items.add(note);
    }

    // Remove Items
    public void removeItem(Note note){
        this.items.remove(note);
    }

    // Remove All Items
    public void removeAllItems(){
        this.items.clear();
    }

    public void updateItem(Note note){
        for (int i = 0; i < this.items.size(); i++) {
            if (this.items.get(i).getId() == note.getId()) {
                this.items.set(i, note);
                notifyItemChanged(i);
                break;
            }
        }
    }


    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        FragmentAllNoteRecyclerListViewAdapterBinding bind = FragmentAllNoteRecyclerListViewAdapterBinding.inflate(weakActivity.get().getLayoutInflater(), parent, false);
        ViewHolder viewHolder = new ViewHolder(bind);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.createView(items.get(holder.getBindingAdapterPosition()));
    }

    @Override
    public int getItemCount() {
        return this.items.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        FragmentAllNoteRecyclerListViewAdapterBinding bind;

        public ViewHolder(FragmentAllNoteRecyclerListViewAdapterBinding bind) {
            super(bind.getRoot());
            this.bind = bind;
        }

        @SuppressLint("ClickableViewAccessibility")
        public void createView(Note note) {

            //System.out.println("\n In Adapter" + note.getNoteText() + "\n");

            bind.dateTime.setText((getBindingAdapterPosition() + 1) + ": " + note.getNoteDate());
            bind.noteText.setText(note.getNoteText());

            // Set Adapter Position
            setPosition(getBindingAdapterPosition());

            // On Item Touch
            bind.layout.setOnClickListener(v -> {
                if (itemClickConfiguration != null){
                    itemClickConfiguration.onItemClick(getBindingAdapterPosition(), v);
                }
            });
        }

    }

    // on Item Click interface
    public interface ItemClickConfiguration {
        void onItemClick(int position, View view);
    }

    // Position
    public Integer getPosition() {
        return position;
    }
    public void setPosition(Integer position) {
        this.position = position;
    }

    // Item Click Count
    public void setItemClickConfiguration(ItemClickConfiguration itemClickConfiguration){
        this.itemClickConfiguration = itemClickConfiguration;
    }
}
