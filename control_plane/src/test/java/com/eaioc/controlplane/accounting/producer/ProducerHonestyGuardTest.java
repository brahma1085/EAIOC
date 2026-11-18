package com.eaioc.controlplane.accounting.producer;

import static com.eaioc.controlplane.accounting.producer.ProducerFixtures.fullyEvidenced;
import static com.eaioc.controlplane.accounting.producer.ProducerFixtures.maximallyFavourableReal;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.eaioc.controlplane.accounting.ledger.CostLedgerStore;
import com.eaioc.controlplane.accounting.measurement.ExecutionLedgerWriter;
import com.eaioc.controlplane.accounting.measurement.ExecutionMeasurementStore;
import com.eaioc.controlplane.accounting.measurement.Measurement;
import java.lang.reflect.Constructor;
import java.lang.reflect.Executable;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Architect pre-flight condition C1 for {@code REM-P0.1.B-04}: a production caller must not be able to
 * assert evidence the producer did not derive, so it can never obtain {@code verified = true}. Three
 * independent guards: <b>structure</b> (no public member accepts a measurement or a map; the explicit
 * channel is package-private), <b>behavior</b> (the most favourable real inputs still give
 * {@code verified = false}) and <b>semantics</b> (an estimate never verifies; a demanded verified entry on
 * unevidenced members is rejected).
 */
class ProducerHonestyGuardTest {

    private static List<Executable> publicEntryPoints(Class<?> type) {
        List<Executable> out = new ArrayList<>();
        for (Constructor<?> c : type.getDeclaredConstructors()) {
            if (Modifier.isPublic(c.getModifiers())) {
                out.add(c);
            }
        }
        for (Method m : type.getDeclaredMethods()) {
            if (Modifier.isPublic(m.getModifiers())) {
                out.add(m);
            }
        }
        return out;
    }

    @Test
    void noPublicMemberOfTheInputSurface_acceptsAMeasurementOrAMapOfValues() {
        for (Class<?> type : List.of(ExecutionEvidence.class, ExecutionEntryProducer.class, LocalMeasurements.class)) {
            for (Executable e : publicEntryPoints(type)) {
                for (Class<?> parameter : e.getParameterTypes()) {
                    assertThat(Map.class.isAssignableFrom(parameter))
                        .as("%s.%s must not accept a Map", type.getSimpleName(), e.getName()).isFalse();
                    assertThat(Measurement.class.isAssignableFrom(parameter))
                        .as("%s.%s must not accept a Measurement", type.getSimpleName(), e.getName()).isFalse();
                    assertThat(Iterable.class.isAssignableFrom(parameter))
                        .as("%s.%s must not accept a collection", type.getSimpleName(), e.getName()).isFalse();
                }
            }
        }
    }

    @Test
    void theExplicitEvidenceChannel_isPackagePrivate_andNotAPublicConstructor() throws Exception {
        Method withExplicit = ExecutionEvidence.class.getDeclaredMethod("withExplicit", Map.class, Map.class);
        assertThat(Modifier.isPublic(withExplicit.getModifiers())).isFalse();
        assertThat(Modifier.isProtected(withExplicit.getModifiers())).isFalse();
        for (Constructor<?> c : ExecutionEvidence.class.getDeclaredConstructors()) {
            assertThat(Modifier.isPublic(c.getModifiers())).as("no public constructor on ExecutionEvidence").isFalse();
        }
        assertThat(Modifier.isFinal(ExecutionEvidence.class.getModifiers())).isTrue();
    }

    @Test
    void theOutputTypes_cannotBeConstructedByProductionCallers() {
        for (Class<?> type : List.of(ProducedEntry.class, UnevidencedMemberException.class)) {
            for (Constructor<?> c : type.getDeclaredConstructors()) {
                assertThat(Modifier.isPublic(c.getModifiers())).as("%s ctor", type.getSimpleName()).isFalse();
            }
        }
    }

    @Test
    void theProducerHasNoPublicVerifiedFlagInput_andOnlyTheRealEvidenceFactoryIsPublicStatic() {
        List<String> publicStatics = Arrays.stream(ExecutionEvidence.class.getDeclaredMethods())
            .filter(m -> Modifier.isPublic(m.getModifiers()) && Modifier.isStatic(m.getModifiers()))
            .map(Method::getName).toList();
        assertThat(publicStatics).containsExactly("of");
        for (Executable e : publicEntryPoints(ExecutionEntryProducer.class)) {
            assertThat(Arrays.stream(e.getParameterTypes()).noneMatch(p -> p == boolean.class || p == Boolean.class))
                .as("no boolean 'verified' parameter on %s", e.getName()).isTrue();
        }
    }

