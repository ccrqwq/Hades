<template>
    <div class="container2">
        <div class="header-wrapper">
            <h3>全部闲置商品</h3>
            <!-- 筛选按钮 -->
            <el-button type="primary" class="filter-btn" @click="showFilterDialog = true">
                <el-icon><Filter /></el-icon>
                筛选
            </el-button>
        </div>
        <div class="card-wrapper">
            <!-- 4. 加个加载占位，体验更好 -->
            <div v-if="loading" style="width:100%;text-align:center;padding:40px">
                加载中...
            </div>
            <el-card 
                v-for="item in goodsList" 
                :key="item.id" 
                class="goods-card" 
                shadow="hover"
                @click="showDetail(item)"
            >
                <div>
                    <!-- 5. 图片加懒加载，防止卡顿 -->
                    <img :src="'http://localhost:8080' + item.image" class="goods-img" loading="lazy" />
                    <div class="title">{{ item.title2 }}</div>
                    <div class="price">¥{{ item.price }}</div>
                </div>
            </el-card>
        </div>

        <!-- 分页组件 -->
        <div class="pagination-wrapper">
            <el-pagination 
                v-model:current-page="page"
                v-model:page-size="pageSize"
                :total="total"
                :page-sizes="[8]"
                layout="total, prev, pager, next"
                background
                @current-change="handlePageChange"
                @size-change="handleSizeChange"
            />
        </div>

        <!-- 筛选弹窗 -->
        <el-dialog v-model="showFilterDialog" title="筛选条件" width="500px" :close-on-click-modal="true">
            <div class="filter-form">
                <!-- 商品分类 -->
                <div class="filter-item">
                    <label>商品分类</label>
                    <el-select v-model="filterForm.class2" placeholder="请选择商品分类" clearable>
                        <el-option label="数码电子" value="1" />
                        <el-option label="书籍教材" value="2" />
                        <el-option label="生活用品" value="3" />
                        <el-option label="运动户外" value="4" />
                        <el-option label="服装鞋包" value="5" />
                        <el-option label="美妆个护" value="6" />
                        <el-option label="玩具乐器" value="7" />
                        <el-option label="家居家纺" value="8" />
                        <el-option label="办公用品" value="9" />
                        <el-option label="其他" value="10" />
                    </el-select>
                </div>
                
                <!-- 价格范围 -->
                <div class="filter-item">
                    <label>价格范围</label>
                    <div class="price-range">
                        <el-input v-model.number="filterForm.minPrice" placeholder="最低价" type="number" class="price-input" />
                        <span class="price-separator">-</span>
                        <el-input v-model.number="filterForm.maxPrice" placeholder="最高价" type="number" class="price-input" />
                    </div>
                </div>
                
                <!-- 新旧程度 -->
                <div class="filter-item">
                    <label>新旧程度</label>
                    <el-select v-model="filterForm.newold" placeholder="请选择新旧程度" clearable>
                        <el-option label="全新" value="全新" />
                        <el-option label="九成新" value="九成新" />
                        <el-option label="八成新" value="八成新" />
                        <el-option label="七成新及以下" value="七成新及以下" />
                    </el-select>
                </div>
                
                <!-- 所在校区 -->
                <div class="filter-item">
                    <label>所在校区</label>
                    <el-select v-model="filterForm.location" placeholder="请选择校区" clearable>
                        <el-option label="浙江财经大学下沙校区" value="浙江财经大学下沙校区" />
                        <el-option label="浙江计量大学下沙校区" value="浙江计量大学下沙校区" />
                        <el-option label="浙江理工大学下沙校区" value="浙江理工大学下沙校区" />
                    </el-select>
                </div>
            </div>
            <template #footer>
                <el-button @click="resetFilter">重置</el-button>
                <el-button type="primary" @click="applyFilter">应用筛选</el-button>
            </template>
        </el-dialog>

        <!-- 商品详情弹窗 -->
        <el-dialog v-model="dialogVisible" title="商品详情" width="600px" :close-on-click-modal="true">
            <div v-if="currentItem" class="detail-container">
                <div class="detail-image">
                    <img :src="'http://localhost:8080' + currentItem.image" alt="商品图片" loading="lazy" />
                </div>
                <div class="detail-info">
                    <h3>{{ currentItem.title2 }}</h3>
                    <div class="detail-price">¥{{ currentItem.price }}</div>
                    <!-- 卖家信息 -->
                    <div class="seller-info" v-if="sellerInfo">
                        <el-avatar :size="40" :src="sellerInfo.avatar || defaultAvatar" class="seller-avatar">
                            <template v-if="!sellerInfo.avatar">
                                <el-icon :size="20"><User /></el-icon>
                            </template>
                        </el-avatar>
                        <div class="seller-detail">
                            <div class="seller-name">{{ sellerInfo.name || sellerInfo.username || '匿名用户' }}</div>
                            <div class="seller-label">卖家</div>
                        </div>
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
                    <!-- 购买状态 -->
                    <div class="buy-status" v-if="currentItem.buyerId">
                        <el-tag v-if="currentItem.transactionStatus === 1" type="success" size="large">已完成交易</el-tag>
                        <el-tag v-else type="warning" size="large">已售出</el-tag>
                    </div>
                </div>
            </div>
            <template #footer>
                <el-button @click="dialogVisible = false">关闭</el-button>
                <el-button type="danger" @click="handleDelete" v-if="isAdmin">
                    删除商品
                </el-button>
                <el-button type="primary" @click="handleBuy" v-if="currentItem && !currentItem.buyerId && !isOwnItem">
                    立即购买
                </el-button>
            </template>
        </el-dialog>
    </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, reactive, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Filter, User } from '@element-plus/icons-vue'
