package com.eaioc.controlplane.policy.context_policy;

import static com.eaioc.controlplane.policy.context_policy.PreExecutionFixtures.MODEL;
import static com.eaioc.controlplane.policy.context_policy.PreExecutionFixtures.PROVIDER;
import static com.eaioc.controlplane.policy.context_policy.PreExecutionFixtures.SECRET;
import static com.eaioc.controlplane.policy.context_policy.PreExecutionFixtures.fixedTokenizer;
import static com.eaioc.controlplane.policy.context_policy.PreExecutionFixtures.input;
import static com.eaioc.controlplane.policy.context_policy.PreExecutionFixtures.plainPricing;
import static com.eaioc.controlplane.policy.context_policy.PreExecutionFixtures.pricingSource;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.eaioc.controlplane.providers.profiles.AssemblyPhase;
import com.eaioc.controlplane.providers.profiles.ProviderBoundInput;
import com.eaioc.controlplane.providers.profiles.TokenBoundClass;
import java.util.List;
import java.math.BigDecimal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

/**
 * REM-P0.4.B-01 tests for {@link CostReconciler}: estimate versus actual, with the actual taken from
 * the caller's in-process measurement (Q11). The reconciler reads no ledger; an unavailable actual
 * stays unavailable and is never zero.
 */
class CostReconcilerTest {

    private ListAppender<ILoggingEvent> logs;
    private Logger log;
    private final CostReconciler reconciler = new CostReconciler();

    @BeforeEach
    void attach() {
        log = (Logger) LoggerFactory.getLogger(CostReconciler.class);
        logs = new ListAppender<>();
        logs.start();
        log.addAppender(logs);
    }

    @AfterEach
    void detach() {
        log.detachAppender(logs);
    }

    /** An ESTABLISHED estimate of exactly 0.0105 USD. */
    private static CostEstimate established() {
        return PreExecutionFixtures.estimator(pricingSource(plainPricing()),
                fixedTokenizer(1000, TokenBoundClass.CERTIFIED_UPPER_BOUND))
            .estimate(PROVIDER, MODEL, input(), 500, null, null);
    }

    private static BigDecimal d(String value) {
        return new BigDecimal(value);
    }

    private CostReconciliation reconcile(CostEstimate est, ActualCost actual, BigDecimal cap) {
        return reconciler.reconcile("tenant-a", "request-1", est, actual, cap);
    }

    @Test
    void actualBelowOrEqualToTheEstimateIsWithinEstimate() {
        CostReconciliation below = reconcile(established(), ActualCost.usd(d("0.0100"), "in-process"), null);
        CostReconciliation equal = reconcile(established(), ActualCost.usd(d("0.0105"), "in-process"), null);

        assertEquals(CostReconciliation.Status.WITHIN_ESTIMATE, below.status());
        assertEquals(CostReconciliation.Status.WITHIN_ESTIMATE, equal.status());
        assertNull(below.overrunUsd());
        assertEquals(0, d("0.0105").compareTo(below.estimatedUsd()));
        assertEquals("pv-1", below.pricingVersion());
    }

    @Test
    void actualAboveTheEstimateIsAnOverrunWithTheDifference() {
        CostReconciliation r = reconcile(established(), ActualCost.usd(d("0.0125"), "in-process"), null);

        assertEquals(CostReconciliation.Status.EXCEEDED_ESTIMATE, r.status());
        assertEquals(0, d("0.0020").compareTo(r.overrunUsd()));
        assertNull(r.exceededCap(), "no cap was supplied, so cap compliance is unknown, not false");
    }

    @Test
    void capComplianceIsReportedWhenACapIsSupplied() {
        assertEquals(Boolean.FALSE,
            reconcile(established(), ActualCost.usd(d("0.0100"), "x"), d("0.0100")).exceededCap(), "equal to the cap is not over it");
        assertEquals(Boolean.TRUE,
            reconcile(established(), ActualCost.usd(d("0.0101"), "x"), d("0.0100")).exceededCap());
    }

    @Test
    void anUnavailableActualStaysUnavailableAndIsNeverZero() {
        CostReconciliation r = reconcile(established(), ActualCost.unavailable(), d("1"));

        assertEquals(CostReconciliation.Status.ACTUAL_UNAVAILABLE, r.status());
        assertNull(r.actualUsd());
        assertNull(r.overrunUsd());
        assertNull(r.exceededCap());
        assertFalse(ActualCost.unavailable().isAvailable());
    }

    @Test
    void aNonUsdActualIsNotComparedToAUsdEstimate() {
        CostReconciliation r = reconcile(established(), new ActualCost(d("0.01"), "EUR", "in-process"), d("1"));

        assertEquals(CostReconciliation.Status.CURRENCY_NOT_COMPARABLE, r.status());
        assertNull(r.actualUsd());
        assertNull(r.exceededCap());
    }

