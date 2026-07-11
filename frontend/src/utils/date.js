/**
 * 日付・日時の表示用フォーマットユーティリティ。
 * 画面入力は常にElement PlusのDatePickerを使用し、自由入力テキストでの日付入力は許可しない
 * （04_画面詳細設計書.md「共通バリデーション方針」に基づく設計判断）。
 */

/** Date または 'yyyy-MM-ddTHH:mm:ss' 形式の文字列を 'yyyy-MM-dd' に整形する */
export function formatDate(value) {
  if (!value) return ''
  const d = value instanceof Date ? value : new Date(value)
  if (Number.isNaN(d.getTime())) return String(value).slice(0, 10)
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${y}-${m}-${day}`
}

/** 日時を 'yyyy-MM-dd HH:mm:ss' に整形する */
export function formatDateTime(value) {
  if (!value) return ''
  const d = value instanceof Date ? value : new Date(value)
  if (Number.isNaN(d.getTime())) return String(value)
  const datePart = formatDate(d)
  const h = String(d.getHours()).padStart(2, '0')
  const mi = String(d.getMinutes()).padStart(2, '0')
  const s = String(d.getSeconds()).padStart(2, '0')
  return `${datePart} ${h}:${mi}:${s}`
}

/** Date を 'yyyy-MM' に整形する（寮費対象年月等で使用） */
export function formatYearMonth(value) {
  if (!value) return ''
  const d = value instanceof Date ? value : new Date(value)
  if (Number.isNaN(d.getTime())) return String(value).slice(0, 7)
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  return `${y}-${m}`
}
