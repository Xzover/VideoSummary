# 🎬 视频智能摘要 — Spring Boot 全栈项目

粘贴视频链接，AI 自动生成结构化摘要，包含关键要点、时间轴和标签。

**技术栈：** Java 21 + Spring Boot 3.5 + Spring AI + H2 + React 19 + Vite + Tailwind CSS

![Java](https://img.shields.io/badge/java-21-red?style=flat&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/spring--boot-3.5-6DB33F?style=flat&logo=springboot)
![Spring AI](https://img.shields.io/badge/spring--ai-1.0-6DB33F?style=flat)
![React](https://img.shields.io/badge/react-19-61DAFB?style=flat&logo=react)
![Tailwind](https://img.shields.io/badge/tailwind-4-06B6D4?style=flat&logo=tailwindcss)

---

## 🏗️ 架构图

```
┌──────────────┐     HTTP/JSON      ┌──────────────┐     LLM API      ┌──────────────┐
│    React     │ ────────────────── │  Spring Boot │ ─────────────── │  OpenAI /    │
│    前端      │    POST /api/      │    后端      │   Spring AI    │  DeepSeek /  │
│   :5173      │    summary         │   :8000      │                │  Ollama      │
└──────────────┘                    └──────┬───────┘                 └──────────────┘
                                          │
                                          ▼
                                   ┌──────────────┐     ┌──────────────┐
                                   │ ProcessBuilder│    │   H2 数据库   │
                                   │  + yt-dlp    │     │  （内嵌）     │
                                   └──────────────┘     └──────────────┘
```

## ✨ 功能

- **多平台支持**：YouTube、Bilibili 以及 yt-dlp 覆盖的所有视频网站
- **Spring AI 驱动**：ChatClient 调用大模型，生成结构化 JSON 摘要
- **多级详细度**：简洁 / 标准 / 详细 三种模式
- **H2 持久化**：零配置内嵌数据库，摘要记录重启不丢失
- **历史记录**：侧栏浏览过往摘要，点击即可回顾
- **Markdown 导出**：一键下载摘要为 Markdown 文件
- **大模型无感切换**：换环境变量就能用 OpenAI / DeepSeek / Ollama / Groq

## 📁 项目结构

```
video-summary-java/
├── backend/
│   ├── pom.xml                              # Maven 依赖（Spring AI BOM）
│   └── src/main/java/com/videosummary/
│       ├── VideoSummaryApplication.java     # Spring Boot 启动类
│       ├── controller/
│       │   └── SummaryController.java       # REST 接口
│       ├── service/
│       │   ├── TranscriptService.java       # yt-dlp 字幕提取
│       │   └── SummaryService.java          # Spring AI 摘要服务
│       ├── model/
│       │   ├── entity/SummaryEntity.java    # JPA 实体 → H2 表
│       │   ├── dto/                         # 请求/响应 DTO
│       │   └── repository/SummaryRepository.java
│       └── exception/
│           └── GlobalExceptionHandler.java  # 全局异常处理
├── frontend/
│   ├── package.json
│   ├── vite.config.js                       # Vite + API 代理
│   └── src/
│       ├── App.jsx                          # 主布局
│       ├── lib/api.js                       # API 请求封装
│       └── components/
│           ├── Header.jsx                   # 顶部标题
│           ├── SummaryForm.jsx              # 链接输入 + 控制
│           ├── ResultCard.jsx               # 摘要结果展示
│           ├── Timeline.jsx                 # 时间轴组件
│           └── HistorySidebar.jsx           # 历史记录侧栏
└── README.md
```

## 🚀 快速开始

### 环境要求

- **Java 21+**
- **Maven 3.9+**
- **yt-dlp** 已安装并在 PATH 中 — [安装指南](https://github.com/yt-dlp/yt-dlp#installation)
- **Node.js 20+**（前端）
- 一个大模型 API Key（OpenAI / DeepSeek / Ollama 均可）

### 1. 启动后端

```bash
cd video-summary-java/backend

# 配置 API Key
set OPENAI_API_KEY=sk-你的真实key
set LLM_MODEL=gpt-4o-mini

# 编译并运行
mvn spring-boot:run
```

后端运行在 **http://localhost:8000**，Swagger 文档在 **http://localhost:8000/swagger-ui.html**。

### 2. 启动前端

```bash
cd video-summary-java/frontend

npm install
npm run dev
```

前端运行在 **http://localhost:5173**（Vite 自动代理 `/api` 到后端 8000 端口）。

### 3. 使用

1. 打开 `http://localhost:5173`
2. 粘贴 YouTube / Bilibili 视频链接
3. 选择摘要详细度
4. 点击"生成摘要"
5. 查看结构化结果，可下载 Markdown

## 🔧 大模型配置

启动后端前设置以下环境变量：

| 变量 | 默认值 | 说明 |
|------|--------|------|
| `OPENAI_API_KEY` | — | API Key（必填） |
| `OPENAI_BASE_URL` | `https://api.openai.com` | API 地址 |
| `LLM_MODEL` | `gpt-4o-mini` | 模型名称 |

**常用服务商配置：**

| 服务商 | `OPENAI_BASE_URL` | `LLM_MODEL` |
|--------|-------------------|-------------|
| OpenAI | `https://api.openai.com` | `gpt-4o-mini` |
| DeepSeek | `https://api.deepseek.com` | `deepseek-chat` |
| Ollama（本地） | `http://localhost:11434` | `llama3.2` |
| Groq | `https://api.groq.com/openai/v1` | `llama-3.1-8b` |

## 📡 API 接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/summary` | 提交视频链接，生成摘要 |
| GET | `/api/history` | 获取历史摘要列表 |
| GET | `/api/summary/{id}` | 查看某条摘要详情 |

### 示例请求

```json
POST /api/summary
{
  "url": "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
  "language": "auto",
  "detailLevel": "standard"
}
```

### 示例响应

```json
{
  "id": "a1b2c3d4e5f6",
  "videoUrl": "https://www.youtube.com/watch?v=...",
  "videoTitle": "Rick Astley - Never Gonna Give You Up",
  "durationSeconds": 213,
  "summary": "本视频是 Rick Astley 的官方 MV……",
  "keyPoints": ["1987 年作为首支单曲发行……", "在 25 个国家登顶排行榜……"],
  "timeline": [
    { "timestamp": "00:15", "title": "前奏", "description": "标志性的合成器前奏" }
  ],
  "tags": ["音乐", "80年代", "流行", "经典"],
  "language": "auto",
  "createdAt": "2026-06-30T18:00:00"
}
```


## 📝 许可证

MIT — 自由使用、修改、分享。

---

实习作品集项目，参考 Claude Code 视频摘要技能生态构建。
