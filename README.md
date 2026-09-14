# 轻记体重健康管理系统

一个面向个人用户的体重健康管理 Web 应用：记录体重体脂、饮食、运动与饮水，自动计算能量与营养收支，给出可执行的饮食调整建议，并跟踪体重目标的达成进度。

> 本系统仅用于健康数据的记录与估算，不构成任何医疗建议。

## 技术栈

- 后端：Spring Boot 2.7 + MyBatis-Plus + MySQL + Flyway + Spring Security + JWT
- 前端：Vue 3 + TypeScript + Vite + Element Plus + ECharts

## 目录结构

```
SlimLog/
├── slim-server/   后端服务
└── slim-web/      前端工程
```

## 本地运行

后端：
```bash
cd slim-server
./mvnw spring-boot:run
```

前端：
```bash
cd slim-web
npm install
npm run dev
```
