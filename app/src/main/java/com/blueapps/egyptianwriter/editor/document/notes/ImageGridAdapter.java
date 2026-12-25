package com.blueapps.egyptianwriter.editor.document.notes;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.blueapps.egyptianwriter.R;
import com.blueapps.egyptianwriter.dashboard.signlist.SignData;
import com.blueapps.egyptianwriter.databinding.ImageItemBinding;
import com.blueapps.egyptianwriter.databinding.SignCardBinding;

import java.util.ArrayList;

public class ImageGridAdapter extends RecyclerView.Adapter<ImageGridAdapter.RecyclerViewHolder> {

    private final ArrayList<ImageData> imageList;

    public ImageGridAdapter(ArrayList<ImageData> imageList){
        this.imageList = imageList;
    }


    @NonNull
    @Override
    public RecyclerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate Layout
        ImageItemBinding binding = ImageItemBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new RecyclerViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerViewHolder holder, int position) {
        // Set the data to textView and ImageView.
        ImageData recyclerData = imageList.get(position);
    }

    @Override
    public int getItemCount() {
        return imageList.size();
    }

    // View Holder Class to handle Recycler View.
    public static class RecyclerViewHolder extends RecyclerView.ViewHolder {

        public ImageItemBinding binding;

        public RecyclerViewHolder(ImageItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

}
