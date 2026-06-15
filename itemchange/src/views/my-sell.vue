<template>
    <div class="container">
        <div class="page-header">
            <div class="header-left">
                <el-icon class="header-icon"><Shop /></el-icon>
                <h2>我卖出的商品</h2>
            </div>
            <div class="header-right">
                <span class="stats-text">共 {{ total }} 件商品</span>
            </div>
        </div>

        <!-- 加载状态 -->
        <div v-if="loading" class="loading-wrapper">
            <el-icon class="is-loading" :size="40" color="#409eff"><Loading /></el-icon>
            <p>加载中...</p>
        </div>

        <!-- 商品列表 -->
        <div v-else-if="goodsList.length > 0" class="card-wrapper">
            <el-card 
                v-for="item in goodsList" 
                :key="item.id" 
                class="goods-card" 
                shadow="hover"
                @click="showDetail(item)"
            >
                <div>
                    <img :src="'http://localhost:8080' + item.image" class="goods-img" loading="lazy" />
                    <div class="title">{{ item.title2 }}</div>
                    <div class="price">¥{{ item.price }}</div>
                </div>
            </el-card>
        </div>

        <!-- 空状态 -->
        <div v-else class="empty-wrapper">
            <el-empty description="暂无卖出记录">
                <el-button type="primary" @click="$router.push('/home/publish')">去发布商品</el-button>
            </el-empty>
        </div>

        <!-- 分页 -->
        <div v-if="total > 0" class="pagination-wrapper">
            <el-pagination 
                v-model:current-page="page"
                v-model:page-size="pageSize"
                :total="total"
                :page-sizes="[8]"
                layout="total, prev, pager, next"
                background
                @current-change="handlePageChange"
            />
        </div>

        <!-- 商品详情弹窗 -->
        <el-dialog v-model="dialogVisible" title="商品详情" width="540px" :close-on-click-modal="true">
            <div v-if="currentItem" class="detail-container">
                <div class="detail-image">
                    <img :src="'http://localhost:8080' + currentItem.image" alt="商品图片" loading="lazy" />
                </div>
                <div class="detail-info">
                    <h3>{{ currentItem.title2 }}</h3>
                    <div class="detail-price">¥{{ currentItem.price }}</div>
                    <div class="detail-item">
                        <span class="label">商品分类：</span>
                        <span>{{ getClassName(currentItem.class2) }}</span>
                    </div>
                    <div class="detail-item">
                        <span class="label">商品描述：</span>
                        <span>{{ currentItem.description || '暂无描述' }}</span>
                    </div>
                    <div class="detail-item">
                        <span class="label">新旧程度：</span>
                        <span>{{ currentItem.newold || '未标注' }}</span>
                    </div>
                    <div class="detail-item">
                        <span class="label">所在校区：</span>
                        <span>{{ currentItem.location || '未标注' }}</span>
                    </div>
                    <div class="detail-item">
                        <span class="label">联系方式：</span>
                        <span>{{ currentItem.phone || '未提供' }}</span>
                    </div>
                    <div class="detail-item">
                        <span class="label">出售状态：</span>
                        <el-tag v-if="currentItem.transactionStatus === 1" type="success">已完成交易</el-tag>
                        <el-tag v-else-if="currentItem.buyerId" type="warning">已售出</el-tag>
                        <el-tag v-else type="info">在售中</el-tag>
                    </div>
                    <!-- 买家信息 -->
                    <div v-if="currentItem.buyerInfo" class="buyer-section">
                        <div class="section-title">买家信息</div>
                        <div class="buyer-info">
                            <el-avatar :size="40" :src="currentItem.buyerInfo.avatar || defaultAvatar" class="buyer-avatar">
                                <template v-if="!currentItem.buyerInfo.avatar">
                                    <el-icon :size="20"><User /></el-icon>
                                </template>
                            </el-avatar>
                            <div class="buyer-detail">
                                <div class="buyer-name">{{ currentItem.buyerInfo.name || currentItem.buyerInfo.username || '匿名用户' }}</div>
                                <div class="buyer-label">买家</div>
                            </div>
                        </div>
                        <div class="detail-item">
                            <span class="label">联系方式：</span>
                            <span>{{ currentItem.buyerInfo.phone || '未提供' }}</span>
                        </div>
                        <div class="detail-item">
                            <span class="label">所在学校：</span>
                            <span>{{ currentItem.buyerInfo.school || '未标注' }}</span>
                        </div>
                    </div>
                </div>
            </div>
            <template #footer>
                <el-button @click="dialogVisible = false">关闭</el-button>
                <el-button type="warning" @click="handleTakeDown" v-if="currentItem && !currentItem.buyerId">
                    下架商品
                </el-button>
                <el-button type="danger" @click="handleCancelOrder" v-if="currentItem && currentItem.buyerId && currentItem.transactionStatus !== 1">
                    取消订单
                </el-button>
            </template>
        </el-dialog>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Shop, Loading, User } from '@element-plus/icons-vue'
