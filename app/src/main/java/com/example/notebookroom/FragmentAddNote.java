package com.example.notebookroom;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;


import com.example.notebookroom.adapter.FragmentAllNoteRecyclerViewAdapter;
import com.example.notebookroom.adapter.WrapContentLinearLayoutManager;
import com.example.notebookroom.alert.AlertShowNote;
import com.example.notebookroom.alert.AlertUpdateNote;
import com.example.notebookroom.databinding.FragmentAddNoteBinding;
import com.example.notebookroom.room.entity.Note;
import com.example.notebookroom.room.repository.NoteRepository;
import com.example.notebookroom.viewmodel.FragmentAddNoteViewModel;

import java.lang.ref.WeakReference;

public class FragmentAddNote extends Fragment {

    private FragmentAddNoteBinding bind;
    private FragmentAddNoteViewModel vm;
    private FragmentAllNoteRecyclerViewAdapter adapter;

    private AlertShowNote alertShowNote;
    private AlertUpdateNote alertUpdateNote;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        vm = new ViewModelProvider(requireActivity()).get(FragmentAddNoteViewModel.class);
        bind = DataBindingUtil.inflate(inflater, R.layout.fragment_add_note, container, false);
        adapter = new FragmentAllNoteRecyclerViewAdapter(new WeakReference<>(getActivity()), new WeakReference<>(getContext()));
        // adding layout manager to the RecyclerView
        bind.list.setLayoutManager(new WrapContentLinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        bind.list.setHasFixedSize(true);
        bind.list.setAdapter(adapter);

        if (savedInstanceState != null){
            bind.topbar.noteText.setText(savedInstanceState.getString("text"));
        }

        // Set note repository
        vm.setRepository(NoteRepository.getInstance(getContext()));
        vm.getTotalItems().observe(getViewLifecycleOwner(), aLong ->
            bind.topbar.totalNotes.setText(aLong == null? "" : "total Notes: " + aLong));

        // Scroll Down Grip Refresh
        bind.refreshLayout.setOnRefreshListener(() -> {
            Toast.makeText(getContext(), "Refreshing...", Toast.LENGTH_SHORT).show();
            vm.loadAllNoteData();
        });

        // List Observer
        vm.getNoteListLiveData().observe(getViewLifecycleOwner(), notes -> {
            if (notes != null){
                adapter.setItems(notes);
                adapter.notifyDataSetChanged();
                vm.setTotalItems((long)notes.size());
            }
            bind.refreshLayout.setRefreshing(false);
        });

        // Date Time Observer
        vm.getNoteDate().observe(getViewLifecycleOwner(), s -> {
            if (s != null){ bind.topbar.noteDateTime.setText(s); }
        });

        // Add Note
        bind.topbar.addNoteButton.setOnClickListener(v -> {
            if (!bind.topbar.noteText.getText().toString().trim().isEmpty()){
                Note note = new Note(
                        null,
                        bind.topbar.noteDateTime.getText().toString().trim(),
                        bind.topbar.noteText.getText().toString().trim()
                );
                vm.addNote(note);
            }
        });
        // On Save
        vm.setOnNoteAdded(() -> {
            Activity activity = getActivity();
            if (activity != null){
                activity.runOnUiThread(() -> {
                    adapter.addItem(vm.getSelectedNote());
                    adapter.notifyItemInserted(adapter.getItemCount());
                    bind.list.smoothScrollToPosition(adapter.getItemCount());
                });
            }
            vm.postTotalItems((long)adapter.getItemCount());
            //showAlertDialog("Saved", "Note saved successfully.");
        });
        // On failed to add note
        vm.setOnFailedToAddNote(() -> {
            Activity activity = getActivity();
            if (activity != null){
                activity.runOnUiThread(() -> showAlertDialog("Failed", "Cound not add the Note!"));
            }
        });

        // Delete All
        bind.topbar.deleteAll.setOnClickListener(v -> {
            vm.deleteAllNotes();
        });

        // Set item click configuration
        adapter.setItemClickConfiguration((position, view) -> {
            vm.setSelectedNote(vm.getNoteListLiveData().getValue().get(position));
            vm.setSelectedPosition(position);
            showPopup(view);
        });

        // Show Note
        vm.getShowNoteAlertDialogueVisibility().observe(getViewLifecycleOwner(), aBoolean -> {
            if (aBoolean != null && aBoolean){
                alertShowNote = new AlertShowNote(false, bind.list);
                alertShowNote.build(new WeakReference<>(getActivity()), vm.getSelectedNote());
                alertShowNote.setCloseByUser(() -> vm.setShowNoteAlertDialogueVisibility(false));
                alertShowNote.show();
            }
        });

        // Show note updated alert
        vm.getUpdateNoteAlertDialogueVisibility().observe(getViewLifecycleOwner(), aBoolean -> {
            if (aBoolean != null && aBoolean){
                alertUpdateNote = new AlertUpdateNote(false, bind.list);
                alertUpdateNote.setOnRetrieveText(() -> vm.getUpdatingText());
                alertUpdateNote.build(new WeakReference<>(getActivity()), vm.getSelectedNote());
                alertUpdateNote.setCloseByUser(() -> {
                    vm.setUpdateNoteAlertDialogueVisibility(false);
                    vm.setUpdatingText("");
                });
                alertUpdateNote.setOnUpdateRequest(note -> {
                    vm.updateNote(note);
                });
                alertUpdateNote.setOnTextChange(text -> {
                    vm.setUpdatingText(text);
                });
                alertUpdateNote.show();
            }
        });

        // On delete
        vm.setOnNoteDeleted(() -> {
            Activity activity = getActivity();
            if (activity != null){
                activity.runOnUiThread(() -> {
                    adapter.removeItem(vm.getSelectedNote());
                    adapter.notifyItemRemoved(vm.getSelectedPosition());
                    bind.list.postDelayed(() -> adapter.notifyDataSetChanged(), 500);
                });
                vm.postTotalItems((long)adapter.getItemCount());
            }
        });
        // On failed to delete
        vm.setOnFailedToDeleteNote(() -> {
            Activity activity = getActivity();
            if (activity != null){
                activity.runOnUiThread(() -> showAlertDialog("Failed", "Could not delete the note!"));
            }
        });
        // On note deleted
        vm.setOnAllNotesDeleted(() -> {
            Activity activity = getActivity();
            if (activity != null){
                activity.runOnUiThread(() -> showAlertDialog("Deleted", "All notes deleted successfully."));
            }
        });

        // On Edit
        vm.setOnNoteUpdated(() -> {
            Activity activity = getActivity();
            if (activity != null){
                activity.runOnUiThread(() -> {
                    adapter.updateItem(vm.getSelectedNote());
                    adapter.notifyItemChanged(vm.getSelectedPosition());
                });
            }
            //showAlertDialog("Updated", "Note updated successfully.");
        });
        // On failed to update
        vm.setOnFailedToUpdateNote(() -> {
            Activity activity = getActivity();
            if (activity != null){
                activity.runOnUiThread(() -> showAlertDialog("Failed", "Note updated failed."));
            }
        });


        return bind.getRoot();
    }

