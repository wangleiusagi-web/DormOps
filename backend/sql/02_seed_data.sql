-- DormOps テストデータ（各テーブル5件）
-- 業務制約（02_業務ロジック詳細設計書.md）に適合：
--   ・employee.gender と dormitory.dormitory_type の一致
--   ・occupancy_history の期間重複なし
--   ・first_dormitory_date は設定する場合、対応する入居履歴のmove_in_dateと一致させる（2026-06-25、
--     06_課題一覧.md No.0049で日本社員限定を解除。本テストデータでは従来通り日本社員のみ設定しているが、
--     中国出張社員への設定が禁止されているわけではない）
--   ・寮費算定は01_schema.sqlのroom.daily_base_rentを02のアルゴリズム（案A、daily_base_rent×在籍日数）で算出した想定値
USE dormops;

-- dormitory（寮）：男性寮3／女性寮2
INSERT INTO dormitory (id, dormitory_name, address, layout, dormitory_type, remark) VALUES
(1, '豊洲C寮',  '東京都江東区豊洲4-10-4', '3DK', 1, '男性寮'),
(2, '大島寮',    '東京都江東区大島6-2-1',  '3DK', 2, '女性寮'),
(3, '青砥寮',    '東京都葛飾区青戸3-5-2',  '2DK', 1, '男性寮'),
(4, '大阪寮',    '大阪府大阪市西区南堀江1-1-1', '3DK', 2, '女性寮'),
(5, '豊洲D寮',  '東京都江東区豊洲4-11-2', '3DK', 1, '男性寮');

-- room（部屋）：寮ごとに1部屋（テストデータ簡略化のため）、room_noは寮単位の連番なので各寮で1
-- daily_base_rentは寮割_サンプル_A.xlsxの実際の日額（洋室1700円、中和室1300円等）に基づく（06_課題一覧.md No.0044）
INSERT INTO room (id, dormitory_id, room_no, room_name, area, capacity, daily_base_rent, has_aircon) VALUES
(1, 1, 1, '洋室',   15.50, 1, 1700.00, 1),
(2, 2, 1, '中和室', 12.00, 1, 1300.00, 0),
(3, 3, 1, '洋室',   14.00, 1, 1600.00, 1),
(4, 4, 1, '中和室', 10.50, 1, 1300.00, 0),
(5, 5, 1, '洋室',   16.00, 1, 1750.00, 1);

-- dormitory_cost（寮コスト）：対象年月は当月（2026-06）想定の1件ずつ（06_課題一覧.md No.0048）
INSERT INTO dormitory_cost (id, dormitory_id, target_year_month, rent, management_fee, electricity_fee, water_fee, other_fee) VALUES
(1, 1, '2026-06', 120000.00, 8000.00, 5000.00, 3000.00, NULL),
(2, 2, '2026-06', 95000.00,  6000.00, 4000.00, 2500.00, NULL),
(3, 3, '2026-06', 110000.00, 7000.00, 4500.00, 2800.00, NULL),
(4, 4, '2026-06', 98000.00,  6500.00, 4200.00, 2600.00, NULL),
(5, 5, '2026-06', 125000.00, 8500.00, 5200.00, 3100.00, NULL);

-- employee（社員／入居者）：日本社員3・瀋陽1・大連1（5値区分、2026-06-25 No.0051で5値化）、性別は紐づく入居予定の寮種別と一致させる
INSERT INTO employee (id, employee_name, gender, employee_type, department, arrival_date, first_dormitory_date, phone, email) VALUES
(1, '山田太郎', 1, 1, '営業部', NULL,         '2022-01-10', '090-1111-1111', 'yamada@example.co.jp'),
(2, '鈴木花子', 2, 1, '人事部', NULL,         '2021-07-01', '090-2222-2222', 'suzuki@example.co.jp'),
(3, '王伟',     1, 3, '瀋陽',   '2025-09-01', NULL,         '090-3333-3333', 'wang@example.com.cn'),
(4, '李娜',     2, 4, '大連',   '2025-10-15', NULL,         '090-4444-4444', 'li@example.com.cn'),
(5, '佐藤健',   1, 1, '技術部', NULL,         '2023-04-01', '090-5555-5555', 'sato@example.co.jp');

-- occupancy_history（入居履歴）：gender×dormitory_typeの整合性確認済み、期間重複なし
INSERT INTO occupancy_history (id, employee_id, dormitory_id, room_id, move_in_date, move_out_date, move_out_reason) VALUES
(1, 1, 1, 1, '2022-01-10', NULL,         NULL),
(2, 2, 2, 2, '2021-07-01', NULL,         NULL),
(3, 3, 3, 3, '2025-09-05', NULL,         NULL),
(4, 4, 4, 4, '2025-10-20', NULL,         NULL),
(5, 5, 5, 5, '2023-04-01', '2026-03-31', '帰任のため退寮');

