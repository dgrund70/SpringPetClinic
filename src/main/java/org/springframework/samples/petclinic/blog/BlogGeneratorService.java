package org.springframework.samples.petclinic.blog;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.samples.petclinic.blog.agents.EditorAgent;
import org.springframework.samples.petclinic.blog.agents.ResearchAgent;
import org.springframework.samples.petclinic.blog.agents.SEOAgent;
import org.springframework.samples.petclinic.blog.agents.WriterAgent;

import javax.annotation.PostConstruct;
import java.util.logging.Logger;

/**
 * Orchestrates the multi-agent blog generation pipeline for morphe.eu.
 *
 * Pipeline:
 *   1. ResearchAgent  — gathers structured topic research
 *   2. WriterAgent    — writes the full draft based on research
 *   3. EditorAgent    — refines grammar, clarity, tone and brand fit
 *   4. SEOAgent       — optimizes for search engines and produces final metadata
 */
@Service
public class BlogGeneratorService {

    private static final Logger logger = Logger.getLogger(BlogGeneratorService.class.getName());

    @Value("${anthropic.api.key:${ANTHROPIC_API_KEY:}}")
    private String apiKey;

    private AnthropicClient client;
    private ResearchAgent researchAgent;
    private WriterAgent writerAgent;
    private EditorAgent editorAgent;
    private SEOAgent seoAgent;

    @PostConstruct
    public void init() {
        if (apiKey != null && !apiKey.isEmpty()) {
            client = AnthropicOkHttpClient.builder()
                .apiKey(apiKey)
                .build();
        } else {
            client = AnthropicOkHttpClient.fromEnv();
        }
        researchAgent = new ResearchAgent(client);
        writerAgent   = new WriterAgent(client);
        editorAgent   = new EditorAgent(client);
        seoAgent      = new SEOAgent(client);

        logger.info("BlogGeneratorService initialized with 4 agents.");
    }

    /**
     * Runs the full multi-agent pipeline and returns a populated BlogPost.
     *
     * @param request the generation parameters
     * @return a fully generated and SEO-optimized BlogPost
     */
    public BlogPost generate(BlogGeneratorRequest request) {
        String topic          = request.getTopic();
        String targetAudience = request.getTargetAudience();
        String tone           = request.getTone();
        String language       = request.getLanguage();

        BlogPost post = new BlogPost(topic);

        // Stage 1: Research
        logger.info("=== Stage 1: Research ===");
        String researchNotes = researchAgent.research(topic, targetAudience, tone, language);
        post.setResearchNotes(researchNotes);

        // Stage 2: Write
        logger.info("=== Stage 2: Write ===");
        String draft = writerAgent.write(topic, researchNotes, targetAudience, tone, language);
        post.setDraft(draft);

        // Stage 3: Edit
        logger.info("=== Stage 3: Edit ===");
        String editedContent = editorAgent.edit(draft, topic, targetAudience, tone, language);
        post.setEditedContent(editedContent);

        // Stage 4: SEO Optimization
        logger.info("=== Stage 4: SEO Optimization ===");
        SEOAgent.SEOResult seoResult = seoAgent.optimize(editedContent, topic, language);

        post.setTitle(seoResult.getTitle());
        post.setMetaDescription(seoResult.getMetaDescription());
        post.setKeywords(seoResult.getKeywords());
        post.setSlug(seoResult.getSlug());
        post.setFinalContent(seoResult.getOptimizedContent());

        logger.info("=== Blog generation complete: \"" + post.getTitle() + "\" ===");
        return post;
    }
}
