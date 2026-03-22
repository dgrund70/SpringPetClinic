package org.springframework.samples.petclinic.blog.agents;

import com.anthropic.client.AnthropicClient;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.Model;
import com.anthropic.models.messages.ThinkingConfigAdaptive;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * SEO Agent — fourth and final stage of the pipeline.
 *
 * Optimizes the edited blog post for search engines: generates an SEO title,
 * meta description, keyword list, URL slug, and lightly enriches the content
 * with natural keyword integration for morphe.eu.
 */
public class SEOAgent extends BaseAgent {

    private static final String SYSTEM_PROMPT =
        MORPHE_CONTEXT + "\n\n" +
        "Jij bent de SEO Agent. Je taak is om een blogbericht te optimaliseren voor " +
        "zoekmachines (SEO) voor de website morphe.eu.\n\n" +
        "Lever de volgende output in dit EXACTE formaat:\n\n" +
        "SEO_TITLE: [pakkende SEO-geoptimaliseerde titel, max 60 tekens]\n" +
        "META_DESCRIPTION: [aantrekkelijke meta-omschrijving, 150-160 tekens]\n" +
        "KEYWORDS: [keyword1, keyword2, keyword3, keyword4, keyword5, keyword6]\n" +
        "SLUG: [url-slug-in-kleine-letters-met-koppeltekens]\n" +
        "CONTENT:\n[de volledig SEO-geoptimaliseerde bloginhoud in Markdown]\n\n" +
        "SEO-richtlijnen:\n" +
        "- Verwerk het primaire zoekwoord organisch in de eerste 100 woorden\n" +
        "- Gebruik zoekwoorden in minimaal 2 kopteksten\n" +
        "- Voeg alt-tekst suggesties toe voor afbeeldingen als [ALT: beschrijving]\n" +
        "- Zorg voor interne linksuggesties als [INTERNE LINK: onderwerp]\n" +
        "- Behoud de leesbaarheid — nooit keyword stuffing";

    public SEOAgent(AnthropicClient client) {
        super(client);
    }

    /**
     * Optimizes the blog post for SEO and returns a structured SEOResult.
     *
     * @param editedContent the polished content from EditorAgent
     * @param topic         the blog topic
     * @param language      the content language
     * @return SEOResult with all SEO metadata and optimized content
     */
    public SEOResult optimize(String editedContent, String topic, String language) {
        String userMessage = String.format(
            "Onderwerp: %s\n" +
            "Taal: %s\n" +
            "Website: morphe.eu\n\n" +
            "=== GEREDIGEERDE BLOGINHOUD ===\n%s\n=== EINDE INHOUD ===\n\n" +
            "Optimaliseer dit blogbericht voor SEO. Volg het opgegeven outputformaat exact.",
            topic, language, editedContent
        );

        String rawResponse = callClaude(SYSTEM_PROMPT, userMessage);
        return parseSEOResponse(rawResponse, editedContent);
    }

    private SEOResult parseSEOResponse(String response, String fallbackContent) {
        SEOResult result = new SEOResult();

        result.setTitle(extractField(response, "SEO_TITLE"));
        result.setMetaDescription(extractField(response, "META_DESCRIPTION"));
        result.setSlug(extractField(response, "SLUG"));

        String keywordsRaw = extractField(response, "KEYWORDS");
        if (keywordsRaw != null && !keywordsRaw.isEmpty()) {
            List<String> keywords = Arrays.stream(keywordsRaw.split(","))
                .map(String::trim)
                .filter(k -> !k.isEmpty())
                .collect(Collectors.toList());
            result.setKeywords(keywords);
        }

        // Extract everything after "CONTENT:\n"
        int contentIdx = response.indexOf("CONTENT:\n");
        if (contentIdx >= 0) {
            result.setOptimizedContent(response.substring(contentIdx + 9).trim());
        } else {
            result.setOptimizedContent(fallbackContent);
        }

        return result;
    }

    private String extractField(String response, String fieldName) {
        Pattern pattern = Pattern.compile("^" + fieldName + ":\\s*(.+)$", Pattern.MULTILINE);
        Matcher matcher = pattern.matcher(response);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        return "";
    }

    @Override
    public String getAgentName() {
        return "SEOAgent";
    }

    /**
     * Structured result from the SEO optimization step.
     */
    public static class SEOResult {
        private String title;
        private String metaDescription;
        private List<String> keywords;
        private String slug;
        private String optimizedContent;

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }

        public String getMetaDescription() { return metaDescription; }
        public void setMetaDescription(String metaDescription) { this.metaDescription = metaDescription; }

        public List<String> getKeywords() { return keywords; }
        public void setKeywords(List<String> keywords) { this.keywords = keywords; }

        public String getSlug() { return slug; }
        public void setSlug(String slug) { this.slug = slug; }

        public String getOptimizedContent() { return optimizedContent; }
        public void setOptimizedContent(String optimizedContent) { this.optimizedContent = optimizedContent; }
    }
}
