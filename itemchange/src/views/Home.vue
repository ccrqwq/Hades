<template>
    <div class="home">
        <!-- 头部 -->
        <div style="display: flex;width: 100%;background-color: #545c64;height: 60px;border:1px solid #eee;">
            <!-- 标题和logo -->
            <div
                style="width: 350px;display: flex;align-items: center;gap: 12px;align-items: center;justify-content: center ;">
                <div class="icon"><img src="@/assets/logo.png" alt="" class="logo-img"></div>
                <div style="display: flex;flex-direction: column;">
                    <div style="font-size: 20px;font-weight: bold;color: #fff;">校园二手</div>
                    <div style="font-size: 12px;color: #fff;">校园闲置交易平台</div>
                </div>
            </div>
            <!-- 导航栏 -->
            <div style="width: 700px; ">
                <el-menu class="el-menu-demo" mode="horizontal" :default-active="router.currentRoute.value.path" router
                    background-color="#545c64" text-color="#fff" active-text-color="#ffd04b" @select="handleSelect">
                    <el-menu-item
                        index="/home/homepage">&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;首页&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;</el-menu-item>
                    <el-menu-item
                        index="/home/class">&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;广场&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;</el-menu-item>
                    <el-menu-item
                        index="/home/campus">&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;交易&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;</el-menu-item>
                    <el-menu-item
                        index="/home/ask">&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;求购&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;</el-menu-item>
                    <el-menu-item
                        index="/home/infor">&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;我的&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;</el-menu-item>
                </el-menu>
            </div>
            <!-- 搜索框 -->
            <div style="width:270px;align-items: center;display: flex;">
                <el-input placeholder="搜索你想要的物品" :prefix-icon="Search" size="medium" class="search-input" clearable
                    v-model="data.title2" @keyup.enter="searchAndJump" />
            </div>
            <!-- 发布按钮 -->
            <div style="align-items: center;display: flex;"><el-button type="primary" size="medium" class="button" round
                    @click="router.push('/home/publish')">&nbsp;发布&nbsp;</el-button></div>
            <!-- 头像和下拉菜单 -->
            <el-dropdown @command="handleDropdownCommand" class="avatar-dropdown">
                <div class="avatar-wrapper">
                    <el-avatar :size="45" @error="errorHandler" :fit="data.headimg" :src="data.user.avatar || defaultAvatar" class="user-avatar">
                        <template v-if="!data.user.avatar">
                            <el-icon :size="24"><User /></el-icon>
                        </template>
                    </el-avatar>
                    <span class="user-name">{{ data.user.name || data.user.username || '用户' }}</span>
                    <el-icon class="dropdown-arrow-icon"><ArrowDown /></el-icon>
                </div>
                <template #dropdown>
                    <el-dropdown-menu>
                        <el-dropdown-item command="buy">我购买的</el-dropdown-item>
                        <el-dropdown-item command="sell">我卖出的</el-dropdown-item>
                        <el-dropdown-item command="want">我求购的</el-dropdown-item>
                        <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
                    </el-dropdown-menu>
                </template>
            </el-dropdown>
        </div>
        <div style="width: 100%;display: flex;" class="main-bg">
            <div class="home-container" style="display: flex;">
                <RouterView @updateUser="load" />
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, reactive, provide, onMounted, onUnmounted } from 'vue'
import { ShoppingBag, Search, ArrowDown, User } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'

