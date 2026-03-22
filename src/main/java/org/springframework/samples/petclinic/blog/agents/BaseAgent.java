package org.springframework.samples.petclinic.blog.agents;

import com.anthropic.client.AnthropicClient;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.Model;
import com.anthropic.models.messages.ThinkingConfigAdaptive;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.logging.Logger;

/**
 * Base class for all blog generation agents.
 * Each agent uses Claude Opus 4.6 with adaptive thinking.
 */
public abstract class BaseAgent {

    protected final Logger logger = Logger.getLogger(getClass().getName());
    protected final AnthropicClient client;

    /** Maximum time in seconds to wait for a single Claude API call. */
    private static final long CALL_TIMEOUT_SECONDS = 120;

    // morphe.eu context injected into every agent
    protected static final String MORPHE_CONTEXT =
        "Je werkt voor morphe.eu, een professionele website die zich richt op " +
        "innovatieve oplossingen, services en content voor zijn doelgroep. " +
        "De website heeft een modern, professioneel imago en richt zich op kwaliteit en expertise.";

    public BaseAgent(AnthropicClient client) {
        this.client = client;
    }

    /**
     * Sends a message to Claude Opus 4.6 with adaptive thinking and returns the text response.
     * Throws a RuntimeException if the API call exceeds CALL_TIMEOUT_SECONDS.
     */
    protected String callClaude(String systemPrompt, String userMessage) {
        long startTime = System.currentTimeMillis();
        logger.info("[" + getAgentName() + "] Calling Claude Opus 4.6... (timeout: " + CALL_TIMEOUT_SECONDS + "s)");

        MessageCreateParams params = MessageCreateParams.builder()
            .model(Model.CLAUDE_OPUS_4_6)
            .maxTokens(8192L)
            .thinking(ThinkingConfigAdaptive.builder().build())
            .system(systemPrompt)
            .addUserMessage(userMessage)
            .build();

        try {
            CompletableFuture<Message> future = CompletableFuture.supplyAsync(
                () -> client.messages().create(params)
            );

            Message response = future.get(CALL_TIMEOUT_SECONDS, TimeUnit.SECONDS);

            StringBuilder result = new StringBuilder();
            response.content().stream()
                .flatMap(block -> block.text().stream())
                .forEach(textBlock -> result.append(textBlock.text()));

            long elapsed = (System.currentTimeMillis() - startTime) / 1000;
            logger.info("[" + getAgentName() + "] Response received in " + elapsed + "s (" + result.length() + " chars).");
            return result.toString().trim();

        } catch (TimeoutException e) {
            long elapsed = (System.currentTimeMillis() - startTime) / 1000;
            logger.severe("[" + getAgentName() + "] TIMEOUT na " + elapsed + "s — API-aanroep overschreed " + CALL_TIMEOUT_SECONDS + " seconden!");
            throw new RuntimeException(
                "Claude API-aanroep time-out na " + CALL_TIMEOUT_SECONDS + "s voor agent: " + getAgentName(), e);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Claude API-aanroep onderbroken voor agent: " + getAgentName(), e);

        } catch (ExecutionException e) {
            long elapsed = (System.currentTimeMillis() - startTime) / 1000;
            logger.severe("[" + getAgentName() + "] Fout na " + elapsed + "s: " + e.getCause().getMessage());
            throw new RuntimeException("Claude API-aanroep mislukt voor agent: " + getAgentName(), e.getCause());
        }
    }

    public abstract String getAgentName();
}
