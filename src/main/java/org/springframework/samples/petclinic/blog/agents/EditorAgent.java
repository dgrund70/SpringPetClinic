package org.springframework.samples.petclinic.blog.agents;

import com.anthropic.client.AnthropicClient;

/**
 * Editor Agent — third stage of the pipeline.
 *
 * Reviews the blog draft and improves clarity, grammar, flow, and consistency
 * of tone. Ensures the content fits the morphe.eu brand voice.
 */
public class EditorAgent extends BaseAgent {

    private static final String SYSTEM_PROMPT =
        MORPHE_CONTEXT + "\n\n" +
        "Jij bent de Editor Agent. Je taak is om een concept-blogbericht te reviewen en te verbeteren.\n\n" +
        "Verbeter de volgende aspecten:\n" +
        "1. **Grammatica en spelling** — corrigeer alle fouten\n" +
        "2. **Helderheid** — maak complexe zinnen toegankelijker\n" +
        "3. **Doorstroming** — zorg voor vloeiende overgangen tussen paragrafen\n" +
        "4. **Consistentie** — uniforme toon, stijl en aanspreekvormen door het hele artikel\n" +
        "5. **Merkidentiteit** — de tekst moet passen bij morphe.eu (professioneel, modern, betrouwbaar)\n" +
        "6. **Structuur** — kopteksten, alinea-lengte en opmaak optimaliseren\n" +
        "7. **Engagement** — zorg dat de openingszin en conclusie sterk zijn\n\n" +
        "Geef uitsluitend de verbeterde volledige tekst terug in Markdown-formaat, " +
        "zonder uitleg of commentaar.";

    public EditorAgent(AnthropicClient client) {
        super(client);
    }

    /**
     * Edits and refines the draft blog post.
     *
     * @param draft          the raw draft from WriterAgent
     * @param topic          the blog topic for context
     * @param targetAudience the intended audience
     * @param tone           the desired tone
     * @param language       the output language
     * @return the polished blog post in Markdown
     */
    public String edit(String draft, String topic, String targetAudience,
                       String tone, String language) {
        String userMessage = String.format(
            "Onderwerp: %s\n" +
            "Doelgroep: %s\n" +
            "Gewenste toon: %s\n" +
            "Taal: %s\n\n" +
            "=== CONCEPT BLOGBERICHT ===\n%s\n=== EINDE CONCEPT ===\n\n" +
            "Redigeer en verbeter dit blogbericht. Retourneer alleen de verbeterde tekst " +
            "in Markdown-formaat.",
            topic, targetAudience, tone, language, draft
        );

        return callClaude(SYSTEM_PROMPT, userMessage);
    }

    @Override
    public String getAgentName() {
        return "EditorAgent";
    }
}
