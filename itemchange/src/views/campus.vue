<template>
    <div class="container2">
        <div class="header-wrapper">
            <h3>我的交易订单</h3>
        </div>

        <!-- 加载状态 -->
        <div v-if="loading" style="width:100%;text-align:center;padding:40px">
            加载中...
        </div>

        <!-- 订单列表 -->
        <div v-else-if="orderList.length > 0" class="card-wrapper">
            <el-card 
                v-for="item in orderList" 
                :key="item.id" 
                class="goods-card" 
                shadow="hover"
            >
                <div>
                    <img :src="'http://localhost:8080' + item.image" class="goods-img" loading="lazy" />
                    <div class="title">{{ item.title2 }}</div>
                    <div class="price">¥{{ item.price }}</div>
                    <div class="pickup-section">
                        <el-input 
                            v-model="item.inputCode" 
                            placeholder="输入面取码" 
                            size="small" 
                            class="pickup-input"
                            maxlength="6"
                        />
                        <el-button type="success" size="small" @click="handleComplete(item)">完成交易</el-button>
                    </div>
                </div>
            </el-card>
        </div>

        <!-- 空状态 -->
        <div v-else class="empty-wrapper">
            <el-empty description="暂无交易订单">
                <el-button type="primary" @click="$router.push('/home/class')">去广场看看</el-button>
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
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from "@/utils/request.js"

const orderList = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(8)
const total = ref(0)

const loadOrders = async () => {
    const user = JSON.parse(localStorage.getItem('user') || '{}')
    if (!user.id) {
        ElMessage.error('请先登录')
        return
    }

    loading.value = true
    try {
        const res = await request.get('itemchange/transaction', {
            params: {
                sellerId: user.id,
                pageNum: page.value,
                pageSize: pageSize.value
            }
        })

        if (res.code === '200') {
            if (res.data && res.data.list) {
                orderList.value = res.data.list.map(item => ({ ...item, inputCode: '' }))
                total.value = res.data.total || 0
            } else {
                orderList.value = []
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

const handleComplete = async (item) => {
    if (!item.inputCode) {
        ElMessage.error('请输入面取码')
        return
    }

    try {
        await ElMessageBox.confirm(
            `确认面取码「${item.inputCode}」并完成交易？`,
            '确认完成交易',
            { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
        )
    } catch {
        return
    }

    try {
        const res = await request.post('/itemchange/complete-transaction', null, {
            params: { itemId: item.id, pickupCode: item.inputCode }
        })
        if (res.code === '200') {
            ElMessage.success('交易完成！')
            loadOrders()
            // 更新本地缓存中的卖家余额
            const user = JSON.parse(localStorage.getItem('user') || '{}')
            if (user.money !== undefined) {
                user.money = user.money + item.price
                localStorage.setItem('user', JSON.stringify(user))
            }
        } else {
            ElMessage.error(res.msg || '操作失败')
        }
    } catch (err) {
        console.error('完成交易失败:', err)
        ElMessage.error('操作失败，请重试')
    }
}

const handlePageChange = (val) => {
    page.value = val
    loadOrders()
}

onMounted(() => {
    loadOrders()
})
</script>

<style scoped>
.card-wrapper {
    display: flex;
    flex-wrap: wrap;
    gap: 20px;
}
.container2 {
    box-sizing: border-box;
    width: 1200px;
    padding-left: 25px;
    position: relative;
    min-height: 500px;
}
.goods-img {
    width: 100%;
    height: 140px;
    object-fit: contain;
}
.goods-card {
    border-radius: 8px;
    width: 270px;
    height: 320px;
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
.pickup-section {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 6px;
    margin-top: 8px;
    padding: 0 10px 10px;
}
.pickup-input {
    width: 100%;
}
.empty-wrapper {
    display: flex;
    justify-content: center;
    align-items: center;
    height: 500px;
}
.pagination-wrapper {
    display: flex;
    justify-content: center;
    align-items: center;
    padding: 20px;
}
.header-wrapper {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
}
</style>
