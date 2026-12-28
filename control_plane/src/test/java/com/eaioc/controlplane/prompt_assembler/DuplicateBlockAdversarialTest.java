package com.eaioc.controlplane.prompt_assembler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * REM-P0.5.B-01 (S3-B-01, T16/T17): hostile and odd inputs never raise, and whatever the eliminator
 * returns passes the deterministic structural gate (kept blocks are an in-order, byte-identical
 * subsequence; surrounding text unchanged). Structural preservation only; no semantic claim.
 */
class DuplicateBlockAdversarialTest {

    private static final DuplicateBlockEliminator ELIMINATOR = new DuplicateBlockEliminator();

    private static Map<String, String> inputs() {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("empty", "");
        m.put("blank-only", "   \n\n \t \n");
        m.put("single line", "just one line of text that is long enough to be eligible for removal");
        String composed = "caf\u00e9 ".repeat(12);
        String decomposed = "cafe\u0301 ".repeat(12);
        m.put("NFC/NFD pair", composed + "\n\n" + decomposed);
        m.put("NBSP separated", "word\u00a0".repeat(12) + "\n\n" + "word\u00a0".repeat(12));
        String emoji = "\uD83D\uDE00 supplementary characters line that is long enough to count here";
        m.put("supplementary characters", emoji + "\n\n" + emoji);
        String unclosed = "```python\ndef f(x):\n    return the_shared_statement_long_enough_here(x)\n\nmore text";
        m.put("unclosed fence", unclosed + "\n\n" + unclosed);
        String nested = "```\nouter\n~~~\ninner fence content that is long enough to be eligible\n~~~\n```";
        m.put("nested fences", nested + "\n\n" + nested);
        m.put("only separators", "\n\n\n\n\r\n\r\n");
        m.put("trailing and leading blanks", "\n\n" + "x".repeat(45) + "\n\n" + "x".repeat(45) + "\n\n\n");
        return m;
    }

    @Test
    void hostileInputs_neverRaise_andAlwaysPassTheStructuralGate() {
        for (Map.Entry<String, String> in : inputs().entrySet()) {
            String text = in.getValue();
            DuplicateBlockEliminator.Result r = ELIMINATOR.apply(text, List.of());
            assertNotNull(r.text(), in.getKey());
            assertNull(DuplicateBlockQualityGate.violation(text, List.of(), r), in.getKey());
            // idempotent: a second pass over the output removes nothing more
            assertEquals(0, ELIMINATOR.apply(r.text(), List.of()).removedBlocks(), in.getKey());
        }
    }

    @Test
    void emptyInput_isANoOp() {
        DuplicateBlockEliminator.Result r = ELIMINATOR.apply("", List.of());
        assertEquals("", r.text());
        assertEquals(0, r.removedBlocks());
    }

    @Test
    void nfcAndNfdForms_areNotTreatedAsDuplicates() {
        String composed = "caf\u00e9 ".repeat(12);
        String decomposed = "cafe\u0301 ".repeat(12);
        assertEquals(0, ELIMINATOR.apply(composed + "\n\n" + decomposed, List.of()).removedBlocks());
    }
}
