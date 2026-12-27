package com.blueapps.egyptianwriter.editor.document.notes.images;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.collection.LruCache;
import androidx.recyclerview.widget.RecyclerView;

import com.blueapps.egyptianwriter.databinding.ImageItemBinding;

import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ImageGridAdapter extends RecyclerView.Adapter<ImageGridAdapter.RecyclerViewHolder> {

    private final ArrayList<ImageData> imageList;
    private final LruCache<Integer, Bitmap> thumbnailCache;
    private ExecutorService executorService;
    private Activity activity;

    public ImageGridAdapter(Activity activity, ArrayList<ImageData> imageList){
        this.imageList = imageList;
        this.activity = activity;

        // Init cache
        ActivityManager am = (ActivityManager) activity.getSystemService(Context.ACTIVITY_SERVICE);
        int memoryClass = am.getMemoryClass(); // RAM in MB, which is reserved for the app
        final int cacheSize = 1024 * 1024 * memoryClass / 4; // 1/4 of RAM in Bytes
        thumbnailCache = new LruCache<>(cacheSize) {
            @Override
            protected int sizeOf(@NonNull Integer key, @NonNull Bitmap value) {
                return value.getByteCount();
            }
        };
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
        ImageData imageData = imageList.get(position);
        if (imageData instanceof ImageLink) {
            ImageLink imageLink = (ImageLink) imageData;

            Bitmap bitmap = imageLink.getImage(holder.binding.getRoot().getContext(), "Biography of Khnumhotep, prince of Beni Hasan");
            holder.binding.image.setImageBitmap(bitmap);
        }
    }

    @Override
    public int getItemCount() {
        return imageList.size();
    }


    public void putThumbnail(Bitmap thumbnail, int id){
        thumbnailCache.put(id, thumbnail);
    }

    public void shutdown(){
        thumbnailCache.evictAll();
        executorService.shutdown();
    }

    public void start(int threadSize){
        this.executorService = Executors.newFixedThreadPool(threadSize);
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
