-- 演示用语句（check-sql / rollback-plan 的录制素材，不参与应用运行）
-- 第 1 条故意没有 WHERE：check-sql 会把它标成 unbounded-write。
UPDATE user SET status = 0;

SELECT id, username, email FROM user WHERE status = 1 AND age >= 18;