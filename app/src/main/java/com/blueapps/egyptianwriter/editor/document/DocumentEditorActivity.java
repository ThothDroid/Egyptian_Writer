package com.blueapps.egyptianwriter.editor.document;

import static com.blueapps.egyptianwriter.editor.document.EditorViewModel.MODE_READ;
import static com.blueapps.egyptianwriter.editor.document.EditorViewModel.MODE_WRITE;
import static com.google.android.material.bottomsheet.BottomSheetBehavior.STATE_COLLAPSED;

import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Handler;
import android.text.SpannableStringBuilder;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.graphics.Insets;
import androidx.core.util.TypedValueCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.FragmentContainerView;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;

import com.blueapps.egyptianwriter.CheckableImageButton;
import com.blueapps.egyptianwriter.R;
import com.blueapps.egyptianwriter.dashboard.documents.DocumentFragment;
import com.blueapps.egyptianwriter.databinding.ActivityDocumentEditorBinding;
import com.blueapps.egyptianwriter.editor.document.edit.EditFragment;
import com.blueapps.egyptianwriter.editor.document.notes.NotesFragment;
import com.blueapps.egyptianwriter.editor.document.notes.NotesManager;
import com.blueapps.egyptianwriter.editor.document.notes.ViewNotesFragment;
import com.blueapps.egyptianwriter.editor.document.properties.PropertiesFragment;
import com.blueapps.egyptianwriter.editor.document.properties.PropertiesManager;
import com.blueapps.glpyhconverter.GlyphConverter;
import com.blueapps.glpyhconverter.toglyphx.exceptions.MdCParseException;
import com.blueapps.thoth.ThothListener;
import com.blueapps.thoth.ThothView;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.otaliastudios.zoom.ZoomLayout;

import net.cachapa.expandablelayout.ExpandableLayout;

import org.w3c.dom.Document;

public class DocumentEditorActivity extends AppCompatActivity implements ImageButtonListener, ThothListener {

    private ActivityDocumentEditorBinding binding;
    private static final String TAG = "DocumentEditorActivity";

    private EditorViewModel viewModel;
    private PropertiesManager propertiesManager;

    private DisplayMetrics displayMetrics;

    private FragmentManager fragmentManager;

    private String filename = "";
    private String name;
    private boolean showNotes = false;
    private BottomSheetBehavior<FrameLayout> bottomSheetBehavior;

