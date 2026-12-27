package com.blueapps.egyptianwriter.editor.document.notes;

import static com.blueapps.egyptianwriter.layoutadapter.GridAdapter.adaptGridMin;

import android.os.Bundle;

import androidx.constraintlayout.helper.widget.Grid;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.blueapps.egyptianwriter.databinding.FragmentViewNotesBinding;
import com.blueapps.egyptianwriter.editor.document.EditorViewModel;
import com.blueapps.egyptianwriter.editor.document.notes.images.ImageData;
import com.blueapps.egyptianwriter.editor.document.notes.images.ImageGridAdapter;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;

public class ViewNotesFragment extends Fragment {

    private FragmentViewNotesBinding binding;
    private EditorViewModel viewModel;
    private ImageGridAdapter imageGridAdapter;
    private String documentName;

    // Views
    private TextView notesText;
    private RecyclerView imageRecycler;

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
        imageRecycler = binding.viewImages;

        // Set text initially
        NotesManager notesManager = viewModel.getFileMaster().getNotesManager();
        if (notesManager != null) {
            notesText.setText(notesManager.getFormattedContent());

            // init RecyclerView
            ArrayList<ImageData> imageList = viewModel.getFileMaster().getNotesManager().getImageLinks();

            GridLayoutManager layoutManager = new GridLayoutManager(getContext(), 4);
            imageRecycler.setLayoutManager(layoutManager);
            adaptGridMin(getContext(), imageRecycler, 120, layoutManager);
            imageGridAdapter = new ImageGridAdapter(getActivity(), layoutManager, imageList, documentName);
            imageRecycler.setAdapter(imageGridAdapter);

            // Make RecyclerView compatible with NestedScrollView
            imageRecycler.post(() -> {
                int spanCount = layoutManager.getSpanCount();
                int itemCount = imageRecycler.getAdapter().getItemCount();

                int itemHeight = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 150, getResources().getDisplayMetrics());

                int totalHeight = (int) Math.ceil((double) itemCount / spanCount) * itemHeight;
                ConstraintLayout.LayoutParams params = (ConstraintLayout.LayoutParams) imageRecycler.getLayoutParams();
                params.height = totalHeight;
                imageRecycler.setLayoutParams(params);
            });

            // receive updates
            viewModel.getFileMaster().getNotesManager().addNoteListener(() -> {
                notesText.setText(viewModel.getFileMaster().getNotesManager().getFormattedContent());
            });
        }

        return binding.getRoot();
    }

    public void setDocumentName(String documentName) {
        this.documentName = documentName;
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