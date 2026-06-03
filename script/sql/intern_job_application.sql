-- ----------------------------
-- 实习投递管理系统数据库设计
-- 依赖：先执行 ry_vue_5.X.sql
-- 说明：
-- 1. 主键使用 MyBatis-Plus ASSIGN_ID 雪花 ID。
-- 2. tenant_id/create_dept/create_by/create_time/update_by/update_time/del_flag 为 RuoYi-Vue-Plus 通用字段。
-- 3. 不使用物理外键，业务层维护数据关系，便于多租户、逻辑删除和代码生成器处理。
-- ----------------------------

-- ----------------------------
-- 1、公司表
-- 作用：维护投递目标公司主体信息。
-- 关系：一家公司可包含多个岗位、多个投递记录，可通过 intern_biz_tag_rel 绑定公司标签。
-- ----------------------------
create table intern_company (
    id              bigint(20)      not null                   comment '公司ID',
    tenant_id       varchar(20)     default '000000'           comment '租户编号',
    company_name    varchar(100)    not null                   comment '公司名称',
    short_name      varchar(60)     default null               comment '公司简称',
    company_type    varchar(30)     default null               comment '公司类型',
    industry        varchar(50)     default null               comment '所属行业',
    city            varchar(50)     default null               comment '所在城市',
    address         varchar(255)    default null               comment '公司地址',
    company_size    varchar(30)     default null               comment '公司规模',
    financing_stage varchar(30)     default null               comment '融资阶段',
    website         varchar(255)    default null               comment '官网地址',
    source          varchar(50)     default null               comment '信息来源',
    priority        varchar(10)     default 'medium'           comment '优先级（high高 medium中 low低）',
    status          char(1)         default '0'                comment '状态（0正常 1停用）',
    description     varchar(1000)   default null               comment '公司简介',
    remark          varchar(500)    default null               comment '备注',
    create_dept     bigint(20)      default null               comment '创建部门',
    create_by       bigint(20)      default null               comment '创建者',
    create_time     datetime                                   comment '创建时间',
    update_by       bigint(20)      default null               comment '更新者',
    update_time     datetime                                   comment '更新时间',
    del_flag        char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    primary key (id),
    key idx_intern_company_name (tenant_id, company_name),
    key idx_intern_company_city (tenant_id, city),
    key idx_intern_company_priority (tenant_id, priority),
    key idx_intern_company_status (tenant_id, status, del_flag)
) engine=innodb comment = '实习投递公司表';


-- ----------------------------
-- 2、岗位表
-- 作用：维护公司下的实习岗位、JD、薪资、投递来源等信息。
-- 关系：多条岗位归属同一家公司；投递记录通过 job_id 关联岗位；可通过 intern_biz_tag_rel 绑定岗位标签。
-- ----------------------------
create table intern_job (
    id                  bigint(20)      not null                   comment '岗位ID',
    tenant_id           varchar(20)     default '000000'           comment '租户编号',
    company_id          bigint(20)      not null                   comment '公司ID',
    job_name            varchar(100)    not null                   comment '岗位名称',
    job_type            varchar(50)     default 'java_backend'     comment '岗位类型',
    city                varchar(50)     default null               comment '工作城市',
    salary_min          decimal(10,2)   default null               comment '薪资下限',
    salary_max          decimal(10,2)   default null               comment '薪资上限',
    education_required  varchar(30)     default null               comment '学历要求',
    experience_required varchar(50)     default null               comment '经验要求',
    tech_stack          varchar(500)    default null               comment '技术栈',
    jd_url              varchar(500)    default null               comment 'JD链接',
    deadline_time       datetime                                   comment '投递截止时间',
    job_status          varchar(30)     default 'open'             comment '岗位状态（open开放 paused暂停 closed关闭）',
    remark              varchar(500)    default null               comment '备注',
    create_dept         bigint(20)      default null               comment '创建部门',
    create_by           bigint(20)      default null               comment '创建者',
    create_time         datetime                                   comment '创建时间',
    update_by           bigint(20)      default null               comment '更新者',
    update_time         datetime                                   comment '更新时间',
    del_flag            char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    primary key (id),
    key idx_intern_job_company (tenant_id, company_id, del_flag),
    key idx_intern_job_name (tenant_id, job_name),
    key idx_intern_job_status (tenant_id, job_status, del_flag),
    key idx_intern_job_city (tenant_id, city),
    key idx_intern_job_tech_stack (tenant_id, tech_stack(100)),
    key idx_intern_job_deadline (tenant_id, deadline_time)
) engine=innodb comment = '实习投递岗位表';


