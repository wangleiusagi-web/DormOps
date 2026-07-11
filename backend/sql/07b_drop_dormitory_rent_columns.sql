-- dormitory.rent/management_fee（No.0037で追加、設計の誤りと判明。06_課題一覧.md No.0048）の削除
-- dormitory_cost移行後、バックエンド・フロントエンドのコードがこれらの列を参照しなくなった後に実行する。
-- 既存dormitory.rent/management_feeはすべてNULL（確認済み、未入力のまま運用されていた）であり、
-- 移行対象データが存在しないため、dormitory_costへのデータ移行INSERTは不要。

USE dormops;

ALTER TABLE dormitory
    DROP COLUMN rent,
    DROP COLUMN management_fee;
