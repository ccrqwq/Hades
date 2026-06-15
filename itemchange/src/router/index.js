import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {path:'/',redirect:'/login'},
    {path: '/home', name: 'home', meta:{title:'主页'} ,component: () => import('../views/Home.vue'), redirect: '/home/homepage', children:[
      {path: 'homepage', name: 'homepage', meta:{title:'首页'} ,component: () => import('../views/Homepage.vue')},
      {path: 'class', name: 'class', meta:{title:'广场'} ,component: () => import('../views/class.vue')},
      {path: 'campus', name: 'campus', meta:{title:'交易'} ,component: () => import('../views/campus.vue')},
      {path: 'ask', name: 'ask', meta:{title:'求购'} ,component: () => import('../views/ask.vue')},
      {path: 'infor', name: 'infor', meta:{title:'我的信息'} ,component: () => import('../views/infor.vue')},
      {path: 'publish', name: 'publish', meta:{title:'发布'} ,component: () => import('../views/publish.vue')},
      {path: 'my-buy', name: 'my-buy', meta:{title:'我购买的'} ,component: () => import('../views/my-buy.vue')},
      {path: 'my-sell', name: 'my-sell', meta:{title:'我卖出的'} ,component: () => import('../views/my-sell.vue')},
      {path: 'my-want', name: 'my-want', meta:{title:'我求购的'} ,component: () => import('../views/my-want.vue')},
    ]},
    {path: '/login', name: 'login', meta:{title:'登录系统'} ,component: () => import('../views/login.vue')},
    {path: '/register', name: 'register', meta:{title:'注册系统'} ,component: () => import('../views/register.vue')},
  ],
})
router.beforeEach((to,from,next)=>{
  document.title=to.meta.title
  next()
})

export default router
