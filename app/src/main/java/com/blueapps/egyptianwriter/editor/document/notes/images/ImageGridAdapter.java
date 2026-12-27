package com.blueapps.egyptianwriter.editor.document.notes.images;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.collection.LruCache;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.blueapps.egyptianwriter.R;
import com.blueapps.egyptianwriter.dashboard.signlist.RecyclerViewAdapter;
import com.blueapps.egyptianwriter.dashboard.signlist.SignData;
import com.blueapps.egyptianwriter.databinding.ImageItemBinding;

import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ImageGridAdapter extends RecyclerView.Adapter<ImageGridAdapter.RecyclerViewHolder> {

    private final ArrayList<ImageData> imageList;
    private RecyclerView recyclerView;
    private GridLayoutManager layoutManager;
    private final LruCache<Integer, Bitmap> thumbnailCache;
    private ExecutorService executorService;
    private Activity activity;
    private String documentName;

    public ImageGridAdapter(Activity activity, GridLayoutManager layoutManager, ArrayList<ImageData> imageList, String documentName){
        this.imageList = imageList;
        this.activity = activity;
        this.layoutManager = layoutManager;
        this.documentName = documentName;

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
        ImageData imageData = imageList.get(position);
        int imageSize = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 112, activity.getResources().getDisplayMetrics());

        if (imageData instanceof ImageLink) {
            ImageLink link = (ImageLink) imageData;

            holder.binding.name.setText(link.getName());

            Bitmap bitmap = thumbnailCache.get(link.getId());
            if (bitmap != null) {
                holder.binding.image.setImageBitmap(bitmap);
            } else {
                holder.binding.image.setImageDrawable(new ColorDrawable(activity.getColor(R.color.l_windowBackground)));
            }
            holder.bind(link, executorService,
                    new ImageTask(imageData, activity, recyclerView, documentName, imageSize, link.getId(), position, this));
        }
    }

    @Override
    public void onAttachedToRecyclerView(@NonNull RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);

        this.recyclerView = recyclerView;

        // Add scroll listener to update visible items
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {

            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                int firstVisiblePosition = layoutManager.findFirstVisibleItemPosition();
                int lastVisiblePosition = layoutManager.findLastVisibleItemPosition();

                // Update all currently visible items
                for (int i = firstVisiblePosition; i <= lastVisiblePosition; i++) {
                    if (i >= 0 && i < imageList.size()) {
                        ImageData item = imageList.get(i);
                        if (item instanceof ImageLink) {
                            ImageLink link = (ImageLink) item;
                            int id = link.getId();
                            Bitmap thumbnail = thumbnailCache.get(id);

                            // If thumbnail is loaded, update the view
                            if (thumbnail != null) {
                                RecyclerView.ViewHolder vh = layoutManager.findViewByPosition(i) != null
                                        ? recyclerView.findViewHolderForAdapterPosition(i)
                                        : null;

                                if (vh != null) {
                                    ((RecyclerViewHolder) vh).binding.image.setImageBitmap(thumbnail);
                                }
                            }
                        }
                    }
                }
            }
        });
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

        public void bind(ImageLink imageLink, ExecutorService executorService, ImageTask imageTask){
            // Store the item's ID in the view for later verification
            this.itemView.setTag(R.id.item_id, imageLink.getId());

            // Load data asynchronously
            if (!executorService.isShutdown()) {
                executorService.submit(imageTask);
            }
        }
    }

}
