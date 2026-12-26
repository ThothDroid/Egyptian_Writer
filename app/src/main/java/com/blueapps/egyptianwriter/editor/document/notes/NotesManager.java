package com.blueapps.egyptianwriter.editor.document.notes;

import static com.blueapps.egyptianwriter.editor.document.FileMaster.ATTR_IMAGE_LINK_NAME;
import static com.blueapps.egyptianwriter.editor.document.FileMaster.ATTR_IMAGE_LINK_SOURCE;
import static com.blueapps.egyptianwriter.editor.document.FileMaster.TAG_NAME_NOTES;
import static com.blueapps.egyptianwriter.editor.document.FileMaster.TAG_NAME_NOTES_IMAGE_LINK;
import static com.blueapps.egyptianwriter.editor.document.FileMaster.TAG_NAME_NOTES_TEXT;
import static com.blueapps.egyptianwriter.editor.document.notes.NoteParser.getElementFromString;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.text.SpannableStringBuilder;

import com.blueapps.egyptianwriter.editor.document.FileListener;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

public class NotesManager {

    private Document notes;
    private ArrayList<FileListener> listeners = new ArrayList<>();


    // Content
    private String content;
    private Element contentElement;
    private ArrayList<ImageLink> imageLinks = new ArrayList<>();

    public NotesManager(Document notes) {
        this.notes = notes;
    }

    public void extractData(){
        Element notesElement = notes.getDocumentElement();

        // extract text
        NodeList textNodes = notesElement.getElementsByTagName(TAG_NAME_NOTES_TEXT);
        if (textNodes.getLength() > 0){
            Node textNode = textNodes.item(0);

            if (textNode instanceof Element) {
                contentElement = (Element) textNode;
                content =  NoteParser.getUnformattedString(contentElement);
            }
        }

        // extract image links
        NodeList imageLinkNodes = notesElement.getElementsByTagName(TAG_NAME_NOTES_IMAGE_LINK);
        for (int i = 0; i < imageLinkNodes.getLength(); i++) {
            Node imageNode = imageLinkNodes.item(i);
            if (imageNode instanceof Element) {
                Element imageElement = (Element) imageNode;
                String source = imageElement.getAttribute(ATTR_IMAGE_LINK_SOURCE);
                String name = imageElement.getAttribute(ATTR_IMAGE_LINK_NAME);
                imageLinks.add(new ImageLink(source, name));
            }
        }

    }

    public void updateDocument(){
        try {
            DocumentBuilderFactory docFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder docBuilder = docFactory.newDocumentBuilder();

            notes = docBuilder.newDocument();
            Element rootElement = notes.createElement(TAG_NAME_NOTES);

            // Text
            rootElement.appendChild(contentElement);

            notes.appendChild(rootElement);

            for (FileListener listener: listeners){
                listener.onNotesChanged(this.notes);
            }
        } catch (ParserConfigurationException e) {
            e.printStackTrace();
        }
    }

    public Document getNotes(){
        return notes;
    }

    public String getContent(){
        return content;
    }

    public SpannableStringBuilder getFormattedContent(){
        return NoteParser.getFormattedString(contentElement);
    }

    public void setContent(String content) {
        this.content = content;

        contentElement = notes.createElement(TAG_NAME_NOTES_TEXT);
        getElementFromString(contentElement, content);

        updateDocument();
    }

    public void setFileListeners(ArrayList<FileListener> fileListeners){
        this.listeners = fileListeners;
    }


    public class ImageLink {

        public String source;
        public String myName;

        public ImageLink(String source, String myName){
            this.source = source;
            this.myName = myName;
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
}
