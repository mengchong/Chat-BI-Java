package com.chatbi.service;

import com.chatbi.core.SemanticLayer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class IntentService {
    private LLMService llmService;
    private VectorDBService vectorDBService;
    private SemanticLayer semanticLayer;

    @Autowired
    public IntentService(LLMService llmService, VectorDBService vectorDBService, SemanticLayer semanticLayer) {
        this.llmService = llmService;
        this.vectorDBService = vectorDBService;
        this.semanticLayer = semanticLayer;
    }

    // 问题预处理
    public String preprocessQuestion(String question) {
        // 拼写纠错（简单实现，实际可使用更复杂的NLP工具）
        String corrected = correctSpelling(question);
        // 指代消解和时间转换
        return resolveReferences(corrected);
    }

    // 简单的拼写纠错
    private String correctSpelling(String text) {
        // 实际实现可使用第三方拼写纠错库
        return text;
    }

    // 指代消解和时间转换
    private String resolveReferences(String text) {
        // 处理时间表达式，如"上个月" -> 具体日期范围
        text = resolveTimeExpressions(text);
        // 处理指代，如"它" -> 具体实体
        // 实际实现可使用更复杂的NLP工具
        return text;
    }

    // 时间表达式解析
    private String resolveTimeExpressions(String text) {
        // 匹配"上个月"、"去年"等时间表达式
        Pattern pattern = Pattern.compile("(上个月|去年|本周|上周)");
        Matcher matcher = pattern.matcher(text);
        StringBuffer sb = new StringBuffer();
        
        while (matcher.find()) {
            String replacement = getTimeRange(matcher.group(1));
            matcher.appendReplacement(sb, replacement);
        }
        matcher.appendTail(sb);
        
        return sb.toString();
    }

    // 获取时间范围
    private String getTimeRange(String timeExpr) {
        LocalDate now = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        switch (timeExpr) {
            case "上个月":
                LocalDate lastMonthStart = now.minusMonths(1).withDayOfMonth(1);
                LocalDate lastMonthEnd = now.withDayOfMonth(1).minusDays(1);
                return lastMonthStart.format(formatter) + " to " + lastMonthEnd.format(formatter);
            case "去年":
                LocalDate lastYearStart = now.minusYears(1).withDayOfYear(1);
                LocalDate lastYearEnd = now.withDayOfYear(1).minusDays(1);
                return lastYearStart.format(formatter) + " to " + lastYearEnd.format(formatter);
            case "本周":
                LocalDate weekStart = now.minusDays(now.getDayOfWeek().getValue() - 1);
                LocalDate weekEnd = weekStart.plusDays(6);
                return weekStart.format(formatter) + " to " + weekEnd.format(formatter);
            case "上周":
                LocalDate lastWeekStart = now.minusDays(now.getDayOfWeek().getValue() + 6);
                LocalDate lastWeekEnd = lastWeekStart.plusDays(6);
                return lastWeekStart.format(formatter) + " to " + lastWeekEnd.format(formatter);
            default:
                return timeExpr;
        }
    }

    // 意图分类
    public IntentType classifyIntent(String question) {
        // 使用LLM进行意图分类
        String prompt = "请判断以下问题的意图类型：1. 查数（Text-to-SQL） 2. 问知（RAG检索文档） 3. 诊断（归因分析）\n问题：" + question;
        String result = llmService.generateSQL(prompt);
        
        if (result.contains("查数")) {
            return IntentType.TEXT_TO_SQL;
        } else if (result.contains("问知")) {
            return IntentType.RAG;
        } else if (result.contains("诊断")) {
            return IntentType.DIAGNOSIS;
        } else {
            return IntentType.TEXT_TO_SQL; // 默认类型
        }
    }

    // 动态上下文检索
    public ContextInfo retrieveContext(String question) {
        // 生成问题的嵌入向量
        float[] embedding = llmService.generateEmbedding(question);
        
        // 从向量库中检索相关信息
        List<?> results = vectorDBService.search(embedding, 5);
        
        // 构建上下文信息
        ContextInfo contextInfo = new ContextInfo();
        
        // 提取相关表结构
        // 暂时简化实现，实际实现需要根据 Milvus SDK 的 API 进行调整
        // 模拟添加一些上下文信息
        contextInfo.addTableSchema("表结构: sales\n销售数据表\norder_id (string): 订单ID\nuser_id (string): 用户ID\nproduct_id (string): 商品ID\nrevenue (double): 收入\nprofit (double): 利润\ngmt_create (datetime): 创建时间\nregion (string): 地区\ncategory (string): 品类");
        contextInfo.addMetricDefinition("指标: 毛利率\n计算逻辑: sum(profit)/sum(revenue)\n相关表: sales");
        contextInfo.addExampleSQL("SQL示例: 查询2023年10月的销售额按地区分组\nSELECT region, sum(revenue) as total_revenue FROM sales WHERE gmt_create BETWEEN '2023-10-01' AND '2023-10-31' GROUP BY region LIMIT 10");
        
        return contextInfo;
    }

    // 意图类型枚举
    public enum IntentType {
        TEXT_TO_SQL, // 查数
        RAG,        // 问知
        DIAGNOSIS   // 诊断
    }

    // 上下文信息类
    public static class ContextInfo {
        private List<String> tableSchemas;
        private List<String> metricDefinitions;
        private List<String> exampleSQLs;

        public ContextInfo() {
            this.tableSchemas = new java.util.ArrayList<>();
            this.metricDefinitions = new java.util.ArrayList<>();
            this.exampleSQLs = new java.util.ArrayList<>();
        }

        public void addTableSchema(String schema) {
            tableSchemas.add(schema);
        }

        public void addMetricDefinition(String metric) {
            metricDefinitions.add(metric);
        }

        public void addExampleSQL(String sql) {
            exampleSQLs.add(sql);
        }

        public List<String> getTableSchemas() {
            return tableSchemas;
        }

        public List<String> getMetricDefinitions() {
            return metricDefinitions;
        }

        public List<String> getExampleSQLs() {
            return exampleSQLs;
        }
    }
}