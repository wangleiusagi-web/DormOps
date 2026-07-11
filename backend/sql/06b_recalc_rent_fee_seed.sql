-- rent_fee（寮費）seedデータの再計算：room.daily_base_rent改名（06_alter_daily_base_rent.sql）後の
-- 新算定式（日額基準料金×在籍日数、当月日数での除算なし）に合わせて既存5件を再計算する。
-- ユーザー承認済み（2026-06-24、06_課題一覧.md No.0044対応）。
-- 既存5件はいずれも対象月を全期間在籍（在籍日数=当月日数=31）のため、新日額×31で再計算する。
USE dormops;

UPDATE rent_fee SET amount = 52700.00, calculation_basis = '豊洲C寮 洋室：日額基準料金1700円×31日' WHERE id = 1;
UPDATE rent_fee SET amount = 40300.00, calculation_basis = '大島寮 中和室：日額基準料金1300円×31日' WHERE id = 2;
UPDATE rent_fee SET amount = 49600.00, calculation_basis = '青砥寮 洋室：日額基準料金1600円×31日' WHERE id = 3;
UPDATE rent_fee SET amount = 40300.00, calculation_basis = '大阪寮 中和室：日額基準料金1300円×31日' WHERE id = 4;
UPDATE rent_fee SET amount = 54250.00, calculation_basis = '豊洲D寮 洋室：日額基準料金1750円×31日（退寮月）' WHERE id = 5;

UPDATE operation_log SET operation_content = '2026-05分 寮費確定：52700円（山田太郎）' WHERE id = 3;
UPDATE operation_log SET operation_content = '2026-03分 寮費確定：54250円（佐藤健）' WHERE id = 5;