const router = useRouter()
const goodsList = ref([])
const errorHandler = () => true
const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
const data = reactive({
    title2: '',
    headimg: "cover",
    url:"https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png",
    user:JSON.parse(localStorage.getItem('user') || '{}')
})
const load = () =>{
    data.user = JSON.parse(localStorage.getItem('user') || '{}')
}
// 下拉菜单命令处理
const handleDropdownCommand = (command) => {
    switch(command) {
        case 'buy':
            router.push('/home/my-buy')
            break
        case 'sell':
            router.push('/home/my-sell')
            break
        case 'want':
            router.push('/home/my-want')
            break
        case 'logout':
            localStorage.removeItem('user')
            sessionStorage.removeItem('user')
            router.push('/login')
            break
    }
}
// 执行搜索并跳转到广场页
const searchAndJump = () =>{
    const user = JSON.parse(localStorage.getItem('user') || '{}')
    if (user) {
        user.searchTitle = data.title2 || ''
        localStorage.setItem('user', JSON.stringify(user))
    }
    
    const currentPath = router.currentRoute.value.path
    if (currentPath === '/home/class') {
        window.dispatchEvent(new Event('refreshSearch'))
    } else {
        router.push('/home/class')
    }
}

// 仅执行搜索，不跳转（用于页面加载时获取数据）
const search = () =>{
    request.get('itemchange/selectall',{
        params:{
        title2:data.title2
    }
    }).then(res => {
    goodsList.value=res.data
  })
}

let refreshTimer = null
const startAutoRefresh = () => {
    refreshTimer = setInterval(() => {
        search()
    }, 30000)
}

const stopAutoRefresh = () => {
    if (refreshTimer) {
        clearInterval(refreshTimer)
        refreshTimer = null
    }
}

onMounted(() => {
    search()
    startAutoRefresh()
})

onUnmounted(() => {
    stopAutoRefresh()
})

provide('goodsList', goodsList)
</script>
<style scoped>
.main-bg {
    min-height: calc(100vh - 62px);
    background:
        radial-gradient(circle at 20% 30%, rgba(79, 140, 255, 0.08), transparent 40%),
        radial-gradient(circle at 80% 20%, rgba(0, 200, 150, 0.08), transparent 40%),
        linear-gradient(180deg, #f5f7fa, #eef2f7);
}

.el-menu--horizontal {
    border-bottom: none;
}

.search-input {
    width: 250px;
    height: 35px;
}

.search-input :deep(.el-input__wrapper) {
    border-radius: 40px;
    background-color: #f5f5f5;
    box-shadow: none;
    border: none;
}

.search-input :deep(.el-input__inner) {
    color: #333;
}

.search-input :deep(.el-input__prefix) {
    color: #999;
}

.el-menu .is-active {
    background-color: #434a50 !important;
}

.icon {
    width: 40px;
    height: 40px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: small;
}

.el-menu-demo {
    flex: 1;
    display: flex;
    justify-content: center;
}

.logo-img {
    width: 100%;
    height: 100%;
    object-fit: contain;
}
.el-icon--right {
  color: #fff;
}

/* 头像下拉菜单样式 */
.avatar-dropdown {
    flex: 1;
    margin-left: 65px;
}

.avatar-wrapper {
    display: flex;
    align-items: center;
    justify-content: flex-start;
    cursor: pointer;
    padding: 4px 8px;
    border-radius: 30px;
    transition: all 0.3s ease;
}

.avatar-wrapper:hover {
    background-color: rgba(255, 255, 255, 0.1);
}

.avatar-wrapper:active {
    background-color: rgba(255, 255, 255, 0.15);
}

.user-avatar {
    transition: all 0.3s ease;
    border: none !important;
}

.user-avatar :deep(.el-avatar) {
    border: none !important;
}

.user-avatar :deep(.el-avatar:hover) {
    border: none !important;
}

.avatar-wrapper:hover .user-avatar {
    transform: scale(1.05);
    border: none !important;
}

.user-name {
    font-size: 18px;
    color: white;
    margin-left: 10px;
    margin-right: 8px;
    font-weight: 500;
}

.dropdown-arrow-icon {
    color: rgba(255, 255, 255, 0.8);
    font-size: 14px;
    transition: all 0.3s ease;
}

.avatar-wrapper:hover .dropdown-arrow-icon {
    color: #fff;
    transform: rotate(180deg);
}

.home-container {
    width: 1200px;
    margin: 8px auto;
    background: transparent;
    border-radius: 16px;
    padding: 0px;
    min-height: calc(100vh - 80px);
    box-shadow: none;
}
</style>