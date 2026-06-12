# Mental Health Platform / 心理健康评估平台

面向学生、教师和管理员的心理健康评估与咨询平台。仓库保留清洗后的前后端历史，并统一为 `backend/` 与 `frontend/`。

A mental-health assessment and consultation platform for students, teachers, and administrators. Sanitized frontend and backend histories are preserved in one repository.

## 核心功能 / Highlights

- 心理量表、测评任务、报告与重点关注学生管理
- 教师咨询、预约、消息、资源和反馈流程
- 用户、角色、认证、数据管理和后台统计

## 本人工作 / My Work

- 完成后端业务接口、权限认证、数据管理和咨询流程
- 基于前端模板完成业务页面、接口联调和角色工作台
- 整合前后端并处理部署与问题排查
- 使用 AI 辅助开发，并负责验证和调整业务逻辑

## 目录 / Structure

- `backend/`: Spring Boot backend
- `frontend/`: Vue 3 administration and user interface

## 启动 / Run

1. 复制 `backend/src/main/resources/application.example.yml` 为 `application.yml`。
2. 复制 `frontend/.env.example` 为 `.env`。
3. 后端运行 `backend/mvnw.cmd spring-boot:run`。
4. 前端进入 `frontend/`，执行 `pnpm install` 与 `pnpm dev`。

## 技术与来源 / Stack And Attribution

Backend: Spring Boot, Java 17, MyBatis-Plus, Spring Security, MySQL, Redis.

Frontend: Vue 3, TypeScript, Vite, Element Plus. The frontend is adapted from the open-source SoybeanAdmin template; this repository does not claim the template foundation as original work.

前端基于开源 SoybeanAdmin 模板进行业务适配，本仓库不将模板基础能力声明为原创。

## 安全与限制 / Security And Limitations

- 不包含真实心理健康数据、数据库备份、生产密钥或真实配置。
- 仅用于学习和作品展示，不能替代专业心理健康服务。
- No real assessment data, database backups, production secrets, or private configurations are included.
