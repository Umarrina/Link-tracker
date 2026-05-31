package backend.academy.linktracker.ai.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "ai-agent")
public class AiAgentProperties {
    private Filtering filtering = new Filtering();
    private Summarization summarization = new Summarization();

    public static class Filtering {
        private List<String> stopWords = List.of();
        private List<String> excludedAuthors = List.of();
        private int minLength = 0;

        public List<String> getStopWords() {
            return stopWords;
        }

        public void setStopWords(List<String> stopWords) {
            this.stopWords = stopWords;
        }

        public List<String> getExcludedAuthors() {
            return excludedAuthors;
        }

        public void setExcludedAuthors(List<String> excludedAuthors) {
            this.excludedAuthors = excludedAuthors;
        }

        public int getMinLength() {
            return minLength;
        }

        public void setMinLength(int minLength) {
            this.minLength = minLength;
        }
    }

    public static class Summarization {
        private int threshold = 500;
        private String type = "truncation";
        private Ai ai = new Ai();

        public static class Ai {
            private String apiUrl;
            private String apiToken;

            public String getApiUrl() {
                return apiUrl;
            }

            public void setApiUrl(String apiUrl) {
                this.apiUrl = apiUrl;
            }

            public String getApiToken() {
                return apiToken;
            }

            public void setApiToken(String apiToken) {
                this.apiToken = apiToken;
            }
        }

        public int getThreshold() {
            return threshold;
        }

        public void setThreshold(int threshold) {
            this.threshold = threshold;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public Ai getAi() {
            return ai;
        }

        public void setAi(Ai ai) {
            this.ai = ai;
        }
    }

    public Filtering getFiltering() {
        return filtering;
    }

    public void setFiltering(Filtering filtering) {
        this.filtering = filtering;
    }

    public Summarization getSummarization() {
        return summarization;
    }

    public void setSummarization(Summarization summarization) {
        this.summarization = summarization;
    }
}
