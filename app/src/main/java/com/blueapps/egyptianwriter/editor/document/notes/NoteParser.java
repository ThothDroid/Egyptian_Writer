package com.blueapps.egyptianwriter.editor.document.notes;

import org.apache.commons.lang3.StringUtils;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.w3c.dom.Text;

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
                if (StringUtils.containsAny(element.getTagName(), "b", "i", "u", "t")) {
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

}
