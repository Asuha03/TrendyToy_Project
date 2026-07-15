<template>
  <router-view />
</template>

<style>
/* 🌟 全局高阶质感补丁 */
body, html {
  margin: 0;
  padding: 0;
  background-color: #f4f6f9; /* 更现代、更柔和的灰蓝底色 */
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
  -webkit-font-smoothing: antialiased;
}

/* 全局卡片悬浮动效与去边框 */
.el-card {
  border: none !important;
  border-radius: 12px !important;
  transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1) !important;
}
.el-card:hover {
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.06) !important;
  transform: translateY(-3px);
}

/* 全局按钮圆润化 */
.el-button {
  border-radius: 6px !important;
}
.el-button.is-round {
  border-radius: 20px !important;
}
</style>