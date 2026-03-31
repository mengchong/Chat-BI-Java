package com.chatbi.service;

import com.chatbi.config.AppConfig;
import com.theokanning.openai.service.OpenAiService;
import com.theokanning.openai.completion.CompletionRequest;
import com.theokanning.openai.embedding.EmbeddingRequest;
import com.theokanning.openai.embedding.EmbeddingResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class LLMService {
    private OpenAiService openAiService;
    private AppConfig.LLMConfig llmConfig;

    @Autowired
    public LLMService(AppConfig appConfig) {
        this.llmConfig = appConfig.getLlm();
        this.openAiService = new OpenAiService(llmConfig.getApiKey());
    }

    // 生成SQL
    public String generateSQL(String prompt) {
        CompletionRequest request = CompletionRequest.builder()
                .model(llmConfig.getModel())
                .prompt(prompt)
                .temperature(llmConfig.getTemperature().doubleValue())
                .maxTokens(llmConfig.getMaxTokens())
                .build();
        return openAiService.createCompletion(request).getChoices().get(0).getText();
    }

    // 生成嵌入向量
    public float[] generateEmbedding(String text) {
        EmbeddingRequest request = EmbeddingRequest.builder()
                .model("text-embedding-ada-002")
                .input(java.util.List.of(text))
                .build();
        EmbeddingResult result = openAiService.createEmbeddings(request);
        List<Double> embeddingList = result.getData().get(0).getEmbedding();
        float[] embedding = new float[embeddingList.size()];
        for (int i = 0; i < embeddingList.size(); i++) {
            embedding[i] = embeddingList.get(i).floatValue();
        }
        return embedding;
    }

    // 自我修正SQL
    public String selfCorrectSQL(String originalSQL, String errorMessage) {
        String prompt = "请修正以下SQL语句，错误信息是：" + errorMessage + "\n原始SQL：" + originalSQL;
        return generateSQL(prompt);
    }

    // 生成分析结论
    public String generateAnalysis(String queryResult) {
        String prompt = "请根据以下查询结果，生成自然语言分析结论：" + queryResult;
        return generateSQL(prompt);
    }
}