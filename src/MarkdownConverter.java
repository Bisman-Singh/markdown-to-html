import java.io.*;
import java.nio.file.*;
import java.util.regex.*;

/**
 * Convert Markdown to HTML.
 * # heading -> h1, **bold** -> strong, *italic* -> em, - item -> li, [text](url) -> a
 * Author: Bisman Singh <bismanmadaan1@gmail.com>
 */
public class MarkdownConverter {

    public static String convert(String md) {
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html><html><head><meta charset=\"utf-8\"></head><body>\n");

        String[] lines = md.split("\n");
        boolean inList = false;

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];

            if (line.startsWith("# ")) {
                if (inList) { html.append("</ul>\n"); inList = false; }
                html.append("<h1>").append(convertInline(line.substring(2))).append("</h1>\n");
            } else if (line.startsWith("## ")) {
                if (inList) { html.append("</ul>\n"); inList = false; }
                html.append("<h2>").append(convertInline(line.substring(3))).append("</h2>\n");
            } else if (line.startsWith("### ")) {
                if (inList) { html.append("</ul>\n"); inList = false; }
                html.append("<h3>").append(convertInline(line.substring(4))).append("</h3>\n");
            } else if (line.startsWith("- ") || line.startsWith("* ")) {
                if (!inList) { html.append("<ul>\n"); inList = true; }
                html.append("<li>").append(convertInline(line.substring(2))).append("</li>\n");
            } else if (line.trim().isEmpty()) {
                if (inList) { html.append("</ul>\n"); inList = false; }
                html.append("\n");
            } else {
                if (inList) { html.append("</ul>\n"); inList = false; }
                html.append("<p>").append(convertInline(line)).append("</p>\n");
            }
        }
        if (inList) html.append("</ul>\n");

        html.append("</body></html>");
        return html.toString();
    }

    private static String convertInline(String s) {
        s = escape(s);
        s = replaceLinks(s);
        s = replaceBold(s);
        s = replaceItalic(s);
        return s;
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static String replaceLinks(String s) {
        Pattern p = Pattern.compile("\\[([^\\]]+)\\]\\(([^)]+)\\)");
        Matcher m = p.matcher(s);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            m.appendReplacement(sb, "<a href=\"" + m.group(2) + "\">" + m.group(1) + "</a>");
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private static String replaceBold(String s) {
        return s.replaceAll("\\*\\*([^*]+)\\*\\*", "<strong>$1</strong>");
    }

    private static String replaceItalic(String s) {
        return s.replaceAll("\\*([^*]+)\\*", "<em>$1</em>");
    }

}
