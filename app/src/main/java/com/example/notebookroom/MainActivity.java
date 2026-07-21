package com.example.notebookroom;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.notebookroom.databinding.ActivityMainBinding;
import com.example.notebookroom.viewmodel.ActivityMainViewModel;
import com.example.notebookroom.viewmodel.FragmentAddNoteViewModel;


public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding bind;
    private ActivityMainViewModel vm;

    private FragmentAddNote fragmentAddNote = new FragmentAddNote();
    private Fragment activeFragment = new FragmentAddNote();

    // Fragments ViewModel
    private FragmentAddNoteViewModel fragmentSellViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
/*        EdgeToEdge.enable(this);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.container), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });*/

        bind = DataBindingUtil.setContentView(this, R.layout.activity_main);
        vm = new ViewModelProvider(this).get(ActivityMainViewModel.class);

        fragmentSellViewModel = new ViewModelProvider(this).get(FragmentAddNoteViewModel.class);

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .add(bind.container.getId(), fragmentAddNote, "1")
                    .commit();
            switchFragment(fragmentAddNote);
        } else {
            switchFragment(activeFragment);
        }

    }

    private void switchFragment(Fragment target) {
        if (target != activeFragment) {
            getSupportFragmentManager().beginTransaction()
                    .hide(activeFragment)
                    .show(target)
                    .commit();
            activeFragment = target;
        }
    }
}