import request from "@/utils/request.js"

const router = useRouter()
const goodsList = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(8)
const total = ref(0)
const dialogVisible = ref(false)
const currentItem = ref(null)
const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

// 分类名称映射
const classMap = {
    '1': '数码电子',
    '2': '书籍教材',
    '3': '生活用品',
    '4': '运动户外',
    '5': '服装鞋包',
    '6': '美妆个护',
    '7': '玩具乐器',
    '8': '家居家纺',
    '9': '办公用品',
    '10': '其他'
}

const getClassName = (classId) => {
    return classMap[classId] || '其他'
}

const loadMySellList = async () => {
    const user = JSON.parse(localStorage.getItem('user') || '{}')
    if (!user.id) {
        ElMessage.error('请先登录')
        router.push('/login')
        return
    }

    loading.value = true
    try {
        const res = await request.get('itemchange/my-sell', {
            params: {
                sellerId: user.id,
                pageNum: page.value,
                pageSize: pageSize.value
            }
        })

        if (res.code === '200') {
            if (res.data && res.data.list) {
                goodsList.value = res.data.list
                total.value = res.data.total || 0
            } else {
                goodsList.value = []
                total.value = 0
            }
        } else {
            ElMessage.error(res.msg || '获取数据失败')
        }
    } catch (err) {
        console.error('获取数据失败:', err)
        ElMessage.error('获取数据失败')
    } finally {
        loading.value = false
    }
}

const handlePageChange = (val) => {
    page.value = val
    loadMySellList()
}

const showDetail = (item) => {
    currentItem.value = item
    dialogVisible.value = true
}

const handleTakeDown = async () => {
    if (!currentItem.value) return

    try {
        await ElMessageBox.confirm(
            `确定要下架商品「${currentItem.value.title2}」吗？下架后商品将不再显示在广场。`,
            '确认下架',
            { confirmButtonText: '确定下架', cancelButtonText: '取消', type: 'warning' }
        )
    } catch {
        return
    }

    try {
        const res = await request.post('/itemchange/take-down', null, {
            params: { itemId: currentItem.value.id }
        })
        if (res.code === '200') {
            ElMessage.success('商品已下架')
            dialogVisible.value = false
            loadMySellList()
        } else {
            ElMessage.error(res.msg || '下架失败')
        }
    } catch (err) {
        console.error('下架失败:', err)
        ElMessage.error('下架失败，请重试')
    }
}

const handleCancelOrder = async () => {
    if (!currentItem.value) return

    try {
        await ElMessageBox.confirm(
            `确定要取消订单「${currentItem.value.title2}」吗？取消后金额将退还给买家。`,
            '确认取消订单',
            { confirmButtonText: '确定取消', cancelButtonText: '再想想', type: 'warning' }
        )
    } catch {
        return
    }

    try {
        const res = await request.post('/itemchange/cancel-order', null, {
            params: { itemId: currentItem.value.id }
        })
        if (res.code === '200') {
            ElMessage.success('订单已取消，金额已退还给买家')
            dialogVisible.value = false
            loadMySellList()
        } else {
            ElMessage.error(res.msg || '取消失败')
        }
    } catch (err) {
        console.error('取消订单失败:', err)
        ElMessage.error('取消失败，请重试')
    }
}

