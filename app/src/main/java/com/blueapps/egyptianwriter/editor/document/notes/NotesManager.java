package com.blueapps.egyptianwriter.editor.document.notes;

import static com.blueapps.egyptianwriter.editor.document.FileMaster.TAG_NAME_NOTES;
import static com.blueapps.egyptianwriter.editor.document.FileMaster.TAG_NAME_NOTES_TEXT;
import static com.blueapps.egyptianwriter.editor.document.notes.NoteParser.getElementFromString;

import android.text.SpannableStringBuilder;

import com.blueapps.egyptianwriter.editor.document.FileListener;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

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

}
