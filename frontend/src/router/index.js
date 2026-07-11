/**
 * ルーティングテーブル設定。
 * ルーティング構成はStage6_プロトタイプ設計書.md「6.1 画面一覧」に対応する。
 * S14（寮費一覧）・S15〜S17（備品管理）は2026-06-24に実装。S23/S24（寮コスト管理）は同日、
 * 06_課題一覧.md No.0048で追加。S18〜S21（Excel取込）は2026-06-25に実装し、これで
 * 全画面（S01〜S24）の実装が完了した。
 */
import { createRouter, createWebHistory } from 'vue-router'
import { isLoggedIn } from '@/utils/auth'

const Layout = () => import('@/layout/index.vue')

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: 'ログイン', public: true }
  },
  {
    path: '/',
    component: Layout,
    redirect: '/menu',
    children: [
      {
        path: 'menu',
        name: 'Menu',
        component: () => import('@/views/menu/index.vue'),
        meta: { title: 'メニュー', group: 'メイン' }
      },
      // S03/S04 寮管理
      {
        path: 'dormitories',
        name: 'DormitoryList',
        component: () => import('@/views/dormitory/index.vue'),
        meta: { title: '寮一覧', group: '寮管理' }
      },
      {
        path: 'dormitories/new',
        name: 'DormitoryCreate',
        component: () => import('@/views/dormitory/edit.vue'),
        meta: { title: '寮登録', group: '寮管理' }
      },
      {
        path: 'dormitories/:id/edit',
        name: 'DormitoryEdit',
        component: () => import('@/views/dormitory/edit.vue'),
        meta: { title: '寮編集', group: '寮管理' }
      },
      // S05/S06 部屋管理
      {
        path: 'dormitories/:dormitoryId/rooms',
        name: 'RoomList',
        component: () => import('@/views/room/index.vue'),
        meta: { title: '部屋一覧', group: '寮管理' }
      },
      {
        path: 'rooms/new',
        name: 'RoomCreate',
        component: () => import('@/views/room/edit.vue'),
        meta: { title: '部屋登録', group: '寮管理' }
      },
      {
        path: 'rooms/:id/edit',
        name: 'RoomEdit',
        component: () => import('@/views/room/edit.vue'),
        meta: { title: '部屋編集', group: '寮管理' }
      },
      // S07/S08 入居者管理
      {
        path: 'employees',
        name: 'EmployeeList',
        component: () => import('@/views/employee/index.vue'),
        meta: { title: '入居者一覧', group: '入退寮管理' }
      },
      {
        path: 'employees/new',
        name: 'EmployeeCreate',
        component: () => import('@/views/employee/edit.vue'),
        meta: { title: '入居者登録', group: '入退寮管理' }
      },
      {
        path: 'employees/:id/edit',
        name: 'EmployeeEdit',
        component: () => import('@/views/employee/edit.vue'),
        meta: { title: '入居者編集', group: '入退寮管理' }
      },
      // S09/S10/S11 入退寮処理
      {
        path: 'occupancy-history/new',
        name: 'OccupancyCreate',
        component: () => import('@/views/occupancyHistory/checkin.vue'),
        meta: { title: '入寮登録', group: '入退寮管理' }
      },
      {
        path: 'occupancy-history',
        name: 'OccupancyHistoryList',
        component: () => import('@/views/occupancyHistory/index.vue'),
        meta: { title: '入居履歴一覧', group: '入退寮管理' }
      },
      {
        path: 'occupancy-history/:id/checkout',
        name: 'OccupancyCheckout',
        component: () => import('@/views/occupancyHistory/checkout.vue'),
        meta: { title: '退寮処理', group: '入退寮管理' }
      },
      // S16 退去時備品処理（2026-06-24に実装）
      {
        path: 'occupancy-history/:id/asset-disposition',
        name: 'AssetDisposition',
        component: () => import('@/views/occupancyHistory/assetDisposition.vue'),
        meta: { title: '退去時備品処理', group: '入退寮管理' }
      },
      // S12 長期利用者一覧
      {
        path: 'long-term-residents',
        name: 'LongTermResidentList',
        component: () => import('@/views/longTermResident/index.vue'),
        meta: { title: '長期利用者一覧', group: '長期管理' }
      },
      // S13 空き室一覧
      {
        path: 'vacancies',
        name: 'VacancyList',
        component: () => import('@/views/vacancy/index.vue'),
        meta: { title: '空き室一覧', group: '寮管理' }
      },
      // S14 寮費一覧
      {
        path: 'rent-fees',
        name: 'RentFeeList',
        component: () => import('@/views/rentFee/index.vue'),
        meta: { title: '寮費一覧', group: '費用管理' }
      },
      // S23/S24 寮コスト管理（2026-06-24、06_課題一覧.md No.0048で追加）
      {
        path: 'dormitory-costs',
        name: 'DormitoryCostList',
        component: () => import('@/views/dormitoryCost/index.vue'),
        meta: { title: '寮コスト一覧', group: '費用管理' }
      },
      {
        path: 'dormitory-costs/new',
        name: 'DormitoryCostCreate',
        component: () => import('@/views/dormitoryCost/edit.vue'),
        meta: { title: '寮コスト登録', group: '費用管理' }
      },
      {
        path: 'dormitory-costs/:id/edit',
        name: 'DormitoryCostEdit',
        component: () => import('@/views/dormitoryCost/edit.vue'),
        meta: { title: '寮コスト編集', group: '費用管理' }
      },
      // S15/S17 備品管理（2026-06-24に実装）
      {
        path: 'assets',
        name: 'AssetList',
        component: () => import('@/views/asset/index.vue'),
        meta: { title: '備品マスタ一覧', group: '備品管理' }
      },
      {
        path: 'asset-storage',
        name: 'AssetStorageList',
        component: () => import('@/views/assetStorage/index.vue'),
        meta: { title: '備品保管管理', group: '備品管理' }
      },
      // S18〜S21 Excel取込（2026-06-25に実装）
      {
        path: 'excel-import/upload',
        name: 'ExcelImportUpload',
        component: () => import('@/views/excelImport/upload.vue'),
        meta: { title: 'Excel取込（アップロード）', group: 'データ移行' }
      },
      {
        path: 'excel-import/mapping',
        name: 'ExcelImportMapping',
        component: () => import('@/views/excelImport/mapping.vue'),
        meta: { title: 'Excel取込（マッピング・検証）', group: 'データ移行' }
      },
      {
        path: 'excel-import/errors',
        name: 'ExcelImportErrors',
        component: () => import('@/views/excelImport/errors.vue'),
        meta: { title: 'Excel取込（エラー一覧）', group: 'データ移行' }
      },
      {
        path: 'excel-import/preview',
        name: 'ExcelImportPreview',
        component: () => import('@/views/excelImport/preview.vue'),
        meta: { title: 'Excel取込（プレビュー・確定）', group: 'データ移行' }
      },
      // S22 操作ログ
      {
        path: 'operation-logs',
        name: 'OperationLogList',
        component: () => import('@/views/operationLog/index.vue'),
        meta: { title: '操作ログ一覧', group: 'システム管理' }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/menu'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

/**
 * グローバルルーティングガード。
 * 未ログイン状態でログイン画面以外にアクセスした場合はログイン画面へリダイレクトする。
 * ログイン済み状態でログイン画面にアクセスした場合はメニュー画面へリダイレクトする。
 */
router.beforeEach((to, from, next) => {
  const loggedIn = isLoggedIn()

  if (to.meta.public) {
    if (loggedIn && to.name === 'Login') {
      next('/menu')
      return
    }
    next()
    return
  }

  if (!loggedIn) {
    next('/login')
    return
  }

  next()
})

export default router
