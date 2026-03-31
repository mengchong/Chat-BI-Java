# Chat-BI 分析助手项目介绍文档

## 1. 项目概述

Chat-BI 是一个基于 LLM (大语言模型) 的智能数据分析助手，旨在实现 SQL 准确率 90%+ 和自助分析效率提升 68% 的目标。该项目构建了一套完整的工程化闭环，包括语义理解、知识检索、安全管控和反馈迭代等核心功能，使用 Java 语言实现。

### 核心目标
- 自然语言到 SQL 的准确转换
- 业务术语与物理字段的智能映射
- 安全的 SQL 执行环境
- 持续优化的反馈机制
- 高效的自助数据分析体验

## 2. 技术架构

### 2.1 总体架构
项目采用分层架构设计，主要包含以下核心模块：

| 层级 | 模块 | 功能 |
|------|------|------|
| 用户层 | ChatBIController | 处理用户请求，提供 REST API 接口 |
| 大脑层 | LLMService + IntentService | 意图识别、语义解析、SQL 生成 |
| 知识层 | SemanticLayer + VectorDBService | 存储指标定义、表结构、历史优质 SQL |
| 执行层 | SQLExecutorService | SQL 校验、权限控制、查询执行 |
| 反馈层 | FeedbackService | 收集用户反馈，管理黄金数据集 |

### 2.2 技术栈
- **后端框架**：Spring Boot 2.7.15
- **数据库**：MySQL 8.0.30
- **LLM 集成**：OpenAI GPT-3.5-turbo
- **向量数据库**：Milvus (简化为内存存储)
- **SQL 解析**：JSqlParser 4.6
- **构建工具**：Maven

## 3. 核心功能模块

### 3.1 语义层 (SemanticLayer)
- **功能**：管理业务术语与物理字段的映射关系
- **核心组件**：
  - 指标定义：将业务术语绑定计算逻辑
  - 维度注册：明确维度的物理映射
  - 同义词库：为字段配置业务别名
  - 表结构管理：存储表结构和字段信息

### 3.2 意图识别与上下文增强 (IntentService)
- **功能**：理解用户意图，检索相关上下文
- **核心流程**：
  - 问题预处理：拼写纠错、指代消解
  - 意图分类：判断用户是查数、问知还是诊断
  - 动态上下文检索：从向量库中检索相关表结构、指标和示例 SQL

### 3.3 SQL 生成与修正 (LLMService)
- **功能**：生成可执行且逻辑正确的 SQL
- **核心能力**：
  - 基于 Prompt 工程生成 SQL
  - 生成文本嵌入向量
  - 自我修正 SQL 语法和逻辑错误
  - 生成分析结论

### 3.4 安全沙箱与执行 (SQLExecutorService)
- **功能**：确保 SQL 执行的安全性和可靠性
- **核心机制**：
  - 语法检查：使用 JSqlParser 验证 SQL 语法
  - 敏感操作检测：防止 DROP/UPDATE/DELETE 等操作
  - 行级权限控制：根据用户身份注入权限过滤
  - 数据脱敏：对敏感字段进行掩码处理
  - 资源限制：设置查询超时和扫描行数上限

### 3.5 反馈与优化 (FeedbackService)
- **功能**：收集用户反馈，持续优化系统
- **核心功能**：
  - 记录用户对结果的评分和评论
  - 收集用户修正的 SQL，形成黄金数据集
  - 分析 Bad Case，指导系统优化
  - 提供反馈统计信息

## 4. 核心代码位置及作用

### 4.1 配置文件
- **pom.xml**：项目依赖管理，包含 Spring Boot、MySQL 驱动、OpenAI 客户端等依赖
- **application.yml**：应用配置，包括数据库连接、LLM 配置、向量数据库配置和安全设置

### 4.2 核心类
- **ChatBiApplication.java**：应用程序入口，初始化 Spring 上下文
- **AppConfig.java**：核心配置类，管理数据库、LLM、向量数据库和安全配置
- **SemanticLayer.java**：语义层实现，管理指标、维度、同义词和表结构
- **LLMService.java**：LLM 集成服务，处理 SQL 生成、嵌入向量生成和自我修正
- **ChatBIService.java**：核心业务逻辑，编排整个 Chat-BI 工作流
- **SQLExecutorService.java**：SQL 执行服务，处理 SQL 验证、权限控制和数据脱敏
- **IntentService.java**：意图识别服务，处理问题预处理和上下文检索
- **FeedbackService.java**：反馈服务，管理用户反馈和黄金数据集
- **ChatBIController.java**：REST API 控制器，提供查询、反馈和统计接口

