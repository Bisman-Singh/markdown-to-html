import java.util.*;
import java.util.regex.*;

public class MarkdownParser {

    public static abstract class Node {
        public List<Node> children = new ArrayList<>();
    }

    public static class Document extends Node {}

    public static class Heading extends Node {
        public int level;
        public Heading(int level) { this.level = level; }
    }

    public static class Paragraph extends Node {}

    public static class Bold extends Node {}

    public static class Italic extends Node {}

    public static class InlineCode extends Node {
        public String code;
        public InlineCode(String code) { this.code = code; }
    }

    public static class CodeBlock extends Node {
        public String language;
        public String code;
        public CodeBlock(String language, String code) {
            this.language = language;
            this.code = code;
        }
    }

    public static class Link extends Node {
        public String url;
        public String text;
        public Link(String text, String url) { this.text = text; this.url = url; }
    }

    public static class Image extends Node {
        public String alt;
        public String url;
        public Image(String alt, String url) { this.alt = alt; this.url = url; }
    }

    public static class UnorderedList extends Node {}

    public static class OrderedList extends Node {}

    public static class ListItem extends Node {}

    public static class Blockquote extends Node {}

    public static class HorizontalRule extends Node {}

    public static class LineBreak extends Node {}

    public static class Text extends Node {
        public String content;
        public Text(String content) { this.content = content; }
    }

    public Document parse(String markdown) {
        Document doc = new Document();
        String[] lines = markdown.split("\n", -1);
        int i = 0;

        while (i < lines.length) {
            String line = lines[i];

            if (line.matches("^```.*")) {
                String lang = line.substring(3).trim();
                StringBuilder code = new StringBuilder();
                i++;
                while (i < lines.length && !lines[i].matches("^```\\s*$")) {
                    if (code.length() > 0) code.append("\n");
                    code.append(lines[i]);
                    i++;
                }
                doc.children.add(new CodeBlock(lang, code.toString()));
                i++;
                continue;
            }

            if (line.matches("^#{1,6}\\s+.*")) {
                int level = 0;
                while (level < line.length() && line.charAt(level) == '#') level++;
                String text = line.substring(level).trim();
                Heading heading = new Heading(level);
                heading.children.addAll(parseInline(text));
                doc.children.add(heading);
                i++;
                continue;
            }

            if (line.matches("^(---+|\\*\\*\\*+|___+)\\s*$")) {
                doc.children.add(new HorizontalRule());
                i++;
                continue;
            }

            if (line.matches("^>\\s?.*")) {
                Blockquote bq = new Blockquote();
                StringBuilder content = new StringBuilder();
                while (i < lines.length && lines[i].matches("^>\\s?.*")) {
                    String bqLine = lines[i].replaceFirst("^>\\s?", "");
                    if (content.length() > 0) content.append("\n");
                    content.append(bqLine);
                    i++;
                }
                Paragraph p = new Paragraph();
                p.children.addAll(parseInline(content.toString()));
                bq.children.add(p);
                doc.children.add(bq);
                continue;
            }

            if (line.matches("^\\s*[-*]\\s+.*")) {
                UnorderedList ul = new UnorderedList();
                while (i < lines.length && lines[i].matches("^\\s*[-*]\\s+.*")) {
                    String itemText = lines[i].replaceFirst("^\\s*[-*]\\s+", "");
                    ListItem li = new ListItem();
                    li.children.addAll(parseInline(itemText));
                    ul.children.add(li);
                    i++;
                }
                doc.children.add(ul);
                continue;
            }

            if (line.matches("^\\s*\\d+\\.\\s+.*")) {
                OrderedList ol = new OrderedList();
                while (i < lines.length && lines[i].matches("^\\s*\\d+\\.\\s+.*")) {
                    String itemText = lines[i].replaceFirst("^\\s*\\d+\\.\\s+", "");
                    ListItem li = new ListItem();
                    li.children.addAll(parseInline(itemText));
                    ol.children.add(li);
                    i++;
                }
                doc.children.add(ol);
                continue;
            }

            if (line.trim().isEmpty()) {
                i++;
                continue;
            }

            StringBuilder paraText = new StringBuilder();
            while (i < lines.length && !lines[i].trim().isEmpty()
                    && !lines[i].matches("^#{1,6}\\s+.*")
                    && !lines[i].matches("^```.*")
                    && !lines[i].matches("^(---+|\\*\\*\\*+|___+)\\s*$")
                    && !lines[i].matches("^>\\s?.*")
                    && !lines[i].matches("^\\s*[-*]\\s+.*")
                    && !lines[i].matches("^\\s*\\d+\\.\\s+.*")) {
                if (paraText.length() > 0) {
                    if (lines[i - 1].endsWith("  ")) {
                        paraText.append("\n");
                    } else {
                        paraText.append(" ");
                    }
                }
                paraText.append(lines[i].trim());
                i++;
            }
            Paragraph p = new Paragraph();
            p.children.addAll(parseInline(paraText.toString()));
            doc.children.add(p);
        }

        return doc;
    }

