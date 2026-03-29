# xtimer 服务

定时任务微服务（Spring Boot + Nacos + MyBatis + Redis）。

## 模块说明

- `api`：Feign 接口与 DTO
- `common`：公共 Redis、统一响应等
- `xtimer`：可启动的应用模块

## 本地运行

1. 导入 `db/xtimer.sql` 创建库表
2. 按需修改 `xtimer/src/main/resources/application.yml`（MySQL、Redis、Nacos）
3. 在仓库根目录执行：`mvn -pl xtimer -am spring-boot:run`
