/**
 * 一覧画面の<el-table>に共通で適用するヘッダースタイル。
 * 見出しを中央寄せにし、背景色を明細行より一段濃くする（2026-06-24、06_課題一覧.md No.0033）。
 * 各列の`align`（右詰め等）はヘッダーにも継承されるため、`header-cell-style`で明示的に
 * 中央寄せを上書きする必要がある。今後新規作成する一覧画面の<el-table>にも本定数を適用すること。
 */
export const LIST_TABLE_HEADER_STYLE = {
  textAlign: 'center',
  backgroundColor: 'var(--el-color-primary-light-8)',
  color: 'var(--dormops-primary-dark)',
  fontWeight: '700'
}
