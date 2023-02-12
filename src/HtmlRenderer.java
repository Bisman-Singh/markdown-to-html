public class HtmlRenderer {

    private static final String DARK_THEME_CSS =
        "body { background-color: #1a1a2e; color: #e0e0e0; font-family: -apple-system, BlinkMacSystemFont, " +
        "'Segoe UI', Roboto, Oxygen, sans-serif; line-height: 1.7; max-width: 800px; margin: 0 auto; " +
        "padding: 2rem; }\n" +
        "h1, h2, h3, h4, h5, h6 { color: #e94560; margin-top: 1.5em; margin-bottom: 0.5em; }\n" +
        "h1 { border-bottom: 2px solid #e94560; padding-bottom: 0.3em; }\n" +
        "h2 { border-bottom: 1px solid #333; padding-bottom: 0.2em; }\n" +
        "a { color: #0f3460; text-decoration: none; } a:hover { text-decoration: underline; color: #e94560; }\n" +
        "code { background-color: #16213e; padding: 0.2em 0.4em; border-radius: 3px; font-size: 0.9em; " +
        "font-family: 'Fira Code', 'Cascadia Code', monospace; }\n" +
        "pre { background-color: #16213e; padding: 1em; border-radius: 6px; overflow-x: auto; " +
        "border: 1px solid #333; }\n" +
        "pre code { background: none; padding: 0; }\n" +
        "blockquote { border-left: 4px solid #e94560; margin: 1em 0; padding: 0.5em 1em; " +
        "background-color: #16213e; border-radius: 0 4px 4px 0; }\n" +
        "hr { border: none; border-top: 1px solid #333; margin: 2em 0; }\n" +
        "img { max-width: 100%; border-radius: 6px; }\n" +
        "ul, ol { padding-left: 2em; }\n" +
        "li { margin: 0.3em 0; }\n" +
        "table { border-collapse: collapse; width: 100%; }\n" +
        "th, td { border: 1px solid #333; padding: 0.5em; text-align: left; }\n" +
        "th { background-color: #16213e; }";

    public String render(MarkdownParser.Document doc, boolean fragment) {
        StringBuilder sb = new StringBuilder();

        if (!fragment) {
            sb.append("<!DOCTYPE html>\n<html lang=\"en\">\n<head>\n");
            sb.append("  <meta charset=\"UTF-8\">\n");
            sb.append("  <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n");
            sb.append("  <title>Markdown Document</title>\n");
            sb.append("  <style>\n    ").append(DARK_THEME_CSS).append("\n  </style>\n");
            sb.append("</head>\n<body>\n");
        }

        for (MarkdownParser.Node child : doc.children) {
            renderNode(child, sb);
        }

        if (!fragment) {
            sb.append("</body>\n</html>\n");
        }

        return sb.toString();
    }

    private void renderNode(MarkdownParser.Node node, StringBuilder sb) {
        if (node instanceof MarkdownParser.Heading h) {
            sb.append("<h").append(h.level).append(">");
            renderChildren(h, sb);
            sb.append("</h").append(h.level).append(">\n");
        } else if (node instanceof MarkdownParser.Paragraph) {
            sb.append("<p>");
            renderChildren(node, sb);
            sb.append("</p>\n");
        } else if (node instanceof MarkdownParser.Bold) {
            sb.append("<strong>");
            renderChildren(node, sb);
            sb.append("</strong>");
        } else if (node instanceof MarkdownParser.Italic) {
            sb.append("<em>");
            renderChildren(node, sb);
            sb.append("</em>");
        } else if (node instanceof MarkdownParser.InlineCode ic) {
            sb.append("<code>").append(escapeHtml(ic.code)).append("</code>");
        } else if (node instanceof MarkdownParser.CodeBlock cb) {
            sb.append("<pre><code");
            if (!cb.language.isEmpty()) {
                sb.append(" class=\"language-").append(escapeHtml(cb.language)).append("\"");
            }
            sb.append(">").append(escapeHtml(cb.code)).append("</code></pre>\n");
        } else if (node instanceof MarkdownParser.Link link) {
            sb.append("<a href=\"").append(escapeHtml(link.url)).append("\">")
              .append(escapeHtml(link.text)).append("</a>");
        } else if (node instanceof MarkdownParser.Image img) {
            sb.append("<img src=\"").append(escapeHtml(img.url))
              .append("\" alt=\"").append(escapeHtml(img.alt)).append("\">");
        } else if (node instanceof MarkdownParser.UnorderedList) {
            sb.append("<ul>\n");
            for (MarkdownParser.Node child : node.children) {
                sb.append("  <li>");
                renderChildren(child, sb);
                sb.append("</li>\n");
            }
            sb.append("</ul>\n");
        } else if (node instanceof MarkdownParser.OrderedList) {
            sb.append("<ol>\n");
            for (MarkdownParser.Node child : node.children) {
                sb.append("  <li>");
                renderChildren(child, sb);
                sb.append("</li>\n");
            }
            sb.append("</ol>\n");
        } else if (node instanceof MarkdownParser.Blockquote) {
            sb.append("<blockquote>\n");
            renderChildren(node, sb);
            sb.append("</blockquote>\n");
        } else if (node instanceof MarkdownParser.HorizontalRule) {
            sb.append("<hr>\n");
        } else if (node instanceof MarkdownParser.LineBreak) {
            sb.append("<br>\n");
        } else if (node instanceof MarkdownParser.Text t) {
            sb.append(escapeHtml(t.content));
        }
    }

    private void renderChildren(MarkdownParser.Node node, StringBuilder sb) {
        for (MarkdownParser.Node child : node.children) {
            renderNode(child, sb);
        }
    }

    private String escapeHtml(String text) {
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;");
    }
}
