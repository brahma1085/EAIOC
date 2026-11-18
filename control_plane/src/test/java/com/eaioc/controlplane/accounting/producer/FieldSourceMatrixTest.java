package com.eaioc.controlplane.accounting.producer;

import static org.assertj.core.api.Assertions.assertThat;

import com.eaioc.controlplane.accounting.ledger.CostLedgerEntry;
import java.io.IOException;
import java.lang.reflect.RecordComponent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/**
 * {@code REM-P0.1.B-04} acceptance: "the matrix lists all 58 members and agrees with the entry type by
 * reflection", each member in exactly one class, the 58-field coverage gap stated in the matrix
 * (Definition of Done (2)), and the document, the enum and {@code CostLedgerEntry} agreeing.
 */
class FieldSourceMatrixTest {

    private static final Path MATRIX = Path.of("accounting", "producer", "FieldSourceMatrix.md");
    private static final Pattern ROW = Pattern.compile("^\\| `([a-z0-9_.]+)` \\| (\\w+) \\| (\\w+) \\| (.*) \\|$");

    private static String snake(String camel) {
        return camel.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toLowerCase();
    }

    private static Set<String> canonicalPathsFromTheEntryType() {
        Set<String> paths = new TreeSet<>();
        Set<String> groups = Set.of("input", "output", "cache", "model", "tools", "workflow", "cost",
            "performance", "quality");
        for (RecordComponent group : CostLedgerEntry.class.getRecordComponents()) {
            if (groups.contains(group.getName())) {
                for (RecordComponent member : group.getType().getRecordComponents()) {
                    paths.add(group.getName() + "." + snake(member.getName()));
                }
            }
        }
        return paths;
    }

    @Test
    void theTableHolds58CanonicalAnd16RetainedMembers() {
        long canonical = Arrays.stream(LedgerMember.values()).filter(LedgerMember::canonical).count();
        long retained = Arrays.stream(LedgerMember.values()).filter(m -> !m.canonical()).count();

        assertThat(canonical).isEqualTo(58);
        assertThat(retained).isEqualTo(16);
        assertThat(LedgerMember.values()).hasSize(74);
    }

    @Test
    void theCanonicalPaths_equalTheNineGroupRecordComponentsOfTheEntryType_byReflection() {
        Set<String> fromTheEntryType = canonicalPathsFromTheEntryType();
        Set<String> fromTheTable = new TreeSet<>();
        for (LedgerMember m : LedgerMember.values()) {
            if (m.canonical()) {
                fromTheTable.add(m.path());
            }
        }

        assertThat(fromTheEntryType).hasSize(58);
        assertThat(fromTheTable).isEqualTo(fromTheEntryType);
    }

    @Test
    void theRetainedPaths_areExactlyTheSixteenMeasurementBearingTopLevelComponents() {
        List<String> names = List.of(
            "baselineInputTokens", "baselineOutputTokens", "actualInputTokens", "actualOutputTokens",
            "cachedTokens", "tokensAvoidedByPruning", "tokensAvoidedByCache", "tokensAvoidedByEarlyExit",
            "optimizerOverheadTokens", "baselineCost", "actualCost", "cachedCostSaved", "optimizerCost",
            "grossSavings", "netSavings", "netSavingsPct");
        Set<String> components = new HashSet<>();
        for (RecordComponent c : CostLedgerEntry.class.getRecordComponents()) {
            components.add(c.getName());
        }
        Set<String> expected = new TreeSet<>();
        for (String n : names) {
            assertThat(components).as("%s is a CostLedgerEntry component", n).contains(n);
            expected.add(LedgerMember.RETAINED_PREFIX + snake(n));
        }
        Set<String> fromTheTable = new TreeSet<>();
        for (LedgerMember m : LedgerMember.values()) {
            if (!m.canonical()) {
                fromTheTable.add(m.path());
            }
        }

        assertThat(fromTheTable).isEqualTo(expected);
    }

    @Test
    void onlyTheTwoHd4MembersAreNullable_andOnlyCostToolIsContractAuthorizedInapplicable() {
        assertThat(Arrays.stream(LedgerMember.values()).filter(LedgerMember::nullable).map(LedgerMember::path))
            .containsExactlyInAnyOrder("model.reasoning_tokens", "cost.tool");
        assertThat(Arrays.stream(LedgerMember.values())
            .filter(m -> m.sourceClass() == FieldSourceClass.INAPPLICABLE_CONTRACT_AUTHORIZED)
            .map(LedgerMember::path)).containsExactly("cost.tool");
        assertThat(LedgerMember.MODEL_REASONING_TOKENS.sourceClass()).isEqualTo(FieldSourceClass.DIRECTLY_MEASURED);
    }

