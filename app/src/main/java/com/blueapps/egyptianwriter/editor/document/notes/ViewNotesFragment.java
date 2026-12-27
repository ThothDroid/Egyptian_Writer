package com.blueapps.egyptianwriter.editor.document.notes;

import static com.blueapps.egyptianwriter.layoutadapter.GridAdapter.adaptGridMin;

import android.os.Bundle;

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

import com.blueapps.egyptianwriter.R;
import com.blueapps.egyptianwriter.databinding.FragmentViewNotesBinding;
import com.blueapps.egyptianwriter.editor.document.EditorViewModel;
import com.blueapps.egyptianwriter.editor.document.FileListener;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.w3c.dom.Document;

import java.util.ArrayList;

public class ViewNotesFragment extends Fragment implements FileListener {

    private FragmentViewNotesBinding binding;
    private EditorViewModel viewModel;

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
        notesText.setText(viewModel.getFileMaster().getNotesManager().getFormattedContent());

        ArrayList<ImageData> imageList = new ArrayList<>();
        imageList.add(new ImageData());
        imageList.add(new ImageData());
        imageList.add(new ImageData());
        imageList.add(new ImageData());

        // init RecyclerView
        imageRecycler.setLayoutManager(new GridLayoutManager(getContext(), 4));
        adaptGridMin(getContext(), imageRecycler, 120, (GridLayoutManager) imageRecycler.getLayoutManager());
        imageRecycler.setAdapter(new ImageGridAdapter(imageList));

        // Make RecyclerView compatible with NestedScrollView
        imageRecycler.post(() -> {
            GridLayoutManager layoutManager = (GridLayoutManager) imageRecycler.getLayoutManager();
            int spanCount = layoutManager.getSpanCount();
            int itemCount = imageRecycler.getAdapter().getItemCount();

            int itemHeight = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 120, getResources().getDisplayMetrics());

            int totalHeight = (int) Math.ceil((double) itemCount / spanCount) * itemHeight;
            ConstraintLayout.LayoutParams params = (ConstraintLayout.LayoutParams) imageRecycler.getLayoutParams();
            params.height = totalHeight;
            imageRecycler.setLayoutParams(params);
        });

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
        notesText.setText(viewModel.getFileMaster().getNotesManager().getFormattedContent());
    }
}