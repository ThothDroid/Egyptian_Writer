package com.blueapps.egyptianwriter.layoutadapter;

import static androidx.core.util.TypedValueCompat.dpToPx;

import android.content.Context;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class GridAdapter {

    public static void adaptGridMax(Context context, RecyclerView grid, int maxLengthDp, GridLayoutManager gridManager){

        float maxLengthPx = dpToPx(maxLengthDp, context.getResources().getDisplayMetrics());

        grid.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
            int width = grid.getWidth();
            int columnCount = (int) ((width / maxLengthPx) + 1);
            gridManager.setSpanCount(columnCount);
        });
    }

    public static void adaptGridMin(Context context, RecyclerView grid, int minLengthDp, GridLayoutManager gridManager){

        float minLengthPx = dpToPx(minLengthDp, context.getResources().getDisplayMetrics());

        grid.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
            int width = grid.getWidth();
            int columnCount = Math.max(1, (int) (width / minLengthPx)); // To prevent a column count of zero
            gridManager.setSpanCount(columnCount);
        });
    }

}