-- ----------------------------
-- 3、投递记录表
-- 作用：记录一次岗位投递的完整业务主线，是系统核心事实表。
-- 关系：关联公司、岗位、简历版本；状态变化写入 intern_application_status_log；面试记录通过 application_id 关联。
-- ----------------------------
create table intern_application (
    id               bigint(20)      not null                   comment '投递ID',
    tenant_id        varchar(20)     default '000000'           comment '租户编号',
    company_id       bigint(20)      not null                   comment '公司ID',
    job_id           bigint(20)      not null                   comment '岗位ID',
    resume_id        bigint(20)      default null               comment '简历版本ID',
    apply_channel    varchar(30)     default null               comment '投递渠道',
    apply_time       datetime                                   comment '投递时间',
    current_status   varchar(30)     default 'pending'          comment '当前状态（pending待投递 applied已投递 written笔试 interview面试 offer Offer rejected已拒绝 abandoned已放弃）',
    priority         varchar(10)     default 'medium'           comment '优先级（high高 medium中 low低）',
    expected_salary  varchar(50)     default null               comment '期望薪资',
    contact_name     varchar(50)     default null               comment '联系人',
    contact_info     varchar(100)    default null               comment '联系方式',
    next_follow_time datetime                                   comment '下次跟进时间',
    last_follow_time datetime                                   comment '最后跟进时间',
    result           varchar(30)     default null               comment '投递结果',
    fail_reason      varchar(255)    default null               comment '失败原因',
    version          bigint(20)      default 0                  comment '乐观锁版本',
    remark           varchar(1000)   default null               comment '备注',
    create_dept      bigint(20)      default null               comment '创建部门',
    create_by        bigint(20)      default null               comment '创建者',
    create_time      datetime                                   comment '创建时间',
    update_by        bigint(20)      default null               comment '更新者',
    update_time      datetime                                   comment '更新时间',
    del_flag         char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    primary key (id),
    key idx_intern_app_company (tenant_id, company_id, del_flag),
    key idx_intern_app_job (tenant_id, job_id, del_flag),
    key idx_intern_app_resume (tenant_id, resume_id),
    key idx_intern_app_status (tenant_id, current_status, del_flag),
    key idx_intern_app_apply_time (tenant_id, apply_time),
    key idx_intern_app_next_follow (tenant_id, next_follow_time),
    key idx_intern_app_create_by (tenant_id, create_by, del_flag),
    key idx_intern_app_user_job (tenant_id, create_by, job_id, del_flag)
) engine=innodb comment = '实习投递记录表';


-- ----------------------------
-- 4、投递状态变更日志表
-- 作用：记录投递状态的每一次流转，支持面试讲解中的状态机、审计和复盘。
-- 关系：多条状态日志归属一条投递记录。
-- ----------------------------
create table intern_application_status_log (
    id             bigint(20)      not null                   comment '日志ID',
    tenant_id      varchar(20)     default '000000'           comment '租户编号',
    application_id bigint(20)      not null                   comment '投递ID',
    from_status    varchar(30)     default null               comment '变更前状态',
    to_status      varchar(30)     not null                   comment '变更后状态',
    change_time    datetime                                   comment '变更时间',
    operator_id    bigint(20)      default null               comment '操作人ID',
    change_reason  varchar(255)    default null               comment '变更原因',
    note           varchar(1000)   default null               comment '说明',
    create_dept    bigint(20)      default null               comment '创建部门',
    create_by      bigint(20)      default null               comment '创建者',
    create_time    datetime                                   comment '创建时间',
    update_by      bigint(20)      default null               comment '更新者',
    update_time    datetime                                   comment '更新时间',
    del_flag       char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    primary key (id),
    key idx_intern_status_log_app (tenant_id, application_id, del_flag),
    key idx_intern_status_log_to (tenant_id, to_status),
    key idx_intern_status_log_time (tenant_id, change_time),
    key idx_intern_status_log_operator (tenant_id, operator_id)
) engine=innodb comment = '实习投递状态变更日志表';


