/**
 * 数値表示用フォーマットユーティリティ（2026-06-23、06_課題一覧.md No.12・No.13で新設）。
 */

/** 寮IDを3桁ゼロパディング表示にする（例：3 → '003'） */
export function formatDormitoryId(id) {
  if (id === null || id === undefined) return ''
  return String(id).padStart(3, '0')
}

/** 金額を3桁区切りカンマ付きで表示する（例：50000 → '50,000'） */
export function formatAmount(value) {
  if (value === null || value === undefined || value === '') return ''
  return Number(value).toLocaleString('ja-JP')
}