import request from "@/utils/request.js"

// 2. 修复：弃用inject，本地定义商品列表（彻底解决卡死）
const goodsList = ref([])
// 加载状态
const loading = ref(false)

// 分页参数（不变）
const page = ref(1)
const pageSize = ref(8)
const total = ref(0)
// 搜索关键词（新增：全局变量）
const searchTitle = ref('')

// 筛选弹窗状态
const showFilterDialog = ref(false)
// 筛选条件表单
const filterForm = reactive({
    class2: '',
    minPrice: null,
    maxPrice: null,
    newold: '',
    location: ''
})

// 3. 修复：使用事件处理代替watch监听
const handlePageChange = (val) => {
  console.log('页码变化:', val)
  page.value = val
  loadGoodsList()
}

const handleSizeChange = (val) => {
  console.log('每页数量变化:', val)
  pageSize.value = val
  page.value = 1 // 重置到第一页
  loadGoodsList()
}

// 加载商品列表（逻辑优化，支持筛选）
const loadGoodsList = async () => {
    // 防止重复请求
    if(loading.value) return
    loading.value = true

    const requestPageSize = pageSize.value || 8 // 确保有默认值
    console.log('请求参数:', { 
        title2: searchTitle.value, 
        class2: filterForm.class2,
        newold: filterForm.newold,
        location: filterForm.location,
        minPrice: filterForm.minPrice,
        maxPrice: filterForm.maxPrice,
        pageNum: page.value, 
        pageSize: requestPageSize 
    })
    
    try {
        const res = await request.get('itemchange/selectpage', {
            params: {
                title2: searchTitle.value,
                class2: filterForm.class2 || undefined,
                newold: filterForm.newold || undefined,
                location: filterForm.location || undefined,
                minPrice: filterForm.minPrice || undefined,
                maxPrice: filterForm.maxPrice || undefined,
                pageNum: page.value,
                pageSize: requestPageSize
            }
        })
        console.log('接口返回:', res)
        
        if (res.code === '200') {
            // 检查返回结构
            if (res.data && res.data.list) {
                goodsList.value = res.data.list
                total.value = res.data.total || 0
            } else {
                // 兼容可能的返回结构
                goodsList.value = res.data || []
                total.value = 0
            }
            console.log('商品列表:', goodsList.value)
            console.log('总数:', total.value)
        } else {
            ElMessage.error(res.msg || '获取商品列表失败')
        }
    } catch (err) {
        console.error('获取商品列表失败:', err)
        ElMessage.error('获取商品列表失败')
    } finally {
        loading.value = false
    }
}

