# 实习投递管理系统

> 基于 `dromara/RuoYi-Vue-Plus 5.X` 二次开发的 Java 后端实习求职管理系统。项目围绕“公司调研、岗位管理、简历版本、投递跟进、面试复盘、数据统计”构建完整业务闭环，适合作为 Java 后端实习简历项目和面试讲解项目。

## 项目介绍

实习投递管理系统是一个面向学生和求职者的投递过程管理平台，帮助用户统一管理目标公司、实习岗位、简历版本、投递记录、面试记录、标签和附件，并通过统计看板分析投递效率、面试转化率、Offer 转化率等关键指标。

项目不是简单 CRUD 练习，而是在成熟后台管理框架上完成业务模块二次开发，覆盖后端分层设计、权限控制、数据隔离、Excel 导入导出、文件上传、状态流转、统计分析和前端可视化等企业后台常见能力。

## 项目背景

Java 后端实习求职过程中，投递信息通常分散在表格、邮件、招聘 App 和聊天记录中，容易出现以下问题：

- 投递公司和岗位信息难以统一维护
- 同一个岗位可能重复投递
- 简历版本、投递渠道和面试反馈缺少关联
- 投递状态流转没有日志，复盘困难
- 无法量化统计回复率、面试率、Offer 转化率

本项目将求职投递过程抽象为后台管理系统中的业务对象，通过规范化数据表和权限模型沉淀完整流程，既能解决真实求职管理问题，也能展示 Java 后端工程能力。

## 技术栈

### 后端

| 技术 | 说明 |
| --- | --- |
| Java 17+ / Java 21 | 后端运行环境 |
| Spring Boot 3.5.x | 应用基础框架 |
| Sa-Token | 登录认证、接口权限控制 |
| MyBatis-Plus | ORM、分页、逻辑删除、多租户支持 |
| MySQL | 业务数据存储 |
| Redis / Redisson | 缓存、登录态、分布式能力 |
| FastExcel | Excel 导入导出、导入模板 |
| Hutool / Lombok / MapStruct Plus | 工具、实体转换、代码简化 |
| SpringDoc | 接口文档支持 |
| RuoYi-Vue-Plus | 后台管理基座 |

### 前端

| 技术 | 说明 |
| --- | --- |
| Vue 3 | 前端框架 |
| TypeScript | 类型约束 |
| Element Plus | 管理后台 UI 组件 |
| Vite | 构建工具 |
| Pinia | 状态管理 |
| ECharts | 统计图表 |
| Axios | HTTP 请求 |

## 系统架构

```mermaid
flowchart LR
    User["用户/管理员"] --> UI["Vue3 + Element Plus 前端"]
    UI --> Router["动态路由 / 按钮权限"]
    Router --> API["Axios API 层"]
    API --> Controller["Spring Boot Controller"]
    Controller --> Auth["Sa-Token 权限校验"]
    Auth --> Service["业务 Service"]
    Service --> Guard["数据隔离与安全校验"]
    Guard --> Mapper["MyBatis-Plus Mapper"]
    Mapper --> DB[("MySQL")]
    Service --> Excel["FastExcel 导入导出"]
    Service --> OSS["文件上传 / OSS 能力"]
    Service --> Stat["统计聚合"]
    Stat --> DB
```

### 后端模块结构

```text
ruoyi-modules/
  ruoyi-intern/
    src/main/java/org/dromara/intern/
      controller/      # REST 接口
      domain/          # Entity / Bo / Vo
      mapper/          # Mapper 接口
      service/         # Service 接口与实现
      support/         # 权限、导入解析等辅助类
    src/main/resources/mapper/intern/
      *.xml            # 复杂联表查询和统计 SQL
```

### 前端模块结构

```text
plus-ui/src/
  api/intern/          # 实习投递系统 API 封装
  views/intern/        # 公司、岗位、投递、面试、统计等页面
```

## 核心功能

### 1. 公司管理

- 公司名称、简称、类型、行业、官网、城市、规模、融资阶段、备注维护
- 支持新增、修改、删除、详情、分页查询、导入、导出
- 支持公司标签绑定和附件关联

