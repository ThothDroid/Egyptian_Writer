package com.blueapps.egyptianwriter.layoutadapter;

import static androidx.core.util.TypedValueCompat.dpToPx;

import android.content.Context;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class GridAdapter {

    public static void adaptGrid(Context context, RecyclerView grid, int maxLengthDp, GridLayoutManager gridManager){

        float maxLengthPx = dpToPx(maxLengthDp, context.getResources().getDisplayMetrics());

        grid.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
            int width = grid.getWidth();
            int columnCount = (int) ((width / maxLengthPx) + 1);
            gridManager.setSpanCount(columnCount);
        });
    }

}
