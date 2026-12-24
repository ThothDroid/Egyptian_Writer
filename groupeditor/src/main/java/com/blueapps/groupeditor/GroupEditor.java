package com.blueapps.groupeditor;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.blueapps.signprovider.SignProvider;

import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;
import java.util.ArrayList;

public class GroupEditor extends View {

    private static final String TAG = "GroupEditor";

    private SignProvider signProvider;

    // Paints
    private Paint fillPaintAlpha;
    private Paint fillPaint;
    private Paint borderPaint;

    private final ArrayList<GroupListener> listeners = new ArrayList<>();

    // Values
    private Group group;
    private int activeBox = 0;
    private int activeSpace = -1;
    private int boxStrokeWidth = 1;
    private boolean showOtherBox = true;

    // Constants
    public static final int SPACE_WIDE = 0;
    public static final int SPACE_SQUARE = 1;
    public static final int SPACE_HIGH = 2;

    public GroupEditor(Context context) {
        super(context);
        constructor();
    }

    public GroupEditor(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        constructor();
    }

    public GroupEditor(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        constructor();
    }

    public GroupEditor(Context context, @Nullable AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        constructor();
    }

    private void constructor(){
        signProvider = new SignProvider(getContext());
        fillPaintAlpha = new Paint();
        fillPaintAlpha.setStrokeCap(Paint.Cap.ROUND);
        fillPaintAlpha.setStyle(Paint.Style.FILL);
        fillPaint = new Paint();
        fillPaint.setStrokeCap(Paint.Cap.ROUND);
        fillPaint.setStyle(Paint.Style.FILL);
        borderPaint = new Paint();
        borderPaint.setStrokeCap(Paint.Cap.ROUND);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(boxStrokeWidth);
    }

    public void init(String signId) throws XmlPullParserException, IOException {
        signId = signProvider.getGardinerFromPhonetic(signId);
        // get Sign
        Drawable drawable = signProvider.getSign(signId);
        Rect bound = moveSign(drawable, getHeight()).getBounds();

        this.group = new Group(new RectF(bound), signId);
        groupChanged();
        this.invalidate();
    }

    public void init(Group group){
        this.group = group;
        groupChanged();
        this.invalidate();
    }

    public Group getGroup(){
        return group;
    }

