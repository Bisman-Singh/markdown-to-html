import java.io.IOException;
import java.nio.file.*;

public class Main {
    public static void main(String[] args) throws IOException {
        if (args.length < 1) {
            System.err.println("Usage: java Main input.md [output.html]");
            System.exit(1);
        }

        String content = Files.readString(Paths.get(args[0]));
        MarkdownParser parser = new MarkdownParser();
        HtmlRenderer renderer = new HtmlRenderer();
        MarkdownParser.Document doc = parser.parse(content);
        boolean fragment = args.length < 2;
        String html = renderer.render(doc, fragment);

        if (args.length >= 2) {
            Files.writeString(Paths.get(args[1]), html);
            System.out.println("Written to " + args[1]);
        } else {
            System.out.println(html);
        }
    }
}
