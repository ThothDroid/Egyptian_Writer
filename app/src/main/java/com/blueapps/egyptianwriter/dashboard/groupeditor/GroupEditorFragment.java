package com.blueapps.egyptianwriter.dashboard.groupeditor;

import static com.blueapps.egyptianwriter.dashboard.groupeditor.SpaceTextWatcher.VALUE_TYPE_SIZE;
import static com.blueapps.egyptianwriter.dashboard.groupeditor.SpaceTextWatcher.VALUE_TYPE_X;
import static com.blueapps.egyptianwriter.dashboard.groupeditor.SpaceTextWatcher.VALUE_TYPE_Y;
import static com.blueapps.groupeditor.GroupEditor.SPACE_HIGH;
import static com.blueapps.groupeditor.GroupEditor.SPACE_SQUARE;
import static com.blueapps.groupeditor.GroupEditor.SPACE_WIDE;
import static com.blueapps.groupeditor.Space.TYPE_HIGH;
import static com.blueapps.groupeditor.Space.TYPE_SQUARE;
import static com.blueapps.groupeditor.Space.TYPE_WIDE;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.blueapps.egyptianwriter.R;
import com.blueapps.egyptianwriter.databinding.FragmentGroupEditorBinding;
import com.blueapps.groupeditor.Box;
import com.blueapps.groupeditor.Group;
import com.blueapps.groupeditor.GroupEditor;
import com.blueapps.groupeditor.GroupListener;
import com.google.android.material.tabs.TabLayout;

import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;

public class GroupEditorFragment extends Fragment implements GroupListener {

    private FragmentGroupEditorBinding binding;

    // Views
    private GroupEditor groupEditor;
    private EditText inputId;
    private TextView idText;
    private TabLayout tabLayout;
    private CheckBox showOtherBoxCheckbox;
    // Vertical space
    private TextView vertSpace;
    private EditText vertSpaceX;
    private EditText vertSpaceY;
    private EditText vertSpaceSize;
    // Square space
    private TextView squareSpace;
    private EditText squareSpaceX;
    private EditText squareSpaceY;
    private EditText squareSpaceSize;
    // Wide space
    private TextView wideSpace;
    private EditText wideSpaceX;
    private EditText wideSpaceY;
    private EditText wideSpaceSize;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        // binding
        binding = FragmentGroupEditorBinding.inflate(inflater, container, false);
        View rootView = binding.getRoot();

        // initialize views
        groupEditor = binding.groupEditor;
        inputId = binding.inputId;
        idText = binding.textId;
        tabLayout = binding.boxes;
        showOtherBoxCheckbox = binding.showOtherBox;
        vertSpace = binding.vertSpaceTitle;
        vertSpaceX = binding.vertSpaceXText;
        vertSpaceY = binding.vertSpaceYText;
        vertSpaceSize = binding.vertSpaceSizeText;
        squareSpace = binding.squareSpaceTitle;
        squareSpaceX = binding.squareSpaceXText;
        squareSpaceY = binding.squareSpaceYText;
        squareSpaceSize = binding.squareSpaceSizeText;
        wideSpace = binding.wideSpaceTitle;
        wideSpaceX = binding.wideSpaceXText;
        wideSpaceY = binding.wideSpaceYText;
        wideSpaceSize = binding.wideSpaceSizeText;

