package com.blueapps.egyptianwriter.editor.document.notes.images;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.io.File;

public class ImageLink extends ImageData {

    private String source;
    private String myName;
    private int id;

    public ImageLink(String source, String myName, int id){
        this.source = source;
        this.myName = myName;
        this.id = id;
    }

    public int getId(){
        return id;
    }

    public String getName(){
        return myName;
    }

    public String getSource(){
        return source;
    }

    public Bitmap getImage(Context context, String documentName){
        File folder = new File(context.getFilesDir() + "/Images/" + documentName);
        File image = new File(folder, source);

        if (image.exists()){
            return BitmapFactory.decodeFile(image.getAbsolutePath());
        }
        return null;
    }
}
