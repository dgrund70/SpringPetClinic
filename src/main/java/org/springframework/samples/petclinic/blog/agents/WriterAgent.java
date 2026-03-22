package org.springframework.samples.petclinic.blog.agents;

import com.anthropic.client.AnthropicClient;

/**
 * Writer Agent — second stage of the pipeline.
 *
 * Takes the structured research notes from the ResearchAgent and writes
 * a complete, engaging blog post draft for morphe.eu.
 */
public class WriterAgent extends BaseAgent {

    private static final String SYSTEM_PROMPT =
        MORPHE_CONTEXT + "\n\n" +
        "Jij bent de Writer Agent. Je taak is om op basis van onderzoeksnotities een " +
        "volledig, boeiend blogbericht te schrijven voor morphe.eu.\n\n" +
        "Volg deze structuur:\n" +
        "- Pakkende introductie (haak de lezer direct)\n" +
        "- Duidelijke H2/H3 kopteksten voor elke sectie\n" +
        "- Informatieve en waardevolle hoofdtekst\n" +
        "- Praktische tips of voorbeelden waar relevant\n" +
        "- Sterke conclusie met call-to-action\n\n" +
        "Schrijfrichtlijnen:\n" +
        "- Houd zinnen helder en toegankelijk\n" +
        "- Varieer in zinslengte voor ritme\n" +
        "- Spreek de lezer direct aan (jij/u afhankelijk van context)\n" +
        "- Vermijd jargon tenzij de doelgroep dit verwacht\n" +
        "- Streef naar 800-1200 woorden\n" +
        "- Schrijf in Markdown-formaat";

    public WriterAgent(AnthropicClient client) {
        super(client);
    }

    /**
     * Writes a blog post draft based on research notes.
     *
     * @param topic          the blog topic
     * @param researchNotes  structured notes from the ResearchAgent
     * @param targetAudience the intended audience
     * @param tone           the desired tone
     * @param language       the output language
     * @return a complete blog post draft in Markdown
     */
    public String write(String topic, String researchNotes, String targetAudience,
                        String tone, String language) {
        String userMessage = String.format(
            "Onderwerp: %s\n" +
            "Doelgroep: %s\n" +
            "Toon: %s\n" +
            "Taal: %s\n\n" +
            "=== ONDERZOEKSNOTITIES ===\n%s\n=== EINDE NOTITIES ===\n\n" +
            "Schrijf nu een volledig, boeiend blogbericht voor morphe.eu op basis van " +
            "bovenstaande onderzoeksnotities. Gebruik Markdown-opmaak.",
            topic, targetAudience, tone, language, researchNotes
        );

        return callClaude(SYSTEM_PROMPT, userMessage);
    }

    @Override
    public String getAgentName() {
        return "WriterAgent";
    }
}