-- ----------------------------
-- 5、面试记录表
-- 作用：记录笔试、技术面、HR面等安排、结果和复盘。
-- 关系：多条面试记录归属一条投递记录，可通过附件表挂载录音、题目、复盘材料等。
-- ----------------------------
create table intern_interview (
    id               bigint(20)      not null                   comment '面试ID',
    tenant_id        varchar(20)     default '000000'           comment '租户编号',
    application_id   bigint(20)      not null                   comment '投递ID',
    round_no         int(4)          default 1                  comment '轮次',
    interview_type   varchar(30)     default null               comment '面试类型',
    interview_time   datetime                                   comment '面试时间',
    location         varchar(255)    default null               comment '面试地点或会议链接',
    interviewer      varchar(100)    default null               comment '面试官',
    question_note    text                                       comment '题目记录',
    review_note      text                                       comment '复盘内容',
    result           varchar(30)     default null               comment '面试结果（pending待定 pass通过 fail未通过 cancel取消）',
    next_follow_time datetime                                   comment '下次跟进时间',
    remark           varchar(1000)   default null               comment '备注',
    create_dept      bigint(20)      default null               comment '创建部门',
    create_by        bigint(20)      default null               comment '创建者',
    create_time      datetime                                   comment '创建时间',
    update_by        bigint(20)      default null               comment '更新者',
    update_time      datetime                                   comment '更新时间',
    del_flag         char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    primary key (id),
    key idx_intern_interview_app (tenant_id, application_id, del_flag),
    key idx_intern_interview_time (tenant_id, interview_time),
    key idx_intern_interview_result (tenant_id, result, del_flag),
    key idx_intern_interview_type (tenant_id, interview_type)
) engine=innodb comment = '实习投递面试记录表';


-- ----------------------------
-- 6、简历版本表
-- 作用：维护不同方向、不同版本的简历，支持投递记录绑定投递时使用的简历版本。
-- 关系：投递记录通过 resume_id 关联简历版本；简历文件通过 intern_attachment 绑定。
-- ----------------------------
create table intern_resume (
    id               bigint(20)      not null                   comment '简历ID',
    tenant_id        varchar(20)     default '000000'           comment '租户编号',
    resume_name      varchar(100)    not null                   comment '简历名称',
    target_direction varchar(50)     not null                   comment '目标岗位方向',
    file_address     varchar(500)    default null               comment '文件地址',
    version_no       varchar(30)     default null               comment '版本号',
    oss_id           bigint(20)      default null               comment 'OSS文件ID',
    attachment_id    bigint(20)      default null               comment '附件ID',
    is_default       char(1)         default 'N'                comment '是否默认（Y是 N否）',
    remark           varchar(500)    default null               comment '备注',
    create_dept      bigint(20)      default null               comment '创建部门',
    create_by        bigint(20)      default null               comment '创建者',
    create_time      datetime                                   comment '创建时间',
    update_by        bigint(20)      default null               comment '更新者',
    update_time      datetime                                   comment '更新时间',
    del_flag         char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    primary key (id),
    key idx_intern_resume_direction (tenant_id, target_direction, del_flag),
    key idx_intern_resume_default (tenant_id, create_by, target_direction, is_default, del_flag),
    key idx_intern_resume_version (tenant_id, resume_name, version_no),
    key idx_intern_resume_oss (tenant_id, oss_id)
) engine=innodb comment = '实习投递简历版本表';