onMounted(() => {
    loadMySellList()
})
</script>

<style scoped>
.container {
    box-sizing: border-box;
    width: 1200px;
    padding-left: 25px;
    position: relative;
    min-height: 500px;
}

.page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
}

.header-left {
    display: flex;
    align-items: center;
    gap: 12px;
}

.header-icon {
    font-size: 28px;
    color: #409eff;
}

.header-left h2 {
    margin: 0;
    font-size: 24px;
    color: #303133;
    font-weight: 600;
}

.header-right {
    display: flex;
    align-items: center;
}

.stats-text {
    font-size: 14px;
    color: #909399;
    background: #f5f7fa;
    padding: 6px 16px;
    border-radius: 20px;
}

.loading-wrapper {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    height: 500px;
    color: #909399;
}

.loading-wrapper p {
    margin-top: 16px;
    font-size: 14px;
}

.empty-wrapper {
    display: flex;
    justify-content: center;
    align-items: center;
    height: 500px;
}

.card-wrapper {
    display: flex;
    flex-wrap: wrap;
    gap: 20px;
}

.goods-img {
    width: 100%;
    height: 180px;
    object-fit: contain;
}

.goods-card {
    border-radius: 8px;
    width: 270px;
    height: 270px;
    text-align: center;
    transition: all 0.3s ease;
    cursor: pointer;
    background: #fafafa;
    border: 1px solid #e8e9eb;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
    transition: all 0.25s ease;
    overflow: hidden;
}

.goods-card:hover {
    transform: translateY(-6px);
    box-shadow: 0 12px 24px rgba(0, 0, 0, 0.12);
}

.title {
    font-size: 14px;
    color: #333;
    margin: 8px 0 8px;
    line-height: 1;
    display: -webkit-box;
    -webkit-box-orient: vertical;
    overflow: hidden;
    text-overflow: ellipsis;
}

.price {
    font-size: 15px;
    color: #ff4d4f;
    font-weight: bold;
    margin: 0;
}

:deep(.el-card__body) {
    padding-bottom: 0 !important;
}

.pagination-wrapper {
    display: flex;
    justify-content: center;
    align-items: center;
    padding: 10px 20px;
    position: absolute;
    bottom: 10px;
    left: 50%;
    transform: translateX(-50%);
}

.detail-container {
    display: flex;
    gap: 20px;
}

.detail-image {
    flex-shrink: 0;
    width: 240px;
    height: 240px;
    border-radius: 8px;
    overflow: hidden;
    background: #f5f7fa;
}

.detail-image img {
    width: 100%;
    height: 100%;
    object-fit: contain;
}

.detail-info {
    flex: 1;
    min-width: 0;
}

.detail-info h3 {
    margin: 0 0 10px 0;
    font-size: 18px;
    color: #303133;
    line-height: 1.4;
}

.detail-price {
    font-size: 24px;
    color: #f56c6c;
    font-weight: bold;
    margin-bottom: 16px;
}

.detail-item {
    margin-bottom: 10px;
    font-size: 14px;
    color: #606266;
    display: flex;
    align-items: flex-start;
    line-height: 1.5;
}

.detail-item .label {
    font-weight: 500;
    color: #909399;
    min-width: 80px;
    flex-shrink: 0;
}

.buyer-section {
    margin-top: 16px;
    padding-top: 16px;
    border-top: 1px solid #ebeef5;
}

.section-title {
    font-size: 15px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 12px;
}

.buyer-info {
    display: flex;
    align-items: center;
    margin-bottom: 12px;
    padding: 8px 10px;
    background: #f5f7fa;
    border-radius: 8px;
}

.buyer-avatar {
    margin-right: 10px;
}

.buyer-detail {
    display: flex;
    flex-direction: column;
}

.buyer-name {
    font-size: 14px;
    font-weight: 500;
    color: #303133;
}

.buyer-label {
    font-size: 12px;
    color: #909399;
    margin-top: 2px;
}

:deep(.el-dialog__body) {
    overflow-y: auto;
    max-height: 70vh;
}

:deep(.el-dialog) {
    border-radius: 12px;
}
</style>
