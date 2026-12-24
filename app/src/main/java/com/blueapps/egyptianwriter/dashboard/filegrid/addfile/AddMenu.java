package com.blueapps.egyptianwriter.dashboard.filegrid.addfile;

import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.PopupWindow;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;

import com.blueapps.egyptianwriter.R;
import com.blueapps.egyptianwriter.databinding.AddMenuBinding;

import java.util.ArrayList;

public class AddMenu {

    AddMenuBinding binding;
    private PopupWindow popupWindow;
    private Context context;

    private boolean dismissed = true;

    private int x = 0;
    private int y = 0;

    private ArrayList<AddMenuListener> listeners = new ArrayList<>();

    public AddMenu(Context context, String importText, String createText){

        this.context = context;

        LayoutInflater layoutInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        binding = AddMenuBinding.inflate(layoutInflater);
        popupWindow = new PopupWindow(context);
        popupWindow.setContentView(binding.getRoot());

        popupWindow.setWidth(ConstraintLayout.LayoutParams.WRAP_CONTENT);
        popupWindow.setHeight(ConstraintLayout.LayoutParams.WRAP_CONTENT);
        popupWindow.setFocusable(true);
        popupWindow.setContentView(binding.getRoot());
        popupWindow.setAnimationStyle(R.style.popup_window_animation);

        popupWindow.setBackgroundDrawable(new ColorDrawable());

        binding.importFile.setText(importText);
        binding.createFile.setText(createText);

        binding.container.post(() -> {
            int maxWidth = 0;

            for (int i=0; i < binding.container.getChildCount(); i++){
                View child = binding.container.getChildAt(i);
                if (child.getWidth() > maxWidth) {
                    maxWidth = child.getWidth();
                }
            }

            binding.container.getLayoutParams().width = (int) (maxWidth + TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 3, context.getResources().getDisplayMetrics()));
            binding.container.requestLayout();


            for (int i = 0; i < binding.container.getChildCount(); i++){
                View child = binding.container.getChildAt(i);
                child.getLayoutParams().width = LinearLayout.LayoutParams.MATCH_PARENT;
                child.requestLayout();
            }
        });

        binding.importFile.setOnClickListener(view -> {
            dismissed = false;
            popupWindow.dismiss();
            for (AddMenuListener listener: listeners){
                listener.OnImportFile();
            }
        });
        binding.createFile.setOnClickListener(view -> {
            for (AddMenuListener listener: listeners){
                listener.OnCreateFile();
            }
            dismissed = false;
            popupWindow.dismiss();
        });
        popupWindow.setOnDismissListener(() -> {
            if (dismissed) {
                for (AddMenuListener listener : listeners) {
                    listener.OnAboard();
                }
            }
        });

    }

    public void show(){
        popupWindow.showAtLocation(binding.getRoot(), Gravity.NO_GRAVITY, x + DPtoPX(24), y + DPtoPX(24)); // Displays popup above the anchor view.
    }

    public void addAddMenuListener(AddMenuListener listener){
        listeners.add(listener);
    }

    public void setPosition(int x, int y){
        this.x = x;
        this.y = y;
    }

    public int DPtoPX(float dp) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, context.getResources().getDisplayMetrics());
    }

}