### 2. 岗位管理

- 岗位关联公司
- 管理岗位名称、岗位类型、城市、薪资范围、学历要求、经验要求、技术栈、JD 链接、截止时间、岗位状态
- 支持按公司、城市、岗位状态、技术栈筛选
- 前端列表展示公司名称，新增/编辑时可选择公司

### 3. 简历版本管理

- 管理简历名称、目标岗位方向、文件地址、版本号、是否默认
- 支持上传附件或绑定附件记录
- 同一用户同一岗位方向只能设置一个默认简历

### 4. 投递记录管理

- 投递记录关联公司、岗位、简历版本
- 管理投递渠道、投递时间、当前状态、优先级、期望薪资、备注
- 状态包括：待投递、已投递、笔试、面试、Offer、已拒绝、已放弃
- 新增投递时校验同一用户不能对同一岗位重复投递
- 支持状态流转接口，每次状态变化写入日志表
- 前端支持列表视图和 Kanban 看板视图

### 5. 面试记录管理

- 面试记录关联投递记录
- 管理面试轮次、面试类型、面试时间、面试官、地点/会议链接、问题、回答复盘、结果、下次跟进时间
- 支持按投递记录查看面试历史
- 投递详情页展示面试时间线
- 新增面试通过时自动更新投递状态

### 6. 标签与附件管理

- 标签支持公司标签、岗位标签、投递标签
- 公司和岗位可绑定多个彩色标签
- 附件可关联简历、公司、岗位、投递记录、面试记录
- 复用 RuoYi-Vue-Plus 文件上传能力，支持上传、下载、删除

### 7. 求职数据统计看板

- 总投递数、已投递数、面试数、Offer 数、拒绝数
- 回复率、面试率、Offer 转化率
- 不同城市岗位数量
- 不同技术栈岗位数量
- 每周投递趋势
- 不同公司类型投递分布
- 支持按时间范围筛选

### 8. Excel 导入导出

- 公司管理：导入、导出、模板下载
- 岗位管理：导入、导出、模板下载
- 投递记录：导入、导出、模板下载
- 面试记录：导出
- 导入时进行字段校验、关联数据解析和错误提示

## 数据库设计

初始化 SQL：

- `script/sql/intern_job_application.sql`
- `script/sql/intern_job_application_demo_data.sql`

### 核心数据表

| 表名 | 说明 |
| --- | --- |
| `intern_company` | 公司表，记录目标公司基础信息 |
| `intern_job` | 岗位表，记录实习岗位信息并关联公司 |
| `intern_application` | 投递记录表，系统核心表，关联公司、岗位、简历 |
| `intern_application_status_log` | 投递状态变更日志表，记录每次状态流转 |
| `intern_interview` | 面试记录表，关联投递记录 |
| `intern_resume` | 简历版本表，记录不同岗位方向的简历版本 |
| `intern_tag` | 标签表，支持公司、岗位、投递标签 |
| `intern_biz_tag_rel` | 业务标签关联表，公司/岗位/投递与标签多对多关系 |
| `intern_attachment` | 附件表，关联简历、公司、岗位、投递、面试等业务对象 |

### 表关系

```mermaid
erDiagram
    intern_company ||--o{ intern_job : "has"
    intern_company ||--o{ intern_application : "applied_to"
    intern_job ||--o{ intern_application : "target"
    intern_resume ||--o{ intern_application : "used_by"
    intern_application ||--o{ intern_application_status_log : "status_changes"
    intern_application ||--o{ intern_interview : "interviews"
    intern_tag ||--o{ intern_biz_tag_rel : "binds"
    intern_company ||--o{ intern_biz_tag_rel : "company_tags"
    intern_job ||--o{ intern_biz_tag_rel : "job_tags"
    intern_application ||--o{ intern_biz_tag_rel : "application_tags"
    intern_attachment }o--|| intern_company : "optional"
    intern_attachment }o--|| intern_job : "optional"
    intern_attachment }o--|| intern_application : "optional"
    intern_attachment }o--|| intern_interview : "optional"
    intern_attachment }o--|| intern_resume : "optional"
```