    // Views
    private View root;
    private TextView documentTitle;
    private ImageButton buttonBack;
    private ImageButton buttonMode;
    private ConstraintLayout warningContainer;
    private ThothView thothView;
    private ExpandableLayout expandableLayout;
    private ConstraintLayout background;
    private FragmentContainerView containerView;
    private CheckableImageButton buttonWrite;
    private CheckableImageButton buttonSettings;
    private CheckableImageButton buttonNotes;
    private ZoomLayout zoomLayout;
    private FrameLayout notesLayout;
    private ConstraintLayout notesBackground;
    private TextView noteTitle;
    private FragmentContainerView notesContent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Create non fullscreen layout
        binding = ActivityDocumentEditorBinding.inflate(getLayoutInflater());
        EdgeToEdge.enable(this);
        setContentView(binding.getRoot());
        // Optimize for software keyboard on android 15+
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime());
            Insets navInsets = insets.getInsets(WindowInsetsCompat.Type.navigationBars());

            int topInset = Math.max(navInsets.top, systemBars.top);
            int bottomInset = Math.max(imeInsets.bottom, navInsets.bottom);

            root.setPadding(navInsets.left, topInset, navInsets.right, bottomInset);

            return insets;
        });

        // get Extras
        Intent intent = getIntent();
        name = intent.getStringExtra(DocumentFragment.KEY_NAME);
        filename = intent.getStringExtra(DocumentFragment.KEY_FILE_NAME);

        // get ViewModel
        viewModel = new ViewModelProvider(this).get(EditorViewModel.class);
        propertiesManager = new ViewModelProvider(this).get(PropertiesManager.class);

        // Set names for Views
        root = binding.getRoot();
        documentTitle = binding.documentTitle;
        buttonBack = binding.buttonBack;
        buttonMode = binding.buttonMode;
        warningContainer = binding.warningContainer;
        thothView = binding.glyphXView;
        expandableLayout = binding.editorExpandLayout;
        background = binding.editorContainer;
        containerView = binding.editFragmentContainer;
        buttonWrite = binding.buttonWrite;
        buttonSettings = binding.buttonSettings;
        buttonNotes = binding.buttonNotes;
        zoomLayout = binding.zoom;
        notesContent = binding.notesContent;
        noteTitle = binding.viewNotesTitle;
        notesLayout = binding.notesContainer;
        notesBackground = binding.backgroundContainer;
        displayMetrics = getResources().getDisplayMetrics();

        documentTitle.setText(name);
        buttonBack.setOnClickListener(view -> {
            finish();
        });
        buttonMode.setOnClickListener(view -> {
            if (viewModel.isNoIssue()) {
                if (viewModel.getMode()) {
                    viewModel.setMode(MODE_WRITE);
                    hideBottomSheet(true);
                    moveZoomLayout(false);
                    buttonMode.setImageDrawable(AppCompatResources.getDrawable(this, R.drawable.edit_note));
                    expandableLayout.expand(true);
                } else {
                    viewModel.setMode(MODE_READ);
                    enableBottomSheet();
                    moveZoomLayout(true);
                    buttonMode.setImageDrawable(AppCompatResources.getDrawable(this, R.drawable.opened_book));
                    expandableLayout.collapse(true);
                }
            }
        });

        if (viewModel.getMode()) {
            expandableLayout.collapse(false);
        } else {
            hideBottomSheet(true);
            moveZoomLayout(false);
            expandableLayout.expand(false);
        }

        viewModel.setFileMaster(new FileMaster(this, root, filename));
        viewModel.getFileMaster().clearFileListeners(); // On each OnCreate a new listener is added, which leads to a lot of junk
        viewModel.getFileMaster().addFileListener(new FileListener() {
            @Override
            public void onGlyphXChanged(Document GlyphX) {
                try {
                    thothView.setGlyphXText(GlyphX);
                } catch (Exception e){
                    e.printStackTrace();
                }
            }

            @Override
            public void onMdCChanged(String mdc) {
                Handler handler = new Handler(getMainLooper());
                handler.post(() -> {
                    if(warningContainer != null) warningContainer.setVisibility(View.INVISIBLE);
                });
            }

            @Override
            public void onMdCError() {
                Handler handler = new Handler(getMainLooper());
                handler.post(() -> {
                    if(warningContainer != null) warningContainer.setVisibility(View.VISIBLE);
                });
            }

            @Override
            public void onSettingsChanged(Document settings){

            }

            @Override
            public void onNotesChanged(Document notes) {
                // Hide bottom sheet when no notes
                SpannableStringBuilder noteString = viewModel.getFileMaster().getNotesManager().getFormattedContent();
                if (noteString.length() > 0) {
                    showNotes = true;
                    enableBottomSheet();
                } else {
                    hideBottomSheet(false);
                    showNotes = false;
                }
            }
        });
        // Check MdC validity
        String MdC = viewModel.getFileMaster().getMdc();
        try {
            GlyphConverter.convertToGlyphXDocument(MdC);
            warningContainer.setVisibility(View.INVISIBLE);
        } catch (MdCParseException e){
            warningContainer.setVisibility(View.VISIBLE);
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
        propertiesManager.extractData(this);

        try {
            thothView.setGlyphXText(viewModel.getFileMaster().getGlyphX());
        } catch (Exception e){
            e.printStackTrace();
            // TODO: Error handling
        }
        thothView.setAltText(viewModel.getFileMaster().getMdc());

        fragmentManager = getSupportFragmentManager();
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.replace(containerView.getId(), new EditFragment());
        transaction.commit();

        background.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
            int orientation = getResources().getConfiguration().orientation;
            if (orientation == Configuration.ORIENTATION_LANDSCAPE) {
                // In landscape
                expandableLayout.setOrientation(ExpandableLayout.HORIZONTAL);

                // Set up width of EditText
                int width = background.getWidth();

                ConstraintLayout.LayoutParams lp = (ConstraintLayout.LayoutParams) expandableLayout.getLayoutParams();
                lp.width = (int) (width * 0.5);
                expandableLayout.setLayoutParams(lp);
            } else {
                // In portrait
                expandableLayout.setOrientation(ExpandableLayout.VERTICAL);
                // Set up height of EditText
                int height = background.getHeight();

                ConstraintLayout.LayoutParams lp = (ConstraintLayout.LayoutParams) expandableLayout.getLayoutParams();
                lp.height = (int) (height * 0.5);
                expandableLayout.setLayoutParams(lp);
            }
        });

        // Bottom sheet
        bottomSheetBehavior = BottomSheetBehavior.from(notesLayout);
        bottomSheetBehavior.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
            @Override
            public void onStateChanged(@NonNull View view, int i) {
                if (i == STATE_COLLAPSED) {
                    noteTitle.setText(getString(R.string.notes_title_show_notes));
                } else {
                    noteTitle.setText(getString(R.string.notes_title));
                }

                if (getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE){
                    if (i == STATE_COLLAPSED) {
                        notesLayout.setPadding(notesLayout.getPaddingLeft(),
                                (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 50, getResources().getDisplayMetrics()),
                                notesLayout.getPaddingRight(), notesLayout.getPaddingBottom());
                        moveZoomLayout(false);
                    } else {
                        // Remove padding when in landscape mode and expanded
                        notesLayout.setPadding(notesLayout.getPaddingLeft(), 0, notesLayout.getPaddingRight(), notesLayout.getPaddingBottom());
                        // make space for Bottom Sheet
                        moveZoomLayout(true);
                    }
                }
            }

            @Override
            public void onSlide(@NonNull View view, float v) {}
        });

        bottomSheetBehavior.setGestureInsetBottomIgnored(true);
        bottomSheetBehavior.setFitToContents(false);
        bottomSheetBehavior.setState(STATE_COLLAPSED);

        // Orientation specific changes
        if (getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE) {
            // Skip half expanded
            bottomSheetBehavior.setHalfExpandedRatio(0.999999f);
            // Make sure it's on the right half of the screen
            background.post(() -> {
                CoordinatorLayout.LayoutParams lp = (CoordinatorLayout.LayoutParams) notesLayout.getLayoutParams();
                lp.setMarginStart(background.getWidth() / 2);
                notesLayout.setLayoutParams(lp);
            });
        } else {
            bottomSheetBehavior.setHalfExpandedRatio(0.5f);
        }

        // clicking behavior
        notesBackground.setOnClickListener(view -> {
            if (bottomSheetBehavior.getState() == STATE_COLLAPSED) {
                bottomSheetBehavior.setState(BottomSheetBehavior.STATE_HALF_EXPANDED);
            }
        });

        // Hide bottom sheet when no notes
        NotesManager notesManager = viewModel.getFileMaster().getNotesManager();
        if (notesManager != null) {
            SpannableStringBuilder notes = notesManager.getFormattedContent();
            if (notes.length() > 0 && viewModel.getMode() == MODE_READ) {
                showNotes = true;
            } else {
                hideBottomSheet(false);
                showNotes = false;
            }
        } else {
            notesLayout.setVisibility(View.GONE);
        }

        // Init notes
        FragmentTransaction transaction1 = fragmentManager.beginTransaction();
        ViewNotesFragment viewNotesFragment = new ViewNotesFragment();
        viewNotesFragment.setDocumentName(name);
        transaction1.replace(notesContent.getId(), viewNotesFragment);
        transaction1.commit();

        ImageButtonGroup imageButtonGroup = new ImageButtonGroup();
        imageButtonGroup.addImageButton(buttonWrite);
        imageButtonGroup.addImageButton(buttonSettings);
        imageButtonGroup.addImageButton(buttonNotes);
        imageButtonGroup.addImageButtonListener(this);

        // TODO update THOTH Library and remove line:
        thothView.setWritingDirection(propertiesManager.getWritingDirection().getValue());

        // Update ThothView
        propertiesManager.getTextSize().observe(this, integer -> {
            thothView.setTextSize((int) TypedValueCompat.spToPx(integer, getResources().getDisplayMetrics()));
            // TODO update THOTH Library and remove line:
            thothView.setWritingDirection(propertiesManager.getWritingDirection().getValue());
        });
        propertiesManager.getVerticalOrientation().observe(this, integer -> {
            thothView.setVerticalOrientation(integer);
            // TODO update THOTH Library and remove line:
            thothView.setWritingDirection(propertiesManager.getWritingDirection().getValue());
        });
        propertiesManager.getWritingLayout().observe(this, integer -> {
            thothView.setWritingLayout(integer);
            // TODO update THOTH Library and remove line:
            thothView.setWritingDirection(propertiesManager.getWritingDirection().getValue());
        });
        propertiesManager.getWritingDirection().observe(this, integer -> {
            thothView.setWritingDirection(integer);
        });

        // init ThothView
        thothView.setSignPadding(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 5, displayMetrics));
        thothView.setLayoutSignPadding(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 3, displayMetrics));
        thothView.setInterLinePadding(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 15, displayMetrics));
        thothView.setThothListener(this);

    }

    private void hideBottomSheet(boolean editLayoutOpen){
        if (editLayoutOpen){
            if (!(getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE)){
                notesLayout.setVisibility(View.GONE);
            }
        } else {
            notesLayout.setVisibility(View.GONE);
        }
    }

    private void enableBottomSheet(){
        if (showNotes){
            notesLayout.setVisibility(View.VISIBLE);
        }
    }

    private void moveZoomLayout(boolean expanded){
        if (getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE){
            if (expanded){
                if (!(bottomSheetBehavior.getState() == STATE_COLLAPSED) && showNotes){
                    CoordinatorLayout.LayoutParams lp = (CoordinatorLayout.LayoutParams) zoomLayout.getLayoutParams();
                    // make space for Bottom Sheet
                    lp.setMarginEnd(background.getWidth() / 2);
                    zoomLayout.setLayoutParams(lp);
                }
            } else {
                CoordinatorLayout.LayoutParams lp = (CoordinatorLayout.LayoutParams) zoomLayout.getLayoutParams();
                // make space for Bottom Sheet
                lp.setMarginEnd(0);
                zoomLayout.setLayoutParams(lp);
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        //thothView.cancelRender();
        binding = null;
    }

    @Override
    public void OnPositionChanges(int position) {
        FragmentTransaction transaction = fragmentManager.beginTransaction();

        switch (position){
            case 0:
                transaction.replace(containerView.getId(), new EditFragment());
                break;
            case 1:
                transaction.replace(containerView.getId(), new PropertiesFragment());
                break;
            case 2:
                NotesFragment notesFragment = new NotesFragment();
                notesFragment.setDocumentName(name);
                transaction.replace(containerView.getId(), notesFragment);
        }

        transaction.commit();
    }

    // ThothListener
    @Override
    public void OnRenderStart() {
        Log.d(TAG, "Render started!");
    }

    @Override
    public void OnRender(float v, int i, int i1) {
        Log.d(TAG, "Rendering: " + v + "% [" + i + "/" + i1 + "]");
    }

    @Override
    public void OnRenderCancel() {
        Log.d(TAG, "Render canceled!");
    }

    @Override
    public void OnRenderFinished() {
        Log.d(TAG, "Render finished!");
    }
}