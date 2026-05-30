package com.example.ragknowledgeassistant.rag.Cleaner;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.TextNode;
import org.jsoup.parser.Parser;
import org.jsoup.select.NodeVisitor;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * HTML 文档清洗器：
 * <ol>
 *     <li>用 Jsoup 剥离 script/style/nav/header/footer 等噪声节点</li>
 *     <li>按块级结构抽取纯文本，保留段落层次</li>
 *     <li>在文本层做控制字符、换行、空白归一化</li>
 * </ol>
 * 设计上沿用 {@link PdfDocumentCleaner} 的“空页跳过 + 保留 metadata”约定，
 * 可和它并列注入到清洗流水线里，对非 HTML 文档直接透传原对象。
 */
@Service
public class HtmlDocumentCleaner implements Cleaner {

    /** 直接整段删掉的节点 */
    private static final String REMOVE_SELECTOR =
            "script, style, noscript, template, svg, iframe, object, embed, " +
            "nav, header, footer, aside, form, button, input, select, textarea";

    /** 换行前后需要额外追加段落分隔的块级元素 */
    private static final String BLOCK_SELECTOR =
            "p, div, section, article, li, tr, h1, h2, h3, h4, h5, h6, " +
            "pre, blockquote, table, thead, tbody, tfoot, figure";

    private static final Pattern CONTROL_CHARS = Pattern.compile("[\\p{Cntrl}&&[^\r\n\t]]");
    private static final Pattern LINE_TRIM     = Pattern.compile("(?m)^[ \\t]+|[ \\t]+$");
    private static final Pattern MULTI_BLANK   = Pattern.compile("\\n{3,}");
    private static final Pattern MULTI_SPACE   = Pattern.compile("[ \\t]{2,}");

    @Override
    public List<Document> cleaner(List<Document> documents) {
        List<Document> result = new ArrayList<>();
        for (Document document : documents) {
            String text = document.getText();
            if (text == null || text.isBlank()) {
                continue;
            }

            String cleaned = isHtml(document, text)
                    ? cleanHtml(text)
                    : normalizeText(text);

            if (cleaned.isEmpty()) {
                continue;
            }
            result.add(new Document(cleaned, document.getMetadata()));
        }
        return result;
    }

    /** 判断是否按 HTML 处理：优先看 metadata，其次看内容是否包含标签 */
    private boolean isHtml(Document document, String text) {
        Object fileType = document.getMetadata().get("fileType");
        Object filename = document.getMetadata().get("filename");

        if (fileType != null && fileType.toString().toLowerCase(Locale.ROOT).contains("html")) {
            return true;
        }
        if (filename != null) {
            String name = filename.toString().toLowerCase(Locale.ROOT);
            if (name.endsWith(".html") || name.endsWith(".htm")) {
                return true;
            }
        }
        // 兜底：含有明显的标签且包含结束标签
        return text.contains("<") && text.contains(">") && text.contains("</");
    }

    /** 解析 HTML，剥离噪声节点后抽取带段落结构的纯文本 */
    private String cleanHtml(String html) {
        org.jsoup.nodes.Document dom = Jsoup.parse(html, "", Parser.htmlParser());
        dom.select(REMOVE_SELECTOR).remove();
        // 注释节点 Jsoup 默认不会作为文本输出，这里不用手动清

        Element root = dom.body() != null ? dom.body() : dom;
        StringBuilder buffer = new StringBuilder(root.wholeText().length());

        root.traverse(new NodeVisitor() {
            @Override
            public void head(Node node, int depth) {
                if (node instanceof TextNode textNode) {
                    buffer.append(textNode.text());
                } else if (node instanceof Element element) {
                    if ("br".equalsIgnoreCase(element.tagName())) {
                        buffer.append('\n');
                    }
                }
            }

            @Override
            public void tail(Node node, int depth) {
                if (node instanceof Element element && element.is(BLOCK_SELECTOR)) {
                    buffer.append("\n\n");
                }
            }
        });

        return normalizeText(buffer.toString());
    }

    /** 文本层归一化，和 PdfDocumentCleaner 保持一致的输出风格 */
    private String normalizeText(String text) {
        String unified = text.replace("\r\n", "\n").replace("\r", "\n");
        unified = CONTROL_CHARS.matcher(unified).replaceAll("");
        unified = LINE_TRIM.matcher(unified).replaceAll("");
        unified = MULTI_BLANK.matcher(unified).replaceAll("\n\n");
        unified = MULTI_SPACE.matcher(unified).replaceAll(" ");
        return unified.trim();
    }

    /** 仅在需要时调用，保持与 PdfDocumentCleaner 同款的调试手法 */
    @SuppressWarnings("unused")
    public void debug(List<Document> before, List<Document> after) {
        Objects.requireNonNull(before);
        Objects.requireNonNull(after);
        System.out.println("---------- HTML 清洗前 ----------");
        printAll(before);
        System.out.println("---------- HTML 清洗后 ----------");
        printAll(after);
        System.out.println("---------------------------------");
    }

    private void printAll(List<Document> documents) {
        int i = 1;
        for (Document document : documents) {
            System.out.printf("第%d段内容：%n", i++);
            System.out.println(document.getText());
            System.out.println(document.getMetadata());
        }
    }

}