-- ----------------------------
-- 7、标签表
-- 作用：维护可复用标签，例如大厂、外企、远程、Java、Spring、算法多等。
-- 关系：通过 intern_biz_tag_rel 与公司或岗位建立多对多关系。
-- ----------------------------
create table intern_tag (
    id          bigint(20)      not null                   comment '标签ID',
    tenant_id   varchar(20)     default '000000'           comment '租户编号',
    tag_name    varchar(50)     not null                   comment '标签名称',
    tag_type    varchar(30)     default 'company'          comment '标签类型（company公司 job岗位 application投递）',
    color       varchar(30)     default null               comment '标签颜色',
    sort        int(4)          default 0                  comment '显示顺序',
    status      char(1)         default '0'                comment '状态（0正常 1停用）',
    remark      varchar(500)    default null               comment '备注',
    create_dept bigint(20)      default null               comment '创建部门',
    create_by   bigint(20)      default null               comment '创建者',
    create_time datetime                                   comment '创建时间',
    update_by   bigint(20)      default null               comment '更新者',
    update_time datetime                                   comment '更新时间',
    del_flag    char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    primary key (id),
    key idx_intern_tag_name (tenant_id, tag_name),
    key idx_intern_tag_type (tenant_id, tag_type, status, del_flag),
    key idx_intern_tag_sort (tenant_id, sort)
) engine=innodb comment = '实习投递标签表';


-- ----------------------------
-- 8、公司/岗位标签关联表
-- 作用：维护标签与公司、岗位的多对多关系。
-- 关系：biz_type=company 时 biz_id 指向 intern_company.id；biz_type=job 时 biz_id 指向 intern_job.id；biz_type=application 时 biz_id 指向 intern_application.id；tag_id 指向 intern_tag.id。
-- ----------------------------
create table intern_biz_tag_rel (
    id          bigint(20)      not null                   comment '关联ID',
    tenant_id   varchar(20)     default '000000'           comment '租户编号',
    biz_type    varchar(30)     not null                   comment '业务类型（company公司 job岗位 application投递）',
    biz_id      bigint(20)      not null                   comment '业务ID',
    tag_id      bigint(20)      not null                   comment '标签ID',
    create_dept bigint(20)      default null               comment '创建部门',
    create_by   bigint(20)      default null               comment '创建者',
    create_time datetime                                   comment '创建时间',
    update_by   bigint(20)      default null               comment '更新者',
    update_time datetime                                   comment '更新时间',
    del_flag    char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    primary key (id),
    key idx_intern_tag_rel_biz (tenant_id, biz_type, biz_id, del_flag),
    key idx_intern_tag_rel_tag (tenant_id, tag_id, del_flag),
    key idx_intern_tag_rel_lookup (tenant_id, biz_type, biz_id, tag_id)
) engine=innodb comment = '实习投递标签关联表';


-- ----------------------------
-- 9、附件表
-- 作用：统一维护实习投递业务附件，例如简历文件、JD截图、面试题、复盘文档等。
-- 关系：biz_type 标识附件归属对象；oss_id 指向系统对象存储表 sys_oss.oss_id。
-- ----------------------------
create table intern_attachment (
    id              bigint(20)      not null                   comment '附件ID',
    tenant_id       varchar(20)     default '000000'           comment '租户编号',
    biz_type        varchar(30)     not null                   comment '业务类型（company公司 job岗位 application投递 interview面试 resume简历）',
    biz_id          bigint(20)      not null                   comment '业务ID',
    attachment_type varchar(30)     default 'other'            comment '附件类型（resume简历 jd职位描述 interview面试 review复盘 other其他）',
    oss_id          bigint(20)      default null               comment 'OSS文件ID',
    attachment_name varchar(255)    not null                   comment '附件名称',
    original_name   varchar(255)    default null               comment '原始文件名',
    file_suffix     varchar(20)     default null               comment '文件后缀',
    file_size       bigint(20)      default null               comment '文件大小（字节）',
    file_url        varchar(500)    default null               comment '文件访问地址',
    sort            int(4)          default 0                  comment '显示顺序',
    remark          varchar(500)    default null               comment '备注',
    create_dept     bigint(20)      default null               comment '创建部门',
    create_by       bigint(20)      default null               comment '创建者',
    create_time     datetime                                   comment '创建时间',
    update_by       bigint(20)      default null               comment '更新者',
    update_time     datetime                                   comment '更新时间',
    del_flag        char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    primary key (id),
    key idx_intern_attach_biz (tenant_id, biz_type, biz_id, del_flag),
    key idx_intern_attach_oss (tenant_id, oss_id),
    key idx_intern_attach_type (tenant_id, attachment_type, del_flag),
    key idx_intern_attach_create_time (tenant_id, create_time)
) engine=innodb comment = '实习投递附件表';


