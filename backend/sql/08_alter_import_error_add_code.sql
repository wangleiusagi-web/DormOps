-- import_errorにerror_code列を追加（2026-06-25、Excel取込機能実装のため）
-- E001〜E006を一意に判別するための列。field_name/error_messageだけでは
-- 例：「入寮日」がE001（必須未入力）かE002（日付解釈不可）かE006（重複）かを判別できない。
USE dormops;

ALTER TABLE import_error
    ADD COLUMN error_code VARCHAR(10) NOT NULL DEFAULT '' COMMENT 'エラーコード：E001〜E006' AFTER excel_row_number;
