-- roomテーブルへの「部屋番号」項目（room_no）追加
-- 出典：10.documents\30.詳細設計書\06_課題一覧.md No.11（2026-06-23確定）
-- room.id（主キー）は全寮共通のグローバル連番のため、寮単位で1から連番になる表示専用の
-- room_noを別途追加する。既存DBには影響しない。dormopsデータベースのroomテーブルのみを変更する。

USE dormops;

ALTER TABLE room
    ADD COLUMN room_no INT UNSIGNED NULL COMMENT '部屋番号（寮単位の連番、1から開始。idとは別の表示専用項目）' AFTER dormitory_id;

-- 既存データを寮単位（dormitory_id）でidの昇順に1から振り直す
UPDATE room r
    JOIN (
        SELECT id, ROW_NUMBER() OVER (PARTITION BY dormitory_id ORDER BY id) AS rn
        FROM room
    ) t ON t.id = r.id
SET r.room_no = t.rn;

ALTER TABLE room
    MODIFY COLUMN room_no INT UNSIGNED NOT NULL COMMENT '部屋番号（寮単位の連番、1から開始。idとは別の表示専用項目）';

ALTER TABLE room
    ADD UNIQUE KEY uk_room_dormitory_room_no (dormitory_id, room_no);
