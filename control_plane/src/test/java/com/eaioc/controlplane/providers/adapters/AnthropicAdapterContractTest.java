package com.eaioc.controlplane.providers.adapters;

import com.eaioc.controlplane.providers.adapters.AdapterContractFixture.Reply.Kind;
import com.eaioc.controlplane.providers.adapters.anthropic.AnthropicConfig;
import com.eaioc.controlplane.providers.adapters.anthropic.AnthropicMessagesExecutionPort;
import com.eaioc.controlplane.providers.adapters.anthropic.HttpTransport;
import java.net.URI;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Runs the shared adapter contract against the Anthropic adapter, with no network: a scripted
 * {@link HttpTransport} stands in for the provider. Every Anthropic-specific detail (wire bodies, the
 * 500 status) lives in this fixture; the shared assertions know none of it.
 */
class AnthropicAdapterContractTest extends AbstractExecutionPortContract {

    private static final class Fixture implements AdapterContractFixture {
        private final AtomicInteger attempts = new AtomicInteger();

        @Override
        public String providerId() {
            return AnthropicMessagesExecutionPort.PROVIDER_ID;
        }

        @Override
        public ExecutionPort portReplying(Reply reply) {
            HttpTransport transport = (uri, headers, body, timeoutMs) -> {
                attempts.incrementAndGet();
                return switch (reply.kind()) {
                    case SUCCESS -> new HttpTransport.Response(200, successBody(reply));
                    case USAGE_ABSENT -> new HttpTransport.Response(200,
                        "{\"content\":[{\"type\":\"text\",\"text\":\"x\"}],\"stop_reason\":\"end_turn\"}");
                    case UNPARSEABLE -> new HttpTransport.Response(200, "not json at all");
                    case PROVIDER_ERROR_RESPONSE -> new HttpTransport.Response(500, "{}");
                    case TIMEOUT -> throw new HttpTransport.TransportTimeoutException();
                    case CONNECTION_NEVER_ESTABLISHED -> throw new HttpTransport.ConnectionNotEstablishedException();
                };
            };
            return new AnthropicMessagesExecutionPort(
                new AnthropicConfig(URI.create("https://api.example.test"), "sk-test-FAKE-CONTRACT-KEY", "2023-06-01",
                    256, 1000),
                transport);
        }

        private static String successBody(Reply r) {
            String cache = r.cachedInputTokens() == null ? "" : ",\"cache_read_input_tokens\":" + r.cachedInputTokens();
            return "{\"content\":[{\"type\":\"text\",\"text\":\"" + r.content() + "\"}],\"stop_reason\":\"end_turn\","
                + "\"usage\":{\"input_tokens\":" + r.inputTokens() + ",\"output_tokens\":" + r.outputTokens() + cache + "}}";
        }

        @Override
        public int providerAttempts() {
            return attempts.get();
        }

        @Override
        public boolean supports(Kind kind) {
            return true;
        }

        @Override
        public boolean refusesForeignProviderIds() {
            return true;
        }

        @Override
        public boolean classifiesNeverEstablishedConnectionAsNotExecuted() {
            return true;
        }
    }

    @Override
    protected AdapterContractFixture fixture() {
        return new Fixture();
    }
}
