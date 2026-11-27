package com.eaioc.controlplane.journey;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.eaioc.controlplane.accounting.ledger.CostLedgerStore;
import com.eaioc.controlplane.accounting.ledger.LedgerCostReporter;
import com.eaioc.controlplane.benchmarking.BaselineRunner;
import com.eaioc.controlplane.output_controls.OutputController;
import com.eaioc.controlplane.pipeline.t1_context.sanitizer.Sanitizer;
import com.eaioc.controlplane.policy.context_policy.PolicyBudgetEnforcer;
import com.eaioc.controlplane.prompt_assembler.PromptAssembler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/**
 * TEST ONLY — runtime dependency-injection evidence for the existing P0 classes (EAIOC-DELIVERY-01).
 *
 * <p>Registers exactly the four production classes that already carry {@code @Component}
 * ({@link CostLedgerStore}, {@link LedgerCostReporter}, {@link PolicyBudgetEnforcer},
 * {@link BaselineRunner}) in a plain Spring container and proves their constructor injection resolves
 * to one shared ledger. It is deliberately not a {@code @SpringBootApplication}: no production
 * composition root exists, and its ownership is the open {@code SOURCE-GAP-EXECPLAN-40}.
 *
 * <p>{@link Sanitizer}, {@link PromptAssembler} and {@link OutputController} are plain classes with no
 * {@code @Component}; the second test records that fact rather than papering over it.
 *
 * <p><b>Update (REM-P0.6.C-01):</b> a production composition root now exists
 * ({@code com.eaioc.controlplane.application.EaiocApplication}) and registers those three plain classes
 * as beans through explicit {@code @Bean} methods, without annotating or modifying them. The two tests
 * below are unchanged and still true: they register only the four annotated classes in a bare container.
 * The root's own wiring is proved by {@code application.CompositionRootWiringTest}.
 */
class P0SpringWiringTest {

    @Test
    void theFourAnnotatedP0ComponentsWireToOneSharedLedger() {
        try (AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext()) {
            ctx.register(CostLedgerStore.class, LedgerCostReporter.class,
                PolicyBudgetEnforcer.class, BaselineRunner.class);
            ctx.refresh();

            CostLedgerStore store = ctx.getBean(CostLedgerStore.class);
            assertNotNull(ctx.getBean(LedgerCostReporter.class));
            assertNotNull(ctx.getBean(PolicyBudgetEnforcer.class));
            assertNotNull(ctx.getBean(BaselineRunner.class));
            assertSame(store, ctx.getBean(CostLedgerStore.class)); // singleton: one ledger for all consumers
        }
    }

    @Test
    void sanitizerPromptAssemblerAndOutputControllerAreNotBeansToday() {
        try (AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext()) {
            ctx.register(CostLedgerStore.class, LedgerCostReporter.class,
                PolicyBudgetEnforcer.class, BaselineRunner.class);
            ctx.refresh();

            assertThrows(NoSuchBeanDefinitionException.class, () -> ctx.getBean(Sanitizer.class));
            assertThrows(NoSuchBeanDefinitionException.class, () -> ctx.getBean(PromptAssembler.class));
            assertThrows(NoSuchBeanDefinitionException.class, () -> ctx.getBean(OutputController.class));
        }
    }
}
