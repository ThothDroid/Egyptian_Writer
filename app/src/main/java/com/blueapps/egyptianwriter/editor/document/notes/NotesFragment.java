package com.blueapps.egyptianwriter.editor.document.notes;

import static com.blueapps.egyptianwriter.layoutadapter.GridAdapter.adaptGridMin;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.blueapps.egyptianwriter.databinding.FragmentNotesBinding;
import com.blueapps.egyptianwriter.editor.document.EditorViewModel;
import com.blueapps.egyptianwriter.editor.document.notes.images.ImageData;
import com.blueapps.egyptianwriter.editor.document.notes.images.ImageGridAdapter;

import java.util.ArrayList;

public class NotesFragment extends Fragment {

    private FragmentNotesBinding binding;

    private EditorViewModel viewModel;
    private ImageGridAdapter imageGridAdapter;
    private String documentName;


    // Views
    EditText editNotes;
    RecyclerView recyclerView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentNotesBinding.inflate(inflater, container, false);

        // Get ViewModel
        viewModel = new ViewModelProvider(getActivity()).get(EditorViewModel.class);

        // Set names for Views
        recyclerView = binding.images;
        editNotes = binding.editNotes;

        editNotes.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable editable) {
                if (viewModel.isNoIssue()) {
                    viewModel.getFileMaster().getNotesManager().setContent(String.valueOf(editNotes.getText()));
                }
            }

            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }
        });

        // Set text initially
        NotesManager notesManager = viewModel.getFileMaster().getNotesManager();
        if (notesManager != null) {
            editNotes.setText(notesManager.getContent());

            // init RecyclerView
            ArrayList<ImageData> imageList = viewModel.getFileMaster().getNotesManager().getImageLinks();

            GridLayoutManager layoutManager = new GridLayoutManager(getContext(), 4);
            recyclerView.setLayoutManager(layoutManager);
            adaptGridMin(getContext(), recyclerView, 120, layoutManager);
            imageGridAdapter = new ImageGridAdapter(getActivity(), layoutManager, imageList, documentName);
            recyclerView.setAdapter(imageGridAdapter);

            // Make RecyclerView compatible with NestedScrollView
            recyclerView.post(() -> {
                int spanCount = layoutManager.getSpanCount();
                int itemCount = recyclerView.getAdapter().getItemCount();

                int itemHeight = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 150, getResources().getDisplayMetrics());

                int totalHeight = (int) Math.ceil((double) itemCount / spanCount) * itemHeight;
                ConstraintLayout.LayoutParams params = (ConstraintLayout.LayoutParams) recyclerView.getLayoutParams();
                params.height = totalHeight;
                recyclerView.setLayoutParams(params);
            });
        }


        return binding.getRoot();
    }

    public void setDocumentName(String documentName) {
        this.documentName = documentName;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    @Override
    public void onStart() {
        super.onStart();
        if (imageGridAdapter != null) imageGridAdapter.start(1);
    }

    @Override
    public void onStop() {
        super.onStop();
        if (imageGridAdapter != null) imageGridAdapter.shutdown();
    }
}