-- ----------------------------
-- 菜单权限：实习投递目录
-- ----------------------------
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12000, '实习投递', 0, 6, 'intern', null, '', 1, 0, 'M', '0', '0', '', 'guide', 103, 1, sysdate(), null, null, '实习投递管理目录');

-- ----------------------------
-- 菜单权限：求职统计看板
-- ----------------------------
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12005, '统计看板', 12000, 0, 'dashboard', 'intern/dashboard/index', '', 1, 0, 'C', '0', '0', 'intern:dashboard:list', 'chart', 103, 1, sysdate(), null, null, '求职统计看板菜单');

-- ----------------------------
-- 菜单权限：公司管理
-- ----------------------------
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12010, '公司管理', 12000, 1, 'company', 'intern/company/index', '', 1, 0, 'C', '0', '0', 'intern:company:list', 'company', 103, 1, sysdate(), null, null, '公司管理菜单');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12011, '公司查询', 12010, 1, '#', '', '', 1, 0, 'F', '0', '0', 'intern:company:query', '#', 103, 1, sysdate(), null, null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12012, '公司新增', 12010, 2, '#', '', '', 1, 0, 'F', '0', '0', 'intern:company:add', '#', 103, 1, sysdate(), null, null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12013, '公司修改', 12010, 3, '#', '', '', 1, 0, 'F', '0', '0', 'intern:company:edit', '#', 103, 1, sysdate(), null, null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12014, '公司删除', 12010, 4, '#', '', '', 1, 0, 'F', '0', '0', 'intern:company:remove', '#', 103, 1, sysdate(), null, null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12015, '公司导出', 12010, 5, '#', '', '', 1, 0, 'F', '0', '0', 'intern:company:export', '#', 103, 1, sysdate(), null, null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12016, '公司导入', 12010, 6, '#', '', '', 1, 0, 'F', '0', '0', 'intern:company:import', '#', 103, 1, sysdate(), null, null, '');

-- ----------------------------
-- 菜单权限：岗位管理
-- ----------------------------
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12020, '岗位管理', 12000, 2, 'job', 'intern/job/index', '', 1, 0, 'C', '0', '0', 'intern:job:list', 'list', 103, 1, sysdate(), null, null, '岗位管理菜单');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12021, '岗位查询', 12020, 1, '#', '', '', 1, 0, 'F', '0', '0', 'intern:job:query', '#', 103, 1, sysdate(), null, null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12022, '岗位新增', 12020, 2, '#', '', '', 1, 0, 'F', '0', '0', 'intern:job:add', '#', 103, 1, sysdate(), null, null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12023, '岗位修改', 12020, 3, '#', '', '', 1, 0, 'F', '0', '0', 'intern:job:edit', '#', 103, 1, sysdate(), null, null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12024, '岗位删除', 12020, 4, '#', '', '', 1, 0, 'F', '0', '0', 'intern:job:remove', '#', 103, 1, sysdate(), null, null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12025, '岗位导出', 12020, 5, '#', '', '', 1, 0, 'F', '0', '0', 'intern:job:export', '#', 103, 1, sysdate(), null, null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12026, '岗位导入', 12020, 6, '#', '', '', 1, 0, 'F', '0', '0', 'intern:job:import', '#', 103, 1, sysdate(), null, null, '');

