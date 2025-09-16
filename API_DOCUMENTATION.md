《健康大数据应用创新研发中心统计分析》后端API文档
1. 全局说明
   根路径 (Base URL): 所有API的请求根路径为 http://localhost:8080。

认证方式 (Authentication):

除登录注册等少数公开接口外，所有API均需进行JWT认证。

前端在每次请求时，需要在请求头 (Header) 中加入 Authorization 字段，其值为 Bearer <Your_JWT_Token>。

Token 可在成功登录后从 /api/auth/login 接口的响应中获取。

标准响应格式 (Standard Response): 所有API均返回统一的 CommonResult 格式。

成功响应示例:

JSON

{
"code": 200,
"data": { ... }, // 具体数据内容
"msg": "成功",
"total": 100 // (仅分页接口提供)
}
失败响应示例:

JSON

{
"code": 403,
"data": null,
"msg": "没有该操作权限",
"total": null
}
2. 认证模块 (AuthController)
   路径: /api/auth

2.1 用户注册
功能: 创建一个新用户，默认分配为“分析师”角色。

路径: POST /api/auth/register

所需角色: 无 (公开接口)

请求体 (Request Body):

JSON

{
"userName": "newUser",
"password": "password123",
"email": "newuser@example.com",
"phoneNumber": "13800138000"
}
成功响应 (Success Response): 200 OK

JSON

{
"code": 200,
"data": {
"userId": 6,
"userName": "newUser",
"passwordHash": null, // 密码不会被返回
"email": "newuser@example.com",
"phoneNumber": "13800138000",
// ... 其他用户信息
},
"msg": "成功"
}
2.2 请求登录验证码
功能: 为指定用户生成一个5分钟有效的登录验证码。

路径: POST /api/auth/request-login-code

所需角色: 无 (公开接口)

请求体 (Request Body):

JSON

{
"userName": "admin"
}
成功响应 (Success Response): 200 OK

JSON

{
"code": 200,
"data": "验证码已生成（模拟）：123456", // data中为模拟返回的验证码，方便测试
"msg": "成功"
}
2.3 用户登录
功能: 用户使用用户名、密码和验证码进行登录，成功后返回JWT Token。

路径: POST /api/auth/login

所需角色: 无 (公开接口)

请求体 (Request Body):

JSON

{
"userName": "admin",
"password": "123456",
"verificationCode": "123456"
}
成功响应 (Success Response): 200 OK

JSON

{
"code": 200,
"data": {
"token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
"userId": 1,
"userName": "admin",
"roles": ["ADMIN"]
},
"msg": "成功"
}
3. 用户管理模块 (UserController)
   路径: /api/users

所需角色: ADMIN (系统管理员)

接口列表:

GET /api/users/page: 分页查询用户列表。

Query参数: pageNo (页码), pageSize (每页数量)。

GET /api/users/{id}: 根据ID查询单个用户信息。

POST /api/users: 新增用户 (不处理密码，通常配合注册接口使用)。

PUT /api/users: 更新用户信息。

DELETE /api/users/{id}: 根据ID逻辑删除用户。

4. 角色管理模块 (RoleController)
   路径: /api/roles

所需角色: ADMIN (系统管理员)

接口列表:

GET /api/roles/page: 分页查询角色列表。

GET /api/roles/{id}: 根据ID查询单个角色信息。

POST /api/roles: 新增角色。

PUT /api/roles: 更新角色信息。

DELETE /api/roles/{id}: 根据ID逻辑删除角色。

5. 权限管理模块 (PermissionController)
   路径: /api/permissions

所需角色: ADMIN (系统管理员)

接口列表:

GET /api/permissions/page: 分页查询权限列表。

GET /api/permissions/{id}: 根据ID查询单个权限信息。

POST /api/permissions: 新增权限。

PUT /api/permissions: 更新权限信息。

DELETE /api/permissions/{id}: 根据ID物理删除权限。

6. 权限分配模块
   6.1 用户-角色分配 (UserRoleController)
   路径: /api/user-roles

所需角色: ADMIN

接口列表:

POST /api/user-roles: 为用户分配角色。请求体: {"userId": 1, "roleId": 2}。

DELETE /api/user-roles: 移除用户的角色。请求体同上。

GET /api/user-roles/user/{userId}: 查询指定用户拥有的所有角色ID。

6.2 角色-权限分配 (RolePermissionController)
路径: /api/role-permissions

所需角色: ADMIN

接口列表:

POST /api/role-permissions: 为角色分配权限。请求体: {"roleId": 2, "permissionId": 1}。

DELETE /api/role-permissions: 移除角色的权限。请求体同上。

GET /api/role-permissions/role/{roleId}: 查询指定角色拥有的所有权限ID。

