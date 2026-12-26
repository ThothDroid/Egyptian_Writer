package com.blueapps.egyptianwriter.editor.document.notes;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.blueapps.egyptianwriter.R;
import com.blueapps.egyptianwriter.databinding.FragmentViewNotesBinding;
import com.blueapps.egyptianwriter.editor.document.EditorViewModel;
import com.blueapps.egyptianwriter.editor.document.FileListener;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.w3c.dom.Document;

public class ViewNotesFragment extends Fragment implements FileListener {

    private FragmentViewNotesBinding binding;
    private EditorViewModel viewModel;

    // Views
    private TextView notesText;

    public ViewNotesFragment() {
        // Required empty public constructor
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);


    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(requireActivity()).get(EditorViewModel.class);

        // Inflate the layout for this fragment
        binding = FragmentViewNotesBinding.inflate(inflater, container, false);

        // set names for views
        notesText = binding.notesText;

        // Set text initially
        notesText.setText(viewModel.getFileMaster().getFormattingNotesText());

        // receive updates
        viewModel.getFileMaster().addFileListener(this);

        return binding.getRoot();
    }

    @Override
    public void onGlyphXChanged(Document GlyphX) {

    }

    @Override
    public void onMdCChanged(String mdc) {

    }

    @Override
    public void onMdCError() {

    }

    @Override
    public void onSettingsChanged(Document settings) {

    }

    @Override
    public void onNotesChanged(Document notes) {
        notesText.setText(viewModel.getFileMaster().getFormattingNotesText());
    }
}