package com.chatbi.core;

import java.util.List;
import java.util.Map;

public class SemanticLayer {
    // 指标定义
    private Map<String, MetricDefinition> metrics;
    // 维度注册
    private Map<String, DimensionDefinition> dimensions;
    // 同义词库
    private Map<String, List<String>> synonyms;
    // 表结构信息
    private Map<String, TableSchema> tableSchemas;

    public SemanticLayer() {
        this.metrics = new java.util.HashMap<>();
        this.dimensions = new java.util.HashMap<>();
        this.synonyms = new java.util.HashMap<>();
        this.tableSchemas = new java.util.HashMap<>();
    }

    // 注册指标
    public void registerMetric(String metricName, MetricDefinition metric) {
        metrics.put(metricName, metric);
    }

    // 注册维度
    public void registerDimension(String dimensionName, DimensionDefinition dimension) {
        dimensions.put(dimensionName, dimension);
    }

    // 添加同义词
    public void addSynonyms(String fieldName, List<String> synonymList) {
        synonyms.put(fieldName, synonymList);
    }

    // 添加表结构
    public void addTableSchema(String tableName, TableSchema schema) {
        tableSchemas.put(tableName, schema);
    }

    // 根据业务术语查找指标
    public MetricDefinition findMetric(String term) {
        return metrics.get(term);
    }

    // 根据业务术语查找维度
    public DimensionDefinition findDimension(String term) {
        return dimensions.get(term);
    }

    // 根据同义词查找字段
    public String findFieldBySynonym(String synonym) {
        for (Map.Entry<String, List<String>> entry : synonyms.entrySet()) {
            if (entry.getValue().contains(synonym)) {
                return entry.getKey();
            }
        }
        return null;
    }

    // 获取表结构
    public TableSchema getTableSchema(String tableName) {
        return tableSchemas.get(tableName);
    }

    // 指标定义类
    public static class MetricDefinition {
        private String name;
        private String calculationLogic;
        private List<String> relatedTables;

        public MetricDefinition(String name, String calculationLogic, List<String> relatedTables) {
            this.name = name;
            this.calculationLogic = calculationLogic;
            this.relatedTables = relatedTables;
        }

        public String getName() {
            return name;
        }

        public String getCalculationLogic() {
            return calculationLogic;
        }

        public List<String> getRelatedTables() {
            return relatedTables;
        }
    }

    // 维度定义类
    public static class DimensionDefinition {
        private String name;
        private String physicalMapping;
        private String dataType;

        public DimensionDefinition(String name, String physicalMapping, String dataType) {
            this.name = name;
            this.physicalMapping = physicalMapping;
            this.dataType = dataType;
        }

        public String getName() {
            return name;
        }

        public String getPhysicalMapping() {
            return physicalMapping;
        }

        public String getDataType() {
            return dataType;
        }
    }

    // 表结构类
    public static class TableSchema {
        private String tableName;
        private List<ColumnInfo> columns;
        private String description;

        public TableSchema(String tableName, List<ColumnInfo> columns, String description) {
            this.tableName = tableName;
            this.columns = columns;
            this.description = description;
        }

        public String getTableName() {
            return tableName;
        }

        public List<ColumnInfo> getColumns() {
            return columns;
        }

        public String getDescription() {
            return description;
        }
    }

    // 列信息类
    public static class ColumnInfo {
        private String columnName;
        private String dataType;
        private String comment;
        private boolean isPrimaryKey;

        public ColumnInfo(String columnName, String dataType, String comment, boolean isPrimaryKey) {
            this.columnName = columnName;
            this.dataType = dataType;
            this.comment = comment;
            this.isPrimaryKey = isPrimaryKey;
        }

        public String getColumnName() {
            return columnName;
        }

        public String getDataType() {
            return dataType;
        }

        public String getComment() {
            return comment;
        }

        public boolean isPrimaryKey() {
            return isPrimaryKey;
        }
    }
}