// 重置筛选条件
const resetFilter = () => {
    filterForm.class2 = ''
    filterForm.minPrice = null
    filterForm.maxPrice = null
    filterForm.newold = ''
    filterForm.location = ''
}

// 应用筛选条件
const applyFilter = () => {
    page.value = 1 // 重置到第一页
    loadGoodsList()
    showFilterDialog.value = false
}

// 搜索逻辑：获取搜索关键词和分类筛选
const checkSearchKeyword = () => {
    const user = JSON.parse(localStorage.getItem('user'))
    if (user && user.searchTitle !== undefined) {
        // 使用搜索关键词（包括空字符串，用于清除之前的搜索）
        searchTitle.value = user.searchTitle || ''
        user.searchTitle = ''
        localStorage.setItem('user', JSON.stringify(user))
        page.value = 1 // 重置到第一页
    }
    // 检查分类筛选
    if (user && user.filterClassId) {
        filterForm.class2 = user.filterClassId
        user.filterClassId = ''
        user.filterClass = ''
        localStorage.setItem('user', JSON.stringify(user))
        page.value = 1
    }
}

// 监听全局刷新搜索事件
const handleRefreshSearch = () => {
    checkSearchKeyword()
    loadGoodsList()
}

// 弹窗逻辑（不变）
const dialogVisible = ref(false)
const currentItem = ref(null)
const sellerInfo = ref(null)
const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

// 判断是否是自己的商品
const isOwnItem = computed(() => {
    const user = JSON.parse(localStorage.getItem('user') || '{}')
    return currentItem.value && currentItem.value.sellerId === user.id
})

// 判断是否是管理员
const isAdmin = computed(() => {
    const user = JSON.parse(localStorage.getItem('user') || '{}')
    return user.role === 'admin'
})

const showDetail = async (item) => {
    currentItem.value = item
    sellerInfo.value = null
    dialogVisible.value = true

    // 加载卖家信息
    if (item.sellerId) {
        try {
            const res = await request.get(`/selectid/${item.sellerId}`)
            if (res.code === '200') {
                sellerInfo.value = res.data
            }
        } catch (err) {
            console.error('获取卖家信息失败:', err)
        }
    }
}

// 购买商品
const handleBuy = async () => {
    if (!currentItem.value) return

    // 确认购买
    try {
        await ElMessageBox.confirm(
            `确定要购买「${currentItem.value.title2}」吗？价格：¥${currentItem.value.price}`,
            '确认购买',
            { confirmButtonText: '确定购买', cancelButtonText: '取消', type: 'warning' }
        )
    } catch {
        return // 用户取消
    }

    try {
        const res = await request.post('/itemchange/buy', null, {
            params: { itemId: currentItem.value.id }
        })
        if (res.code === '200') {
            const pickupCode = res.data?.pickupCode || ''
            dialogVisible.value = false
            // 刷新列表
            loadGoodsList()
            // 更新本地缓存中的用户余额
            const user = JSON.parse(localStorage.getItem('user') || '{}')
            if (user.money !== undefined) {
                user.money = user.money - currentItem.value.price
                localStorage.setItem('user', JSON.stringify(user))
            }
            // 弹出面取码提示
            ElMessageBox.alert(
                `<div style="text-align:center;">
                    <p style="font-size:14px;margin-bottom:10px;">购买成功！请截图保存您的面取码</p>
                    <div style="font-size:32px;font-weight:bold;color:#409eff;letter-spacing:6px;padding:15px;background:#f0f9ff;border-radius:8px;">${pickupCode}</div>
                    <p style="font-size:12px;color:#909399;margin-top:10px;">请妥善保管，交易时出示给卖家</p>
                </div>`,
                '面取码',
                { dangerouslyUseHTMLString: true, confirmButtonText: '我知道了' }
            )
        } else {
            ElMessage.error(res.msg || '购买失败')
        }
    } catch (err) {
        console.error('购买失败:', err)
        ElMessage.error('购买失败，请重试')
    }
}

