package org.springframework.samples.petclinic.blog;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Represents a fully generated blog post for morphe.eu.
 * Produced by the multi-agent pipeline: Research → Write → Edit → SEO.
 */
public class BlogPost {

    private String topic;
    private String title;
    private String metaDescription;
    private List<String> keywords;
    private String researchNotes;
    private String draft;
    private String editedContent;
    private String finalContent;
    private String slug;
    private LocalDateTime generatedAt;

    public BlogPost(String topic) {
        this.topic = topic;
        this.generatedAt = LocalDateTime.now();
    }

    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMetaDescription() { return metaDescription; }
    public void setMetaDescription(String metaDescription) { this.metaDescription = metaDescription; }

    public List<String> getKeywords() { return keywords; }
    public void setKeywords(List<String> keywords) { this.keywords = keywords; }

    public String getResearchNotes() { return researchNotes; }
    public void setResearchNotes(String researchNotes) { this.researchNotes = researchNotes; }

    public String getDraft() { return draft; }
    public void setDraft(String draft) { this.draft = draft; }

    public String getEditedContent() { return editedContent; }
    public void setEditedContent(String editedContent) { this.editedContent = editedContent; }

    public String getFinalContent() { return finalContent; }
    public void setFinalContent(String finalContent) { this.finalContent = finalContent; }

    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }

    public LocalDateTime getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(LocalDateTime generatedAt) { this.generatedAt = generatedAt; }
}
