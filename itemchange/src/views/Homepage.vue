<template>
    <div class="homepage">
        <!-- 顶部横幅 -->
        <div class="banner-container" :style="{
            backgroundImage: `url(${bgImg})`,
            width: '100%',
            height: '280px',
            backgroundSize: 'cover',
            backgroundRepeat: 'no-repeat',
            backgroundPosition: 'center',
        }">
            <div class="banner-text">
                <h2>让闲置流动起来</h2>
                <h2>发现校园好物</h2>
                <p>安全 · 便捷 · 绿色 · 实惠</p>
                <el-button type="primary" size="large" @click="router.push('/home/publish')">立即发布</el-button>
            </div>
        </div>

        <!-- 主体内容 -->
        <div class="main-content">
            <!-- 左侧栏 -->
            <div class="side-panel left-panel">
                <div class="panel-card">
                    <h3 class="panel-title">商品分类</h3>
                    <div class="category-list">
                        <div v-for="cat in categories" :key="cat.id" class="category-item" @click="goToClass(cat.id, cat.name)">
                            <span class="cat-icon">{{ cat.icon }}</span>
                            <span class="cat-name">{{ cat.name }}</span>
                        </div>
                    </div>
                </div>
                <div class="panel-card stats-card">
                    <h3 class="panel-title">平台数据</h3>
                    <div class="stats-grid">
                        <div class="stat-item">
                            <div class="stat-num">{{ totalGoods }}</div>
                            <div class="stat-label">在售商品</div>
                        </div>
                        <div class="stat-item">
                            <div class="stat-num">10</div>
                            <div class="stat-label">商品分类</div>
                        </div>
                        <div class="stat-item">
                            <div class="stat-num">3</div>
                            <div class="stat-label">合作校区</div>
                        </div>
                        <div class="stat-item">
                            <div class="stat-num">24h</div>
                            <div class="stat-label">快速交易</div>
                        </div>
                    </div>
                </div>
            </div>

            <!-- 中间商品区 -->
            <div class="center-panel">
                <div class="section-header">
                    <h3>最新商品</h3>
                    <span class="more-link" @click="router.push('/home/class')">查看更多 ></span>
                </div>
                <div class="goods-grid">
                    <div v-for="item in latestGoods" :key="item.id" class="goods-card" @click="showDetail(item)">
                        <img :src="'http://localhost:8080' + item.image" class="goods-img" loading="lazy" />
                        <div class="goods-title">{{ item.title2 }}</div>
                        <div class="goods-price">¥{{ item.price }}</div>
                    </div>
                </div>
                <div v-if="latestGoods.length === 0 && !loading" class="empty-goods">
                    <el-empty description="暂无商品，快去发布吧！" />
                </div>
            </div>

            <!-- 右侧栏 -->
            <div class="side-panel right-panel">
                <div class="panel-card">
                    <h3 class="panel-title">交易须知</h3>
                    <div class="tips-list">
                        <div class="tip-item">
                            <span class="tip-icon">1</span>
                            <span>当面交易，验货付款</span>
                        </div>
                        <div class="tip-item">
                            <span class="tip-icon">2</span>
                            <span>选择校内公共场所交易</span>
                        </div>
                        <div class="tip-item">
                            <span class="tip-icon">3</span>
                            <span>仔细检查商品质量</span>
                        </div>
                        <div class="tip-item">
                            <span class="tip-icon">4</span>
                            <span>保留交易记录凭证</span>
                        </div>
                        <div class="tip-item">
                            <span class="tip-icon">5</span>
                            <span>遇到问题及时联系管理员</span>
                        </div>
                    </div>
                </div>
                <div class="panel-card">
                    <h3 class="panel-title">快速入口</h3>
                    <div class="quick-links">
                        <div class="quick-btn" @click="router.push('/home/publish')">
                            <span class="quick-icon">📦</span>
                            <span>发布商品</span>
                        </div>
                        <div class="quick-btn" @click="router.push('/home/class')">
                            <span class="quick-icon">🔍</span>
                            <span>浏览广场</span>
                        </div>
                        <div class="quick-btn" @click="router.push('/home/my-sell')">
                            <span class="quick-icon">💰</span>
                            <span>我的卖出</span>
                        </div>
                        <div class="quick-btn" @click="router.push('/home/my-buy')">
                            <span class="quick-icon">📋</span>
                            <span>我的购买</span>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <!-- 商品详情弹窗 -->
        <el-dialog v-model="dialogVisible" title="商品详情" width="500px">
            <div v-if="currentItem" class="detail-container">
                <div class="detail-image">
                    <img :src="'http://localhost:8080' + currentItem.image" alt="商品图片" />
                </div>
                <div class="detail-info">
                    <h3>{{ currentItem.title2 }}</h3>
                    <div class="detail-price">¥{{ currentItem.price }}</div>
                    <div class="detail-row"><span class="label">分类：</span>{{ getClassName(currentItem.class2) }}</div>
                    <div class="detail-row"><span class="label">新旧程度：</span>{{ currentItem.newold }}</div>
                    <div class="detail-row"><span class="label">所在校区：</span>{{ currentItem.location }}</div>
                    <div class="detail-row"><span class="label">联系方式：</span>{{ currentItem.contact }}</div>
                    <div class="detail-row"><span class="label">描述：</span>{{ currentItem.description || '暂无描述' }}</div>
                </div>
            </div>
        </el-dialog>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request.js'