    @Test
    void maximallyFavourableRealInputs_stillYieldAnUnverifiedEntry_neverVerified() {
        ExecutionEntryProducer producer = new ExecutionEntryProducer(
            new ExecutionLedgerWriter(new CostLedgerStore()), new ExecutionMeasurementStore());

        ProducedEntry p = producer.produce(maximallyFavourableReal("tenant-a", "r1"));

        assertThat(p.entry().verified()).isFalse();
        assertThat(p.unmeasuredMembers()).as("most members stay not measured from real inputs").hasSizeGreaterThan(40);
    }

    @Test
    void anEstimate_neverVerifies_evenWhenEveryOtherMemberIsEvidenced() {
        ExecutionEvidence real = maximallyFavourableReal("tenant-a", "r1");
        EnumMap<LedgerMember, ResolvedMember> resolved = MemberResolver.resolve(real, 0);
        Map<String, Measurement> explicit = new HashMap<>();
        Map<String, String> labels = new HashMap<>();
        for (LedgerMember m : LedgerMember.values()) {
            if (m.nullable() || resolved.get(m).evidenced()) {
                continue;
            }
            if (m.kind() == MemberKind.LABEL) {
                labels.put(m.path(), "fixture-label");
            } else if (m == LedgerMember.QUALITY_USER_TASK_SCORE) {
                explicit.put(m.path(), Measurement.estimated(new BigDecimal("0.5"), "score")); // the only estimate
            } else {
                explicit.put(m.path(), Measurement.measured(m.kind() == MemberKind.SCORE
                    ? new BigDecimal("0.5") : m.kind() == MemberKind.FLAG ? BigDecimal.ONE : BigDecimal.valueOf(3),
                    m.kind().unit()));
            }
        }
        ExecutionEvidence almost = real.withExplicit(explicit, labels);

        EnumMap<LedgerMember, ResolvedMember> all = MemberResolver.resolve(almost, 0);
        assertThat(EntryAssembler.unevidenced(all)).containsExactly("quality.user_task_score");
        assertThat(EntryAssembler.verified(all)).isFalse();
        // and the estimate is not written into the ledger field
        assertThat(EntryAssembler.assemble(almost, all).quality().userTaskScore()).isZero();
    }

    @Test
    void aFullyEvidencedFixture_isVerified_provingTheFixtureIsTheOnlyWay() {
        ExecutionEvidence full = fullyEvidenced("tenant-a", "r1", null);

        assertThat(EntryAssembler.verified(MemberResolver.resolve(full, 0))).isTrue();
        assertThat(EntryAssembler.unevidenced(MemberResolver.resolve(full, 0))).isEmpty();
    }

    @Test
    void aPlaceholderRetainedBaselineCost_blocksVerification_theStricterRuleThatProtectsTheBaselineReader() {
        // every canonical member and every other retained member is evidenced; only retained.baseline_cost is not
        ExecutionEvidence nearlyFull = fullyEvidenced("tenant-a", "r1", "retained.baseline_cost");

        EnumMap<LedgerMember, ResolvedMember> all = MemberResolver.resolve(nearlyFull, 0);

        assertThat(EntryAssembler.unevidenced(all)).containsExactly("retained.baseline_cost");
        assertThat(EntryAssembler.verified(all)).isFalse();
        assertThat(EntryAssembler.assemble(nearlyFull, all).baselineCost())
            .as("the placeholder is present, so the entry must not be verified").isZero();
    }

    @Test
    void requireVerifiedOnUnevidencedMembers_isRejectedByTheProducer() {
        ExecutionEntryProducer producer = new ExecutionEntryProducer(
            new ExecutionLedgerWriter(new CostLedgerStore()), new ExecutionMeasurementStore());

        assertThatThrownBy(() -> producer.produce(maximallyFavourableReal("tenant-a", "r1").requiringVerified()))
            .isInstanceOf(UnevidencedMemberException.class);
    }

    @Test
    void theNullableHd4Members_neverCountAgainstVerified_butAreNullNotZeroWhenUnavailable() {
        ExecutionEvidence full = fullyEvidenced("tenant-a", "r1", null);
        EnumMap<LedgerMember, ResolvedMember> all = MemberResolver.resolve(full, 0);

        assertThat(all.get(LedgerMember.COST_TOOL).evidenced()).isFalse();
        assertThat(EntryAssembler.verified(all)).isTrue();
        assertThat(EntryAssembler.assemble(full, all).cost().tool()).isNull();
    }
}
