package com.blueapps.egyptianwriter.editor.document.notes;

import android.graphics.Typeface;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.style.StyleSpan;
import android.text.style.UnderlineSpan;

import com.blueapps.egyptianwriter.TranskriptionManager;

import org.apache.commons.lang3.StringUtils;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.w3c.dom.Text;

import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NoteParser {

    public static String getUnformattedString(Element textElement){

        StringBuilder stringBuilder = new StringBuilder();

        NodeList nodeList = textElement.getChildNodes();
        for (int i = 0; i < nodeList.getLength(); i++) {
            Node node = nodeList.item(i);
            if (node instanceof Text) {
                Text text = (Text) node;
                stringBuilder.append(text.getNodeValue());
            } else if (node instanceof Element) {
                Element element = (Element) node;
                if (StringUtils.equalsAny(element.getTagName(), "b", "i", "u", "t")) {
                    stringBuilder.append('<');
                    stringBuilder.append(element.getTagName());
                    stringBuilder.append('>');
                    stringBuilder.append(getUnformattedString(element));
                    stringBuilder.append("</");
                    stringBuilder.append(element.getTagName());
                    stringBuilder.append('>');
                }
            }
        }

        return stringBuilder.toString();

    }

    public static SpannableStringBuilder getFormattedString(Element textElement){
        SpannableStringBuilder stringBuilder = new SpannableStringBuilder();

        NodeList nodeList = textElement.getChildNodes();
        for (int i = 0; i < nodeList.getLength(); i++) {
            Node node = nodeList.item(i);

            if (node instanceof Text) {
                Text text = (Text) node;
                stringBuilder.append(text.getNodeValue());
            } else if (node instanceof Element) {
                Element element = (Element) node;
                if (element.getTagName().equals("b")) {
                    SpannableString text = new SpannableString(getFormattedString(element));
                    text.setSpan(new StyleSpan(Typeface.BOLD), 0, text.length(), SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE);
                    stringBuilder.append(text);
                } else if(element.getTagName().equals("i")) {
                    SpannableString text = new SpannableString(getFormattedString(element));
                    text.setSpan(new StyleSpan(Typeface.ITALIC), 0, text.length(), SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE);
                    stringBuilder.append(text);
                } else if(element.getTagName().equals("u")) {
                    SpannableString text = new SpannableString(getFormattedString(element));
                    text.setSpan(new UnderlineSpan(), 0, text.length(), SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE);
                    stringBuilder.append(text);
                } else if(element.getTagName().equals("t")) {
                    SpannableString text = new SpannableString(getFormattedString(element));
                    text = TranskriptionManager.convertTranskription(text);
                    stringBuilder.append(text);
                }
            }
        }

        return stringBuilder;
    }

    public static Element getElementFromString(Element element, String text){

        // split tags and normal text
        ArrayList<String> items = new ArrayList<>();
        Pattern pattern = Pattern.compile("<([biut])>(.*?)</\\1>", Pattern.DOTALL);
        Matcher matcher = pattern.matcher(text);

        int start = 0;
        while (matcher.find()) {
            if (matcher.start() > start) {
                items.add(text.substring(start, matcher.start()));
            }

            items.add(matcher.group());
            start = matcher.end();
        }

        if (start < text.length()) {
            items.add(text.substring(start));
        }

        // Build XML structure
        for(String item: items){

            matcher = pattern.matcher(item);

            if (matcher.matches()) {
                // tag string
                String tagName = matcher.group(1);
                String content = matcher.group(2);

                Element childElement = element.getOwnerDocument().createElement(tagName);
                getElementFromString(childElement, content);
                element.appendChild(childElement);
            } else {
                // normal string
                Text textNode = element.getOwnerDocument().createTextNode(item);
                element.appendChild(textNode);
            }

        }

        return element;
    }

}
