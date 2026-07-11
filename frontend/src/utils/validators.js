/**
 * Element Plusフォーム（el-form）の rules で使用するバリデータ関数群。
 * 04_画面詳細設計書.md のバリデーションルール・エラーメッセージにそのまま対応する。
 */

/** 電話番号（半角数字・ハイフンのみ許可） */
const PHONE_REGEXP = /^[0-9-]*$/

/** メールアドレス簡易チェック */
const EMAIL_REGEXP = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

/**
 * 電話番号バリデータ（任意項目、入力時のみ形式チェック）。
 */
export function validatePhone(_rule, value, callback) {
  if (!value) {
    callback()
    return
  }
  if (!PHONE_REGEXP.test(value)) {
    callback(new Error('電話番号の形式が正しくありません'))
    return
  }
  callback()
}

/**
 * メールアドレスバリデータ（任意項目、入力時のみ形式チェック）。
 */
export function validateEmail(_rule, value, callback) {
  if (!value) {
    callback()
    return
  }
  if (!EMAIL_REGEXP.test(value)) {
    callback(new Error('メールアドレスの形式が正しくありません'))
    return
  }
  callback()
}

/**
 * 正の数値バリデータ（0より大きい値）。
 */
export function validatePositiveNumber(_rule, value, callback) {
  if (value === null || value === undefined || value === '') {
    callback()
    return
  }
  if (Number(value) <= 0) {
    callback(new Error('正の数値で入力してください'))
    return
  }
  callback()
}

/**
 * 0以上の数値バリデータ（日額基準料金等）。
 */
export function validateNonNegativeNumber(_rule, value, callback) {
  if (value === null || value === undefined || value === '') {
    callback(new Error('正の数値で入力してください'))
    return
  }
  if (Number(value) < 0) {
    callback(new Error('正の数値で入力してください'))
    return
  }
  callback()
}

/**
 * 0以上の数値バリデータ（任意項目。家賃・管理費等、未入力を許容しつつ入力時のみ0以上をチェックする）。
 */
export function validateOptionalNonNegativeNumber(_rule, value, callback) {
  if (value === null || value === undefined || value === '') {
    callback()
    return
  }
  if (Number(value) < 0) {
    callback(new Error('0以上の数値で入力してください'))
    return
  }
  callback()
}

/**
 * 1以上の整数バリデータ（定員・基準年数等）。
 */
export function validatePositiveInteger(_rule, value, callback) {
  if (value === null || value === undefined || value === '') {
    callback(new Error('1以上の整数を入力してください'))
    return
  }
  if (!Number.isInteger(Number(value)) || Number(value) < 1) {
    callback(new Error('1以上の整数を入力してください'))
    return
  }
  callback()
}