import bgImg from '@/assets/bg.png'

const router = useRouter()
const latestGoods = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const currentItem = ref(null)
const totalGoods = ref(0)

const categories = [
    { id: '1', name: '数码电子', icon: '📱' },
    { id: '2', name: '书籍教材', icon: '📚' },
    { id: '3', name: '生活用品', icon: '🧴' },
    { id: '4', name: '运动户外', icon: '⚽' },
    { id: '5', name: '服装鞋包', icon: '👗' },
    { id: '6', name: '美妆个护', icon: '💄' },
    { id: '7', name: '玩具乐器', icon: '🎸' },
    { id: '8', name: '家居家纺', icon: '🛋️' },
    { id: '9', name: '办公用品', icon: '🖊️' },
    { id: '10', name: '其他', icon: '📦' }
]

const classMap = {
    '1': '数码电子', '2': '书籍教材', '3': '生活用品', '4': '运动户外',
    '5': '服装鞋包', '6': '美妆个护', '7': '玩具乐器', '8': '家居家纺',
    '9': '办公用品', '10': '其他'
}

const getClassName = (classId) => classMap[classId] || '未知分类'

const goToClass = (catId, catName) => {
    const user = JSON.parse(localStorage.getItem('user') || '{}')
    user.searchTitle = ''
    user.filterClass = catName
    user.filterClassId = catId
    localStorage.setItem('user', JSON.stringify(user))
    router.push('/home/class')
}

const loadLatestGoods = () => {
    loading.value = true
    request.get('/itemchange/selectpage', {
        params: { page: 1, pageSize: 8 }
    }).then(res => {
        if (res.code === '200') {
            latestGoods.value = res.data.list || []
            totalGoods.value = res.data.total || 0
        }
    }).finally(() => {
        loading.value = false
    })
}

const showDetail = (item) => {
    currentItem.value = item
    dialogVisible.value = true
}

onMounted(() => {
    loadLatestGoods()
})
</script>

<style scoped>
.homepage {
    width: 100%;
    margin-bottom: 0;
    min-height: calc(100vh - 80px);
    display: flex;
    flex-direction: column;
}

/* 横幅 */
.banner-container {
    display: flex;
    align-items: center;
    flex-shrink: 0;
}

.banner-text {
    text-align: left;
    color: #1a1a1a;
    padding-left: 8%;
}

.banner-text h2 {
    font-weight: bold;
    font-size: 20px;
    margin: 0;
    line-height: 1.2;
}

.banner-text p {
    padding-top: 6px;
    padding-bottom: 8px;
    color: #555;
    font-size: 13px;
    margin: 0;
    letter-spacing: 2px;
}

.banner-text .el-button {
    padding: 6px 16px;
    font-size: 12px;
}

/* 主体三栏布局 */
.main-content {
    display: flex;
    gap: 16px;
    padding: 8px 0 0 0;
    align-items: stretch;
    flex: 1;
}

/* 侧边栏 */
.side-panel {
    width: 220px;
    flex-shrink: 0;
    display: flex;
    flex-direction: column;
    gap: 12px;
}

