package com.eaioc.controlplane.application;

import com.eaioc.controlplane.accounting.ledger.CostLedgerStore;
import com.eaioc.controlplane.accounting.ledger.LedgerCostReporter;
import com.eaioc.controlplane.accounting.measurement.ExecutionLedgerWriter;
import com.eaioc.controlplane.accounting.measurement.ExecutionMeasurementStore;
import com.eaioc.controlplane.benchmarking.BaselineRunner;
import com.eaioc.controlplane.policy.context_policy.PolicyBudgetEnforcer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Import;

/**
 * Production composition root ({@code REM-P0.6.C-01}, Q6; implementation remediation for
 * {@code SOURCE-GAP-EXECPLAN-40}, which this class does <b>not</b> close).
 *
 * <p>No component scanning: the six existing {@code @Component} classes are imported by name and
 * {@link ControlPlaneConfiguration} registers the rest explicitly, so nothing in the test tree can be
 * picked up by scanning. No web starter, no REST endpoint, no public API. With no provider
 * configured the application starts and the central layer refuses execution fail closed.
 */
@SpringBootConfiguration
@EnableAutoConfiguration
@Import({
    ControlPlaneConfiguration.class,
    CostLedgerStore.class,
    LedgerCostReporter.class,
    ExecutionLedgerWriter.class,
    ExecutionMeasurementStore.class,
    PolicyBudgetEnforcer.class,
    BaselineRunner.class
})
public class EaiocApplication {

    public static void main(String[] args) {
        SpringApplication.run(EaiocApplication.class, args);
    }
}
