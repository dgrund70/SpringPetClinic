package org.springframework.samples.petclinic.blog.agents;

import com.anthropic.client.AnthropicClient;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.Model;
import com.anthropic.models.messages.ThinkingConfigAdaptive;

import java.util.logging.Logger;

/**
 * Base class for all blog generation agents.
 * Each agent uses Claude Opus 4.6 with adaptive thinking.
 */
public abstract class BaseAgent {

    protected final Logger logger = Logger.getLogger(getClass().getName());
    protected final AnthropicClient client;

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
     */
    protected String callClaude(String systemPrompt, String userMessage) {
        logger.info("[" + getAgentName() + "] Calling Claude Opus 4.6...");

        MessageCreateParams params = MessageCreateParams.builder()
            .model(Model.CLAUDE_OPUS_4_6)
            .maxTokens(8192L)
            .thinking(ThinkingConfigAdaptive.builder().build())
            .system(systemPrompt)
            .addUserMessage(userMessage)
            .build();

        Message response = client.messages().create(params);

        StringBuilder result = new StringBuilder();
        response.content().stream()
            .flatMap(block -> block.text().stream())
            .forEach(textBlock -> result.append(textBlock.text()));

        logger.info("[" + getAgentName() + "] Response received (" + result.length() + " chars).");
        return result.toString().trim();
    }

    public abstract String getAgentName();
}