### 通用字段

业务表统一遵循 RuoYi-Vue-Plus 风格，包含：

| 字段 | 说明 |
| --- | --- |
| `id` | 主键 ID |
| `tenant_id` | 租户 ID |
| `create_by` | 创建人 |
| `create_time` | 创建时间 |
| `update_by` | 更新人 |
| `update_time` | 更新时间 |
| `del_flag` | 逻辑删除标识 |
| `remark` | 备注 |

## 页面截图占位

> 以下路径为截图占位，部署或本地运行后可替换为真实截图，适合放入 GitHub 项目页和简历附件。

### 统计看板

![统计看板](docs/screenshots/dashboard.png)

### 公司管理

![公司管理](docs/screenshots/company-list.png)

### 岗位管理

![岗位管理](docs/screenshots/job-list.png)

### 投递记录列表

![投递记录列表](docs/screenshots/application-list.png)

### 投递 Kanban 看板

![投递 Kanban 看板](docs/screenshots/application-kanban.png)

### 面试记录

![面试记录](docs/screenshots/interview-list.png)

## 启动步骤

### 1. 环境准备

| 环境 | 建议版本 |
| --- | --- |
| JDK | 17+，推荐 21 |
| Maven | 3.8+ |
| Node.js | 20+ |
| MySQL | 8.x |
| Redis | 6.x+ |

### 2. 拉取后端和前端

```bash
git clone <your-repo-url>
cd RuoYi-Vue-Plus-git
```

前端项目位于同级目录：

```bash
cd ../plus-ui
```

### 3. 初始化数据库

创建数据库：

```sql
CREATE DATABASE `ry-vue` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
```

按顺序导入：

```text
1. RuoYi-Vue-Plus 官方基础 SQL
2. script/sql/intern_job_application.sql
3. script/sql/intern_job_application_demo_data.sql
```

### 4. 修改后端配置

修改 `ruoyi-admin/src/main/resources/application-dev.yml`：

```yaml
spring:
  datasource:
    dynamic:
      datasource:
        master:
          url: jdbc:mysql://localhost:3306/ry-vue
          username: root
          password: your_password
  data:
    redis:
      host: localhost
      port: 6379
      password: ruoyi123
```

### 5. 启动后端

```bash
mvn -pl ruoyi-admin -am -DskipTests clean package
java -jar ruoyi-admin/target/ruoyi-admin.jar
```

默认地址：

```text
http://localhost:8080
```

### 6. 启动前端

```bash
cd ../plus-ui
npm install
npm run dev
```

默认地址：

```text
http://localhost:80
```

### 7. 构建验证

后端：

```bash
mvn -pl ruoyi-modules/ruoyi-intern -am -DskipTests compile
mvn -pl ruoyi-admin -am -DskipTests clean package
```

前端：

```bash
npm run build:prod
```

## 接口示例

> 实际调用需携带登录后的 `Authorization` Token，以下仅展示业务接口结构。

### 公司分页查询

```bash
curl -X GET "http://localhost:8080/intern/company/list?pageNum=1&pageSize=10&companyName=字节" \
  -H "Authorization: Bearer <token>"
```

### 新增公司

```bash
curl -X POST "http://localhost:8080/intern/company" \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "companyName": "示例科技有限公司",
    "shortName": "示例科技",
    "companyType": "民营企业",
    "industry": "互联网",
    "city": "杭州",
    "companySize": "500-999人",
    "financingStage": "B轮",
    "remark": "Java 后端实习重点关注公司"
  }'
```

### 岗位分页查询

```bash
curl -X GET "http://localhost:8080/intern/job/list?pageNum=1&pageSize=10&city=北京&jobStatus=open&techStack=Java" \
  -H "Authorization: Bearer <token>"
```

### 新增投递记录

