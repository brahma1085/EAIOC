package com.eaioc.controlplane.accounting.measurement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.eaioc.controlplane.accounting.ledger.MissingTenantIdException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * {@code REM-P0.1.B-03} acceptance: "The same {@code (tenant_id, request_id)} always yields the same
 * entry identity, and different tenants never collide" — plus the Failure-Path "null/blank tenant".
 */
class ExecutionEntryIdentityTest {

    @Test
    void sameTenantAndRequest_alwaysYieldTheSameIdentity() {
        String first = ExecutionEntryIdentity.entryIdFor("tenant-a", "request-1");

        for (int i = 0; i < 100; i++) {
            assertThat(ExecutionEntryIdentity.entryIdFor("tenant-a", "request-1")).isEqualTo(first);
        }
    }

    @Test
    void sameRequestIdUnderDifferentTenants_neverCollides() {
        assertThat(ExecutionEntryIdentity.entryIdFor("tenant-a", "request-1"))
            .isNotEqualTo(ExecutionEntryIdentity.entryIdFor("tenant-b", "request-1"));
    }

    @Test
    void differentRequestsOfOneTenant_haveDifferentIdentities() {
        assertThat(ExecutionEntryIdentity.entryIdFor("tenant-a", "request-1"))
            .isNotEqualTo(ExecutionEntryIdentity.entryIdFor("tenant-a", "request-2"));
    }

    @Test
    void identityIsInjective_evenWhenIdentifiersContainTheSeparator() {
        // the length prefix is what makes these distinct
        assertThat(ExecutionEntryIdentity.entryIdFor("a:b", "c"))
            .isNotEqualTo(ExecutionEntryIdentity.entryIdFor("a", "b:c"));
        assertThat(ExecutionEntryIdentity.entryIdFor("1:a", "x"))
            .isNotEqualTo(ExecutionEntryIdentity.entryIdFor("1", "a:x"));
        assertThat(ExecutionEntryIdentity.entryIdFor("a", ":b"))
            .isNotEqualTo(ExecutionEntryIdentity.entryIdFor("a:", "b"));
    }

    @Test
    void identityIsInjectiveAcrossAnAdversarialGrid() {
        List<String> tenants = List.of("a", "a:", "a:b", "1", "1:a", " a", "a ", "tenant-a", "10:abcdefghij");
        List<String> requests = List.of("r", ":r", "r:", "1:r", "b:c", "a:b:c", " r", "r ", "10:abcdefghij", "x:y");

        Set<String> seen = new HashSet<>();
        for (String tenant : tenants) {
            for (String request : requests) {
                assertThat(seen.add(ExecutionEntryIdentity.entryIdFor(tenant, request)))
                    .as("collision for (%s, %s)", tenant, request)
                    .isTrue();
            }
        }
        assertThat(seen).hasSize(tenants.size() * requests.size());
    }

    @Test
    void tenantIsTheFirstNamespaceComponent() {
        assertThat(ExecutionEntryIdentity.entryIdFor("tenant-a", "request-1"))
            .startsWith("exec-v1:8:tenant-a:")
            .endsWith(":request-1");
    }

    @Test
    void nullOrBlankTenant_isRejected_neverDefaulted() {
        assertThatThrownBy(() -> ExecutionEntryIdentity.entryIdFor(null, "request-1"))
            .isInstanceOf(MissingTenantIdException.class);
        assertThatThrownBy(() -> ExecutionEntryIdentity.entryIdFor("", "request-1"))
            .isInstanceOf(MissingTenantIdException.class);
        assertThatThrownBy(() -> ExecutionEntryIdentity.entryIdFor("   ", "request-1"))
            .isInstanceOf(MissingTenantIdException.class);
    }

    @Test
    void nullOrBlankRequestId_isRejected_neverDefaulted() {
        assertThatThrownBy(() -> ExecutionEntryIdentity.entryIdFor("tenant-a", null))
            .isInstanceOf(IllegalArgumentException.class)
            .isNotInstanceOf(MissingTenantIdException.class);
        assertThatThrownBy(() -> ExecutionEntryIdentity.entryIdFor("tenant-a", ""))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> ExecutionEntryIdentity.entryIdFor("tenant-a", "  "))
            .isInstanceOf(IllegalArgumentException.class);
    }
}
