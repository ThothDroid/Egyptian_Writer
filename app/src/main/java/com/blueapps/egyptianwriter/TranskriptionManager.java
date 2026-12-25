package com.blueapps.egyptianwriter;

import android.text.SpannableString;
import android.text.SpannableStringBuilder;

public class TranskriptionManager {

    public static SpannableString convertTranskription(SpannableString input){

        SpannableStringBuilder stringBuilder = new SpannableStringBuilder();
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            char newChar = c;

            switch (c){

                case 'A':
                    newChar = 'Ꜣ';
                    break;

                case 'a':
                    newChar = 'Ꜥ';
                    break;

                case 'H':
                    newChar = 'ḥ';
                    break;

                case 'x':
                    newChar = 'ḫ';
                    break;

                case 'X':
                    newChar = 'ẖ';
                    break;

                case 'i':
                    newChar = 'j';
                    break;

                case 'S':
                    newChar = 'š';
                    break;

                case 'T':
                    newChar = 'ṯ';
                    break;

                case 'D':
                    newChar = 'ḏ';
                    break;

            }

            stringBuilder.append(newChar);
        }

        // All replacements are one UTF-16 code unit, so the span ranges remain unchanged.
        for (Object span : input.getSpans(0, input.length(), Object.class)) {
            int start = input.getSpanStart(span);
            int end = input.getSpanEnd(span);
            int flags = input.getSpanFlags(span);
            stringBuilder.setSpan(span, start, end, flags);
        }

        return SpannableString.valueOf(stringBuilder);
    }

}