-- rent_fee（寮費）：02のアルゴリズム（daily_base_rent×在籍日数、当月日数での除算なし）に基づく算出値
INSERT INTO rent_fee (id, employee_id, occupancy_history_id, target_year_month, amount, calculation_basis, status) VALUES
(1, 1, 1, '2026-05', 52700.00, '豊洲C寮 洋室：日額基準料金1700円×31日', 1),
(2, 2, 2, '2026-05', 40300.00, '大島寮 中和室：日額基準料金1300円×31日', 1),
(3, 3, 3, '2026-05', 49600.00, '青砥寮 洋室：日額基準料金1600円×31日',   0),
(4, 4, 4, '2026-05', 40300.00, '大阪寮 中和室：日額基準料金1300円×31日', 0),
(5, 5, 5, '2026-03', 54250.00, '豊洲D寮 洋室：日額基準料金1750円×31日（退寮月）', 1);

-- asset（備品）
INSERT INTO asset (id, asset_name, asset_type, status, storage_location_id) VALUES
(1, 'ベッド',           '家具',   0, NULL),
(2, '学習机',           '家具',   0, NULL),
(3, '椅子',             '家具',   1, 1),
(4, 'エアコン（可動型）', '電化製品', 1, 2),
(5, '冷蔵庫',           '電化製品', 2, NULL);

-- storage_location（保管場所）
INSERT INTO storage_location (id, location_name, remark) VALUES
(1, '豊洲C寮倉庫',   NULL),
(2, '大島寮倉庫',     NULL),
(3, '本社地下倉庫A', '大型備品用'),
(4, '本社地下倉庫B', '小型備品用'),
(5, '青砥寮倉庫',     NULL);

-- asset_disposition_history（備品処理履歴）：佐藤健（occupancy_history_id=5）の退寮時処理
INSERT INTO asset_disposition_history (id, asset_id, occupancy_history_id, disposition_type, storage_location_id, disposed_at, remark) VALUES
(1, 1, 5, 2, NULL, '2026-03-31', '次回入居者がそのまま利用'),
(2, 2, 5, 1, 1,    '2026-03-31', NULL),
(3, 3, 5, 1, 1,    '2026-03-31', NULL),
(4, 4, 5, 1, 2,    '2026-03-31', NULL),
(5, 5, 5, 0, NULL, '2026-03-31', '経年劣化のため廃棄');

-- operation_log（操作ログ）
INSERT INTO operation_log (id, operation_type, target_table, target_id, operator, operation_content) VALUES
(1, 0, 'occupancy_history',         1, 'admin001', '入寮登録：山田太郎 → 豊洲C寮 洋室'),
(2, 0, 'occupancy_history',         5, 'admin001', '退寮確定：佐藤健、退寮日2026-03-31、理由：帰任のため退寮'),
(3, 1, 'rent_fee',                  1, 'admin001', '2026-05分 寮費確定：52700円（山田太郎）'),
(4, 2, 'asset_disposition_history', 5, 'admin001', '冷蔵庫（ID5）を廃棄処理'),
(5, 1, 'rent_fee',                  5, 'admin001', '2026-03分 寮費確定：54250円（佐藤健）');

-- import_batch（取込バッチ）
INSERT INTO import_batch (id, file_name, operator, executed_at, status) VALUES
(1, '寮割_2026年4月.xlsx',   'admin001', '2026-04-01 10:00:00', 2),
(2, '寮割_2026年5月.xlsx',   'admin001', '2026-05-01 10:00:00', 2),
(3, '寮割_テスト.xlsx',       'admin001', '2026-06-01 09:00:00', 1),
(4, '寮割_2026年6月.xlsx',   'admin001', '2026-06-20 14:00:00', 0),
(5, '寮割_サンプルA.xlsx',   'admin002', '2026-06-22 16:30:00', 1);

-- import_error（取込エラー）：status=1（エラーあり）のバッチ（3・5）に対応
-- import_error：E004（No.0049廃止）・E005（No.0051廃止）は実際には発生しないためサンプルを現行エラーコードのみで構成
INSERT INTO import_error (id, import_batch_id, excel_row_number, field_name, error_message) VALUES
(1, 3, 5,  '退寮日',       '日付として解釈できない値です（「一年？」）'),
(2, 3, 8,  '退寮日',       '日付として解釈できない値です（値：「H32.10.01」）'),
(3, 3, 12, '寮費(6月以降)', '数値として解釈できない値です'),
(4, 5, 3,  '寮費(4月以降)', '数値として解釈できない値です（値：「－」）'),
(5, 5, 20, '入寮日',        '同一部屋・同一期間で入居履歴が重複しています');
