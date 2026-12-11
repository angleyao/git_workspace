<template>
  <el-container class="app-shell">
    <el-aside class="sidebar" width="228px">
      <router-link to="/dashboard" class="brand" aria-label="返回资源看板">
        <span class="brand-mark"><i class="el-icon-box"></i></span>
        <span class="brand-copy">
          <strong>ResourceOS</strong>
          <small>资源管理系统</small>
        </span>
      </router-link>

      <div class="nav-caption">工作空间</div>
      <el-menu
        class="sidebar-menu"
        :default-active="$route.path"
        router
        background-color="transparent"
        text-color="#a9bfba"
        active-text-color="#ffffff">
        <el-menu-item index="/dashboard">
          <i class="el-icon-data-analysis"></i>
          <span slot="title">资源看板</span>
        </el-menu-item>
        <el-menu-item index="/resources">
          <i class="el-icon-files"></i>
          <span slot="title">资源管理</span>
        </el-menu-item>
      </el-menu>

      <div class="sidebar-footer">
        <div class="storage-icon"><i class="el-icon-coin"></i></div>
        <div class="storage-copy">
          <span><i class="online-dot"></i>本地资源库</span>
          <small>数据持久化存储</small>
        </div>
      </div>
    </el-aside>

    <el-container class="main-container">
      <el-header class="topbar" height="82px">
        <div class="page-heading">
          <h1>{{ $route.meta.title }}</h1>
          <p>{{ $route.meta.subtitle }}</p>
        </div>
        <div class="topbar-meta">
          <i class="el-icon-date"></i>
          <time>{{ currentDate }}</time>
        </div>
      </el-header>
      <el-main class="main-content">
        <transition name="page" mode="out-in">
          <router-view />
        </transition>
      </el-main>
    </el-container>
  </el-container>
</template>

<script>
export default {
  name: 'App',
  data() {
    return {
      currentDate: new Intl.DateTimeFormat('zh-CN', {
        year: 'numeric',
        month: 'long',
        day: 'numeric',
        weekday: 'short'
      }).format(new Date())
    };
  }
};
</script>

<style scoped>
.app-shell {
  min-height: 100vh;
  background: #f3f6f4;
}

.sidebar {
  position: relative;
  display: flex;
  flex-direction: column;
  height: 100vh;
  position: sticky;
  top: 0;
  overflow: hidden;
  background: #112c2a;
  box-shadow: 10px 0 36px rgba(17, 44, 42, 0.06);
  z-index: 10;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  height: 82px;
  padding: 0 24px;
  color: #fff;
  text-decoration: none;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  flex-shrink: 0;
}

.brand-mark {
  display: grid;
  place-items: center;
  width: 38px;
  height: 38px;
  flex-shrink: 0;
  border-radius: 11px;
  color: #143b35;
  background: #8dd9c6;
  font-size: 21px;
  transform: rotate(-4deg);
}

.brand-copy {
  display: flex;
  flex-direction: column;
  gap: 2px;
  white-space: nowrap;
}

.brand-copy strong {
  font-size: 17px;
  letter-spacing: 0.2px;
}

.brand-copy small {
  color: #9cb6b1;
  font-size: 11px;
  letter-spacing: 2px;
}

.nav-caption {
  padding: 30px 24px 12px;
  color: #6f9089;
  font-size: 11px;
  letter-spacing: 1.5px;
}

.sidebar-menu {
  border-right: 0;
  padding: 0 12px;
}

.sidebar-menu .el-menu-item {
  height: 50px;
  line-height: 50px;
  margin-bottom: 6px;
  border-radius: 9px;
  font-size: 14px;
}

.sidebar-menu .el-menu-item i {
  color: #89a8a1;
  font-size: 18px;
}

.sidebar-menu .el-menu-item:hover {
  background: rgba(255, 255, 255, 0.055) !important;
}

.sidebar-menu .el-menu-item.is-active {
  background: #246b60 !important;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.12);
}

.sidebar-menu .el-menu-item.is-active i {
  color: #a8ebda;
}

.sidebar-footer {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: auto 16px 20px;
  padding: 14px;
  border: 1px solid rgba(255, 255, 255, 0.09);
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.035);
}

.storage-icon {
  display: grid;
  place-items: center;
  width: 32px;
  height: 32px;
  flex-shrink: 0;
  border-radius: 8px;
  color: #9cd9c9;
  background: rgba(141, 217, 198, 0.1);
}

.storage-copy {
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
  white-space: nowrap;
}

.storage-copy span {
  color: #d7e5e1;
  font-size: 12px;
}

.storage-copy small {
  color: #789890;
  font-size: 10px;
}

.online-dot {
  display: inline-block;
  width: 6px;
  height: 6px;
  margin-right: 6px;
  border-radius: 50%;
  background: #7fd6b9;
  box-shadow: 0 0 0 3px rgba(127, 214, 185, 0.1);
}

.main-container {
  min-width: 0;
}

.topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  padding: 0 30px;
  background: rgba(255, 255, 255, 0.86);
  border-bottom: 1px solid #e2e9e5;
  backdrop-filter: blur(10px);
}

.page-heading h1 {
  margin: 0 0 5px;
  color: #19312e;
  font-size: 21px;
  font-weight: 650;
  letter-spacing: -0.3px;
}

.page-heading p {
  margin: 0;
  color: #7a8c87;
  font-size: 12px;
}

.topbar-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  border: 1px solid #e4eae6;
  border-radius: 8px;
  color: #647873;
  background: #fafcfb;
  font-size: 12px;
  white-space: nowrap;
}

.main-content {
  width: 100%;
  max-width: 1600px;
  margin: 0 auto;
  padding: 28px 30px 36px;
  box-sizing: border-box;
}

.page-enter-active,
.page-leave-active {
  transition: opacity 0.16s ease, transform 0.16s ease;
}

.page-enter,
.page-leave-to {
  opacity: 0;
  transform: translateY(4px);
}

@media (max-width: 768px) {
  .sidebar {
    width: 76px !important;
  }

  .brand {
    justify-content: center;
    padding: 0;
  }

  .brand-copy,
  .nav-caption,
  .sidebar-footer,
  .sidebar-menu .el-menu-item span {
    display: none;
  }

  .sidebar-menu {
    padding: 24px 10px 0;
  }

  .sidebar-menu .el-menu-item {
    padding: 0 !important;
    text-align: center;
  }

  .sidebar-menu .el-menu-item i {
    margin: 0;
  }

  .topbar {
    padding: 0 20px;
  }

  .main-content {
    padding: 20px;
  }
}

@media (max-width: 520px) {
  .topbar-meta {
    display: none;
  }

  .topbar {
    height: 72px !important;
    padding: 0 16px;
  }

  .main-content {
    padding: 16px 14px 28px;
  }

  .page-heading h1 {
    font-size: 19px;
  }
}

@media (prefers-reduced-motion: reduce) {
  .page-enter-active,
  .page-leave-active {
    transition: none;
  }
}
</style>
