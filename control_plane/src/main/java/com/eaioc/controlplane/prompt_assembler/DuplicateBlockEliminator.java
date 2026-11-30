package com.eaioc.controlplane.prompt_assembler;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * The first measurable context optimization: deterministic removal of <b>exact duplicate blocks</b> from
 * the user-supplied part of a prompt. A block is a run of non-blank lines; blank lines separate blocks,
 * except inside a fenced code region (<code>```</code> or <code>~~~</code>), which is always one block.
 *
 * <p>A block is removed only when (1) its content is at least {@link #MIN_BLOCK_CHARS} characters
 * (short blocks such as separators, list items or {@code OK} are never touched), and (2) its comparison
 * key equals an earlier block of the user input, or an earlier block of a <em>protected</em> text supplied
 * by the caller (the system and developer instructions). The first occurrence is always kept; protected
 * texts themselves are never modified ({@code CLAUDE.md} rule 6): they only serve as the reference a
 * user-input duplicate is compared against.
 *
 * <p>The comparison key is case-sensitive and <b>keeps line structure and leading indentation</b>
 * (so Python, YAML, nested lists and tables that differ only in layout are different blocks); it ignores
 * only line-ending style and trailing whitespace; interior spacing is significant. The 40-character minimum
 * counts content with whitespace runs (indentation, line breaks) collapsed to one space.
 *
 * <p>Everything that is not a removed block is returned byte-for-byte: the original separators, leading
 * text and trailing text are preserved; only a removed block and the separator that followed it go away.
 * If removal would leave no block at all (the whole user input duplicates protected text), the input is
 * returned unchanged so a request is never reduced to nothing.
 *
 * <p><b>Interim and non-canonical.</b> This is an operator-directed, user-input-text-only stand-in, not the
 * canonical {@code T1.10-CONTEXT-DEDUPLICATOR} (TECH-004, INTF-007), which operates on {@code ContextItem[]}
 * under a tenant scope and does not exist yet (its types are not in {@code core/}). Its result passes through
 * {@link DuplicateBlockQualityGate} and is recorded as a {@link DuplicateBlockDecision}.
 *
 * <p>Known limit: identical text can be intentional (emphasis, "repeat this twice", counting or
 * transformation tasks, legal wording); exact matching cannot tell, which is why callers must enable this
 * deliberately. Pure and deterministic: no similarity heuristics, no model call. Callers must treat any
 * exception as "optimization not applied" (fail-open for optimization; {@code CLAUDE.md} rule 2).
 */
public class DuplicateBlockEliminator {

    /** Blocks shorter than this (trimmed) are never eligible for removal. */
    public static final int MIN_BLOCK_CHARS = 40;

    /** Outcome of one application. {@code text} equals the input when {@code removedBlocks == 0}. */
    public record Result(String text, int removedBlocks, int removedChars) {
    }

    /** A block's character range in the source text and whether it is a fenced region. */
    private record Span(int start, int end, boolean fenced) {
    }

    /**
     * @param userText the text to optimize (never modified in place)
     * @param protectedTexts instruction texts that must stay intact; their blocks only seed the comparison
     */
    public Result apply(String userText, List<String> protectedTexts) {
        Objects.requireNonNull(userText, "userText");
        Objects.requireNonNull(protectedTexts, "protectedTexts");

        Set<String> seen = new HashSet<>();
        for (String protectedText : protectedTexts) {
            if (protectedText == null) {
                continue;
            }
            for (Span span : spans(protectedText)) {
                String key = key(protectedText.substring(span.start(), span.end()));
                if (contentLength(key) >= MIN_BLOCK_CHARS) {
                    seen.add(key);
                }
            }
        }

        List<Span> spans = spans(userText);
        boolean[] remove = new boolean[spans.size()];
        int removed = 0;
        int removedChars = 0;
        int kept = 0;
        for (int i = 0; i < spans.size(); i++) {
            Span span = spans.get(i);
            String key = key(userText.substring(span.start(), span.end()));
            if (contentLength(key) >= MIN_BLOCK_CHARS && !seen.add(key)) {
                remove[i] = true;
                removed++;
                removedChars += span.end() - span.start();
            } else {
                kept++;
            }
        }
        if (removed == 0 || kept == 0) {
            return new Result(userText, 0, 0); // nothing to remove, or it would erase the whole request
        }

        StringBuilder out = new StringBuilder(userText.length());
        out.append(userText, 0, spans.get(0).start());
        int lastKept = -1;
        for (int i = 0; i < spans.size(); i++) {
            if (!remove[i]) {
                lastKept = i;
            }
        }
        for (int i = 0; i <= lastKept; i++) {
            if (remove[i]) {
                continue;
            }
            Span span = spans.get(i);
            out.append(userText, span.start(), span.end());
            if (i < lastKept) {
                out.append(userText, span.end(), spans.get(i + 1).start()); // the separator that followed it
            }
        }
        out.append(userText, spans.get(spans.size() - 1).end(), userText.length()); // original trailing text
        return new Result(out.toString(), removed, removedChars);
    }

    /** The block texts of {@code text}, as this eliminator defines blocks (used by the quality gate). */
    static List<String> blockTexts(String text) {
        List<String> blocks = new ArrayList<>();
        for (Span span : spans(text)) {
            blocks.add(text.substring(span.start(), span.end()));
        }
        return blocks;
    }

    /** Text before the first block (blank lines only), preserved verbatim by {@link #apply}. */
    static String leadingText(String text) {
        List<Span> spans = spans(text);
        return spans.isEmpty() ? text : text.substring(0, spans.get(0).start());
    }

    /** Text after the last block, preserved verbatim by {@link #apply}. */
    static String trailingText(String text) {
        List<Span> spans = spans(text);
        return spans.isEmpty() ? "" : text.substring(spans.get(spans.size() - 1).end());
    }

    /** The text between consecutive blocks (index i is the separator after block i), preserved by {@link #apply}. */
    static List<String> separatorTexts(String text) {
        List<Span> spans = spans(text);
        List<String> separators = new ArrayList<>();
        for (int i = 0; i + 1 < spans.size(); i++) {
            separators.add(text.substring(spans.get(i).end(), spans.get(i + 1).start()));
        }
        return separators;
    }

    /** The comparison key of a block, exactly as {@link #apply} computes it. */
    static String comparisonKey(String block) {
        return key(block);
    }

    /** True when a block is long enough to be eligible (content with whitespace runs collapsed). */
    static boolean eligible(String key) {
        return contentLength(key) >= MIN_BLOCK_CHARS;
    }

    /**
     * Splits {@code text} into blocks (runs of non-blank lines; a fenced region is one block). Each span
     * starts at its first line's first character (indentation included) and ends before its last line's
     * terminator, so the text between spans is exactly the original separator.
     */
    private static List<Span> spans(String text) {
        List<Span> spans = new ArrayList<>();
        int blockStart = -1;
        int blockEnd = -1;
        boolean blockFenced = false;
        char fenceChar = 0;
        int fenceLen = 0;
        int pos = 0;
        while (pos < text.length()) {
            int lineEnd = pos;
            while (lineEnd < text.length() && !isTerminator(text.charAt(lineEnd))) {
                lineEnd++;
            }
            int next = lineEnd;
            if (next < text.length()) {
                next += text.startsWith("\r\n", next) ? 2 : 1;
            }
            String line = text.substring(pos, lineEnd);
            boolean blank = line.isBlank();

            if (fenceChar != 0) { // inside a fence: every line belongs to the block, blank or not
                blockEnd = lineEnd;
                if (closesFence(line, fenceChar, fenceLen)) {
                    fenceChar = 0;
                }
            } else if (blank) {
                if (blockStart >= 0) {
                    spans.add(new Span(blockStart, blockEnd, blockFenced));
                    blockStart = -1;
                    blockFenced = false;
                }
            } else {
                if (blockStart < 0) {
                    blockStart = pos;
                }
                blockEnd = lineEnd;
                int[] opening = opensFence(line);
                if (opening != null) {
                    fenceChar = (char) opening[0];
                    fenceLen = opening[1];
                    blockFenced = true;
                }
            }
            pos = next;
        }
        if (blockStart >= 0) {
            spans.add(new Span(blockStart, blockEnd, blockFenced));
        }
        return spans;
    }

    private static boolean isTerminator(char c) {
        // exactly the characters the regex \R treats as line breaks (so the splitter and key() agree)
        return c == 0x0A || c == 0x0D || c == 0x0B || c == 0x0C || c == 0x85 || c == 0x2028 || c == 0x2029;
    }

    /** Returns {fenceChar, length} if {@code line} opens a ``` or ~~~ fence (up to 3 spaces of indent), else null. */
    private static int[] opensFence(String line) {
        String t = indentTrimmed(line);
        if (t == null || t.isEmpty() || (t.charAt(0) != '`' && t.charAt(0) != '~')) {
            return null;
        }
        char c = t.charAt(0);
        int n = 0;
        while (n < t.length() && t.charAt(n) == c) {
            n++;
        }
        return n >= 3 ? new int[] {c, n} : null;
    }

    private static boolean closesFence(String line, char fenceChar, int fenceLen) {
        String t = indentTrimmed(line);
        if (t == null) {
            return false;
        }
        t = t.stripTrailing();
        if (t.length() < fenceLen) {
            return false;
        }
        for (int i = 0; i < t.length(); i++) {
            if (t.charAt(i) != fenceChar) {
                return false;
            }
        }
        return true;
    }

    /** The line without up to 3 leading spaces, or null when it is indented 4+ columns (not a fence line). */
    private static String indentTrimmed(String line) {
        int n = 0;
        while (n < line.length() && line.charAt(n) == ' ') {
            n++;
        }
        return n > 3 ? null : line.substring(n);
    }

    /** Length of the block's content with all whitespace runs (indentation, line breaks) counted as one space. */
    private static int contentLength(String key) {
        return key.replaceAll("\\s+", " ").strip().length();
    }

    /**
     * Comparison key: line endings normalized and trailing whitespace dropped; leading indentation, interior
     * spacing and line breaks are kept exactly, so blocks that differ in layout or spacing are never equal.
     */
    private static String key(String block) {
        StringBuilder key = new StringBuilder(block.length());
        boolean firstLine = true;
        for (String line : block.split("\\R", -1)) {
            if (!firstLine) {
                key.append('\n');
            }
            firstLine = false;
            key.append(line.stripTrailing());
        }
        return key.toString();
    }
}