7. 患者记录管理模块 (PatientRecordController)
   路径: /api/records

GET /api/records/page: 分页查询患者记录。

所需角色: ADMIN, RESEARCHER, ANALYST

GET /api/records/{id}: 根据ID查询单条记录。

所需角色: ADMIN, RESEARCHER, ANALYST

POST /api/records: 新增一条患者记录。

所需角色: RESEARCHER

PUT /api/records: 更新一条患者记录。

所需角色: RESEARCHER

DELETE /api/records/{id}: 逻辑删除一条记录。

所需角色: ADMIN, RESEARCHER

POST /api/records/import: 通过Excel批量导入数据。

所需角色: RESEARCHER

请求类型: multipart/form-data

参数: file (上传的Excel文件)

GET /api/records/export: 将所有数据导出为Excel文件。

所需角色: ADMIN, ANALYST

备注: 此接口直接返回文件流，浏览器会自动触发下载。

8. 数据管理高级功能 (DataManagementController)
   路径: /api/data-management

POST /api/data-management/cleanse: 执行数据清洗。

功能: 扫描所有记录，找出身高或体重数据无效（<=0）的记录。

所需角色: ADMIN, RESEARCHER

成功响应: 返回一个包含 totalRecordsChecked, invalidRecordsFound, invalidRecordIds 等字段的报告。

POST /api/data-management/deduplicate: 执行数据去重。

功能: 根据 patient_identifier 字段去重，保留最新的一条记录。

所需角色: ADMIN, RESEARCHER

成功响应: 返回一个包含 totalDuplicatesFound, totalRecordsRemoved 等字段的报告。

9. 标签管理模块
   9.1 标签管理 (TagController)
   路径: /api/tags

接口列表:

GET /api/tags: 获取所有已创建的标签。

所需角色: ADMIN, RESEARCHER, ANALYST

POST /api/tags: 创建一个新标签。

所需角色: ADMIN, RESEARCHER, ANALYST

请求体: {"tagName": "高血压", "tagDescription": "确诊为高血压的样本"}

DELETE /api/tags/{id}: 根据ID删除一个标签。

所需角色: ADMIN

9.2 记录与标签关联 (PatientRecordTagController)
路径: /api/record-tags

接口列表:

POST /api/record-tags: 为一条记录打上标签。

所需角色: ADMIN, RESEARCHER

请求体: {"recordId": 101, "tagId": 1}

DELETE /api/record-tags: 移除记录的某个标签。请求体同上。

所需角色: ADMIN, RESEARCHER

GET /api/record-tags/record/{recordId}: 查询某条记录拥有的所有标签。

所需角色: ADMIN, RESEARCHER, ANALYST

GET /api/record-tags/tag/{tagId}: 查询拥有某个标签的所有记录。

所需角色: ADMIN, RESEARCHER, ANALYST

10. 统计分析模块 (StatisticsController)
    路径: /api/statistics

GET /api/statistics: 获取描述性统计。

功能: 计算所有记录的总数，以及身高和体重的均值、中位数、标准差。

所需角色: ADMIN, ANALYST

成功响应: 返回一个 StatisticsDto 对象。

GET /api/statistics/grouped-by-type: 获取分组对比统计。

功能: 按 record_type 分组，计算每个组的总数、平均身高和平均体重。

所需角色: ADMIN, ANALYST

成功响应: 返回 GroupedStatisticsDto 对象列表，非常适合用于生成柱状图。

GET /api/statistics/correlation: 获取相关性分析。

功能: 计算身高和体重之间的皮尔逊相关系数。

所需角色: ADMIN, ANALYST

成功响应: 返回一个 CorrelationDto 对象，包含系数值和文字解释。

GET /api/statistics/trend/weight-by-month: 获取趋势分析。

功能: 按月度统计平均体重的变化趋势。

所需角色: ADMIN, ANALYST

成功响应: 返回一个 TrendAnalysisDto 对象，其 dataPoints 字段是时间序列数据，非常适合用于生成折线图。

11. 日志审计模块 (OperationLogController)
    路径: /api/logs

GET /api/logs/{id}: 根据ID查询单条日志。

所需角色: ADMIN, AUDITOR

POST /api/logs/search: 高级搜索和分页查询日志。

所需角色: ADMIN, AUDITOR

请求体 (Request Body): 包含分页参数 pageNo, pageSize 和筛选参数 userName, operationType, startTime, endTime。所有筛选参数均为可选。

JSON

{
"pageNo": 1,
"pageSize": 10,
"userName": "admin",
"operationType": "DATA_IMPORT",
"startTime": "2023-10-01T00:00:00",
"endTime": "2023-10-31T23:59:59"
}