package com.chatbi.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "chatbi")
public class AppConfig {
    private DatabaseConfig database;
    private LLMConfig llm;
    private VectorDBConfig vectorDb;
    private SecurityConfig security;

    public DatabaseConfig getDatabase() {
        return database;
    }

    public void setDatabase(DatabaseConfig database) {
        this.database = database;
    }

    public LLMConfig getLlm() {
        return llm;
    }

    public void setLlm(LLMConfig llm) {
        this.llm = llm;
    }

    public VectorDBConfig getVectorDb() {
        return vectorDb;
    }

    public void setVectorDb(VectorDBConfig vectorDb) {
        this.vectorDb = vectorDb;
    }

    public SecurityConfig getSecurity() {
        return security;
    }

    public void setSecurity(SecurityConfig security) {
        this.security = security;
    }

    public static class DatabaseConfig {
        private String url;
        private String username;
        private String password;
        private String driverClassName;

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getDriverClassName() {
            return driverClassName;
        }

        public void setDriverClassName(String driverClassName) {
            this.driverClassName = driverClassName;
        }
    }

    public static class LLMConfig {
        private String apiKey;
        private String model;
        private Integer temperature;
        private Integer maxTokens;

        public String getApiKey() {
            return apiKey;
        }

        public void setApiKey(String apiKey) {
            this.apiKey = apiKey;
        }

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }

        public Integer getTemperature() {
            return temperature;
        }

        public void setTemperature(Integer temperature) {
            this.temperature = temperature;
        }

        public Integer getMaxTokens() {
            return maxTokens;
        }

        public void setMaxTokens(Integer maxTokens) {
            this.maxTokens = maxTokens;
        }
    }

    public static class VectorDBConfig {
        private String host;
        private Integer port;
        private String collectionName;

        public String getHost() {
            return host;
        }

        public void setHost(String host) {
            this.host = host;
        }

        public Integer getPort() {
            return port;
        }

        public void setPort(Integer port) {
            this.port = port;
        }

        public String getCollectionName() {
            return collectionName;
        }

        public void setCollectionName(String collectionName) {
            this.collectionName = collectionName;
        }
    }

    public static class SecurityConfig {
        private Integer queryTimeout;
        private Long maxScanRows;

        public Integer getQueryTimeout() {
            return queryTimeout;
        }

        public void setQueryTimeout(Integer queryTimeout) {
            this.queryTimeout = queryTimeout;
        }

        public Long getMaxScanRows() {
            return maxScanRows;
        }

        public void setMaxScanRows(Long maxScanRows) {
            this.maxScanRows = maxScanRows;
        }
    }
}