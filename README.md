# Markdown to HTML

Convert Markdown to HTML: # heading, **bold**, *italic*, - list items, [text](url).

**Author:** Bisman Singh <bismanmadaan1@gmail.com>

## Conversions

- `# heading` -> `<h1>`
- `**bold**` -> `<strong>`
- `*italic*` -> `<em>`
- `- item` -> `<li>`
- `[text](url)` -> `<a href="url">text</a>`

## Build & Run

```bash
make
java -cp out MarkdownConverter input.md output.html
```

Or stdout: `java -cp out MarkdownConverter input.md`

<sub><sup>Originally developed and tested locally during learning. Later organized and pushed to GitHub for portfolio visibility.</sup></sub>
