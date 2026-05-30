# RAG 评估数据复现说明

这份说明用于生成简历中可以引用的真实 RAG 评估数据，不用于编造指标。

## 前置条件

1. PostgreSQL + pgvector 可用，项目默认连接：

```text
jdbc:postgresql://localhost:5432/postgres
username: postgres
password: postgres
```

2. 设置模型环境变量：

```powershell
$env:AIXORA_STORE_API_KEY="你的聊天模型 key"
$env:MODELSCOPE_API_KEY="你的魔搭 ModelScope Token"
```

3. 启动项目：

```powershell
.\mvnw.cmd spring-boot:run
```

## 运行评估

另开一个 PowerShell 终端，在项目根目录执行：

```powershell
.\scripts\run-rag-evaluation.ps1
```

脚本会自动执行：

1. 创建临时知识库。
2. 上传 `docs/项目面试深度辅导报告.md`。
3. 等待文档状态变成 `VECTORIZED`。
4. 使用 `docs/rag-evaluation-questions.json` 调用 `/api/chat/evaluate`。
5. 输出结果到 `docs/rag-evaluation-result.json`。

## 简历数据怎么写

只有当 `docs/rag-evaluation-result.json` 真实生成后，才能把结果写进简历。

模板：

```text
构建 10 条项目知识库评估问题集，通过 /api/chat/evaluate 统计检索命中率、平均召回数和平均耗时；在 topK=5、similarityThreshold=0.35 下，命中率为 X%，平均召回 Y 个片段，平均检索耗时 Z ms。
```

不要写没有跑出来的数据，也不要把当前轻量关键词召回写成 BM25。