-- ----------------------------
-- 菜单权限：简历版本管理
-- ----------------------------
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12030, '简历版本', 12000, 3, 'resume', 'intern/resume/index', '', 1, 0, 'C', '0', '0', 'intern:resume:list', 'documentation', 103, 1, sysdate(), null, null, '简历版本菜单');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12031, '简历查询', 12030, 1, '#', '', '', 1, 0, 'F', '0', '0', 'intern:resume:query', '#', 103, 1, sysdate(), null, null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12032, '简历新增', 12030, 2, '#', '', '', 1, 0, 'F', '0', '0', 'intern:resume:add', '#', 103, 1, sysdate(), null, null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12033, '简历修改', 12030, 3, '#', '', '', 1, 0, 'F', '0', '0', 'intern:resume:edit', '#', 103, 1, sysdate(), null, null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12034, '简历删除', 12030, 4, '#', '', '', 1, 0, 'F', '0', '0', 'intern:resume:remove', '#', 103, 1, sysdate(), null, null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12035, '设置默认简历', 12030, 5, '#', '', '', 1, 0, 'F', '0', '0', 'intern:resume:setDefault', '#', 103, 1, sysdate(), null, null, '');

-- ----------------------------
-- 菜单权限：投递记录管理
-- ----------------------------
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12040, '投递记录', 12000, 4, 'application', 'intern/application/index', '', 1, 0, 'C', '0', '0', 'intern:application:list', 'education', 103, 1, sysdate(), null, null, '投递记录菜单');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12041, '投递查询', 12040, 1, '#', '', '', 1, 0, 'F', '0', '0', 'intern:application:query', '#', 103, 1, sysdate(), null, null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12042, '投递新增', 12040, 2, '#', '', '', 1, 0, 'F', '0', '0', 'intern:application:add', '#', 103, 1, sysdate(), null, null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12043, '投递修改', 12040, 3, '#', '', '', 1, 0, 'F', '0', '0', 'intern:application:edit', '#', 103, 1, sysdate(), null, null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12044, '投递删除', 12040, 4, '#', '', '', 1, 0, 'F', '0', '0', 'intern:application:remove', '#', 103, 1, sysdate(), null, null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12045, '状态流转', 12040, 5, '#', '', '', 1, 0, 'F', '0', '0', 'intern:application:changeStatus', '#', 103, 1, sysdate(), null, null, '');

-- ----------------------------
-- 菜单权限：面试记录管理
-- ----------------------------
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12050, '面试记录', 12000, 5, 'interview', 'intern/interview/index', '', 1, 0, 'C', '0', '0', 'intern:interview:list', 'date', 103, 1, sysdate(), null, null, '面试记录菜单');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12051, '面试查询', 12050, 1, '#', '', '', 1, 0, 'F', '0', '0', 'intern:interview:query', '#', 103, 1, sysdate(), null, null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12052, '面试新增', 12050, 2, '#', '', '', 1, 0, 'F', '0', '0', 'intern:interview:add', '#', 103, 1, sysdate(), null, null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12053, '面试修改', 12050, 3, '#', '', '', 1, 0, 'F', '0', '0', 'intern:interview:edit', '#', 103, 1, sysdate(), null, null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12054, '面试删除', 12050, 4, '#', '', '', 1, 0, 'F', '0', '0', 'intern:interview:remove', '#', 103, 1, sysdate(), null, null, '');

-- ----------------------------
-- 菜单权限：标签管理
-- ----------------------------
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12060, '标签管理', 12000, 6, 'tag', 'intern/tag/index', '', 1, 0, 'C', '0', '0', 'intern:tag:list', 'price-tag', 103, 1, sysdate(), null, null, '标签管理菜单');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12061, '标签查询', 12060, 1, '#', '', '', 1, 0, 'F', '0', '0', 'intern:tag:query', '#', 103, 1, sysdate(), null, null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12062, '标签新增', 12060, 2, '#', '', '', 1, 0, 'F', '0', '0', 'intern:tag:add', '#', 103, 1, sysdate(), null, null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12063, '标签修改', 12060, 3, '#', '', '', 1, 0, 'F', '0', '0', 'intern:tag:edit', '#', 103, 1, sysdate(), null, null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12064, '标签删除', 12060, 4, '#', '', '', 1, 0, 'F', '0', '0', 'intern:tag:remove', '#', 103, 1, sysdate(), null, null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12065, '标签绑定', 12060, 5, '#', '', '', 1, 0, 'F', '0', '0', 'intern:tag:bind', '#', 103, 1, sysdate(), null, null, '');