    public void addGroupListener(GroupListener listener){
        listeners.add(listener);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {

        int widthMode = MeasureSpec.getMode(widthMeasureSpec);
        int widthSize = MeasureSpec.getSize(widthMeasureSpec);
        int heightMode = MeasureSpec.getMode(heightMeasureSpec);
        int heightSize = MeasureSpec.getSize(heightMeasureSpec);

        int width;
        int height;

        //Measure Width
        if (widthMode == MeasureSpec.EXACTLY) {
            //Must be this size
            width = widthSize;
        } else if (widthMode == MeasureSpec.AT_MOST) {
            //Can't be bigger than...
            width = widthSize;
        } else {
            //Be whatever you want
            width = 100;
        }

        int desiredHeight = width / 2;

        //Measure Height
        if (heightMode == MeasureSpec.EXACTLY) {
            //Must be this size
            height = heightSize;
        } else if (heightMode == MeasureSpec.AT_MOST) {
            //Can't be bigger than...
            height = Math.min(desiredHeight, heightSize);
        } else {
            //Be whatever you want
            height = desiredHeight;
        }

        //MUST CALL THIS
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        try {

            if (group == null){
                init("#");
            }

            // get Sign
            Drawable sign = signProvider.getSign(group.getSignId());
            RectF bound = group.getSignBound();
            sign.setBounds((int) bound.left, (int) bound.top, (int) bound.right, (int) bound.bottom);

            // Draw background
            fillPaintAlpha.setColor(getResources().getColor(R.color.l_group_view_background, getContext().getTheme()));
            canvas.drawRect(0, 0, getWidth(), getHeight(), fillPaintAlpha);

            fillPaintAlpha.setColor(getResources().getColor(R.color.l_group_view_background_more, getContext().getTheme()));
            canvas.drawRect(0, 0, bound.left, getHeight(), fillPaintAlpha);
            canvas.drawRect(bound.right, 0, getWidth(), getHeight(), fillPaintAlpha);

            sign.draw(canvas);

            // draw boxes
            if (!showOtherBox){
                if (activeBox == 0){
                    drawBox(canvas, group.getFirstBox(), true);
                } else {
                    drawBox(canvas, group.getSecondBox(), false);
                }
            } else {
                if (activeBox == 0) {
                    drawBox(canvas, group.getSecondBox(), false);
                    drawBox(canvas, group.getFirstBox(), true);
                } else {
                    drawBox(canvas, group.getFirstBox(), true);
                    drawBox(canvas, group.getSecondBox(), false);
                }
            }

        } catch (IOException | XmlPullParserException e) {
            throw new RuntimeException(e);
        }
    }

    private Drawable moveSign(Drawable drawable, int rootHeight) {
        // create drawable
        Rect bound = new Rect(0, 0, (int) getDrawableWidth(drawable), (int) getDrawableHeight(drawable));

        // scale sign
        float ratio = (float) bound.width() / (float) bound.height();
        int originalHeight = bound.bottom;
        int originalWidth = bound.right;
        if (originalHeight >= 1000){
            bound.bottom = rootHeight;
        } else {
            bound.bottom = (int) (rootHeight * ((float) originalHeight / 1000));
        }
        bound.right = (int) (ratio * bound.bottom);
        if (originalWidth >= 1000){
            bound.right = rootHeight;
            bound.bottom = (int) ((float) bound.right / ratio);
        }

        // center sign vertically
        int height = bound.height();
        int ty = (getHeight() / 2) - (height / 2);
        bound.top = bound.top + ty;
        bound.bottom = bound.bottom + ty;

        // center sign horizontally
        int width = bound.width();
        int tx = (getWidth() / 2) - (width / 2);
        bound.left = bound.left + tx;
        bound.right = bound.right + tx;

        drawable.setBounds(bound);
        return drawable;
    }

    private void drawBox(Canvas canvas, Box box, boolean firstBox){

        if (firstBox && activeBox == 0){
            borderPaint.setColor(getResources().getColor(R.color.l_group_view_first_box_border, getContext().getTheme()));
            fillPaintAlpha.setColor(getResources().getColor(R.color.l_group_view_first_box_fill_alpha, getContext().getTheme()));
            fillPaint.setColor(getResources().getColor(R.color.l_group_view_first_box_fill, getContext().getTheme()));
        } else if (!firstBox && activeBox == 1){
            borderPaint.setColor(getResources().getColor(R.color.l_group_view_second_box_border, getContext().getTheme()));
            fillPaintAlpha.setColor(getResources().getColor(R.color.l_group_view_second_box_fill_alpha, getContext().getTheme()));
            fillPaint.setColor(getResources().getColor(R.color.l_group_view_second_box_fill, getContext().getTheme()));
        } else {
            borderPaint.setColor(getResources().getColor(R.color.l_group_view_box_border, getContext().getTheme()));
            fillPaintAlpha.setColor(getResources().getColor(R.color.l_group_view_box_fill, getContext().getTheme()));
        }

        // move active space to the top
        if (activeSpace == SPACE_HIGH) {
            drawSpace(canvas, box.getHighSpace(), SPACE_HIGH, firstBox);
            drawSpace(canvas, box.getSquareSpace(), SPACE_SQUARE, firstBox);
            drawSpace(canvas, box.getWideSpace(), SPACE_WIDE, firstBox);
        } else if (activeSpace == SPACE_SQUARE) {
            drawSpace(canvas, box.getSquareSpace(), SPACE_SQUARE, firstBox);
            drawSpace(canvas, box.getWideSpace(), SPACE_WIDE, firstBox);
            drawSpace(canvas, box.getHighSpace(), SPACE_HIGH, firstBox);
        } else {
            drawSpace(canvas, box.getWideSpace(), SPACE_WIDE, firstBox);
            drawSpace(canvas, box.getSquareSpace(), SPACE_SQUARE, firstBox);
            drawSpace(canvas, box.getHighSpace(), SPACE_HIGH, firstBox);
        }
    }

    private void drawSpace(Canvas canvas, Space space, int spaceName, boolean firstBox){
        RectF rect = space.getViewRectF((float) getHeight());

        canvas.drawRect(rect, fillPaintAlpha);
        canvas.drawRect(rect, borderPaint);

        boolean active = (firstBox && (activeBox == 0)) || (!firstBox && activeBox == 1);

        if (activeSpace == spaceName && active) {
            canvas.drawCircle(rect.left, rect.top, 50, fillPaint);
            canvas.drawCircle(rect.left, rect.top, 50, borderPaint);

            canvas.drawCircle(rect.right, rect.top, 50, fillPaint);
            canvas.drawCircle(rect.right, rect.top, 50, borderPaint);

            canvas.drawCircle(rect.left, rect.bottom, 50, fillPaint);
            canvas.drawCircle(rect.left, rect.bottom, 50, borderPaint);

            canvas.drawCircle(rect.right, rect.bottom, 50, fillPaint);
            canvas.drawCircle(rect.right, rect.bottom, 50, borderPaint);
        }
    }

    private void groupChanged(){
        for (GroupListener listener: listeners){
            listener.onGroupChanged(group);
        }
    }

    private float getDrawableWidth(Drawable drawable){
        float width = drawable.getIntrinsicWidth();
        float density = getContext().getResources().getDisplayMetrics().density;

        width = width / density;

        Log.i(TAG, "Density: " + density);

        return width;
    }

    private float getDrawableHeight(Drawable drawable){
        float height = drawable.getIntrinsicHeight();
        float density = getContext().getResources().getDisplayMetrics().density;

        height = height / density;

        Log.i(TAG, "Density: " + density);

        return height;
    }

    // Getter and Setters


    public int getBoxStrokeWidth() {
        return boxStrokeWidth;
    }

    public void setBoxStrokeWidth(int boxStrokeWidth) {
        this.boxStrokeWidth = boxStrokeWidth;
        borderPaint.setStrokeWidth(boxStrokeWidth);
        invalidate();
    }

    public int getActiveBox() {
        return activeBox;
    }

    public void setActiveBox(int activeBox) {
        this.activeBox = activeBox;
        invalidate();
    }

    public int getActiveSpace() {
        return activeSpace;
    }

    public void setActiveSpace(int activeSpace) {
        this.activeSpace = activeSpace;
        for (GroupListener listener : listeners) {
            listener.onActiveSpaceChanged(activeSpace);
        }
        invalidate();
    }

    public boolean isShowOtherBox() {
        return showOtherBox;
    }

    public void setShowOtherBox(boolean showOtherBox) {
        this.showOtherBox = showOtherBox;
        invalidate();
    }
}