    @Test
    void anEstimateThatWasNeverEstablishedIsReportedNotCompared() {
        CostEstimate none = PreExecutionFixtures.estimator(pricingSource(), fixedTokenizer(10, TokenBoundClass.EXACT_FOR_MODEL))
            .estimate(PROVIDER, MODEL, input(), 5, null, null);
        CostEstimate advisory = PreExecutionFixtures.estimator(pricingSource(plainPricing()), fixedTokenizer(10, TokenBoundClass.APPROXIMATE))
            .estimate(PROVIDER, MODEL, input(), 5, null, null);

        CostReconciliation rNone = reconcile(none, ActualCost.usd(d("2"), "x"), d("1"));
        CostReconciliation rAdvisory = reconcile(advisory, ActualCost.usd(d("0.0001"), "x"), d("1"));

        assertEquals(CostReconciliation.Status.ESTIMATE_NOT_ESTABLISHED, rNone.status());
        assertNull(rNone.estimatedUsd());
        assertEquals(Boolean.TRUE, rNone.exceededCap(), "the actual is still checked against the cap");
        assertEquals(CostReconciliation.Status.ESTIMATE_NOT_ESTABLISHED, rAdvisory.status());
        assertEquals(Boolean.FALSE, rAdvisory.exceededCap());
    }

    @Test
    void anActualCostCannotBeNegative() {
        assertThrows(IllegalArgumentException.class, () -> ActualCost.usd(d("-0.01"), "x"));
        assertThrows(NullPointerException.class, () -> ActualCost.usd(null, "x"));
    }

    @Test
    void reconcilingNeedsEveryIdentifierAndInput() {
        assertThrows(NullPointerException.class, () -> reconciler.reconcile(null, "r", established(), ActualCost.unavailable(), null));
        assertThrows(NullPointerException.class, () -> reconciler.reconcile("t", null, established(), ActualCost.unavailable(), null));
        assertThrows(NullPointerException.class, () -> reconciler.reconcile("t", "r", null, ActualCost.unavailable(), null));
        assertThrows(NullPointerException.class, () -> reconciler.reconcile("t", "r", established(), null, null));
    }

    @Test
    void everyCallLogsOneLineWithIdentifiersAndNoContent() {
        reconcile(established(), ActualCost.usd(d("0.0100"), SECRET), null);
        reconcile(established(), ActualCost.usd(d("0.0200"), "in-process"), d("0.0150"));

        assertEquals(2, logs.list.size());
        for (ILoggingEvent event : logs.list) {
            String line = event.getFormattedMessage();
            assertFalse(line.contains(SECRET), line);
            assertTrue(line.contains("tenant_id=tenant-a"), line);
            assertTrue(line.contains("request_id=request-1"), line);
            assertTrue(line.contains("event_type=COST_RECONCILED"), line);
        }
        assertEquals(Level.INFO, logs.list.get(0).getLevel());
        assertEquals(Level.WARN, logs.list.get(1).getLevel(), "an overrun is logged as a warning");
    }

    @Test
    void anAdvisoryEstimateIsNeverSurfacedAsAnEstimateInAnyBranch() {
        CostEstimate advisory = PreExecutionFixtures.estimator(pricingSource(plainPricing()), fixedTokenizer(10, TokenBoundClass.APPROXIMATE))
            .estimate(PROVIDER, MODEL, input(), 5, null, null);
        assertEquals(CostEstimate.Status.ADVISORY, advisory.status());
        assertTrue(advisory.totalUsd() != null, "the advisory figure exists on the estimate itself");

        CostReconciliation unavailable = reconcile(advisory, ActualCost.unavailable(), null);
        CostReconciliation otherCurrency = reconcile(advisory, new ActualCost(d("0.01"), "EUR", "x"), null);
        CostReconciliation compared = reconcile(advisory, ActualCost.usd(d("0.01"), "x"), null);

        assertEquals(CostReconciliation.Status.ACTUAL_UNAVAILABLE, unavailable.status());
        assertNull(unavailable.estimatedUsd());
        assertEquals(CostReconciliation.Status.CURRENCY_NOT_COMPARABLE, otherCurrency.status());
        assertNull(otherCurrency.estimatedUsd());
        assertEquals(CostReconciliation.Status.ESTIMATE_NOT_ESTABLISHED, compared.status());
        assertNull(compared.estimatedUsd());
    }

    @Test
    void theEstimatePhaseIsCarriedSoAPreAssemblyEstimateIsNotTakenForACompleteBound() {
        ProviderBoundInput post = new ProviderBoundInput(AssemblyPhase.POST_ASSEMBLY, "", "", "x", "ctx", List.of(), 0);
        CostEstimate postEstimate = PreExecutionFixtures.estimator(pricingSource(plainPricing()),
                fixedTokenizer(1000, TokenBoundClass.CERTIFIED_UPPER_BOUND)).estimate(PROVIDER, MODEL, post, 500, null, null);

        assertEquals(AssemblyPhase.PRE_ASSEMBLY,
            reconcile(established(), ActualCost.usd(d("0.01"), "x"), null).estimatePhase());
        assertEquals(AssemblyPhase.POST_ASSEMBLY,
            reconcile(postEstimate, ActualCost.usd(d("0.01"), "x"), null).estimatePhase());
    }

    @Test
    void theCallerCorrelationIdIsLoggedWhenSuppliedAndTheRequestIdIsTheDocumentedDefault() {
        reconciler.reconcile("tenant-a", "request-1", "corr-xyz", established(), ActualCost.usd(d("0.01"), "x"), null);
        reconcile(established(), ActualCost.usd(d("0.01"), "x"), null);

        assertTrue(logs.list.get(0).getFormattedMessage().contains("correlation_id=corr-xyz"));
        assertTrue(logs.list.get(1).getFormattedMessage().contains("correlation_id=request-1"));
        assertThrows(NullPointerException.class, () -> reconciler.reconcile(
            "tenant-a", "request-1", (String) null, established(), ActualCost.unavailable(), null));
    }

}
