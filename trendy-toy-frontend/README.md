# TrendyToy - 跨境潮玩智能推荐系统前端中台

本工程为 **TrendyToy 跨境潮玩智能推荐系统** 的前端单页应用（SPA）中台，采用前沿的渐进式前端框架技术栈进行构建。项目不仅实现了标准的跨境潮玩商品交易流转，更作为数据呈现核心，深度融合了全站运营数据监控大屏、买家多维特征画像雷达以及实时混合推荐结果的可视化呈现。

## 🛠️ 技术栈蓝图

*   **构建工具**：Vite 5.x
*   **核心框架**：Vue 3.x (SFC Composition API)
*   **路由管理**：Vue Router 4.x (内嵌动态前置路由防御守卫)
*   **UI 框架**：Element Plus (整合 @element-plus/icons-vue 图标库)
*   **数据通信**：Axios (完成二次拦截封装，提供全域防雪崩级异常降级捕获)
*   **可视化引擎**：ECharts 5.x (负责高维雷达图、库存饼图、交易折线图的精细化渲染)

## 📁 核心工程目录解析

```text
trendy-toy-frontend/
├── src/
│   ├── api/
│   │   ├── request.js    # Axios 请求实例封装与拦截器控制
│   │   └── index.js      # 全局后端 API 接口内聚映射层
│   ├── router/
│   │   └── index.js      # 前端路由控制中心与安全防火墙
│   ├── views/
│   │   ├── Admin.vue     # 全局数据看板大屏与 RFM 运营中枢
│   │   ├── RecommendHome.vue # 沉浸式玻璃拟物风格智能推荐页
│   │   ├── Recommend.vue # 经典卡片布局多路召回专属推荐页
│   │   ├── ItemDetail.vue # 商品档案解密与行为埋点上报页
│   │   └── Profile.vue   # 买家多维数字资产与共鸣藏品页
│   ├── App.vue           # 根组件视图
│   └── main.js           # 系统全局入口配置文件
├── vite.config.js        # Vite 构建配置文件与反向代理网关
└── package.json          # 系统依赖描述文件
```

## 🚀 本地开发与联调部署

### 1. 依赖环境装配
在前端工程根目录下执行以下命令，完成核心库及运行依赖的无缝拉取：
```bash
npm install
```

### 2. 联调服务配置
工程已通过 `vite.config.js` 的 `server.proxy` 网关层拦截了 `/api` 请求，并自动反向代理至后端的本地服务地址。确保您在与 Spring Boot 后端（默认运行于 `8080` 端口）本地联调时，网络代理通路保持顺畅：
```javascript
proxy: {
  '/api': {
    target: 'http://localhost:8080',
    changeOrigin: true
  }
}
```

### 3. 启动本地服务
执行以下命令，在开发模式下热启动前端中台，浏览器将默认开启 `http://localhost:5173`：
```bash
npm run dev
```

### 4. 生产构建打包
项目交付与正式部署时，执行以下指令完成多维度代码压缩混淆和体积瘦身，生成生产环境可用的静态产物：
```bash
npm run build
```

## 🔒 核心工程级安全机制

*   **前端路由守卫 (Router Guard)**：在路由转换前置阶段进行拦截检查。未授权的普通漫游者账号在试图通过浏览器输入 `/admin` 路径非法访问后台时，系统将阻断其组件加载，并强行重定向至首页。
*   **统一通信拦截器 (Axios Interceptor)**：对所有请求和响应进行双向切面拦截。拦截后端的逻辑异常并自动友好提示，在后端服务器波动时，确保前端主页面绝不白屏崩溃。
```