    @Test
    void everyMemberIsClassifiedExactlyOnce_andHasANote() {
        Set<String> seen = new HashSet<>();
        for (LedgerMember m : LedgerMember.values()) {
            assertThat(seen.add(m.path())).as("duplicate path %s", m.path()).isTrue();
            assertThat(m.sourceClass()).isNotNull();
            assertThat(m.note()).isNotBlank();
        }
    }

    @Test
    void theMeasurementRecordHoldsExactly57Members_underTheRecordsCapOf64() {
        long inRecord = Arrays.stream(LedgerMember.values()).filter(LedgerMember::inMeasurementRecord).count();

        assertThat(inRecord).isEqualTo(57);
        assertThat(inRecord).isLessThanOrEqualTo(64);
        // the four string members are never in the numeric record
        assertThat(Arrays.stream(LedgerMember.values()).filter(m -> m.kind() == MemberKind.LABEL)
            .noneMatch(LedgerMember::inMeasurementRecord)).isTrue();
    }

    @Test
    void theCommittedMatrixDocument_listsEveryMemberOnce_withTheEnumsKindAndClass() throws IOException {
        assertThat(MATRIX).as("run from the control_plane module").isRegularFile();
        Map<String, String[]> rows = new HashMap<>();
        Set<String> kinds = new HashSet<>();
        for (MemberKind k : MemberKind.values()) {
            kinds.add(k.name());
        }
        for (String line : Files.readAllLines(MATRIX)) {
            Matcher m = ROW.matcher(line);
            if (m.matches() && kinds.contains(m.group(2))) {
                assertThat(rows.put(m.group(1), new String[] {m.group(2), m.group(3)}))
                    .as("member %s appears twice in the matrix", m.group(1)).isNull();
            }
        }

        assertThat(rows).hasSize(74);
        for (LedgerMember member : LedgerMember.values()) {
            String[] row = rows.get(member.path());
            assertThat(row).as("matrix row for %s", member.path()).isNotNull();
            assertThat(row[0]).isEqualTo(member.kind().name());
            assertThat(row[1]).as("class of %s", member.path()).isEqualTo(member.sourceClass().name());
        }
    }

    @Test
    void theMatrixStatesTheCoverageGapAndTheRequiredDisclosures() throws IOException {
        String doc = Files.readString(MATRIX);

        assertThat(doc).contains("58-field coverage gap is stated here")
            .contains("stricter than the registered row")
            .contains("SOURCE-GAP-EXECPLAN-11").contains("SOURCE-GAP-EXECPLAN-12").contains("SOURCE-GAP-EXECPLAN-15")
            .contains("Request B").contains("Requests A")
            .contains("cache-write rate").contains("future source or decision")
            .contains("No logging is added")
            .contains("ProducedEntry.fieldProvenance()")
            .contains("Retained, non-canonical").contains("D-2")
            .contains("savings_by_stage")
            .contains("every real-input entry is `verified = false`");
    }

    @Test
    void theCoverageCountsInTheDocumentMatchTheEnum() throws IOException {
        long direct = Arrays.stream(LedgerMember.values())
            .filter(m -> m.canonical() && m.sourceClass() == FieldSourceClass.DIRECTLY_MEASURED).count();
        long derived = Arrays.stream(LedgerMember.values())
            .filter(m -> m.canonical() && m.sourceClass() == FieldSourceClass.DERIVED).count();
        long notYet = Arrays.stream(LedgerMember.values())
            .filter(m -> m.canonical() && m.sourceClass() == FieldSourceClass.NOT_YET_MEASURED).count();
        long future = Arrays.stream(LedgerMember.values())
            .filter(m -> m.canonical() && m.sourceClass() == FieldSourceClass.REQUIRES_FUTURE_SOURCE_OR_DECISION).count();

        assertThat(Files.readString(MATRIX)).contains(
            direct + " `DIRECTLY_MEASURED`, " + derived + " `DERIVED`, 1 `INAPPLICABLE_CONTRACT_AUTHORIZED`, "
                + notYet + " `NOT_YET_MEASURED`, " + future + " `REQUIRES_FUTURE_SOURCE_OR_DECISION`");
        assertThat(direct + derived).isEqualTo(10);
    }
}
