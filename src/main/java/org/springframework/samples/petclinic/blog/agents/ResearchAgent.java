package org.springframework.samples.petclinic.blog.agents;

import com.anthropic.client.AnthropicClient;

/**
 * Research Agent — first stage of the pipeline.
 *
 * Analyzes the requested blog topic in the context of morphe.eu and produces
 * structured research notes: key points, target audience insights, relevant
 * sub-topics, and suggested angles for the post.
 */
public class ResearchAgent extends BaseAgent {

    private static final String SYSTEM_PROMPT =
        MORPHE_CONTEXT + "\n\n" +
        "Jij bent de Research Agent. Je taak is om diepgaand onderzoek te doen naar een gegeven " +
        "blogonderwerp en gestructureerde onderzoeksnotities te produceren. " +
        "Analyseer het onderwerp vanuit meerdere invalshoeken:\n" +
        "1. Kernboodschappen en feiten\n" +
        "2. Doelgroepinzichten (wie leest dit, wat interesseert hen?)\n" +
        "3. Relevante sub-onderwerpen en trends\n" +
        "4. Mogelijke invalshoeken of unieke perspectieven\n" +
        "5. Praktische tips of voorbeelden die de lezer waarde bieden\n\n" +
        "Geef je output als gestructureerde onderzoeksnotities in het opgegeven formaat. " +
        "Wees grondig maar beknopt.";

    public ResearchAgent(AnthropicClient client) {
        super(client);
    }

    /**
     * Researches the given topic and returns structured notes.
     *
     * @param topic          the blog topic
     * @param targetAudience the intended audience
     * @param tone           the desired tone
     * @param language       the output language
     * @return research notes as a structured string
     */
    public String research(String topic, String targetAudience, String tone, String language) {
        String userMessage = String.format(
            "Onderwerp: %s\n" +
            "Doelgroep: %s\n" +
            "Toon: %s\n" +
            "Taal van het uiteindelijke artikel: %s\n\n" +
            "Voer grondig onderzoek uit naar dit onderwerp en lever gestructureerde " +
            "onderzoeksnotities op die een schrijver kan gebruiken om een overtuigend " +
            "en informatief blogbericht te maken voor morphe.eu.",
            topic, targetAudience, tone, language
        );

        return callClaude(SYSTEM_PROMPT, userMessage);
    }

    @Override
    public String getAgentName() {
        return "ResearchAgent";
    }
}