```bash
curl -X POST "http://localhost:8080/intern/application" \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "companyId": 1,
    "jobId": 1001,
    "resumeId": 2001,
    "applyChannel": "Boss直聘",
    "applyTime": "2026-06-03 10:00:00",
    "currentStatus": "applied",
    "priority": "high",
    "expectedSalary": "200-300/天",
    "remark": "已内推，等待 HR 回复"
  }'
```

### 投递状态流转

```bash
curl -X PUT "http://localhost:8080/intern/application/changeStatus" \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "id": 3001,
    "toStatus": "interview",
    "changeReason": "收到一面通知"
  }'
```

### 统计看板

```bash
curl -X GET "http://localhost:8080/intern/dashboard?beginTime=2026-05-01&endTime=2026-06-30" \
  -H "Authorization: Bearer <token>"
```

## 权限设计

系统复用 RuoYi-Vue-Plus 的菜单、角色、按钮权限和 Sa-Token 权限注解。

### 菜单权限

| 模块 | 菜单权限 |
| --- | --- |
| 统计看板 | `intern:dashboard:list` |
| 公司管理 | `intern:company:list` |
| 岗位管理 | `intern:job:list` |
| 简历版本 | `intern:resume:list` |
| 投递记录 | `intern:application:list` |
| 面试记录 | `intern:interview:list` |
| 标签管理 | `intern:tag:list` |
| 附件管理 | `intern:attachment:list` |

### 按钮权限

| 操作 | 权限后缀 |
| --- | --- |
| 查询 | `query` |
| 新增 | `add` |
| 修改 | `edit` |
| 删除 | `remove` |
| 导出 | `export` |
| 导入 | `import` |
| 状态流转 | `changeStatus` |
| 设置默认简历 | `setDefault` |
| 标签绑定 | `bind` |
| 附件下载 | `download` |

### 数据隔离

- 普通用户只能查看、修改、删除自己创建的数据
- 管理员和租户管理员可查看全部数据
- 新增岗位时校验公司归属
- 新增投递时校验公司、岗位、简历归属
- 新增面试时校验投递记录归属
- 标签绑定、附件绑定、附件下载均进行业务对象归属校验
- 删除操作统一使用逻辑删除

## 技术亮点

1. 基于成熟后台框架二次开发
   不是从零搭建玩具项目，而是在 RuoYi-Vue-Plus 5.X 基础上扩展独立业务模块，遵循企业后台分层规范。

2. 完整业务闭环
   从公司、岗位、简历、投递、面试、标签、附件到统计看板，覆盖真实实习投递流程。

3. 投递状态流转与日志追踪
   投递状态变化通过专门接口处理，并写入状态变更日志，方便复盘和审计。

4. 数据隔离与越权防护
   普通用户只能操作自己的数据，管理员可查看全量数据，避免跨用户访问公司、岗位、简历、投递、面试等记录。

5. Excel 导入导出
   复用项目现有 Excel 能力，实现公司、岗位、投递导入导出和模板下载，导入时支持字段校验和错误提示。

6. 统计看板
   聚合投递数、面试数、Offer 数、回复率、面试率、Offer 转化率，并通过折线图、柱状图、饼图展示。

7. 前端双视图
   投递记录同时支持表格列表和 Kanban 看板，适合展示不同状态下的求职进度。

8. 多租户与逻辑删除
   表结构包含 `tenant_id` 和 `del_flag`，遵循 RuoYi-Vue-Plus 多租户与逻辑删除规范。

## 项目难点和解决方案

### 难点 1：如何避免同一用户重复投递同一岗位

**问题：** 同一个岗位可能通过不同渠道重复录入，导致统计失真。

**解决方案：** 在投递新增逻辑中基于 `create_by + job_id + del_flag` 做重复校验，普通用户不能对同一岗位重复创建投递记录。

### 难点 2：投递状态变化如何可追溯

**问题：** 如果只在投递表保存当前状态，无法知道从哪个状态变更而来。

**解决方案：** 设计 `intern_application_status_log` 表，每次状态流转记录原状态、目标状态、操作人、操作时间和变更原因。

