package com.chatbi.service;

import com.chatbi.core.SemanticLayer;
import com.chatbi.service.IntentService.ContextInfo;
import com.chatbi.service.IntentService.IntentType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ChatBIService {
    private IntentService intentService;
    private LLMService llmService;
    private SQLExecutorService sqlExecutorService;
    private FeedbackService feedbackService;
    private SemanticLayer semanticLayer;

    @Autowired
    public ChatBIService(IntentService intentService, LLMService llmService, SQLExecutorService sqlExecutorService, FeedbackService feedbackService, SemanticLayer semanticLayer) {
        this.intentService = intentService;
        this.llmService = llmService;
        this.sqlExecutorService = sqlExecutorService;
        this.feedbackService = feedbackService;
        this.semanticLayer = semanticLayer;
    }

    // 处理用户查询
    public ChatBIResponse processQuery(String question, String userId) {
        String queryId = UUID.randomUUID().toString();
        
        // 1. 问题预处理
        String processedQuestion = intentService.preprocessQuestion(question);
        
        // 2. 意图分类
        IntentType intentType = intentService.classifyIntent(processedQuestion);
        
        // 3. 动态上下文检索
        ContextInfo contextInfo = intentService.retrieveContext(processedQuestion);
        
        // 4. 生成SQL
        String sql = generateSQL(processedQuestion, contextInfo);
        
        // 5. SQL自我修正
        sql = selfCorrectSQL(sql);
        
        // 6. 执行SQL
        List<Map<String, Object>> result = null;
        String errorMessage = null;
        try {
            result = sqlExecutorService.executeQuery(sql, userId);
        } catch (Exception e) {
            errorMessage = e.getMessage();
        }
        
        // 7. 生成分析结论
        String analysis = null;
        if (result != null && !result.isEmpty()) {
            analysis = llmService.generateAnalysis(result.toString());
        }
        
        // 8. 构建响应
        return new ChatBIResponse(queryId, question, sql, result, errorMessage, analysis);
    }

    // 生成SQL
    private String generateSQL(String question, ContextInfo contextInfo) {
        // 构建Prompt
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是一个专业的SQL生成助手，根据用户问题和提供的上下文信息，生成正确的SQL语句。\n");
        prompt.append("用户问题：").append(question).append("\n");
        
        // 添加表结构信息
        if (!contextInfo.getTableSchemas().isEmpty()) {
            prompt.append("相关表结构：\n");
            for (String schema : contextInfo.getTableSchemas()) {
                prompt.append(schema).append("\n");
            }
        }
        
        // 添加指标定义
        if (!contextInfo.getMetricDefinitions().isEmpty()) {
            prompt.append("相关指标定义：\n");
            for (String metric : contextInfo.getMetricDefinitions()) {
                prompt.append(metric).append("\n");
            }
        }
        
        // 添加示例SQL
        if (!contextInfo.getExampleSQLs().isEmpty()) {
            prompt.append("示例SQL：\n");
            for (String example : contextInfo.getExampleSQLs()) {
                prompt.append(example).append("\n");
            }
        }
        
        prompt.append("\n请按照以下步骤生成SQL：\n");
        prompt.append("1. 分析用户意图，确定需要查询的表和字段\n");
        prompt.append("2. 确定表之间的关联关系\n");
        prompt.append("3. 编写SQL语句，确保语法正确\n");
        prompt.append("4. 避免使用SELECT *，只选择需要的字段\n");
        prompt.append("5. 添加适当的LIMIT子句，限制返回结果数量\n");
        prompt.append("6. 确保SQL语句符合数据库规范\n");
        
        // 调用LLM生成SQL
        return llmService.generateSQL(prompt.toString());
    }

    // 自我修正SQL
    private String selfCorrectSQL(String sql) {
        // 语法检查
        if (!sqlExecutorService.validateSQLSyntax(sql)) {
            // 语法错误，修正
            sql = llmService.selfCorrectSQL(sql, "语法错误");
        }
        
        // 检查敏感操作
        if (sqlExecutorService.containsSensitiveOperations(sql)) {
            // 包含敏感操作，修正
            sql = llmService.selfCorrectSQL(sql, "包含敏感操作，只能执行SELECT查询");
        }
        
        // 检查全表扫描
        if (sqlExecutorService.containsFullTableScan(sql)) {
            // 包含全表扫描，修正
            sql = llmService.selfCorrectSQL(sql, "避免使用SELECT *，只选择需要的字段");
        }
        
        return sql;
    }

    // 记录用户反馈
    public void recordFeedback(String queryId, int rating, String comment, String correctedSQL) {
        feedbackService.recordFeedback(queryId, rating, comment, correctedSQL);
    }

    // 获取反馈统计
    public FeedbackService.FeedbackStats getFeedbackStats() {
        return feedbackService.getFeedbackStats();
    }

    // 分析Bad Case
    public List<FeedbackService.BadCase> analyzeBadCases() {
        return feedbackService.analyzeBadCases();
    }

    // Chat-BI响应类
    public static class ChatBIResponse {
        private String queryId;
        private String question;
        private String sql;
        private List<Map<String, Object>> result;
        private String errorMessage;
        private String analysis;

        public ChatBIResponse(String queryId, String question, String sql, List<Map<String, Object>> result, String errorMessage, String analysis) {
            this.queryId = queryId;
            this.question = question;
            this.sql = sql;
            this.result = result;
            this.errorMessage = errorMessage;
            this.analysis = analysis;
        }

        public String getQueryId() {
            return queryId;
        }

        public String getQuestion() {
            return question;
        }

        public String getSql() {
            return sql;
        }

        public List<Map<String, Object>> getResult() {
            return result;
        }

        public String getErrorMessage() {
            return errorMessage;
        }

        public String getAnalysis() {
            return analysis;
        }
    }
}