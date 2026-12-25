package com.blueapps.egyptianwriter.editor.document;

import static com.blueapps.egyptianwriter.editor.document.notes.NoteParser.getElementFromString;

import android.app.Activity;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.view.View;

import com.blueapps.egyptianwriter.R;
import com.blueapps.egyptianwriter.editor.document.notes.NoteParser;
import com.blueapps.egyptianwriter.issuecenter.Issue;
import com.blueapps.glpyhconverter.GlyphConverter;
import com.blueapps.glpyhconverter.toglyphx.exceptions.MdCParseException;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.w3c.dom.Text;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Objects;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

public class FileMaster {

    private final File file;
    private final File path;
    private Activity context;
    private View anchor;

    private final ArrayList<FileListener> listeners = new ArrayList<>();
    // Content
    private Document glyphX;
    private String content;
    private Document rootDocument;
    private Document settings;
    private Document notes;

    private String mdc = "";

    // Constants
    public static final String DOCUMENT_VERSION_CODE = "1.1";
    // XML
    public static final String ROOT_TAG_GLYPHX = "ancientText";
    public static final String ATTR_VERSION = "version";
    public static final String ROOT_TAG_DOCUMENT = "ancientDocument";
    public static final String TAG_NAME_GLYPHX = "ancientText";
    public static final String TAG_NAME_MDC = "mdc";
    public static final String TAG_NAME_SETTINGS = "settings";
    public static final String TAG_NAME_NOTES = "notes";
    public static final String TAG_NAME_NOTES_TEXT = "text";
    public static final String TAG_NAME_ITEM = "item";
    public static final String ATTR_TYPE = "type";


    public FileMaster(Activity context, View anchor, File file){
        constructor(context, anchor);
        this.path = new File(context.getFilesDir() + "/Documents");
        this.file = file;
    }

    public FileMaster(Activity context, View anchor, String filename){
        constructor(context, anchor);
        this.path = new File(context.getFilesDir() + "/Documents");
        this.file = new File(path, filename);
    }

    private void constructor(Activity context, View anchor){
        this.context = context;
        this.anchor = anchor;
    }