.panel-card {
    background: #fff;
    border-radius: 10px;
    padding: 14px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
    flex: 1;
    display: flex;
    flex-direction: column;
}

.panel-title {
    font-size: 13px;
    font-weight: 600;
    color: #303133;
    margin: 0 0 10px 0;
    padding-bottom: 8px;
    border-bottom: 2px solid #409eff;
    display: inline-block;
}

/* 分类列表 */
.category-list {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 4px;
    flex: 1;
    align-content: space-around;
}

.category-item {
    display: flex;
    align-items: center;
    gap: 6px;
    padding: 6px 8px;
    border-radius: 6px;
    cursor: pointer;
    transition: all 0.2s;
    font-size: 12px;
    color: #606266;
}

.category-item:hover {
    background: #ecf5ff;
    color: #409eff;
}

.cat-icon {
    font-size: 14px;
    width: 18px;
    text-align: center;
}

/* 统计数据 */
.stats-grid {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 8px;
    flex: 1;
    align-content: space-around;
}

.stat-item {
    text-align: center;
    padding: 10px 4px;
    background: #f5f7fa;
    border-radius: 6px;
}

.stat-num {
    font-size: 14px;
    font-weight: bold;
    color: #409eff;
}

.stat-label {
    font-size: 10px;
    color: #909399;
    margin-top: 2px;
}

/* 中间商品区 */
.center-panel {
    flex: 1;
    min-width: 0;
    display: flex;
    flex-direction: column;
}

.section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 8px;
    padding: 0 4px;
}

.section-header h3 {
    font-size: 16px;
    font-weight: 600;
    color: #303133;
    margin: 0;
}

.more-link {
    font-size: 13px;
    color: #409eff;
    cursor: pointer;
    transition: color 0.2s;
}

.more-link:hover {
    color: #66b1ff;
}

.goods-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 10px;
    flex: 1;
    align-content: start;
}

.goods-card {
    background: #fff;
    border-radius: 8px;
    overflow: hidden;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
    border: 1px solid #e8e9eb;
    cursor: pointer;
    transition: all 0.25s ease;
    text-align: center;
}

.goods-card:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
}

.goods-img {
    width: 100%;
    height: 140px;
    object-fit: contain;
    background: #fafafa;
}

.goods-title {
    font-size: 13px;
    color: #333;
    margin: 4px 10px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}

.goods-price {
    font-size: 16px;
    font-weight: bold;
    color: #ff4d4f;
    margin: 0 0 8px;
}

.empty-goods {
    background: #fff;
    border-radius: 12px;
    padding: 20px;
}

/* 交易须知 */
.tips-list {
    display: flex;
    flex-direction: column;
    gap: 8px;
    flex: 1;
    justify-content: space-around;
}

.tip-item {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 11px;
    color: #606266;
    line-height: 1.3;
}

.tip-icon {
    width: 16px;
    height: 16px;
    background: #409eff;
    color: #fff;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 9px;
    font-weight: bold;
    flex-shrink: 0;
}

/* 快速入口 */
.quick-links {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 8px;
    flex: 1;
    align-content: space-around;
}

.quick-btn {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 4px;
    padding: 12px 6px;
    background: #f5f7fa;
    border-radius: 8px;
    cursor: pointer;
    transition: all 0.2s;
    font-size: 11px;
    color: #606266;
}

.quick-btn:hover {
    background: #ecf5ff;
    color: #409eff;
    transform: translateY(-2px);
}

.quick-icon {
    font-size: 16px;
}

/* 详情弹窗 */
.detail-container {
    display: flex;
    gap: 20px;
}

.detail-image img {
    width: 200px;
    height: 200px;
    object-fit: contain;
    border-radius: 8px;
    background: #f5f7fa;
}

.detail-info h3 {
    margin: 0 0 8px;
    font-size: 18px;
    color: #303133;
}

.detail-price {
    font-size: 24px;
    font-weight: bold;
    color: #ff4d4f;
    margin-bottom: 16px;
}

.detail-row {
    font-size: 14px;
    color: #606266;
    margin-bottom: 8px;
    line-height: 1.6;
}

.detail-row .label {
    color: #909399;
}
</style>
