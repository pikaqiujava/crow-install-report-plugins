# Crow Install Report Plugins

[English](#english) | [中文](#中文)

---

## English

### Overview

Crow Install Report Plugins is a Maven plugin designed to collect and publish test metrics from Maven Surefire test reports to Prometheus PushGateway. This plugin automatically parses test results and converts them into Prometheus metrics for monitoring and visualization purposes.

### Features

- **Automatic Test Metrics Collection**: Parses Maven Surefire test reports automatically
- **Multiple Report Formats**: Supports both TXT and XML report formats
- **Prometheus Integration**: Publishes metrics directly to Prometheus PushGateway
- **Comprehensive Metrics**: Tracks test counts, success rates, failure rates, execution time, and more
- **Traffic Light System**: Provides color-coded status indicators (GREEN/YELLOW/RED) based on test results
- **Exception Tracking**: Captures detailed exception information for failed tests
- **Maven Lifecycle Integration**: Seamlessly integrates with Maven build lifecycle

### Architecture

The plugin follows a clean architecture pattern with the following components:

- **Mojo**: Maven plugin entry point (`TestMetricsMojo`)
- **Command Handler**: Processes metrics publishing commands (`InstallMetricsPushCommandHandler`)
- **Query Service**: Handles test report parsing (`InstallMetricsQueryService`)
- **Strategy Pattern**: Supports different report formats through parsing strategies
- **Domain Models**: Rich domain objects for test metrics and reports
- **Metrics Publisher**: Publishes metrics to Prometheus PushGateway

### Quick Start

#### Prerequisites

- Java 16 or higher
- Maven 3.6+
- Prometheus PushGateway running (default: localhost:9091)

#### Installation

Add the plugin to your `pom.xml`:

```xml
<plugin>
    <groupId>crow.install.report.plugins</groupId>
    <artifactId>crow-install-report-plugins</artifactId>
    <version>1.0.0</version>
    <configuration>
        <prometheusPushGatewayUrl>localhost:9091</prometheusPushGatewayUrl>
        <type>TXT</type>
        <testResultsDir>${project.build.directory}/surefire-reports</testResultsDir>
    </configuration>
    <executions>
        <execution>
            <goals>
                <goal>publish-test-metrics</goal>
            </goals>
        </execution>
    </executions>
</plugin>
```

#### Usage

Run your tests and publish metrics:

```bash
mvn test crow-install-report-plugins:publish-test-metrics
```

Or integrate with the verify phase:

```bash
mvn verify
```

### Configuration Parameters

| Parameter | Description | Default Value | Required |
|-----------|-------------|---------------|----------|
| `prometheusPushGatewayUrl` | Prometheus PushGateway URL | - | Yes |
| `type` | Report parser type (TXT/XML) | TXT | No |
| `testResultsDir` | Test results directory | `${project.build.directory}/surefire-reports` | No |

### Metrics Published

The plugin publishes the following metrics to Prometheus:

- **test_total**: Total number of tests executed
- **test_failures**: Number of failed tests
- **test_errors**: Number of tests with errors
- **test_skipped**: Number of skipped tests
- **test_success_rate**: Success rate percentage
- **test_failure_rate**: Failure rate percentage
- **test_error_rate**: Error rate percentage
- **test_execution_time**: Total test execution time
- **test_traffic_light**: Traffic light indicator (0=GREEN, 1=YELLOW, 2=RED)

All metrics include labels for:
- `group`: Maven groupId
- `artifact`: Maven artifactId
- `version`: Project version
- `instance`: Artifact identifier

### Traffic Light System

The plugin implements a traffic light system for quick status assessment:

- **GREEN (0)**: All tests passed
- **YELLOW (1)**: Some tests failed or had errors (< 20%)
- **RED (2)**: High failure/error rate (≥ 20%)

### Development

#### Building the Project

```bash
mvn clean compile
```

#### Running Tests

```bash
mvn test
```

#### Installing Locally

```bash
mvn clean install
```

### Dependencies

Key dependencies include:

- **Maven Plugin API**: Core Maven plugin functionality
- **Prometheus Client**: Metrics collection and publishing
- **Spring Boot Actuator**: Metrics management
- **Micrometer**: Metrics facade
- **Dom4j**: XML parsing
- **Lombok**: Code generation

### License

This project is licensed under the Crow-storm License, Version 2.0. See [LICENSE.txt](LICENSE.txt) for details.

Commercial licenses are also available. For more information, visit: https://www.crowstorm.com/legal/licensing

### Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Submit a pull request

---

## 中文

### 概述

Crow Install Report Plugins 是一个 Maven 插件，专门用于从 Maven Surefire 测试报告中收集和发布测试指标到 Prometheus PushGateway。该插件能够自动解析测试结果并将其转换为 Prometheus 指标，用于监控和可视化目的。

### 功能特性

- **自动测试指标收集**：自动解析 Maven Surefire 测试报告
- **多种报告格式**：支持 TXT 和 XML 报告格式
- **Prometheus 集成**：直接将指标发布到 Prometheus PushGateway
- **全面的指标**：跟踪测试数量、成功率、失败率、执行时间等
- **交通灯系统**：基于测试结果提供颜色编码状态指示器（绿/黄/红）
- **异常跟踪**：捕获失败测试的详细异常信息
- **Maven 生命周期集成**：与 Maven 构建生命周期无缝集成

### 架构设计

该插件遵循清洁架构模式，包含以下组件：

- **Mojo**：Maven 插件入口点（`TestMetricsMojo`）
- **命令处理器**：处理指标发布命令（`InstallMetricsPushCommandHandler`）
- **查询服务**：处理测试报告解析（`InstallMetricsQueryService`）
- **策略模式**：通过解析策略支持不同的报告格式
- **领域模型**：测试指标和报告的丰富领域对象
- **指标发布器**：将指标发布到 Prometheus PushGateway

### 快速开始

#### 前置条件

- Java 16 或更高版本
- Maven 3.6+
- 运行中的 Prometheus PushGateway（默认：localhost:9091）

#### 安装

在您的 `pom.xml` 中添加插件：

```xml
<plugin>
    <groupId>crow.install.report.plugins</groupId>
    <artifactId>crow-install-report-plugins</artifactId>
    <version>1.0.0</version>
    <configuration>
        <prometheusPushGatewayUrl>localhost:9091</prometheusPushGatewayUrl>
        <type>TXT</type>
        <testResultsDir>${project.build.directory}/surefire-reports</testResultsDir>
    </configuration>
    <executions>
        <execution>
            <goals>
                <goal>publish-test-metrics</goal>
            </goals>
        </execution>
    </executions>
</plugin>
```

#### 使用方法

运行测试并发布指标：

```bash
mvn test crow-install-report-plugins:publish-test-metrics
```

或与验证阶段集成：

```bash
mvn verify
```

### 配置参数

| 参数 | 描述 | 默认值 | 必需 |
|------|------|--------|------|
| `prometheusPushGatewayUrl` | Prometheus PushGateway URL | - | 是 |
| `type` | 报告解析器类型（TXT/XML） | TXT | 否 |
| `testResultsDir` | 测试结果目录 | `${project.build.directory}/surefire-reports` | 否 |

### 发布的指标

插件向 Prometheus 发布以下指标：

- **test_total**：执行的测试总数
- **test_failures**：失败的测试数量
- **test_errors**：有错误的测试数量
- **test_skipped**：跳过的测试数量
- **test_success_rate**：成功率百分比
- **test_failure_rate**：失败率百分比
- **test_error_rate**：错误率百分比
- **test_execution_time**：总测试执行时间
- **test_traffic_light**：交通灯指示器（0=绿色，1=黄色，2=红色）

所有指标都包含以下标签：
- `group`：Maven groupId
- `artifact`：Maven artifactId
- `version`：项目版本
- `instance`：构件标识符

### 交通灯系统

插件实现了交通灯系统，用于快速状态评估：

- **绿色 (0)**：所有测试通过
- **黄色 (1)**：部分测试失败或有错误（< 20%）
- **红色 (2)**：高失败/错误率（≥ 20%）

### 开发

#### 构建项目

```bash
mvn clean compile
```

#### 运行测试

```bash
mvn test
```

#### 本地安装

```bash
mvn clean install
```

### 依赖项

主要依赖包括：

- **Maven Plugin API**：核心 Maven 插件功能
- **Prometheus Client**：指标收集和发布
- **Spring Boot Actuator**：指标管理
- **Micrometer**：指标门面
- **Dom4j**：XML 解析
- **Lombok**：代码生成

### 许可证

本项目采用 Crow-storm License, Version 2.0 许可证。详情请参见 [LICENSE.txt](LICENSE.txt)。

商业许可证也可提供。更多信息请访问：https://www.crowstorm.com/legal/licensing

### 贡献

1. Fork 仓库
2. 创建功能分支
3. 进行更改
4. 为新功能添加测试
5. 提交拉取请求