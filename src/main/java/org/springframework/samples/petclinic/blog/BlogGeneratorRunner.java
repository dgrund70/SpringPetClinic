package org.springframework.samples.petclinic.blog;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.Logger;

/**
 * Optional CLI runner — activated by setting:
 *   blog.generator.run=true
 *
 * Usage:
 *   java -jar app.jar \
 *     --blog.generator.run=true \
 *     --blog.generator.topic="De toekomst van AI in marketing" \
 *     --blog.generator.audience="marketingprofessionals" \
 *     --blog.generator.tone="professioneel en inspirerend" \
 *     --blog.generator.language=Dutch \
 *     --blog.generator.output=./generated-blogs
 *
 * The generated blog post is saved as a Markdown file in the output directory.
 */
@Component
@ConditionalOnProperty(name = "blog.generator.run", havingValue = "true")
public class BlogGeneratorRunner implements CommandLineRunner {

    private static final Logger logger = Logger.getLogger(BlogGeneratorRunner.class.getName());

    private final BlogGeneratorService blogGeneratorService;

    // CLI parameters with defaults
    private String topic;
    private String audience;
    private String tone;
    private String language;
    private String outputDir;

    public BlogGeneratorRunner(BlogGeneratorService blogGeneratorService,
                               @org.springframework.beans.factory.annotation.Value("${blog.generator.topic:De voordelen van innovatie voor bedrijven}") String topic,
                               @org.springframework.beans.factory.annotation.Value("${blog.generator.audience:ondernemers en managers}") String audience,
                               @org.springframework.beans.factory.annotation.Value("${blog.generator.tone:professioneel en informatief}") String tone,
                               @org.springframework.beans.factory.annotation.Value("${blog.generator.language:Dutch}") String language,
                               @org.springframework.beans.factory.annotation.Value("${blog.generator.output:./generated-blogs}") String outputDir) {
        this.blogGeneratorService = blogGeneratorService;
        this.topic     = topic;
        this.audience  = audience;
        this.tone      = tone;
        this.language  = language;
        this.outputDir = outputDir;
    }

    @Override
    public void run(String... args) throws Exception {
        logger.info("=== morphe.eu Multi-Agent Blog Generator ===");
        logger.info("Topic: " + topic);
        logger.info("Audience: " + audience);
        logger.info("Tone: " + tone);
        logger.info("Language: " + language);
        logger.info("Output: " + outputDir);

        BlogGeneratorRequest request = new BlogGeneratorRequest();
        request.setTopic(topic);
        request.setTargetAudience(audience);
        request.setTone(tone);
        request.setLanguage(language);

        BlogPost post = blogGeneratorService.generate(request);

        saveToFile(post);

        System.out.println("\n====================================");
        System.out.println("Blog gegenereerd voor morphe.eu!");
        System.out.println("Titel:       " + post.getTitle());
        System.out.println("Slug:        " + post.getSlug());
        System.out.println("Keywords:    " + post.getKeywords());
        System.out.println("Meta:        " + post.getMetaDescription());
        System.out.println("====================================\n");
    }

    private void saveToFile(BlogPost post) throws IOException {
        Path dir = Paths.get(outputDir);
        Files.createDirectories(dir);

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        String slug = (post.getSlug() != null && !post.getSlug().isEmpty())
            ? post.getSlug()
            : post.getTopic().toLowerCase().replaceAll("[^a-z0-9]+", "-");
        String filename = timestamp + "-" + slug + ".md";
        Path outputPath = dir.resolve(filename);

        StringBuilder content = new StringBuilder();
        content.append("---\n");
        content.append("title: \"").append(safe(post.getTitle())).append("\"\n");
        content.append("description: \"").append(safe(post.getMetaDescription())).append("\"\n");
        content.append("keywords: [").append(String.join(", ", post.getKeywords() != null ? post.getKeywords() : java.util.Collections.emptyList())).append("]\n");
        content.append("slug: \"").append(safe(post.getSlug())).append("\"\n");
        content.append("date: ").append(post.getGeneratedAt().format(DateTimeFormatter.ISO_LOCAL_DATE)).append("\n");
        content.append("site: morphe.eu\n");
        content.append("---\n\n");
        content.append(post.getFinalContent());

        Files.writeString(outputPath, content.toString());
        logger.info("Blog opgeslagen: " + outputPath.toAbsolutePath());
    }

    private String safe(String s) {
        return s != null ? s.replace("\"", "\\\"") : "";
    }
}
