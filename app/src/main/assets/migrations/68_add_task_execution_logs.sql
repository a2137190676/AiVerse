-- 定时任务执行历史：新增 task_execution_logs 表（#318 P2）
CREATE TABLE IF NOT EXISTS task_execution_logs (
    id TEXT NOT NULL PRIMARY KEY,
    taskId TEXT NOT NULL,
    startedAt INTEGER NOT NULL,
    finishedAt INTEGER,
    status TEXT NOT NULL,
    summary TEXT NOT NULL DEFAULT '',
    error TEXT,
    attempt INTEGER NOT NULL DEFAULT 1
);

CREATE INDEX IF NOT EXISTS index_task_execution_logs_taskId ON task_execution_logs(taskId);
