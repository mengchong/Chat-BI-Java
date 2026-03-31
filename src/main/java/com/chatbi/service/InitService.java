package com.chatbi.service;

import com.chatbi.core.SemanticLayer;
import com.chatbi.core.SemanticLayer.ColumnInfo;
import com.chatbi.core.SemanticLayer.DimensionDefinition;
import com.chatbi.core.SemanticLayer.MetricDefinition;
import com.chatbi.core.SemanticLayer.TableSchema;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.List;

@Service
public class InitService {
    private SemanticLayer semanticLayer;
    private VectorDBService vectorDBService;
    private LLMService llmService;

    @Autowired
    public InitService(SemanticLayer semanticLayer, VectorDBService vectorDBService, LLMService llmService) {
        this.semanticLayer = semanticLayer;
        this.vectorDBService = vectorDBService;
        this.llmService = llmService;
    }

    @PostConstruct
    public void init() {
        // 初始化语义层
        initSemanticLayer();
        // 初始化向量库
        initVectorDB();
    }

    // 初始化语义层
    private void initSemanticLayer() {
        // 注册指标
        registerMetrics();
        // 注册维度
        registerDimensions();
        // 添加同义词
        addSynonyms();
        // 添加表结构
        addTableSchemas();
    }

    // 注册指标
    private void registerMetrics() {
        semanticLayer.registerMetric("毛利率", new MetricDefinition("毛利率", "sum(profit)/sum(revenue)", List.of("sales")));
        semanticLayer.registerMetric("活跃用户", new MetricDefinition("活跃用户", "count(distinct user_id)", List.of("user_activity")));
    }

    // 注册维度
    private void registerDimensions() {
        semanticLayer.registerDimension("时间", new DimensionDefinition("时间", "gmt_create", "datetime"));
        semanticLayer.registerDimension("地区", new DimensionDefinition("地区", "region", "string"));
        semanticLayer.registerDimension("品类", new DimensionDefinition("品类", "category", "string"));
    }

    // 添加同义词
    private void addSynonyms() {
        semanticLayer.addSynonyms("gmt_create", List.of("下单时间", "创建日期", "交易时间"));
        semanticLayer.addSynonyms("region", List.of("地区", "区域", "省份", "城市"));
        semanticLayer.addSynonyms("category", List.of("品类", "类别", "商品类别"));
    }

    // 添加表结构
    private void addTableSchemas() {
        // 销售表
        List<ColumnInfo> salesColumns = List.of(
                new ColumnInfo("order_id", "string", "订单ID", true),
                new ColumnInfo("user_id", "string", "用户ID", false),
                new ColumnInfo("product_id", "string", "商品ID", false),
                new ColumnInfo("revenue", "double", "收入", false),
                new ColumnInfo("profit", "double", "利润", false),
                new ColumnInfo("gmt_create", "datetime", "创建时间", false),
                new ColumnInfo("region", "string", "地区", false),
                new ColumnInfo("category", "string", "品类", false)
        );
        semanticLayer.addTableSchema("sales", new TableSchema("sales", salesColumns, "销售数据表"));

        // 用户活动表
        List<ColumnInfo> userActivityColumns = List.of(
                new ColumnInfo("activity_id", "string", "活动ID", true),
                new ColumnInfo("user_id", "string", "用户ID", false),
                new ColumnInfo("activity_type", "string", "活动类型", false),
                new ColumnInfo("gmt_create", "datetime", "创建时间", false),
                new ColumnInfo("region", "string", "地区", false)
        );
        semanticLayer.addTableSchema("user_activity", new TableSchema("user_activity", userActivityColumns, "用户活动表"));
    }

    // 初始化向量库
    private void initVectorDB() {
        // 生成表结构的嵌入向量
        for (String tableName : List.of("sales", "user_activity")) {
            TableSchema schema = semanticLayer.getTableSchema(tableName);
            if (schema != null) {
                String schemaText = "表结构: " + schema.getTableName() + "\n" + schema.getDescription() + "\n";
                for (ColumnInfo column : schema.getColumns()) {
                    schemaText += column.getColumnName() + " (" + column.getDataType() + "): " + column.getComment() + "\n";
                }
                float[] embedding = llmService.generateEmbedding(schemaText);
                // 插入向量库
                vectorDBService.insert(new VectorDBService.VectorData(
                        List.of(System.currentTimeMillis()),
                        List.of(embedding),
                        List.of(schemaText)
                ));
            }
        }

        // 生成指标定义的嵌入向量
        for (String metricName : List.of("毛利率", "活跃用户")) {
            MetricDefinition metric = semanticLayer.findMetric(metricName);
            if (metric != null) {
                String metricText = "指标: " + metric.getName() + "\n计算逻辑: " + metric.getCalculationLogic() + "\n相关表: " + String.join(", ", metric.getRelatedTables());
                float[] embedding = llmService.generateEmbedding(metricText);
                // 插入向量库
                vectorDBService.insert(new VectorDBService.VectorData(
                        List.of(System.currentTimeMillis()),
                        List.of(embedding),
                        List.of(metricText)
                ));
            }
        }

        // 生成示例SQL的嵌入向量
        List<String> exampleSQLs = List.of(
                "SQL示例: 查询2023年10月的销售额按地区分组\nSELECT region, sum(revenue) as total_revenue FROM sales WHERE gmt_create BETWEEN '2023-10-01' AND '2023-10-31' GROUP BY region LIMIT 10",
                "SQL示例: 查询2023年10月的活跃用户数\nSELECT count(distinct user_id) as active_users FROM user_activity WHERE gmt_create BETWEEN '2023-10-01' AND '2023-10-31'"
        );
        for (String exampleSQL : exampleSQLs) {
            float[] embedding = llmService.generateEmbedding(exampleSQL);
            // 插入向量库
            vectorDBService.insert(new VectorDBService.VectorData(
                    List.of(System.currentTimeMillis()),
                    List.of(embedding),
                    List.of(exampleSQL)
            ));
        }
    }
}