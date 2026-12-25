package com.blueapps.egyptianwriter.editor.document.notes;

import static com.blueapps.egyptianwriter.layoutadapter.GridAdapter.adaptGrid;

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

import com.blueapps.egyptianwriter.databinding.FragmentEditBinding;
import com.blueapps.egyptianwriter.databinding.FragmentNotesBinding;
import com.blueapps.egyptianwriter.editor.document.EditorViewModel;

import java.util.ArrayList;

public class NotesFragment extends Fragment {

    private FragmentNotesBinding binding;


    // Views
    RecyclerView recyclerView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentNotesBinding.inflate(inflater, container, false);

        // Set names for Views
        recyclerView = binding.images;

        ArrayList<ImageData> imageList = new ArrayList<>();
        imageList.add(new ImageData());
        imageList.add(new ImageData());
        imageList.add(new ImageData());
        imageList.add(new ImageData());

        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 4));
        adaptGrid(getContext(), recyclerView, 125, (GridLayoutManager) recyclerView.getLayoutManager());
        recyclerView.setAdapter(new ImageGridAdapter(imageList));

        // Make RecyclerView compatible with NestedScrollView
        recyclerView.post(() -> {
            GridLayoutManager layoutManager = (GridLayoutManager) recyclerView.getLayoutManager();
            int spanCount = layoutManager.getSpanCount();
            int itemCount = recyclerView.getAdapter().getItemCount();

            int itemHeight = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 120, getResources().getDisplayMetrics());

            int totalHeight = (int) Math.ceil((double) itemCount / spanCount) * itemHeight;
            ConstraintLayout.LayoutParams params = (ConstraintLayout.LayoutParams) recyclerView.getLayoutParams();
            params.height = totalHeight;
            recyclerView.setLayoutParams(params);
        });


        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}