## 5. 配置说明

### 5.1 数据库配置
```yaml
chatbi:
  database:
    url: jdbc:mysql://localhost:3306/chatbi
    username: root
    password: 123456
    driverClassName: com.mysql.cj.jdbc.Driver
```

### 5.2 LLM 配置
```yaml
chatbi:
  llm:
    apiKey: your_openai_api_key  # 需要替换为实际的 OpenAI API Key
    model: gpt-3.5-turbo
    temperature: 0
    maxTokens: 1000
```

### 5.3 向量数据库配置
```yaml
chatbi:
  vectorDb:
    host: localhost
    port: 19530
    collectionName: chatbi_knowledge
```

### 5.4 安全配置
```yaml
chatbi:
  security:
    queryTimeout: 30  # 查询超时时间（秒）
    maxScanRows: 1000000  # 最大扫描行数
```

## 6. 后续修改建议

### 6.1 功能增强
1. **完善语义层**：
   - 自动同步数据库表结构，减少手动配置
   - 支持更复杂的指标计算逻辑
   - 增加业务规则引擎，处理复杂的业务逻辑

2. **优化 LLM 集成**：
   - 支持更多 LLM 模型，如 GPT-4、Claude 等
   - 实现模型微调，提高特定业务场景的准确率
   - 优化 Prompt 工程，进一步提升 SQL 生成质量

3. **增强安全机制**：
   - 实现更细粒度的权限控制
   - 增加查询计划分析，防止性能问题
   - 完善数据脱敏规则，支持更多敏感字段类型

4. **改进用户体验**：
   - 添加可视化图表自动生成
   - 实现对话历史管理
   - 提供 SQL 编辑和调试界面

### 6.2 技术优化
1. **向量数据库**：
   - 恢复使用 Milvus 向量数据库，提高检索效率
   - 优化向量索引策略，提升相似度搜索性能

2. **性能优化**：
   - 实现 SQL 缓存，避免重复执行相同查询
   - 优化 LLM 调用，减少响应时间
   - 增加异步处理，提高并发能力

3. **可扩展性**：
   - 支持多数据源，如 Hive、Doris 等
   - 实现插件系统，支持自定义功能扩展
   - 增加监控和告警机制

## 7. 部署与运行

### 7.1 环境要求
- JDK 11 或更高版本
- Maven 3.6 或更高版本
- MySQL 8.0 或更高版本
- OpenAI API Key（用于 LLM 集成）
- Milvus 服务（可选，用于向量存储）

### 7.2 部署步骤
1. **配置修改**：
   - 更新 `application.yml` 中的数据库连接信息
   - 替换 `apiKey` 为实际的 OpenAI API Key

2. **构建项目**：
   ```bash
   mvn clean package
   ```

3. **运行应用**：
   ```bash
   java -jar target/chat-bi-java-1.0-SNAPSHOT.jar
   ```

4. **访问 API**：
   - 基础 URL：`http://localhost:8080/api/chatbi`
   - 查询接口：`POST /query`
   - 反馈接口：`POST /feedback`
   - 统计接口：`GET /feedback/stats`
   - Bad Case 分析接口：`GET /feedback/badcases`

### 7.3 开发调试
- **IDE 配置**：使用 IntelliJ IDEA 或 Eclipse 导入 Maven 项目
- **热部署**：使用 Spring Boot DevTools 实现热部署
- **日志配置**：修改 `application.yml` 中的日志级别

## 8. 总结

Chat-BI 分析助手是一个基于 LLM 的智能数据分析工具，通过构建完整的工程化闭环，实现了从自然语言到 SQL 的准确转换，以及安全高效的数据分析。项目采用模块化设计，具有良好的可扩展性和可维护性。

通过持续的反馈迭代和模型优化，Chat-BI 能够不断提升 SQL 生成准确率和分析效率，为用户提供更加智能、高效的数据分析体验。后续可以通过扩展语义层、优化 LLM 集成、增强安全机制和改进用户体验等方式，进一步提升系统性能和功能。

该项目不仅是一个实用的数据分析工具，也是 LLM 在企业级应用中的一个典型案例，展示了如何将大语言模型与传统数据系统相结合，创造出更智能、更高效的业务分析解决方案。