### 难点 3：普通用户和管理员的数据范围不同

**问题：** 后台系统中如果只做菜单权限，普通用户仍可能通过接口访问他人数据。

**解决方案：** 在 Service 层封装数据归属校验逻辑，查询列表时追加 `create_by` 条件，详情、修改、删除、绑定、下载等敏感操作统一校验 owner。

### 难点 4：导入数据需要解析关联对象

**问题：** Excel 导入岗位和投递时，用户更适合填写公司名称、岗位名称、简历名称，而不是数据库 ID。

**解决方案：** 导入监听器中根据当前用户范围解析公司、岗位、简历，并对必填字段、关联存在性和归属权限进行校验，最终返回逐行错误提示。

### 难点 5：统计看板需要兼顾权限和聚合性能

**问题：** 统计数据既要按当前用户隔离，又要支持多维度聚合。

**解决方案：** 后端统计 Mapper 统一接收时间范围和 owner 条件，在 SQL 层完成城市、技术栈、周趋势、公司类型等聚合，减少前端计算压力。

## 后续优化方向

- 增加投递提醒和面试提醒，支持定时任务或站内通知
- 增加邮件/日历集成，将面试时间同步到日历
- 增加 AI 简历匹配建议，根据 JD 和简历内容给出优化建议
- 增加投递漏斗分析，展示从投递到 Offer 的转化路径
- 增加岗位收藏和公司黑名单能力
- 增加移动端或小程序端，方便随时记录投递状态
- 增加单元测试和接口自动化测试，覆盖核心 Service 逻辑
- 增加 Docker Compose，一键启动 MySQL、Redis、后端和前端

## 自测记录

已完成的自测项：

- 后端 `ruoyi-intern` 模块编译通过
- 后端 `ruoyi-admin` 打包通过
- 前端生产构建通过
- 实习模块前端类型筛查未发现命中错误
- 菜单、按钮权限、Controller 权限、SQL 权限静态检查通过
- Mapper XML UTF-8 解析通过
- 初始化测试数据数量满足：20 家公司、50 个岗位、80 条投递、30 条面试

本地动态联调注意事项：

- 后端运行依赖 MySQL 和 Redis
- 请确认 `application-dev.yml` 中数据库用户名、密码与本机一致
- 请确认 Redis `6379` 端口可访问，并配置正确密码

## 适合写进简历的项目描述

### 简历项目描述

**实习投递管理系统｜Java 后端开发｜RuoYi-Vue-Plus 二次开发**

基于 RuoYi-Vue-Plus 5.X 二次开发实习投递管理系统，围绕 Java 后端实习求职场景设计公司、岗位、简历、投递、面试、标签、附件和统计看板等模块。负责后端业务建模、数据库设计、CRUD 接口、权限控制、数据隔离、Excel 导入导出、投递状态流转日志和统计接口开发，并完成前端管理页面、投递 Kanban 看板和可视化图表联调。

### 可量化亮点

- 设计 9 张核心业务表，覆盖公司、岗位、投递、面试、简历、标签、附件等求职业务对象
- 实现 8 个业务模块和 1 个统计看板，支持投递全流程管理
- 实现普通用户和管理员数据隔离，防止越权访问他人投递记录
- 实现投递状态流转日志，支持状态追踪和面试复盘
- 实现公司、岗位、投递 Excel 导入导出和导入模板，提升批量录入效率
- 实现城市、技术栈、周投递趋势、公司类型分布等多维统计

### 面试讲解重点

- 为什么选择 RuoYi-Vue-Plus 作为二开基座
- 如何从求职流程抽象出领域模型和表关系
- 如何设计投递状态机和状态变更日志
- 如何在 Service 层做数据隔离和越权校验
- 如何复用项目已有 Excel、分页、权限、文件上传能力
- 如何设计统计接口并保证普通用户只能统计自己的数据

## 致谢

本项目基于开源项目 [dromara/RuoYi-Vue-Plus](https://github.com/dromara/RuoYi-Vue-Plus) 二次开发，感谢原项目提供的后台管理基础能力。
