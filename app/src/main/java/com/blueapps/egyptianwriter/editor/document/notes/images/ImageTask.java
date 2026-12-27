package com.blueapps.egyptianwriter.editor.document.notes.images;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.media.ThumbnailUtils;

import androidx.recyclerview.widget.RecyclerView;

import com.blueapps.egyptianwriter.R;
import com.blueapps.egyptianwriter.dashboard.signlist.RecyclerViewAdapter;

public class ImageTask implements Runnable {

    private final ImageData image;
    private final Activity activity;
    private final RecyclerView recyclerView;
    private final String documentName;
    private final int size;
    private final int id;
    private final int index;
    private final ImageGridAdapter adapter;

    public ImageTask(ImageData image, Activity activity, RecyclerView recyclerView, String documentName, int size, int id, int index, ImageGridAdapter adapter){
        this.image = image;
        this.activity = activity;
        this.recyclerView = recyclerView;
        this.documentName = documentName;
        this.size = size;
        this.id = id;
        this.index = index;
        this.adapter = adapter;
    }

    @Override
    public void run() {
        if (image instanceof ImageLink) {
            ImageLink imageLink = (ImageLink) image;

            Bitmap bitmap = imageLink.getImage(activity, documentName);
            Bitmap thumbnail = ThumbnailUtils.extractThumbnail(bitmap, size, size);
            bitmap = null; // to save storage

            // save to cache
            adapter.putThumbnail(thumbnail, id);

            // update UI
            activity.runOnUiThread(() -> {
                // Check if the item is still at the same position
                RecyclerView.ViewHolder viewHolder = recyclerView.findViewHolderForAdapterPosition(index);
                if (viewHolder != null && (int) viewHolder.itemView.getTag(R.id.item_id) == id) {
                    ((ImageGridAdapter.RecyclerViewHolder) viewHolder).binding.image.setImageBitmap(thumbnail);
                }
            });
        }
    }
}
