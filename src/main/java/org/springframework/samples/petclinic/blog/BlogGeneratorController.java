package org.springframework.samples.petclinic.blog;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * REST controller for the morphe.eu multi-agent blog generator.
 *
 * POST /api/blog/generate  — run the full 4-agent pipeline
 * GET  /api/blog/health    — check service status
 */
@RestController
@RequestMapping("/api/blog")
public class BlogGeneratorController {

    private final BlogGeneratorService blogGeneratorService;

    public BlogGeneratorController(BlogGeneratorService blogGeneratorService) {
        this.blogGeneratorService = blogGeneratorService;
    }

    /**
     * Generate a complete blog post for morphe.eu using the multi-agent pipeline.
     *
     * Example request body:
     * {
     *   "topic": "De voordelen van duurzame mode",
     *   "targetAudience": "jonge professionals",
     *   "tone": "inspirerend en informatief",
     *   "language": "Dutch"
     * }
     */
    @PostMapping("/generate")
    public ResponseEntity<Map<String, Object>> generate(@RequestBody BlogGeneratorRequest request) {
        if (request.getTopic() == null || request.getTopic().trim().isEmpty()) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Het veld 'topic' is verplicht."));
        }

        BlogPost post = blogGeneratorService.generate(request);

        Map<String, Object> response = new HashMap<>();
        response.put("topic",           post.getTopic());
        response.put("title",           post.getTitle());
        response.put("metaDescription", post.getMetaDescription());
        response.put("keywords",        post.getKeywords());
        response.put("slug",            post.getSlug());
        response.put("finalContent",    post.getFinalContent());
        response.put("generatedAt",     post.getGeneratedAt().toString());

        // Include intermediate stages for transparency / debugging
        response.put("stages", Map.of(
            "researchNotes",  post.getResearchNotes(),
            "draft",          post.getDraft(),
            "editedContent",  post.getEditedContent()
        ));

        return ResponseEntity.ok(response);
    }

    /**
     * Health check endpoint.
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
            "status",  "UP",
            "service", "morphe.eu Multi-Agent Blog Generator",
            "agents",  "ResearchAgent, WriterAgent, EditorAgent, SEOAgent"
        ));
    }
}
