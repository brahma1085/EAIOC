package com.eaioc.controlplane.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.eaioc.controlplane.core.schemas.ControlPlaneRequest;
import com.eaioc.controlplane.core.schemas.LatencyRequirements;
import com.eaioc.controlplane.core.schemas.QualityRequirements;
import com.eaioc.controlplane.core.schemas.RequestType;
import com.eaioc.controlplane.core.schemas.SecurityClassification;
import com.eaioc.controlplane.pipeline.t1_context.sanitizer.Sanitizer;
import com.eaioc.controlplane.pipeline.t1_context.sanitizer.SanitizerOutput;
import com.eaioc.controlplane.policy.context_policy.BudgetEnforcementResult;
import com.eaioc.controlplane.prompt_assembler.AssembledPrompt;
import com.eaioc.controlplane.prompt_assembler.PromptAssembler;
import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Duplicate-block elimination is an explicit opt-in: off by default, on only by its property. */
class DuplicateBlockActivationTest {

    private static final String BLOCK = "java.lang.IllegalStateException: connection pool exhausted while "
        + "acquiring a connection for tenant-a (waited 30000 ms)";

    private static final org.springframework.beans.factory.ObjectProvider<
            com.eaioc.controlplane.prompt_assembler.DuplicateBlockDecisionSink> NO_SINK =
        new org.springframework.beans.factory.support.DefaultListableBeanFactory()
            .getBeanProvider(com.eaioc.controlplane.prompt_assembler.DuplicateBlockDecisionSink.class);

    private static String suffixFor(PromptAssembler assembler) {
        ControlPlaneRequest req = new ControlPlaneRequest(
            "1.0.0", "req-act-1", "corr-act-1", "tenant-act", "org-act",
            "app-act", null, null, null, "task-act", null, 0,
            RequestType.GENERIC_LLM,
            BLOCK + "\n\n" + BLOCK, null, null, null,
            new QualityRequirements(0.9, QualityRequirements.QualityTier.STANDARD, false, true),
            new LatencyRequirements(2000, 500, true),
            null,
            new SecurityClassification(SecurityClassification.Level.INTERNAL, false, null, null),
            null, null,
            false,
            Map.of(), Instant.parse("2026-11-30T00:00:00Z"), null);
        SanitizerOutput sanitized = new Sanitizer().sanitize(req);
        AssembledPrompt out = assembler.assemble(req, sanitized, BudgetEnforcementResult.ok());
        return out.volatileSuffix();
    }

    private static int occurrences(String text) {
        int n = 0;
        for (int i = text.indexOf(BLOCK); i >= 0; i = text.indexOf(BLOCK, i + BLOCK.length())) {
            n++;
        }
        return n;
    }

    @Test
    void default_isOff_theUserInputIsNotOptimized() {
        assertEquals(2, occurrences(suffixFor(new ControlPlaneConfiguration().promptAssembler(false, NO_SINK))));
    }

    @Test
    void property_true_enablesTheOptimization() {
        assertEquals(1, occurrences(suffixFor(new ControlPlaneConfiguration().promptAssembler(true, NO_SINK))));
    }

    @Test
    void theDeclaredPropertyDefault_isFalse() throws Exception {
        var m = ControlPlaneConfiguration.class.getDeclaredMethod("promptAssembler", boolean.class,
            org.springframework.beans.factory.ObjectProvider.class);
        var value = m.getParameters()[0].getAnnotation(org.springframework.beans.factory.annotation.Value.class);
        assertTrue(value.value().endsWith(":false}"), "property default must be false");
    }
}
