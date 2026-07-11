-- employeeテーブルへの「社員ID」項目追加・「来日日」→「赴任日」コメント変更
-- 出典：10.documents\30.詳細設計書\06_課題一覧.md No.3（2026-06-23確定）
-- 既存DBには影響しない。dormopsデータベースのemployeeテーブルのみを変更する。

USE dormops;

ALTER TABLE employee
    ADD COLUMN employee_no VARCHAR(50) NULL COMMENT '社員ID（会社発行の社員番号、英数字コード形式、一意性チェックなし）' AFTER employee_name;

ALTER TABLE employee
    MODIFY COLUMN arrival_date DATE NULL COMMENT '赴任日';
