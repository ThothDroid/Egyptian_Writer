package com.blueapps.egyptianwriter.editor.vocab.cards.fragments.view;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.blueapps.egyptianwriter.databinding.HieroglyphViewBinding;

import java.util.ArrayList;

public class WordViewAdapter extends RecyclerView.Adapter<WordViewAdapter.RecyclerViewHolder> {

    private static final String TAG = "RecyclerViewAdapter";

    private final ArrayList<String> DataArrayList;

    public WordViewAdapter(ArrayList<String> recyclerData){
        this.DataArrayList = recyclerData;
    }

    @NonNull
    @Override
    public WordViewAdapter.RecyclerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate Layout
        HieroglyphViewBinding binding = HieroglyphViewBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new RecyclerViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull WordViewAdapter.RecyclerViewHolder holder, int position) {
        String recyclerData = DataArrayList.get(position);

        holder.binding.hieroglyphicWord.setMdCText(recyclerData.trim());
    }

    @Override
    public int getItemCount() {
        // this method returns the size of recyclerview
        return DataArrayList.size();
    }

    // View Holder Class to handle Recycler View.
    public static class RecyclerViewHolder extends RecyclerView.ViewHolder {

        public HieroglyphViewBinding binding;

        public RecyclerViewHolder(HieroglyphViewBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

}
