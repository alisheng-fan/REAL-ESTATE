export default [
  {
    path: '/realestate',
    component: () => import('@/views/realestate/layout/Layout.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: 'cert/apply',
        name: 'CertApply',
        component: () => import('@/views/realestate/cert/apply/index.vue'),
        meta: { title: '资质申请' }
      },
      {
        path: 'cert/apply/detail',
        name: 'CertApplyDetail',
        component: () => import('@/views/realestate/cert/apply/detail.vue'),
        meta: { title: '资质申请详情' }
      },
      {
        path: 'cert/record',
        name: 'CertRecord',
        component: () => import('@/views/realestate/cert/record.vue'),
        meta: { title: '资质记录查询' }
      },
      {
        path: 'proj/apply',
        name: 'ProjApply',
        component: () => import('@/views/realestate/proj/apply/index.vue'),
        meta: { title: '建设方案申请' }
      },
      {
        path: 'proj/apply/detail',
        name: 'ProjApplyDetail',
        component: () => import('@/views/realestate/proj/apply/detail.vue'),
        meta: { title: '建设方案申报详情' }
      },
      {
        path: 'proj/publicity',
        name: 'ProjPublicity',
        component: () => import('@/views/realestate/proj/publicity/index.vue'),
        meta: { title: '建设方案公示' }
      }
    ]
  }
]
