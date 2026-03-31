package com.chatbi.service;

import com.chatbi.config.AppConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@Service
public class SQLExecutorService {
    private JdbcTemplate jdbcTemplate;
    private AppConfig.SecurityConfig securityConfig;

    @Autowired
    public SQLExecutorService(JdbcTemplate jdbcTemplate, AppConfig appConfig) {
        this.jdbcTemplate = jdbcTemplate;
        this.securityConfig = appConfig.getSecurity();
    }

    // 执行SQL查询
    public List<Map<String, Object>> executeQuery(String sql, String userId) {
        // 注入行级权限
        String securedSQL = injectRowLevelPermission(sql, userId);
        
        // 执行查询
        try {
            return jdbcTemplate.query(securedSQL, new RowMapper<Map<String, Object>>() {
                @Override
                public Map<String, Object> mapRow(ResultSet rs, int rowNum) throws SQLException {
                    Map<String, Object> row = new java.util.HashMap<>();
                    int columnCount = rs.getMetaData().getColumnCount();
                    for (int i = 1; i <= columnCount; i++) {
                        String columnName = rs.getMetaData().getColumnName(i);
                        Object value = rs.getObject(i);
                        // 数据脱敏
                        if (isSensitiveField(columnName)) {
                            value = maskSensitiveData(value);
                        }
                        row.put(columnName, value);
                    }
                    return row;
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("SQL执行失败: " + e.getMessage());
        }
    }

    // 注入行级权限
    private String injectRowLevelPermission(String sql, String userId) {
        // 这里根据用户ID和权限配置，动态注入行级过滤条件
        // 示例：上海区的经理只能查region='Shanghai'的数据
        // 实际实现需要根据权限系统来确定
        return sql;
    }

    // 检查是否为敏感字段
    private boolean isSensitiveField(String fieldName) {
        List<String> sensitiveFields = List.of("phone", "id_card", "password");
        return sensitiveFields.contains(fieldName.toLowerCase());
    }

    // 敏感数据脱敏
    private Object maskSensitiveData(Object value) {
        if (value == null) {
            return null;
        }
        String strValue = value.toString();
        if (strValue.length() <= 4) {
            return "****";
        }
        return strValue.substring(0, 2) + "****" + strValue.substring(strValue.length() - 2);
    }

    // 语法检查
    public boolean validateSQLSyntax(String sql) {
        // 使用JSqlParser进行语法检查
        try {
            net.sf.jsqlparser.parser.CCJSqlParserUtil.parse(sql);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // 检查是否包含敏感操作
    public boolean containsSensitiveOperations(String sql) {
        String lowerSQL = sql.toLowerCase();
        return lowerSQL.contains("drop") || lowerSQL.contains("update") || lowerSQL.contains("delete") || lowerSQL.contains("insert");
    }

    // 检查是否涉及全表扫描
    public boolean containsFullTableScan(String sql) {
        // 简单检查，实际实现需要更复杂的分析
        return sql.toLowerCase().contains("select *");
    }
}