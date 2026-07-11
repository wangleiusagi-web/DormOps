-- roomテーブルの「月額基準料金」(monthly_base_rent)を「日額基準料金」(daily_base_rent)に改名
-- 出典：10.documents\30.詳細設計書\06_課題一覧.md No.0044（2026-06-24確定）
-- 設計時の誤りの修正：寮割_サンプル_A.xlsxの金額は実際には日額であり、月額として
-- 当月の日数で日割りする必要はなかった。カラム名を改名し、既存データは10で除して
-- 日額相当の値に揃える（元seed分・テスト中に画面から追加した分の両方を含む全件が対象）。
-- 既存DBには影響しない。dormopsデータベースのroomテーブルのみを変更する。

USE dormops;

ALTER TABLE room
    CHANGE COLUMN monthly_base_rent daily_base_rent DECIMAL(10,2) NOT NULL
        COMMENT '日額基準料金（円）。寮費算定（案A）の基礎値。詳細は02_業務ロジック詳細設計書を参照';

UPDATE room SET daily_base_rent = ROUND(daily_base_rent / 10, 2);
