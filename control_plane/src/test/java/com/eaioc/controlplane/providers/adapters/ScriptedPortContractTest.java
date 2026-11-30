package com.eaioc.controlplane.providers.adapters;

import com.eaioc.controlplane.providers.adapters.AdapterContractFixture.Reply.Kind;
import com.eaioc.controlplane.providers.adapters.ExecutionFailureException.Classification;
import java.util.ArrayList;
import java.util.List;

/**
 * Runs the shared adapter contract against the deterministic test double. It demonstrates only that the
 * shared assertions carry no vendor dependency: they compile and run against a vendor-free port. It is NOT
 * independent evidence of adapter correctness, because the double's failure steps are scripted to the very
 * classification the assertions expect. Kinds and conventions the double cannot honestly represent (a
 * response without usage, the U1 conventions) are skipped, not passed.
 */
class ScriptedPortContractTest extends AbstractExecutionPortContract {

    private static final class Fixture implements AdapterContractFixture {
        private final List<ScriptedExecutionPort> ports = new ArrayList<>();

        @Override
        public String providerId() {
            return "scripted-provider";
        }

        @Override
        public ExecutionPort portReplying(Reply reply) {
            ScriptedExecutionPort.Step step = switch (reply.kind()) {
                case SUCCESS -> ScriptedExecutionPort.respond(reply.content(),
                    new ExecutionUsage(reply.inputTokens(), reply.outputTokens(), reply.cachedInputTokens(), null));
                case UNPARSEABLE, PROVIDER_ERROR_RESPONSE ->
                    ScriptedExecutionPort.failClassified(Classification.OUTCOME_UNCERTAIN);
                case TIMEOUT -> ScriptedExecutionPort.failTimeout();
                case CONNECTION_NEVER_ESTABLISHED ->
                    ScriptedExecutionPort.failClassified(Classification.DEFINITELY_NOT_EXECUTED);
                case USAGE_ABSENT -> throw new IllegalStateException("unsupported: see supports()");
            };
            ScriptedExecutionPort port = ScriptedExecutionPort.script(step);
            ports.add(port);
            return port;
        }

        @Override
        public int providerAttempts() {
            return ports.stream().mapToInt(ScriptedExecutionPort::callCount).sum();
        }

        @Override
        public boolean supports(Kind kind) {
            return kind != Kind.USAGE_ABSENT;
        }

        @Override
        public boolean refusesForeignProviderIds() {
            return false;
        }

        @Override
        public boolean classifiesNeverEstablishedConnectionAsNotExecuted() {
            return false; // scripted by construction: asserting it would be circular
        }
    }

    @Override
    protected AdapterContractFixture fixture() {
        return new Fixture();
    }
}