// 删除商品（仅管理员）
const handleDelete = async () => {
    if (!currentItem.value) return

    try {
        await ElMessageBox.confirm(
            `确定要删除商品「${currentItem.value.title2}」吗？此操作不可恢复！`,
            '确认删除',
            { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning' }
        )
    } catch {
        return
    }

    try {
        const res = await request.post('/itemchange/delete', null, {
            params: { itemId: currentItem.value.id }
        })
        if (res.code === '200') {
            ElMessage.success('删除成功！')
            dialogVisible.value = false
            loadGoodsList()
        } else {
            ElMessage.error(res.msg || '删除失败')
        }
    } catch (err) {
        console.error('删除失败:', err)
        ElMessage.error('删除失败，请重试')
    }
}

onMounted(() => {
    pageSize.value = 8 // 强制设置每页8条
    checkSearchKeyword() // 检查是否有搜索关键词
    loadGoodsList() // 加载商品列表
    
    // 添加事件监听
    window.addEventListener('refreshSearch', handleRefreshSearch)
})

onUnmounted(() => {
    // 移除事件监听
    window.removeEventListener('refreshSearch', handleRefreshSearch)
})
</script>

<style scoped>
/* 你的样式全部保留，不动 */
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
.detail-container {
    display: flex;
    gap: 20px;
}
.detail-image {
    flex-shrink: 0;
}
.detail-image img {
    width: 200px;
    height: 200px;
    object-fit: contain;
    border-radius: 8px;
    border: 1px solid #eee;
}
.detail-info {
    flex: 1;
}
.detail-info h3 {
    margin: 0 0 10px 0;
    font-size: 18px;
    color: #333;
}
.detail-price {
    font-size: 24px;
    color: #ff4d4f;
    font-weight: bold;
    margin-bottom: 15px;
}
.detail-item {
    margin-bottom: 10px;
    font-size: 14px;
    color: #666;
}
.detail-item .label {
    font-weight: bold;
    color: #333;
    margin-right: 5px;
}

/* 卖家信息 */
.seller-info {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px 16px;
    background: #f5f7fa;
    border-radius: 8px;
    margin-bottom: 12px;
}

.seller-avatar {
    border: 2px solid #e8e9eb;
}

.seller-detail {
    display: flex;
    flex-direction: column;
}

.seller-name {
    font-size: 15px;
    font-weight: 600;
    color: #303133;
}

.seller-label {
    font-size: 12px;
    color: #909399;
}

/* 购买状态 */
.buy-status {
    margin-top: 12px;
}

/* 分页组件样式 */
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

/* 头部包装器 */
.header-wrapper {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
}

/* 筛选按钮 */
.filter-btn {
    margin-right: 10px;
}

/* 筛选表单 */
.filter-form {
    padding: 10px 0;
}

.filter-item {
    display: flex;
    flex-direction: column;
    margin-bottom: 16px;
}

.filter-item label {
    font-size: 14px;
    font-weight: 500;
    color: #606266;
    margin-bottom: 8px;
}

.filter-item .el-select {
    width: 100%;
}

/* 价格范围 */
.price-range {
    display: flex;
    align-items: center;
    gap: 10px;
}

.price-input {
    width: 120px;
}

.price-separator {
    color: #999;
    font-size: 16px;
}
</style>