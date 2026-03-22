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
import java.time.Duration;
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
        String resolvedKey = (apiKey != null && !apiKey.isEmpty())
            ? apiKey
            : System.getenv("ANTHROPIC_API_KEY");

        client = AnthropicOkHttpClient.builder()
            .apiKey(resolvedKey != null ? resolvedKey : "")
            .connectTimeout(Duration.ofSeconds(30))
            .readTimeout(Duration.ofMinutes(3))
            .writeTimeout(Duration.ofSeconds(30))
            .build();

        researchAgent = new ResearchAgent(client);
        writerAgent   = new WriterAgent(client);
        editorAgent   = new EditorAgent(client);
        seoAgent      = new SEOAgent(client);

        logger.info("BlogGeneratorService initialized with 4 agents " +
            "(connectTimeout=30s, readTimeout=3min, writeTimeout=30s).");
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
        long pipelineStart = System.currentTimeMillis();

        // Stage 1: Research
        long t1 = System.currentTimeMillis();
        logger.info("=== Stage 1: Research ===");
        String researchNotes = researchAgent.research(topic, targetAudience, tone, language);
        post.setResearchNotes(researchNotes);
        logger.info("=== Stage 1 klaar in " + elapsed(t1) + "s ===");

        // Stage 2: Write
        long t2 = System.currentTimeMillis();
        logger.info("=== Stage 2: Write ===");
        String draft = writerAgent.write(topic, researchNotes, targetAudience, tone, language);
        post.setDraft(draft);
        logger.info("=== Stage 2 klaar in " + elapsed(t2) + "s ===");

        // Stage 3: Edit
        long t3 = System.currentTimeMillis();
        logger.info("=== Stage 3: Edit ===");
        String editedContent = editorAgent.edit(draft, topic, targetAudience, tone, language);
        post.setEditedContent(editedContent);
        logger.info("=== Stage 3 klaar in " + elapsed(t3) + "s ===");

        // Stage 4: SEO Optimization
        long t4 = System.currentTimeMillis();
        logger.info("=== Stage 4: SEO Optimization ===");
        SEOAgent.SEOResult seoResult = seoAgent.optimize(editedContent, topic, language);
        logger.info("=== Stage 4 klaar in " + elapsed(t4) + "s ===");

        post.setTitle(seoResult.getTitle());
        post.setMetaDescription(seoResult.getMetaDescription());
        post.setKeywords(seoResult.getKeywords());
        post.setSlug(seoResult.getSlug());
        post.setFinalContent(seoResult.getOptimizedContent());

        logger.info("=== Blog generation complete: \"" + post.getTitle() + "\" — totale tijd: " + elapsed(pipelineStart) + "s ===");
        return post;
    }

    private long elapsed(long startMillis) {
        return (System.currentTimeMillis() - startMillis) / 1000;
    }
}
