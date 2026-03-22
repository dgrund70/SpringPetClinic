package org.springframework.samples.petclinic.blog;

/**
 * Request body for generating a blog post.
 */
public class BlogGeneratorRequest {

    private String topic;
    private String targetAudience;
    private String tone;
    private String language;

    public BlogGeneratorRequest() {
        this.tone = "professional and engaging";
        this.targetAudience = "general audience";
        this.language = "Dutch";
    }

    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }

    public String getTargetAudience() { return targetAudience; }
    public void setTargetAudience(String targetAudience) { this.targetAudience = targetAudience; }

    public String getTone() { return tone; }
    public void setTone(String tone) { this.tone = tone; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
}
