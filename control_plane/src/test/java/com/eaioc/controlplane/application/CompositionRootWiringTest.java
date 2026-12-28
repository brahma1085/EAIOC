package com.eaioc.controlplane.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.eaioc.controlplane.accounting.ledger.CostLedgerStore;
import com.eaioc.controlplane.accounting.measurement.ExecutionLedgerWriter;
import com.eaioc.controlplane.accounting.producer.ExecutionEntryProducer;
import com.eaioc.controlplane.output_controls.OutputController;
import com.eaioc.controlplane.pipeline.t1_context.sanitizer.Sanitizer;
import com.eaioc.controlplane.policy.context_policy.PreExecutionBudgetGate;
import com.eaioc.controlplane.prompt_assembler.PromptAssembler;
import com.eaioc.controlplane.providers.adapters.ExecutionPort;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/** Proves the production composition root's wiring, not merely that its classes exist (REM-P0.6.C-01). */
class CompositionRootWiringTest {

    @Test
    void theProductionApplicationStartsThroughSpringBootWithNoProvider() {
        SpringApplication app = new SpringApplication(EaiocApplication.class);
        app.setWebApplicationType(WebApplicationType.NONE);
        try (ConfigurableApplicationContext ctx = app.run()) {
            assertNotNull(ctx.getBean(CentralExecutionLayer.class));
            // production configuration supplies no provider: the port is absent, not defaulted
            assertTrue(ctx.getBeansOfType(ExecutionPort.class).isEmpty());
        }
    }

    @Test
    void theApplicationIsNonWebByClasspath_noInboundIngress() {
        // T44 (P1): without the setWebApplicationType(NONE) override used above, the classpath alone must deduce NONE
        assertEquals(WebApplicationType.NONE, new SpringApplication(EaiocApplication.class).getWebApplicationType());
    }

    @Test
    void allP0ComponentsAreWiredToOneSharedLedger() {
        try (AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext(EaiocApplication.class)) {
            assertNotNull(ctx.getBean(Sanitizer.class));
            assertNotNull(ctx.getBean(PromptAssembler.class));
            assertNotNull(ctx.getBean(OutputController.class));
            assertNotNull(ctx.getBean(PreExecutionBudgetGate.class));
            assertNotNull(ctx.getBean(ExecutionEntryProducer.class));
            assertNotNull(ctx.getBean(ExecutionLedgerWriter.class));
            assertEquals(1, ctx.getBeansOfType(CostLedgerStore.class).size());
            assertSame(ctx.getBean(CostLedgerStore.class), ctx.getBean(CostLedgerStore.class));
        }
    }

    @Test
    void labelledTestStandInsReplaceTheProductionDefaultsOnlyWhenSupplied() {
        try (AnnotationConfigApplicationContext ctx = ExecutionTestSupport.start(
                ExecutionTestSupport.Stand.full(com.eaioc.controlplane.providers.adapters.ScriptedExecutionPort.script()))) {
            assertEquals(1, ctx.getBeansOfType(ExecutionPort.class).size());
        }
    }
}
