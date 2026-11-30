package com.eaioc.controlplane.prompt_assembler;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Deterministic structural quality checkpoint for duplicate-block elimination (TECH-004): it
 * <em>independently re-parses</em> the eliminator's output against the original and accepts it only if the
 * change is exactly "some exact-duplicate blocks removed, nothing else". It does not assess meaning; passing
 * it is a structural-preservation result, <b>not</b> a semantic-equivalence claim.
 *
 * <p>Accepted only when all of these hold (a fixed reason code names the first failed one):
 * <ol>
 *   <li>the request is not reduced to nothing;
 *   <li>the kept blocks are a byte-identical, in-order subsequence of the original blocks (no kept block was
 *       altered, reordered or invented);
 *   <li>the text before the first block, after the last block, and the separator that followed each kept
 *       block are unchanged;
 *   <li>the removal accounting (block count, character count) matches what was reported;
 *   <li>every removed block is long enough to be eligible and has an equal-key canonical copy earlier in the
 *       original user text or in the protected instruction text (so no unique content was removed).
 * </ol>
 * Token-saving and tokenizer-identity conditions are decided by the caller, which owns the counter.
 */
final class DuplicateBlockQualityGate {

    private DuplicateBlockQualityGate() {
    }

    /** Returns {@code null} when the removal is structurally sound, otherwise a fixed reason code. */
    static String violation(
            String original, List<String> protectedTexts, DuplicateBlockEliminator.Result result) {
        String optimized = result.text();
        if (!original.isBlank() && optimized.isBlank()) {
            return "request_would_be_empty";
        }
        String lineViolation = lineLevelViolation(original, protectedTexts, optimized);
        if (lineViolation != null) {
            return lineViolation;
        }
        List<String> originalBlocks = DuplicateBlockEliminator.blockTexts(original);
        List<String> keptBlocks = DuplicateBlockEliminator.blockTexts(optimized);

        List<String> removed = new ArrayList<>();
        Set<String> canonicalKeys = new HashSet<>();
        for (String protectedText : protectedTexts) {
            if (protectedText == null) {
                continue;
            }
            for (String block : DuplicateBlockEliminator.blockTexts(protectedText)) {
                String key = DuplicateBlockEliminator.comparisonKey(block);
                if (DuplicateBlockEliminator.eligible(key)) {
                    canonicalKeys.add(key);
                }
            }
        }
        List<Integer> keptIndexes = new ArrayList<>();
        int next = 0;
        int index = -1;
        for (String block : originalBlocks) {
            index++;
            String key = DuplicateBlockEliminator.comparisonKey(block);
            if (next < keptBlocks.size() && block.equals(keptBlocks.get(next))) {
                next++;
                keptIndexes.add(index);
                canonicalKeys.add(key);
                continue;
            }
            // not kept: it must be an eligible block with an earlier canonical copy
            if (!DuplicateBlockEliminator.eligible(key)) {
                return "removed_block_below_minimum";
            }
            if (!canonicalKeys.contains(key)) {
                return "removed_block_without_canonical_copy";
            }
            removed.add(block);
        }
        if (next != keptBlocks.size()) {
            return "kept_blocks_not_subsequence"; // defensive: unreachable once the line-level checks have passed
        }
        List<String> originalSeparators = DuplicateBlockEliminator.separatorTexts(original);
        List<String> keptSeparators = DuplicateBlockEliminator.separatorTexts(optimized);
        for (int j = 0; j + 1 < keptIndexes.size(); j++) {
            if (!originalSeparators.get(keptIndexes.get(j)).equals(keptSeparators.get(j))) {
                return "separator_changed"; // each kept block keeps the separator that originally followed it
            }
        }
        if (!DuplicateBlockEliminator.leadingText(original).equals(DuplicateBlockEliminator.leadingText(optimized))
                || !DuplicateBlockEliminator.trailingText(original)
                    .equals(DuplicateBlockEliminator.trailingText(optimized))) {
            return "surrounding_text_changed";
        }
        int removedChars = removed.stream().mapToInt(b -> b.length()).sum();
        if (removed.size() != result.removedBlocks() || removedChars != result.removedChars()) {
            return "removal_accounting_mismatch";
        }
        return null;
    }

    /**
     * Checks that do not use the eliminator's block splitter (so a splitter defect cannot hide itself): by
     * lines, no distinct line of the original has vanished (every one survives in the optimized text or in a
     * protected text), and the optimized lines are an in-order subsequence of the original lines.
     */
    private static String lineLevelViolation(String original, List<String> protectedTexts, String optimized) {
        if (optimized.length() > original.length()) {
            return "optimized_longer_than_original";
        }
        List<String> originalLines = contentLines(original);
        List<String> optimizedLines = contentLines(optimized);
        Set<String> available = new HashSet<>(optimizedLines);
        for (String protectedText : protectedTexts) {
            if (protectedText != null) {
                available.addAll(contentLines(protectedText));
            }
        }
        int next = 0;
        for (String line : originalLines) {
            if (next < optimizedLines.size() && line.equals(optimizedLines.get(next))) {
                next++;
            } else if (!available.contains(line)) {
                return "unique_line_lost";
            }
        }
        return next == optimizedLines.size() ? null : "lines_not_subsequence";
    }

    /** Non-blank lines with trailing whitespace dropped (indentation kept). */
    private static List<String> contentLines(String text) {
        List<String> lines = new ArrayList<>();
        for (String line : text.split("\\R", -1)) {
            if (!line.isBlank()) {
                lines.add(line.stripTrailing());
            }
        }
        return lines;
    }
}