-- ----------------------------
-- 菜单权限：附件管理
-- ----------------------------
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12070, '附件管理', 12000, 7, 'attachment', 'intern/attachment/index', '', 1, 0, 'C', '0', '0', 'intern:attachment:list', 'folder-opened', 103, 1, sysdate(), null, null, '附件管理菜单');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12071, '附件查询', 12070, 1, '#', '', '', 1, 0, 'F', '0', '0', 'intern:attachment:query', '#', 103, 1, sysdate(), null, null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12072, '附件新增', 12070, 2, '#', '', '', 1, 0, 'F', '0', '0', 'intern:attachment:add', '#', 103, 1, sysdate(), null, null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12073, '附件修改', 12070, 3, '#', '', '', 1, 0, 'F', '0', '0', 'intern:attachment:edit', '#', 103, 1, sysdate(), null, null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12074, '附件删除', 12070, 4, '#', '', '', 1, 0, 'F', '0', '0', 'intern:attachment:remove', '#', 103, 1, sysdate(), null, null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12075, '附件下载', 12070, 5, '#', '', '', 1, 0, 'F', '0', '0', 'intern:attachment:download', '#', 103, 1, sysdate(), null, null, '');

-- ----------------------------
-- 菜单权限补充：导出按钮与普通用户角色授权
-- ----------------------------
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12036, '简历导出', 12030, 6, '#', '', '', 1, 0, 'F', '0', '0', 'intern:resume:export', '#', 103, 1, sysdate(), null, null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12046, '投递导出', 12040, 6, '#', '', '', 1, 0, 'F', '0', '0', 'intern:application:export', '#', 103, 1, sysdate(), null, null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12047, '投递导入', 12040, 7, '#', '', '', 1, 0, 'F', '0', '0', 'intern:application:import', '#', 103, 1, sysdate(), null, null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12055, '面试导出', 12050, 5, '#', '', '', 1, 0, 'F', '0', '0', 'intern:interview:export', '#', 103, 1, sysdate(), null, null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12066, '标签导出', 12060, 6, '#', '', '', 1, 0, 'F', '0', '0', 'intern:tag:export', '#', 103, 1, sysdate(), null, null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
values(12076, '附件导出', 12070, 6, '#', '', '', 1, 0, 'F', '0', '0', 'intern:attachment:export', '#', 103, 1, sysdate(), null, null, '');

-- 默认普通用户角色（role_id = 4，仅本人数据）授权实习投递管理系统菜单。
-- 超级管理员自动拥有全部权限；租户管理员或其他管理角色可在“系统管理-角色管理”中勾选以下菜单。
INSERT IGNORE INTO sys_role_menu(role_id, menu_id) VALUES
(4, 12000),
(4, 12005),
(4, 12010), (4, 12011), (4, 12012), (4, 12013), (4, 12014), (4, 12015), (4, 12016),
(4, 12020), (4, 12021), (4, 12022), (4, 12023), (4, 12024), (4, 12025), (4, 12026),
(4, 12030), (4, 12031), (4, 12032), (4, 12033), (4, 12034), (4, 12035), (4, 12036),
(4, 12040), (4, 12041), (4, 12042), (4, 12043), (4, 12044), (4, 12045), (4, 12046), (4, 12047),
(4, 12050), (4, 12051), (4, 12052), (4, 12053), (4, 12054), (4, 12055),
(4, 12060), (4, 12061), (4, 12062), (4, 12063), (4, 12064), (4, 12065), (4, 12066),
(4, 12070), (4, 12071), (4, 12072), (4, 12073), (4, 12074), (4, 12075), (4, 12076);
