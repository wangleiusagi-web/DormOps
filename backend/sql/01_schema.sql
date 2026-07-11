-- DormOps スキーマ定義
-- 出典：10.documents\30.詳細設計書\01_ER図・テーブル定義書.md（2026-06-23版、確定済み）
-- 既存DBには影響しない。新規データベース dormops のみを作成・初期化する。

CREATE DATABASE IF NOT EXISTS dormops
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_general_ci;

USE dormops;

-- 3.1 dormitory（寮）
CREATE TABLE dormitory (
    id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '寮ID',
    dormitory_name  VARCHAR(100)    NOT NULL COMMENT '寮名称（例：豊洲C寮）',
    address         VARCHAR(255)    NOT NULL COMMENT '住所',
    layout          VARCHAR(50)     NULL     COMMENT '間取り（例：3DK）',
    dormitory_type  TINYINT         NOT NULL COMMENT '寮種別：1=男性寮, 2=女性寮',
    remark          VARCHAR(500)    NULL     COMMENT '備考',
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時',
    updated_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時',
    is_deleted      TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '論理削除フラグ：0=有効, 1=削除済',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='寮（戸）マスタ';

-- 3.2 room（部屋）
CREATE TABLE room (
    id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '部屋ID',
    dormitory_id    BIGINT UNSIGNED NOT NULL COMMENT '寮ID',
    room_no         INT UNSIGNED    NOT NULL COMMENT '部屋番号（寮単位の連番、1から開始。idとは別の表示専用項目）',
    room_name       VARCHAR(100)    NOT NULL COMMENT '部屋名称（例：洋室／手前洋室／中和室／小和室／小部屋）',
    area            DECIMAL(6,2)    NULL     COMMENT '部屋面積（㎡）',
    capacity        INT             NOT NULL DEFAULT 1 COMMENT '定員（原則1。強制制約ではない）',
    daily_base_rent DECIMAL(10,2)   NOT NULL COMMENT '日額基準料金（円）。寮費算定（案A）の基礎値。詳細は02_業務ロジック詳細設計書を参照',
    has_aircon      TINYINT(1)      NOT NULL DEFAULT 0 COMMENT 'エアコン設置有無：0=無, 1=有',
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時',
    updated_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時',
    is_deleted      TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '論理削除フラグ：0=有効, 1=削除済',
    PRIMARY KEY (id),
    KEY idx_room_dormitory_id (dormitory_id),
    UNIQUE KEY uk_room_dormitory_room_no (dormitory_id, room_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部屋マスタ';

-- 3.3 employee（社員／入居者）
CREATE TABLE employee (
    id                    BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '社員ID',
    employee_name         VARCHAR(100)    NOT NULL COMMENT '氏名',
    employee_no           VARCHAR(50)     NULL     COMMENT '社員ID（会社発行の社員番号、英数字コード形式、一意性チェックなし。2026-06-23追加）',
    gender                TINYINT         NOT NULL COMMENT '性別：1=男性, 2=女性',
    employee_type         TINYINT         NOT NULL COMMENT '入居者区分：1=日本社員, 2=中国出張社員',
    department            VARCHAR(100)    NULL     COMMENT '所属・事業部',
    arrival_date          DATE            NULL     COMMENT '赴任日（2026-06-23、「来日日」から改名）',
    first_dormitory_date  DATE            NULL     COMMENT '初めて寮を使用した入寮日（日本社員のみ設定、設定後は不可変）',
    phone                 VARCHAR(50)     NULL     COMMENT '連絡先（電話）',
    email                 VARCHAR(100)    NULL     COMMENT '連絡先（メール）',
    created_at            DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時',
    updated_at            DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時',
    is_deleted            TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '論理削除フラグ：0=有効, 1=削除済',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='入居者（社員）マスタ';

-- 3.4 occupancy_history（入居履歴）
CREATE TABLE occupancy_history (
    id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '入居履歴ID',
    employee_id     BIGINT UNSIGNED NOT NULL COMMENT '社員ID',
    dormitory_id    BIGINT UNSIGNED NOT NULL COMMENT '寮ID（検索効率化のための冗長保持）',
    room_id         BIGINT UNSIGNED NOT NULL COMMENT '部屋ID',
    move_in_date    DATE            NOT NULL COMMENT '入寮日',
    move_out_date   DATE            NULL     COMMENT '退寮日（在寮中はNULL）',
    move_out_reason VARCHAR(255)    NULL     COMMENT '退寮理由',
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時',
    updated_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時',
    is_deleted      TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '論理削除フラグ：0=有効, 1=削除済',
    PRIMARY KEY (id),
    KEY idx_occupancy_employee_id (employee_id),
    KEY idx_occupancy_room_id (room_id),
    KEY idx_occupancy_dormitory_id (dormitory_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='入居履歴';

-- 3.5 rent_fee（寮費）
CREATE TABLE rent_fee (
    id                    BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '寮費ID',
    employee_id           BIGINT UNSIGNED NOT NULL COMMENT '社員ID',
    occupancy_history_id  BIGINT UNSIGNED NOT NULL COMMENT '入居履歴ID（算定根拠となる入居）',
    target_year_month     CHAR(7)         NOT NULL COMMENT '対象年月（例：2026-04）',
    amount                DECIMAL(10,2)   NOT NULL COMMENT '算出金額（円）',
    calculation_basis     VARCHAR(255)    NULL     COMMENT '算出根拠（面積・日数等）',
    status                TINYINT         NOT NULL DEFAULT 0 COMMENT '確定ステータス：0=未確定, 1=確定',
    created_at            DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時',
    updated_at            DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時',
    is_deleted            TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '論理削除フラグ：0=有効, 1=削除済',
    PRIMARY KEY (id),
    KEY idx_rent_fee_employee_id (employee_id),
    KEY idx_rent_fee_occupancy_history_id (occupancy_history_id),
    UNIQUE KEY uq_rent_fee_employee_month (employee_id, target_year_month, is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='寮費';

-- 3.6 asset（備品）
CREATE TABLE asset (
    id                  BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '備品ID',
    asset_name          VARCHAR(100)    NOT NULL COMMENT '備品名称（ベッド・机・椅子等）',
    asset_type          VARCHAR(100)    NULL     COMMENT '備品種別',
    status              TINYINT         NOT NULL DEFAULT 0 COMMENT '現在の状態：0=使用中, 1=保管中, 2=廃棄済',
    storage_location_id BIGINT UNSIGNED NULL     COMMENT '現在の保管場所ID（保管中の場合に設定）',
    created_at          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時',
    updated_at          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時',
    is_deleted          TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '論理削除フラグ：0=有効, 1=削除済',
    PRIMARY KEY (id),
    KEY idx_asset_storage_location_id (storage_location_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='備品マスタ';

-- 3.7 asset_disposition_history（備品処理履歴）
CREATE TABLE asset_disposition_history (
    id                    BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '履歴ID',
    asset_id              BIGINT UNSIGNED NOT NULL COMMENT '備品ID',
    occupancy_history_id  BIGINT UNSIGNED NOT NULL COMMENT '対応する退去イベント（入居履歴ID）',
    disposition_type      TINYINT         NOT NULL COMMENT '処理区分：0=廃棄, 1=保管, 2=次回利用',
    storage_location_id   BIGINT UNSIGNED NULL     COMMENT '保管場所ID（処理区分が「保管」の場合）',
    disposed_at           DATE            NOT NULL COMMENT '処理日',
    remark                VARCHAR(255)    NULL     COMMENT '備考',
    created_at            DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時',
    updated_at            DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時',
    is_deleted            TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '論理削除フラグ：0=有効, 1=削除済',
    PRIMARY KEY (id),
    KEY idx_adh_asset_id (asset_id),
    KEY idx_adh_occupancy_history_id (occupancy_history_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='備品処理履歴';

-- 3.8 storage_location（保管場所）
CREATE TABLE storage_location (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '保管場所ID',
    location_name VARCHAR(100)    NOT NULL COMMENT '名称',
    remark        VARCHAR(255)    NULL     COMMENT '備考',
    created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時',
    updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時',
    is_deleted    TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '論理削除フラグ：0=有効, 1=削除済',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='保管場所マスタ';

-- 3.9 operation_log（操作ログ）
CREATE TABLE operation_log (
    id                BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'ログID',
    operation_type    TINYINT         NOT NULL COMMENT '操作種別：0=入退寮, 1=寮費決定, 2=備品処理',
    target_table      VARCHAR(100)    NOT NULL COMMENT '対象テーブル名',
    target_id         BIGINT UNSIGNED NOT NULL COMMENT '対象データID',
    operator          VARCHAR(100)    NOT NULL COMMENT '操作者',
    operation_content VARCHAR(1000)   NULL     COMMENT '操作内容（変更前後の値等）',
    created_at        DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時（＝操作日時）',
    updated_at        DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時',
    is_deleted        TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '論理削除フラグ：0=有効, 1=削除済',
    PRIMARY KEY (id),
    KEY idx_operation_log_target (target_table, target_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作ログ';

-- 3.10 import_batch（取込バッチ）
CREATE TABLE import_batch (
    id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'バッチID',
    file_name    VARCHAR(255)    NOT NULL COMMENT 'ファイル名',
    operator     VARCHAR(100)    NOT NULL COMMENT '実行者',
    executed_at  DATETIME        NOT NULL COMMENT '実行日時',
    status       TINYINT         NOT NULL DEFAULT 0 COMMENT 'ステータス：0=検証中, 1=エラーあり, 2=確定済',
    created_at   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時',
    updated_at   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時',
    is_deleted   TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '論理削除フラグ：0=有効, 1=削除済',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Excel取込バッチ';

-- 3.11 import_error（取込エラー）
CREATE TABLE import_error (
    id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'エラーID',
    import_batch_id  BIGINT UNSIGNED NOT NULL COMMENT 'バッチID',
    excel_row_number INT             NOT NULL COMMENT 'Excel上の行番号（MySQL予約語ROW_NUMBERとの衝突を避けた列名）',
    error_code       VARCHAR(10)     NOT NULL COMMENT 'エラーコード：E001〜E006（2026-06-25追加）',
    field_name       VARCHAR(100)    NOT NULL COMMENT '項目名',
    error_message    VARCHAR(255)    NOT NULL COMMENT 'エラー内容',
    created_at       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時',
    updated_at       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時',
    is_deleted       TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '論理削除フラグ：0=有効, 1=削除済',
    PRIMARY KEY (id),
    KEY idx_import_error_batch_id (import_batch_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Excel取込エラー';

-- 3.12 admin_user（管理者ユーザー、2026-06-23追加：ログイン認証用。employeeとは別人格）
CREATE TABLE admin_user (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '管理者ユーザーID',
    login_id      VARCHAR(50)     NOT NULL COMMENT 'ログインID（例：admin001）',
    password_hash VARCHAR(255)    NOT NULL COMMENT 'パスワードハッシュ（BCrypt）',
    display_name  VARCHAR(100)    NOT NULL COMMENT '表示名（ログイン後に画面表示する氏名）',
    status        TINYINT         NOT NULL DEFAULT 1 COMMENT 'ステータス：0=無効化, 1=有効',
    created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時',
    updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時',
    is_deleted    TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '論理削除フラグ：0=有効, 1=削除済',
    PRIMARY KEY (id),
    UNIQUE KEY uq_admin_user_login_id (login_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理者ユーザー（総務部門担当者、ログイン専用）';

-- 3.13 dormitory_cost（寮コスト、2026-06-24追加：06_課題一覧.md No.0048。会社が実際に支払う賃貸コストを
-- （寮＋対象年月）単位で管理する。入居者から徴収する寮費（rent_fee）とは別の概念。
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
