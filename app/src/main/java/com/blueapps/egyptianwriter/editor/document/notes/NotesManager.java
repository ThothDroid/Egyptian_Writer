package com.blueapps.egyptianwriter.editor.document.notes;

import static com.blueapps.egyptianwriter.editor.document.FileMaster.ATTR_IMAGE_LINK_NAME;
import static com.blueapps.egyptianwriter.editor.document.FileMaster.ATTR_IMAGE_LINK_SOURCE;
import static com.blueapps.egyptianwriter.editor.document.FileMaster.TAG_NAME_NOTES;
import static com.blueapps.egyptianwriter.editor.document.FileMaster.TAG_NAME_NOTES_IMAGE_LINK;
import static com.blueapps.egyptianwriter.editor.document.FileMaster.TAG_NAME_NOTES_TEXT;
import static com.blueapps.egyptianwriter.editor.document.notes.NoteParser.getElementFromString;

import android.text.SpannableStringBuilder;

import com.blueapps.egyptianwriter.editor.document.notes.images.ImageData;
import com.blueapps.egyptianwriter.editor.document.notes.images.ImageLink;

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
    private ArrayList<NotesListener> listeners = new ArrayList<>();


    // Content
    private String content;
    private Element contentElement;
    private ArrayList<ImageData> imageLinks = new ArrayList<>();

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
        int counter = 0;
        for (int i = 0; i < imageLinkNodes.getLength(); i++) {
            Node imageNode = imageLinkNodes.item(i);
            if (imageNode instanceof Element) {
                Element imageElement = (Element) imageNode;
                String source = imageElement.getAttribute(ATTR_IMAGE_LINK_SOURCE);
                String name = imageElement.getAttribute(ATTR_IMAGE_LINK_NAME);
                imageLinks.add(new ImageLink(source, name, counter));
            }
            counter++;
        }

    }

    public void updateDocument(){
        try {
            DocumentBuilderFactory docFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder docBuilder = docFactory.newDocumentBuilder();

            notes = docBuilder.newDocument();
            Element rootElement = notes.createElement(TAG_NAME_NOTES);

            // Text
            rootElement.appendChild(notes.adoptNode(contentElement));

            // image links
            for (ImageData imageData: imageLinks) {
                if (imageData instanceof ImageLink) {
                    ImageLink link = (ImageLink) imageData;
                    Element imageElement = notes.createElement(TAG_NAME_NOTES_IMAGE_LINK);
                    imageElement.setAttribute(ATTR_IMAGE_LINK_SOURCE, link.getSource());
                    imageElement.setAttribute(ATTR_IMAGE_LINK_NAME, link.getName());
                    rootElement.appendChild(imageElement);
                }
            }

            notes.appendChild(rootElement);

            for (NotesListener listener: listeners){
                listener.onNotesChanged();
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

    public ArrayList<ImageData> getImageLinks() {
        return imageLinks;
    }

    public void addNoteListener(NotesListener noteListener){
        this.listeners.add(noteListener);
    }
}
