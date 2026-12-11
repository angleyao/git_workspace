import Vue from 'vue';
import VueRouter from 'vue-router';
import DashboardView from '../views/DashboardView.vue';
import ResourceListView from '../views/ResourceListView.vue';

Vue.use(VueRouter);

const router = new VueRouter({
  mode: 'hash',
  routes: [
    { path: '/', redirect: '/dashboard' },
    {
      path: '/dashboard',
      name: 'dashboard',
      component: DashboardView,
      meta: { title: '资源看板', subtitle: '掌握资源分布与使用状态' }
    },
    {
      path: '/resources',
      name: 'resources',
      component: ResourceListView,
      meta: { title: '资源管理', subtitle: '查询、登记与维护资源信息' }
    },
    { path: '*', redirect: '/dashboard' }
  ]
});

router.afterEach(to => {
  document.title = `${to.meta.title || '资源管理'} · ResourceOS`;
});

export default router;