    private List<Node> parseInline(String text) {
        List<Node> nodes = new ArrayList<>();
        int i = 0;
        StringBuilder current = new StringBuilder();

        while (i < text.length()) {
            if (text.charAt(i) == '\n') {
                if (current.length() > 0) {
                    nodes.add(new Text(current.toString()));
                    current.setLength(0);
                }
                nodes.add(new LineBreak());
                i++;
                continue;
            }

            if (i < text.length() - 1 && text.charAt(i) == '!' && text.charAt(i + 1) == '[') {
                int altEnd = text.indexOf(']', i + 2);
                if (altEnd != -1 && altEnd + 1 < text.length() && text.charAt(altEnd + 1) == '(') {
                    int urlEnd = text.indexOf(')', altEnd + 2);
                    if (urlEnd != -1) {
                        if (current.length() > 0) {
                            nodes.add(new Text(current.toString()));
                            current.setLength(0);
                        }
                        String alt = text.substring(i + 2, altEnd);
                        String url = text.substring(altEnd + 2, urlEnd);
                        nodes.add(new Image(alt, url));
                        i = urlEnd + 1;
                        continue;
                    }
                }
            }

            if (text.charAt(i) == '[') {
                int textEnd = text.indexOf(']', i + 1);
                if (textEnd != -1 && textEnd + 1 < text.length() && text.charAt(textEnd + 1) == '(') {
                    int urlEnd = text.indexOf(')', textEnd + 2);
                    if (urlEnd != -1) {
                        if (current.length() > 0) {
                            nodes.add(new Text(current.toString()));
                            current.setLength(0);
                        }
                        String linkText = text.substring(i + 1, textEnd);
                        String url = text.substring(textEnd + 2, urlEnd);
                        nodes.add(new Link(linkText, url));
                        i = urlEnd + 1;
                        continue;
                    }
                }
            }

            if (text.charAt(i) == '`') {
                int end = text.indexOf('`', i + 1);
                if (end != -1) {
                    if (current.length() > 0) {
                        nodes.add(new Text(current.toString()));
                        current.setLength(0);
                    }
                    nodes.add(new InlineCode(text.substring(i + 1, end)));
                    i = end + 1;
                    continue;
                }
            }

            if (i + 1 < text.length() && text.charAt(i) == '*' && text.charAt(i + 1) == '*') {
                int end = text.indexOf("**", i + 2);
                if (end != -1) {
                    if (current.length() > 0) {
                        nodes.add(new Text(current.toString()));
                        current.setLength(0);
                    }
                    Bold bold = new Bold();
                    bold.children.addAll(parseInline(text.substring(i + 2, end)));
                    nodes.add(bold);
                    i = end + 2;
                    continue;
                }
            }

            if (text.charAt(i) == '*') {
                int end = text.indexOf('*', i + 1);
                if (end != -1 && (end + 1 >= text.length() || text.charAt(end + 1) != '*')) {
                    if (current.length() > 0) {
                        nodes.add(new Text(current.toString()));
                        current.setLength(0);
                    }
                    Italic italic = new Italic();
                    italic.children.addAll(parseInline(text.substring(i + 1, end)));
                    nodes.add(italic);
                    i = end + 1;
                    continue;
                }
            }

            current.append(text.charAt(i));
            i++;
        }

        if (current.length() > 0) {
            nodes.add(new Text(current.toString()));
        }

        return nodes;
    }
}