    // Show popup notification
    private void showPopup(View view){
        PopupMenu popupMenu = new PopupMenu(getContext(), view);
        popupMenu.inflate(R.menu.item_option_menu);
        popupMenu.setOnMenuItemClickListener(menuItem -> {
            if (menuItem.getItemId() == R.id.show) {
                vm.setShowNoteAlertDialogueVisibility(true);
                return true;
            } else if (menuItem.getItemId() == R.id.edit) {
                vm.setUpdateNoteAlertDialogueVisibility(true);
                return true;

            }  else if (menuItem.getItemId() == R.id.delete) {
                vm.deleteNote(vm.getSelectedNote());
                return true;

            } else return false;
        });
        popupMenu.show();
    }


    // Show Note Alert
    private void showAlertDialog(String title, String message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle(title);
        builder.setMessage(message);
        builder.setPositiveButton("OK", (dialog, which) -> dialog.dismiss());
        AlertDialog dialog = builder.create();
        dialog.show();
    }


    @Override
    public void onStart() {
        super.onStart();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        // Dismiss Show Alert Dialogue
        if (alertShowNote != null){
            if (alertShowNote.getAlert() != null) {
                if (alertShowNote.getAlert().isShowing()){
                    alertShowNote.getAlert().dismiss();
                }
            }
        }

        // Dismiss Update Alert Dialogue
        if (alertUpdateNote != null){
            if (alertUpdateNote.getAlert() != null) {
                if (alertUpdateNote.getAlert().isShowing()){
                    alertUpdateNote.getAlert().dismiss();
                }
            }
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("text", bind.topbar.noteText.getText().toString().trim());
    }
}