    // The printStackTraceCalls are only in addition to the error handling
    @SuppressWarnings("CallToPrintStackTrace")
    public void extractData(){
        StringBuilder stackTrace = new StringBuilder();

        try {
            stackTrace.append("Trying to create a FileInputStream\n");
            FileInputStream inputStream = new FileInputStream(file/*"testtesttesttesttest"*/);
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
            StringBuilder stringBuilder = new StringBuilder();
            String line;
            stackTrace.append("Trying to extract data from FileInputStream\n");
            while ((line = reader.readLine()) != null) {
                stringBuilder.append(line).append('\n');
            }
            reader.close();
            content = stringBuilder.toString();

            if(content.isEmpty()){
                stackTrace.append("File Content is empty.\n");
                DocumentBuilderFactory docFactory = DocumentBuilderFactory.newInstance();
                stackTrace.append("Trying to create a DocumentBuilder to setup example document\n");
                DocumentBuilder docBuilder = docFactory.newDocumentBuilder();

                //root elements
                glyphX = docBuilder.newDocument();

                Element rootElement = glyphX.createElement(ROOT_TAG_GLYPHX);
                glyphX.appendChild(rootElement);
            } else {
                stackTrace.append("Trying to create a DocumentBuilder to parse document\n");
                stackTrace.append("Trying to parse data from DocumentBuilder\n");
                rootDocument = loadXMLFromString(content);

                if (rootDocument.hasChildNodes()){
                    Element rootElement = rootDocument.getDocumentElement();
                    if (Objects.equals(rootElement.getTagName(), ROOT_TAG_GLYPHX)){
                        glyphX = rootDocument;
                        this.mdc = GlyphConverter.convertToMdC(glyphX);
                    } else if (Objects.equals(rootElement.getTagName(), ROOT_TAG_DOCUMENT)) {
                        NodeList glyphxNodes = rootDocument.getElementsByTagName(TAG_NAME_GLYPHX);
                        if (glyphxNodes.getLength() > 0) {
                            Node glyphxNode = glyphxNodes.item(0);

                            DocumentBuilderFactory docFactory = DocumentBuilderFactory.newInstance();
                            DocumentBuilder docBuilder = docFactory.newDocumentBuilder();
                            glyphX = docBuilder.newDocument();
                            glyphX.appendChild(glyphX.adoptNode(glyphxNode));

                        } else {
                            //throw new Exception();// TODO
                        }

                        NodeList mdcNodes = rootDocument.getElementsByTagName(TAG_NAME_MDC);
                        if (mdcNodes.getLength() > 0){
                            Node mdcNode = mdcNodes.item(0);
                            NodeList childNodes = mdcNode.getChildNodes();

                            for (int i=0; i < childNodes.getLength(); i++){
                                Node node = childNodes.item(i);

                                if (node instanceof Text){
                                    Text text = (Text) node;
                                    this.mdc = text.getWholeText();
                                    this.mdc = this.mdc.trim();
                                    break;
                                }
                            }
                        }

                        NodeList settingsNodes = rootDocument.getElementsByTagName(TAG_NAME_SETTINGS);
                        if (settingsNodes.getLength() > 0){
                            Node settingsNode = settingsNodes.item(0);

                            DocumentBuilderFactory docFactory = DocumentBuilderFactory.newInstance();
                            DocumentBuilder docBuilder = docFactory.newDocumentBuilder();
                            settings = docBuilder.newDocument();
                            settings.appendChild(settings.adoptNode(settingsNode));
                        }

                        NodeList noteNodes = rootDocument.getElementsByTagName(TAG_NAME_NOTES);
                        if (noteNodes.getLength() > 0){
                            Node noteNode = noteNodes.item(0);

                            DocumentBuilderFactory docFactory = DocumentBuilderFactory.newInstance();
                            DocumentBuilder docBuilder = docFactory.newDocumentBuilder();
                            notes = docBuilder.newDocument();
                            notes.appendChild(notes.adoptNode(noteNode));
                        }
                    }
                }
            }

        } catch (FileNotFoundException e){
            e.printStackTrace();
            new Issue(context, context.getString(R.string.error_unexpected_title),
                    context.getString(R.string.error_unexpected_text),
                    stackTrace + "FileNotFoundException on java.io.FileInputStream:\n"
                            + Issue.getStackTrace(e.getStackTrace())).schedule(anchor);
        } catch (IOException e){
            e.printStackTrace();
            new Issue(context, context.getString(R.string.error_unexpected_title),
                    context.getString(R.string.error_unexpected_text),
                    stackTrace + "IOException on java.io.FileInputStream:\n"
                            + Issue.getStackTrace(e.getStackTrace())).schedule(anchor);
        } catch (ParserConfigurationException e){
            e.printStackTrace();
            new Issue(context, context.getString(R.string.error_unexpected_title),
                    context.getString(R.string.error_unexpected_text),
                    stackTrace + "ParserConfigurationException on javax.xml.parsers.DocumentBuilder:\n"
                            + Issue.getStackTrace(e.getStackTrace())).schedule(anchor);
        } catch (SAXException e){
            e.printStackTrace();
            new Issue(context, context.getString(R.string.error_broken_document_title),
                    context.getString(R.string.error_broken_document_text),
                    "SAXException on javax.xml.parsers.DocumentBuilder:\n"
                            + Issue.getStackTrace(e.getStackTrace())).schedule(anchor);
        }

    }

