package com.eaioc.controlplane.prompt_assembler;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * The first measurable context optimization: deterministic removal of <b>exact duplicate blocks</b> from
 * the user-supplied part of a prompt (a block = text separated by a blank line).
 *
 * <p>A block is removed only when (1) it is at least {@link #MIN_BLOCK_CHARS} characters after
 * whitespace-collapsing (short blocks such as separators, list items or {@code OK} are never touched),
 * and (2) its whitespace-collapsed, case-sensitive text equals an earlier block of the user input, or an
 * earlier block of a <em>protected</em> text supplied by the caller (the system and developer
 * instructions). The first occurrence is always kept; everything else, including every protected text
 * itself, is left byte-for-byte unchanged, so security-classified or instruction content is never pruned
 * ({@code CLAUDE.md} rule 6): protected texts only serve as the reference a user-input duplicate is
 * compared against.
 *
 * <p>Pure and deterministic: the same input always yields the same output. No similarity heuristics, no
 * semantic judgment, no model call. Callers must treat any exception as "optimization not applied"
 * (fail-open for optimization; {@code CLAUDE.md} rule 2).
 */
public class DuplicateBlockEliminator {

    /** Blocks shorter than this (after whitespace collapsing) are never eligible for removal. */
    public static final int MIN_BLOCK_CHARS = 40;

    /** Outcome of one application. {@code text} equals the input when {@code removedBlocks == 0}. */
    public record Result(String text, int removedBlocks, int removedChars) {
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
            for (String block : split(protectedText)) {
                String key = key(block);
                if (key.length() >= MIN_BLOCK_CHARS) {
                    seen.add(key);
                }
            }
        }

        List<String> kept = new ArrayList<>();
        int removed = 0;
        int removedChars = 0;
        for (String block : split(userText)) {
            String key = key(block);
            if (key.length() >= MIN_BLOCK_CHARS && !seen.add(key)) {
                removed++;
                removedChars += block.length();
            } else {
                kept.add(block);
            }
        }
        if (removed == 0) {
            return new Result(userText, 0, 0); // the exact input, untouched
        }
        return new Result(String.join("\n\n", kept), removed, removedChars);
    }

    private static String[] split(String text) {
        return text.split("\\R\\s*\\R");
    }

    private static String key(String block) {
        return block.strip().replaceAll("\\s+", " ");
    }
}
