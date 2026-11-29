package com.blueapps.egyptianwriter.editor.vocab.cards;

import static com.blueapps.egyptianwriter.editor.vocab.VocabFileMaster.XML_ATTR_LEARN_EXPIRE_DATE;
import static com.blueapps.egyptianwriter.editor.vocab.VocabFileMaster.XML_ATTR_SCORE;
import static com.blueapps.egyptianwriter.editor.vocab.VocabFileMaster.XML_ATTR_TYPE;
import static com.blueapps.egyptianwriter.editor.vocab.VocabFileMaster.XML_ATTR_VAL_TYPE_WORD;
import static com.blueapps.egyptianwriter.editor.vocab.VocabFileMaster.XML_TAG_DESCRIPTION;
import static com.blueapps.egyptianwriter.editor.vocab.VocabFileMaster.XML_TAG_HIEROGLYPHS;
import static com.blueapps.egyptianwriter.editor.vocab.VocabFileMaster.XML_TAG_NAME_CARD;
import static com.blueapps.egyptianwriter.editor.vocab.VocabFileMaster.XML_TAG_TRANSCRIPTION;
import static com.blueapps.egyptianwriter.editor.vocab.VocabFileMaster.XML_TAG_TRANSLATION;
import static com.blueapps.egyptianwriter.editor.vocab.VocabFileMaster.XML_TAG_VARIANT;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.util.ArrayList;

public class WordCard extends Card implements Parcelable {

    private ArrayList<String> hieroglyphs = new ArrayList<>();
    private String transcription = "";
    private String translation = "";
    private String description = "";

    public WordCard(int index) {
        super(index);
    }

    public WordCard(Element element, int index) {
        super(element, index);

        Node hieroNode = element.getElementsByTagName(XML_TAG_HIEROGLYPHS).item(0);
        NodeList variants = hieroNode.getChildNodes();
        for (int i = 0; i < variants.getLength(); i++) {
            Node variant = variants.item(i);
            if (variant instanceof Element) {
                Element elementVariant = (Element) variant;
                if (elementVariant.getTagName().equals(XML_TAG_VARIANT)) {
                    hieroglyphs.add(getChildString(elementVariant));
                }
            }
        }

        Node transcriptionNode = element.getElementsByTagName(XML_TAG_TRANSCRIPTION).item(0);
        if (transcriptionNode != null) transcription = getChildString(transcriptionNode);

        Node translationNode = element.getElementsByTagName(XML_TAG_TRANSLATION).item(0);
        if (translationNode != null) translation = getChildString(translationNode);

        Node descriptionNode = element.getElementsByTagName(XML_TAG_DESCRIPTION).item(0);
        if (descriptionNode != null) description = getChildString(descriptionNode);

    }

    public ArrayList<String> getHieroglyphs() {
        return hieroglyphs;
    }

    public void setHieroglyphs(ArrayList<String> hieroglyphs) {
        this.hieroglyphs = hieroglyphs;
    }

    public String getTranslation() {
        return translation;
    }

    public void setTranslation(String translation) {
        this.translation = translation;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public Element getElement(Document document) {
        element = document.createElement(XML_TAG_NAME_CARD);
        element.setAttribute(XML_ATTR_TYPE, XML_ATTR_VAL_TYPE_WORD);
        element.setAttribute(XML_ATTR_SCORE, String.valueOf(score));
        element.setAttribute(XML_ATTR_LEARN_EXPIRE_DATE, String.valueOf(learnExpireDate));

        Node hieroNode = document.createElement(XML_TAG_HIEROGLYPHS);
        for (String hieroglyph : hieroglyphs) {
            Element variant = document.createElement(XML_TAG_VARIANT);
            variant.setTextContent(hieroglyph);
            hieroNode.appendChild(variant);
        }
        element.appendChild(hieroNode);

        Node transcriptionNode = document.createElement(XML_TAG_TRANSCRIPTION);
        transcriptionNode.setTextContent(transcription);
        element.appendChild(transcriptionNode);

        Node translationNode = document.createElement(XML_TAG_TRANSLATION);
        translationNode.setTextContent(translation);
        element.appendChild(translationNode);

        Node descriptionNode = document.createElement(XML_TAG_DESCRIPTION);
        descriptionNode.setTextContent(description);
        element.appendChild(descriptionNode);

        return element;
    }

    // Parcel

    @Override
    public void writeToParcel(@NonNull Parcel parcel, int i) {
        super.writeToParcel(parcel, i);
        parcel.writeStringList(hieroglyphs);
        parcel.writeString(transcription);
        parcel.writeString(translation);
        parcel.writeString(description);
    }

    protected WordCard(Parcel in) {
        super(in);
        hieroglyphs = in.createStringArrayList();
        transcription = in.readString();
        translation = in.readString();
        description = in.readString();
    }

    public static final Creator<WordCard> CREATOR = new Creator<>() {
        @Override
        public WordCard createFromParcel(Parcel in) {
            return new WordCard(in);
        }

        @Override
        public WordCard[] newArray(int size) {
            return new WordCard[size];
        }
    };

}
