package com.blueapps.egyptianwriter.editor.document;

import org.w3c.dom.Document;

public interface FileListener {

    void onGlyphXChanged(Document GlyphX);

    void onMdCChanged(String mdc);

    void onMdCError();

    void onSettingsChanged(Document settings);

    void onNotesChanged(Document notes);

}
