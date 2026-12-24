package com.blueapps.egyptianwriter.layoutadapter;

import android.content.Context;
import android.util.TypedValue;
import android.view.View;

public class MaxWidthAdapter {

    public static void adaptMaxWidth(Context context, View container, View view, int maxWidthDp){
        container.post(() -> {
            int measuredWidth = view.getWidth();
            int maxWidthPx = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, maxWidthDp, context.getResources().getDisplayMetrics());
            if (measuredWidth > maxWidthPx) {
                view.getLayoutParams().width = maxWidthPx;
                view.requestLayout();
            }
        });
    }

}
