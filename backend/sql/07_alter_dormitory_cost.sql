-- dormitory_cost（寮コスト）テーブルの新規作成
-- 出典：10.documents\30.詳細設計書\06_課題一覧.md No.0048（2026-06-24確定）
-- 入居者から徴収する寮費（rent_fee）とは別に、会社が実際に支払う賃貸コストを（寮＋対象年月）単位で
-- 管理する。
-- 既存DBには影響しない。dormopsデータベースにdormitory_costテーブルを新規追加するのみ。
-- dormitory.rent/management_fee（No.0037で追加、設計の誤りと判明）のDROPは別スクリプトで行う
-- （バックエンド・フロントエンドのコード更新が完了し、これらの列を参照しなくなった後に実施するため）。

USE dormops;

CREATE TABLE dormitory_cost (
    id                 BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '寮コストID',
    dormitory_id       BIGINT UNSIGNED NOT NULL COMMENT '寮ID',
    target_year_month  CHAR(7)         NOT NULL COMMENT '対象年月（例：2026-04）',
    rent               DECIMAL(10,2)   NOT NULL COMMENT '家賃（円）',
    management_fee     DECIMAL(10,2)   NULL     COMMENT '管理費（円）',
    electricity_fee    DECIMAL(10,2)   NULL     COMMENT '電気費（円）',
    water_fee          DECIMAL(10,2)   NULL     COMMENT '水道費（円）',
    other_fee          DECIMAL(10,2)   NULL     COMMENT 'その他費用（円）',
    remark             VARCHAR(255)    NULL     COMMENT '備考',
    created_at         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時',
    updated_at         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時',
    is_deleted         TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '論理削除フラグ：0=有効, 1=削除済',
    PRIMARY KEY (id),
    KEY idx_dormitory_cost_dormitory_id (dormitory_id),
    UNIQUE KEY uq_dormitory_cost_dormitory_month (dormitory_id, target_year_month, is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='寮コスト（対象年月ごとの賃貸コスト実費）';
