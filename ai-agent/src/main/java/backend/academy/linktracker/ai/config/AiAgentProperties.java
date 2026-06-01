package backend.academy.linktracker.ai.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
@ConfigurationProperties(prefix = "ai-agent")
public class AiAgentProperties {
    private Filtering filtering = new Filtering();
    private Summarization summarization = new Summarization();
    private Prioritization prioritization = new Prioritization();
    private Grouping grouping = new Grouping();

    private Kafka kafka = new Kafka();

    public static class Kafka {
        private String rawTopic = "link.raw-updates";
        private String processedTopic = "link.processed-updates";

        public String getRawTopic() {
            return rawTopic;
        }

        public void setRawTopic(String rawTopic) {
            this.rawTopic = rawTopic;
        }

        public String getProcessedTopic() {
            return processedTopic;
        }

        public void setProcessedTopic(String processedTopic) {
            this.processedTopic = processedTopic;
        }
    }

    public Kafka getKafka() {
        return kafka;
    }

    public void setKafka(Kafka kafka) {
        this.kafka = kafka;
    }

    public Filtering getFiltering() { return filtering; }
    public void setFiltering(Filtering filtering) { this.filtering = filtering; }
    public Summarization getSummarization() { return summarization; }
    public void setSummarization(Summarization summarization) { this.summarization = summarization; }

    public Prioritization getPrioritization() {
        return prioritization;
    }

    public void setPrioritization(Prioritization prioritization) {
        this.prioritization = prioritization;
    }

    public Grouping getGrouping() {
        return grouping;
    }

    public void setGrouping(Grouping grouping) {
        this.grouping = grouping;
    }

    public static class Filtering {
        private List<String> stopWords = List.of();
        private List<String> excludedAuthors = List.of();
        private int minLength = 0;
        public List<String> getStopWords() { return stopWords; }
        public void setStopWords(List<String> stopWords) { this.stopWords = stopWords; }
        public List<String> getExcludedAuthors() { return excludedAuthors; }
        public void setExcludedAuthors(List<String> excludedAuthors) { this.excludedAuthors = excludedAuthors; }
        public int getMinLength() { return minLength; }
        public void setMinLength(int minLength) { this.minLength = minLength; }
    }

    public static class Summarization {
        private int threshold = 500;
        private String type = "truncation";
        private Ai ai = new Ai();

        public int getThreshold() { return threshold; }
        public void setThreshold(int threshold) { this.threshold = threshold; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public Ai getAi() { return ai; }
        public void setAi(Ai ai) { this.ai = ai; }

        public static class Ai {
            private String apiUrl;
            private String apiToken;
            public String getApiUrl() { return apiUrl; }
            public void setApiUrl(String apiUrl) { this.apiUrl = apiUrl; }
            public String getApiToken() { return apiToken; }
            public void setApiToken(String apiToken) { this.apiToken = apiToken; }
        }
    }

    public static class Prioritization {
        private List<String> highKeywords = List.of();
        private List<String> lowKeywords = List.of();

        public List<String> getHighKeywords() {
            return highKeywords;
        }

        public void setHighKeywords(List<String> highKeywords) {
            this.highKeywords = highKeywords;
        }

        public List<String> getLowKeywords() {
            return lowKeywords;
        }

        public void setLowKeywords(List<String> lowKeywords) {
            this.lowKeywords = lowKeywords;
        }
    }

    public static class Grouping {
        private long windowMs = 30000;

        public long getWindowMs() {
            return windowMs;
        }

        public void setWindowMs(long windowMs) {
            this.windowMs = windowMs;
        }
    }
}
