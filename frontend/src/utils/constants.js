/**
 * 業務系の区分値（工業化コード）を一元管理する定数モジュール。
 * バックエンドの `constant` パッケージ（GenderConstant・DormitoryTypeConstant等）の値と
 * 一致させること。文字列リテラルでの判定は禁止し、必ず本モジュールの定数を参照する。
 */

/** 寮種別：1=男性寮, 2=女性寮 */
export const DORMITORY_TYPE = {
  MALE: 1,
  FEMALE: 2
}

export const DORMITORY_TYPE_OPTIONS = [
  { label: '男性寮', value: DORMITORY_TYPE.MALE },
  { label: '女性寮', value: DORMITORY_TYPE.FEMALE }
]

/** 性別：1=男性, 2=女性 */
export const GENDER = {
  MALE: 1,
  FEMALE: 2
}

export const GENDER_OPTIONS = [
  { label: '男性', value: GENDER.MALE },
  { label: '女性', value: GENDER.FEMALE }
]

/**
 * 入居者区分：1=日本社員, 2=CDXT, 3=瀋陽, 4=大連, 5=その他
 * （2026-06-24、06_課題一覧.md No.0051で2値から5値に拡張。Excelの所属列の実データの粒度に合わせ、
 * 中国出張社員側を出身地別に細分化した。CDXTは日本国内の支社・分社で日本社員を表す、No.0050参照）
 */
export const EMPLOYEE_TYPE = {
  JAPANESE: 1,
  CDXT: 2,
  SHENYANG: 3,
  DALIAN: 4,
  OTHER: 5
}

export const EMPLOYEE_TYPE_OPTIONS = [
  { label: '日本社員', value: EMPLOYEE_TYPE.JAPANESE },
  { label: 'CDXT', value: EMPLOYEE_TYPE.CDXT },
  { label: '瀋陽', value: EMPLOYEE_TYPE.SHENYANG },
  { label: '大連', value: EMPLOYEE_TYPE.DALIAN },
  { label: 'その他', value: EMPLOYEE_TYPE.OTHER }
]

/** エアコン設置有無：0=無, 1=有 */
export const AIRCON_STATUS = {
  NONE: 0,
  EQUIPPED: 1
}

/**
 * 部屋の現在の状況：VACANT=空室, OCCUPIED=入居中（定員未満）, FULL=満室（定員と同数）,
 * OVERCAPACITY=超員（定員超過）。
 * 有効な入居履歴の件数と定員（capacity）の比較から算出する表示専用の値であり、
 * 定員は強制制約ではないため入寮自体は拒否しない（2026-06-23、06_課題一覧.md No.27。
 * 2026-06-24、No.0041でOCCUPIEDを「満室未満」に再定義しFULLを新設、3値から4値に拡張）。
 */
export const ROOM_STATUS = {
  VACANT: 'VACANT',
  OCCUPIED: 'OCCUPIED',
  FULL: 'FULL',
  OVERCAPACITY: 'OVERCAPACITY'
}

export const ROOM_STATUS_LABEL = {
  [ROOM_STATUS.VACANT]: '空室',
  [ROOM_STATUS.OCCUPIED]: '入居中',
  [ROOM_STATUS.FULL]: '満室',
  [ROOM_STATUS.OVERCAPACITY]: '超員'
}

/** el-tagの`type`：空室→success（緑）、入居中→primary（青）、満室→warning（オレンジ）、超員→danger（赤） */
export const ROOM_STATUS_TAG_TYPE = {
  [ROOM_STATUS.VACANT]: 'success',
  [ROOM_STATUS.OCCUPIED]: 'primary',
  [ROOM_STATUS.FULL]: 'warning',
  [ROOM_STATUS.OVERCAPACITY]: 'danger'
}

/** 操作ログ種別：0=入退寮, 1=寮費決定, 2=備品処理, 3=Excel取込（2026-06-25追加） */
export const OPERATION_TYPE = {
  OCCUPANCY: 0,
  RENT_FEE: 1,
  ASSET_DISPOSITION: 2,
  EXCEL_IMPORT: 3
}

export const OPERATION_TYPE_OPTIONS = [
  { label: '入退寮', value: OPERATION_TYPE.OCCUPANCY },
  { label: '寮費決定', value: OPERATION_TYPE.RENT_FEE },
  { label: '備品処理', value: OPERATION_TYPE.ASSET_DISPOSITION },
  { label: 'Excel取込', value: OPERATION_TYPE.EXCEL_IMPORT }
]

/** 寮費確定ステータス：0=未確定, 1=確定（2026-06-24、寮費管理機能で追加） */
export const RENT_FEE_STATUS = {
  UNCONFIRMED: 0,
  CONFIRMED: 1
}

export const RENT_FEE_STATUS_LABEL = {
  [RENT_FEE_STATUS.UNCONFIRMED]: '未確定',
  [RENT_FEE_STATUS.CONFIRMED]: '確定'
}

/** el-tagの`type`：未確定→info（グレー）、確定→success（緑） */
export const RENT_FEE_STATUS_TAG_TYPE = {
  [RENT_FEE_STATUS.UNCONFIRMED]: 'info',
  [RENT_FEE_STATUS.CONFIRMED]: 'success'
}

/** 備品の現在の状態：0=使用中, 1=保管中, 2=廃棄済（2026-06-24、備品管理機能で追加） */
export const ASSET_STATUS = {
  IN_USE: 0,
  IN_STORAGE: 1,
  DISPOSED: 2
}

export const ASSET_STATUS_LABEL = {
  [ASSET_STATUS.IN_USE]: '使用中',
  [ASSET_STATUS.IN_STORAGE]: '保管中',
  [ASSET_STATUS.DISPOSED]: '廃棄済'
}

/** el-tagの`type`：使用中→primary（青）、保管中→warning（オレンジ）、廃棄済→info（グレー） */
export const ASSET_STATUS_TAG_TYPE = {
  [ASSET_STATUS.IN_USE]: 'primary',
  [ASSET_STATUS.IN_STORAGE]: 'warning',
  [ASSET_STATUS.DISPOSED]: 'info'
}

/** 退去時備品処理区分：0=廃棄, 1=保管, 2=次回利用（2026-06-24、備品管理機能で追加） */
export const DISPOSITION_TYPE = {
  DISPOSAL: 0,
  STORAGE: 1,
  NEXT_USE: 2
}

export const DISPOSITION_TYPE_OPTIONS = [
  { label: '廃棄', value: DISPOSITION_TYPE.DISPOSAL },
  { label: '保管', value: DISPOSITION_TYPE.STORAGE },
  { label: '次回利用', value: DISPOSITION_TYPE.NEXT_USE }
]

/** 統一レスポンスのステータスコード（バックエンド ResultCodeConstant と一致） */
export const RESULT_CODE = {
  SUCCESS: 200,
  ERROR: 400,
  UNAUTHORIZED: 401,
  SERVER_ERROR: 500
}

/** ラベル変換用の汎用ヘルパー：optionsからvalueに対応するlabelを取得する */
export function getLabelByValue(options, value) {
  const found = options.find((item) => item.value === value)
  return found ? found.label : '-'
}
