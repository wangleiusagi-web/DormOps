-- dormitoryテーブルへの「家賃」「管理費」項目（rent／management_fee）追加
-- 出典：10.documents\30.詳細設計書\06_課題一覧.md No.0037（2026-06-24確定）
-- 会社が賃貸契約に基づき支払う実費（家賃・管理費）を可視化するための追加。両項目とも任意（NULL許容）。
-- 既存DBには影響しない。dormopsデータベースのdormitoryテーブルのみを変更する。

USE dormops;

ALTER TABLE dormitory
    ADD COLUMN rent DECIMAL(10,2) NULL COMMENT '家賃（円、月額。会社が賃貸契約に基づき支払う実費。06_課題一覧.md No.0037で追加）' AFTER dormitory_type,
    ADD COLUMN management_fee DECIMAL(10,2) NULL COMMENT '管理費（円、月額。No.0037で追加）' AFTER rent;