        // Set dynamic size of groupEditor based on screen size
        int screenWidth = getResources().getDisplayMetrics().widthPixels * 3; // So it remains clear, even at maximum zoom
        groupEditor.setLayoutParams(new FrameLayout.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT));

        groupEditor.setBoxStrokeWidth((int) (getResources().getDisplayMetrics().density * 6)); // 1dp stroke width

        inputId.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable editable) {
                try {
                    groupEditor.init(editable.toString());
                } catch (XmlPullParserException | IOException e) {
                    throw new RuntimeException(e);
                }
            }

            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }
        });

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                groupEditor.setActiveBox(tab.getPosition());
                updateSpaceTextBox();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {

            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {

            }
        });

        showOtherBoxCheckbox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            groupEditor.setShowOtherBox(isChecked);
        });

        groupEditor.post(this::updateSpaceTextBox);

        vertSpaceX.addTextChangedListener(new SpaceTextWatcher(groupEditor, tabLayout, TYPE_HIGH, VALUE_TYPE_X));
        vertSpaceY.addTextChangedListener(new SpaceTextWatcher(groupEditor, tabLayout, TYPE_HIGH, VALUE_TYPE_Y));
        vertSpaceSize.addTextChangedListener(new SpaceTextWatcher(groupEditor, tabLayout, TYPE_HIGH, VALUE_TYPE_SIZE));

        squareSpaceX.addTextChangedListener(new SpaceTextWatcher(groupEditor, tabLayout, TYPE_SQUARE, VALUE_TYPE_X));
        squareSpaceY.addTextChangedListener(new SpaceTextWatcher(groupEditor, tabLayout, TYPE_SQUARE, VALUE_TYPE_Y));
        squareSpaceSize.addTextChangedListener(new SpaceTextWatcher(groupEditor, tabLayout, TYPE_SQUARE, VALUE_TYPE_SIZE));

        wideSpaceX.addTextChangedListener(new SpaceTextWatcher(groupEditor, tabLayout, TYPE_WIDE, VALUE_TYPE_X));
        wideSpaceY.addTextChangedListener(new SpaceTextWatcher(groupEditor, tabLayout, TYPE_WIDE, VALUE_TYPE_Y));
        wideSpaceSize.addTextChangedListener(new SpaceTextWatcher(groupEditor, tabLayout, TYPE_WIDE, VALUE_TYPE_SIZE));

        vertSpace.setOnClickListener(v -> {
            if (groupEditor.getActiveSpace() == SPACE_HIGH) {
                groupEditor.setActiveSpace(-1);
            } else {
                groupEditor.setActiveSpace(SPACE_HIGH);
            }
        });
        squareSpace.setOnClickListener(v -> {
            if (groupEditor.getActiveSpace() == SPACE_SQUARE) {
                groupEditor.setActiveSpace(-1);
            } else {
                groupEditor.setActiveSpace(SPACE_SQUARE);
            }
        });
        wideSpace.setOnClickListener(v -> {
            if (groupEditor.getActiveSpace() == SPACE_WIDE) {
                groupEditor.setActiveSpace(-1);
            } else {
                groupEditor.setActiveSpace(SPACE_WIDE);
            }
        });

        // better layout for keyboard
        com.blueapps.thothexampleapp.KeyboardUtils.addKeyboardToggleListener(getActivity(), isVisible -> {
            if (inputId.isFocused()) {
                if (isVisible){
                    tabLayout.setVisibility(View.GONE);
                    binding.boxSettings.setVisibility(View.GONE);
                } else {
                    tabLayout.setVisibility(View.VISIBLE);
                    binding.boxSettings.setVisibility(View.VISIBLE);
                }
            } else {
                if (isVisible) {
                    inputId.setVisibility(View.GONE);
                    binding.titleId.setVisibility(View.GONE);
                    binding.textId.setVisibility(View.GONE);
                    showOtherBoxCheckbox.setVisibility(View.GONE);
                    binding.viewGuideline.setGuidelinePercent(0.3f);

                    // TODO: Measure height of keyboard
                    binding.keyboardGuideline.setGuidelineEnd(900);
                } else {
                    inputId.setVisibility(View.VISIBLE);
                    binding.titleId.setVisibility(View.VISIBLE);
                    binding.textId.setVisibility(View.VISIBLE);
                    showOtherBoxCheckbox.setVisibility(View.VISIBLE);
                    binding.viewGuideline.setGuidelinePercent(0.5f);
                    binding.keyboardGuideline.setGuidelineEnd(0);
                }
            }
        });

        groupEditor.addGroupListener(this);

        return rootView;

    }

    public void setTextDrawable(int drawableId, TextView textView){
        Drawable drawable = ContextCompat.getDrawable(getContext(), drawableId);
        drawable.setBounds(0, 0, drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight());
        textView.setCompoundDrawables(drawable, null, null, null);
    }

    public void updateSpaceTextBox(){
        Box box;
        if (tabLayout.getSelectedTabPosition() == 0) {
            box = groupEditor.getGroup().getFirstBox();
        } else {
            box = groupEditor.getGroup().getSecondBox();
        }
        vertSpaceX.setText(String.valueOf(box.getHighSpace().getRect().left));
        vertSpaceY.setText(String.valueOf(box.getHighSpace().getRect().top));
        vertSpaceSize.setText(String.valueOf(box.getHighSpace().getRect().width()));

        squareSpaceX.setText(String.valueOf(box.getSquareSpace().getRect().left));
        squareSpaceY.setText(String.valueOf(box.getSquareSpace().getRect().top));
        squareSpaceSize.setText(String.valueOf(box.getSquareSpace().getRect().width()));

        wideSpaceX.setText(String.valueOf(box.getWideSpace().getRect().left));
        wideSpaceY.setText(String.valueOf(box.getWideSpace().getRect().top));
        wideSpaceSize.setText(String.valueOf(box.getWideSpace().getRect().height()));
    }

    @Override
    public void onGroupChanged(Group group) {
        idText.setText(group.getSignId());
    }

    @Override
    public void onActiveSpaceChanged(int activeSpace) {
        if (activeSpace == GroupEditor.SPACE_WIDE) {
            setTextDrawable(R.drawable.crop_16_9_filled, wideSpace);
            setTextDrawable(R.drawable.crop_square, squareSpace);
            setTextDrawable(R.drawable.crop_9_16, vertSpace);
        } else if (activeSpace == GroupEditor.SPACE_SQUARE) {
            setTextDrawable(R.drawable.crop_16_9, wideSpace);
            setTextDrawable(R.drawable.crop_square_filled, squareSpace);
            setTextDrawable(R.drawable.crop_9_16, vertSpace);
        } else if (activeSpace == GroupEditor.SPACE_HIGH) {
            setTextDrawable(R.drawable.crop_16_9, wideSpace);
            setTextDrawable(R.drawable.crop_square, squareSpace);
            setTextDrawable(R.drawable.crop_9_16_filled, vertSpace);
        } else {
            setTextDrawable(R.drawable.crop_16_9, wideSpace);
            setTextDrawable(R.drawable.crop_square, squareSpace);
            setTextDrawable(R.drawable.crop_9_16, vertSpace);
        }
    }
}