    public static Document loadXMLFromString(String xml) throws ParserConfigurationException, IOException, SAXException {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        InputSource is = new InputSource(new StringReader(xml));
        return builder.parse(is);
    }
    public static String DocumentToString(Document doc) {
        try {
            StringWriter sw = new StringWriter();
            TransformerFactory tf = TransformerFactory.newInstance();
            Transformer transformer = tf.newTransformer();
            transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "no");
            transformer.setOutputProperty(OutputKeys.METHOD, "xml");
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");

            transformer.transform(new DOMSource(doc), new StreamResult(sw));
            return sw.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    public Document getGlyphX() {
        return glyphX;
    }

    public String getContent() {
        return content;
    }

    public Document getSettings() {
        return settings;
    }

    public void setSettings(Document settings) {
        this.settings = settings;

        // Inform listeners
        for (FileListener listener: listeners){
            listener.onSettingsChanged(this.settings);
        }

        // Apply changes to file
        applyContentToDocument();
        new Thread(new FileChanger(file, rootDocument)).start();
    }

    public Document getNotes() {
        return notes;
    }

    public String getNotesText() {
        if (notes == null) {
            return "";
        }
        Element notesElement = notes.getDocumentElement();

        NodeList noteNodes = notesElement.getElementsByTagName(TAG_NAME_NOTES_TEXT);
        if (noteNodes.getLength() > 0){
            Node noteNode = noteNodes.item(0);

            if (noteNode instanceof Element) {
                return NoteParser.getUnformattedString((Element) noteNode);
            }
        }

        return "";
    }

    public SpannableStringBuilder getFormattingNotesText() {
        if (notes == null) {
            return new SpannableStringBuilder("");
        }
        Element notesElement = notes.getDocumentElement();

        NodeList noteNodes = notesElement.getElementsByTagName(TAG_NAME_NOTES_TEXT);
        if (noteNodes.getLength() > 0){
            Node noteNode = noteNodes.item(0);

            if (noteNode instanceof Element) {
                return NoteParser.getFormattedString((Element) noteNode);
            }
        }

        return new SpannableStringBuilder("");
    }

    public void setNotes(Document notes) {
        this.notes = notes;

        // Inform listeners
        for (FileListener listener: listeners){
            listener.onNotesChanged(this.notes);
        }

        // Apply changes to file
        applyContentToDocument();
        new Thread(new FileChanger(file, rootDocument)).start();
    }

    public void setNotesText(String notes) throws ParserConfigurationException {
        DocumentBuilderFactory docFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder docBuilder = docFactory.newDocumentBuilder();

        Document document = docBuilder.newDocument();
        Element rootElement = document.createElement(TAG_NAME_NOTES);

        // Text
        Element textElement = document.createElement(TAG_NAME_NOTES_TEXT);
        rootElement.appendChild(getElementFromString(textElement, notes));

        document.appendChild(rootElement);
        setNotes(document);
    }

    public Document getRootDocument() {
        return rootDocument;
    }

    public String getMdc(){
        return mdc;
    }

    public void setMdc(String mdc){
        this.mdc = mdc;
        // Inform listeners
        for (FileListener listener: listeners){
            listener.onMdCChanged(this.mdc);
        }

        // calculate glyphx
        changeGlyphXWithMdC();

        // Apply changes to file
        applyContentToDocument();
        new Thread(new FileChanger(file, rootDocument)).start();
    }


    public void addFileListener(FileListener listener){
        this.listeners.add(listener);
    }

    public void clearFileListeners(){
        this.listeners.clear();
    }

    private void changeGlyphXWithMdC(){
        new Thread(() -> {
            // calculate glyphx
            if (mdc.isEmpty()){
                DocumentBuilderFactory docFactory = DocumentBuilderFactory.newInstance();
                DocumentBuilder docBuilder = null;
                try {
                    docBuilder = docFactory.newDocumentBuilder();
                } catch (ParserConfigurationException e) {
                    e.printStackTrace();
                }

                //root elements
                glyphX = docBuilder.newDocument();

                Element rootElement = glyphX.createElement("ancientText");
                glyphX.appendChild(rootElement);
            } else {
                try {
                    this.glyphX = GlyphConverter.convertToGlyphXDocument(this.mdc);
                } catch (MdCParseException e){
                    for (FileListener listener: listeners){
                        listener.onMdCError();
                    }
                    e.printStackTrace();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            for (FileListener listener: listeners){
                listener.onGlyphXChanged(this.glyphX);
            }
        }).start();
    }

    private void applyContentToDocument(){
        DocumentBuilderFactory docFactory = DocumentBuilderFactory.newInstance();
        try {
            DocumentBuilder docBuilder = docFactory.newDocumentBuilder();

            //root elements
            rootDocument = docBuilder.newDocument();

            Element rootElement = rootDocument.createElement(ROOT_TAG_DOCUMENT);

            // Version
            rootElement.setAttribute(ATTR_VERSION, DOCUMENT_VERSION_CODE);

            // children
            // Settings
            if (settings != null) {
                Node settingsNode;
                if (this.settings.hasChildNodes()) {
                    Element oldSettings = getSettings().getDocumentElement();
                    settingsNode = rootDocument.adoptNode(oldSettings.cloneNode(true));
                } else {
                    settingsNode = rootDocument.createElement(TAG_NAME_SETTINGS);
                }
                rootElement.appendChild(settingsNode);
            }

            // Notes
            if (notes != null) {
                Node noteNode;
                if (this.notes.hasChildNodes()) {
                    Element oldNotes = getNotes().getDocumentElement();
                    noteNode = rootDocument.adoptNode(oldNotes.cloneNode(true));
                } else {
                    noteNode = rootDocument.createElement(TAG_NAME_NOTES);
                }
                rootElement.appendChild(noteNode);
            }

            // MdC
            Element mdc = rootDocument.createElement(TAG_NAME_MDC);
            Text mdcNode = rootDocument.createTextNode(this.mdc);
            mdc.appendChild(mdcNode);
            rootElement.appendChild(mdc);

            // GlyphX
            Node glyphXNode;
            if (this.glyphX.hasChildNodes()) {
                Element oldGlyphX = getGlyphX().getDocumentElement();
                glyphXNode = rootDocument.adoptNode(oldGlyphX.cloneNode(true));
            } else {
                glyphXNode = rootDocument.createElement(TAG_NAME_GLYPHX);
            }
            rootElement.appendChild(glyphXNode);


            rootDocument.appendChild(rootElement);
        } catch (ParserConfigurationException e) {
            // TODO: Error handling
            e.printStackTrace();
        }
    }
}
