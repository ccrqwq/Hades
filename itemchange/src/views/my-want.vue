<template>
    <div class="my-want-page">
        <div class="page-header">
            <h2>我发布的求购</h2>
            <el-button type="primary" @click="router.push('/home/ask')">
                <el-icon><ArrowLeft /></el-icon> 返回求购广场
            </el-button>
        </div>

        <el-tabs v-model="activeTab" @tab-change="loadData">
            <el-tab-pane label="我发布的求购" name="published"></el-tab-pane>
            <el-tab-pane label="我发送的提供请求" name="provided"></el-tab-pane>
        </el-tabs>

        <div v-if="loading" class="loading-wrap">
            <el-icon class="is-loading" :size="30"><Loading /></el-icon>
        </div>

        <!-- 我发布的求购 -->
        <div v-else-if="activeTab === 'published'">
            <div v-if="myWantList.length === 0" class="empty-wrap">
                <el-empty description="暂无发布的求购" />
            </div>
            <div v-else class="want-list">
                <div v-for="item in myWantList" :key="item.id" class="want-card" @click="showDetail(item)">
                    <div class="want-header">
                        <el-tag :type="item.status === 0 ? 'success' : 'info'" size="large">
                            {{ item.status === 0 ? '发布中' : '已完成' }}
                        </el-tag>
                        <span class="want-time">{{ formatTime(item.createTime) }}</span>
                    </div>
                    <div class="want-desc">{{ item.description }}</div>
                    <div class="want-footer">
                        <span class="provider-count">收到 {{ item.providerCount || 0 }} 个提供请求</span>
                        <el-button v-if="item.status === 0" size="small" type="danger" @click.stop="handleCancel(item)">
                            取消求购
                        </el-button>
                    </div>
                </div>
            </div>
        </div>

        <!-- 我发送的提供请求 -->
        <div v-else>
            <div v-if="myProviderList.length === 0" class="empty-wrap">
                <el-empty description="暂无发送的提供请求" />
            </div>
            <div v-else class="provider-list">
                <div v-for="item in myProviderList" :key="item.id" class="provider-card" @click="showProviderDetail(item)">
                    <div class="provider-header">
                        <el-tag :type="item.status === 0 ? 'warning' : item.status === 1 ? 'success' : 'info'" size="large">
                            {{ item.status === 0 ? '请求中' : item.status === 1 ? '已接受' : '已拒绝' }}
                        </el-tag>
                        <span class="provider-time">{{ formatTime(item.createTime) }}</span>
                    </div>
                    <div class="provider-want-info">
                        <div class="provider-want-label">求购内容：</div>
                        <div class="provider-want-desc">{{ item.wantDescription }}</div>
                    </div>
                    <div class="provider-my-desc">
                        <div class="provider-my-label">我的提供：</div>
                        <div class="provider-my-text">{{ item.description }}</div>
                    </div>
                    <div class="provider-user-info">
                        <el-avatar :size="32" :src="item.wantUserAvatar || defaultAvatar" />
                        <div class="provider-user-detail">
                            <div class="provider-user-name">{{ item.wantUserName || '匿名用户' }}</div>
                            <div class="provider-user-school">{{ item.wantUserSchool || '未标注学校' }}</div>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <!-- 求购详情对话框 -->
        <el-dialog v-model="showDetailDialog" title="求购详情" width="600px">
            <div v-if="detailWant" class="detail-content">
                <div class="detail-user">
                    <el-avatar :size="44" :src="detailWant.userAvatar || defaultAvatar" />
                    <div class="detail-user-info">
                        <div class="detail-user-name">{{ detailWant.userName || '匿名用户' }}</div>
                        <div class="detail-user-school">{{ detailWant.userSchool || '未标注学校' }}</div>
                    </div>
                    <el-tag :type="detailWant.status === 0 ? 'success' : 'info'" size="large">
                        {{ detailWant.status === 0 ? '发布中' : '已完成' }}
                    </el-tag>
                </div>
                <div class="detail-desc">
                    <div class="detail-label">求购描述</div>
                    <div class="detail-desc-text">{{ detailWant.description }}</div>
                </div>
                <div class="detail-label" style="margin-top: 16px;">
                    提供请求（{{ providers.length }}）
                </div>
                <div v-if="providers.length === 0" class="no-provider">暂无提供请求</div>
                <div v-else class="provider-list">
                    <div v-for="p in providers" :key="p.id" class="provider-item"
                        :class="{ accepted: p.status === 1, rejected: p.status === 2 }">
                        <div class="provider-header">
                            <el-avatar :size="36" :src="p.providerAvatar || defaultAvatar" />
                            <div class="provider-info">
                                <div class="provider-name">{{ p.providerName || '匿名用户' }}</div>
                                <div class="provider-school">{{ p.providerSchool || '未标注学校' }}</div>
                            </div>
                            <el-tag size="small"
                                :type="p.status === 0 ? 'warning' : p.status === 1 ? 'success' : 'info'">
                                {{ p.status === 0 ? '请求中' : p.status === 1 ? '已接受' : '已拒绝' }}
                            </el-tag>
                        </div>
                        <div class="provider-desc">{{ p.description }}</div>
                        <div class="provider-contact">
                            <span>联系方式：{{ p.providerPhone || '未提供' }}</span>
                        </div>
                        <div v-if="detailWant.status === 0 && p.status === 0" class="provider-actions">
                            <el-button type="primary" size="small" @click="handleAccept(p)">接受此请求</el-button>
                        </div>
                    </div>
                </div>
            </div>
            <template #footer>
                <el-button @click="showDetailDialog = false">关闭</el-button>
            </template>
        </el-dialog>

        <!-- 提供请求详情对话框 -->
        <el-dialog v-model="showProviderDetailDialog" title="提供请求详情" width="500px">
            <div v-if="currentProvider" class="provider-detail-content">
                <div class="detail-status">
                    <el-tag :type="currentProvider.status === 0 ? 'warning' : currentProvider.status === 1 ? 'success' : 'info'" size="large">
                        {{ currentProvider.status === 0 ? '请求中' : currentProvider.status === 1 ? '已接受' : '已拒绝' }}
                    </el-tag>
                </div>
                <div class="detail-section">
                    <div class="detail-label">求购信息</div>
                    <div class="detail-text">{{ currentProvider.wantDescription }}</div>
                </div>
                <div class="detail-section">
                    <div class="detail-label">我的提供</div>
                    <div class="detail-text">{{ currentProvider.description }}</div>
                </div>
                <div class="detail-section">
                    <div class="detail-label">求购用户</div>
                    <div class="detail-user-row">
                        <el-avatar :size="40" :src="currentProvider.wantUserAvatar || defaultAvatar" />
                        <div class="detail-user-info">
                            <div class="detail-user-name">{{ currentProvider.wantUserName || '匿名用户' }}</div>
                            <div class="detail-user-school">{{ currentProvider.wantUserSchool || '未标注学校' }}</div>
                            <div class="detail-user-phone">联系方式：{{ currentProvider.wantUserPhone || '未提供' }}</div>
                        </div>
                    </div>
                </div>
            </div>
            <template #footer>
                <el-button @click="showProviderDetailDialog = false">关闭</el-button>
            </template>
        </el-dialog>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Loading } from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()
const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
const currentUser = JSON.parse(localStorage.getItem('user') || '{}')

const activeTab = ref('published')
const loading = ref(false)
const myWantList = ref([])
const myProviderList = ref([])

const showDetailDialog = ref(false)
const detailWant = ref(null)
const providers = ref([])

const showProviderDetailDialog = ref(false)
const currentProvider = ref(null)

const formatTime = (time) => {
    if (!time) return ''
    const d = new Date(time)
    const now = new Date()
    const diff = now - d
    if (diff < 60000) return '刚刚'
    if (diff < 3600000) return Math.floor(diff / 60000) + '分钟前'
    if (diff < 86400000) return Math.floor(diff / 3600000) + '小时前'
    return d.toLocaleDateString('zh-CN')
}

const loadData = async () => {
    loading.value = true
    try {
        if (activeTab.value === 'published') {
            const res = await request.get('/want/my-want')
            if (res.code === '200') {
                myWantList.value = res.data || []
            }
        } else {
            const res = await request.get('/want/my-provider')
            if (res.code === '200') {
                myProviderList.value = res.data || []
            }
        }
    } catch (err) {
        console.error(err)
    } finally {
        loading.value = false
    }
}

const showDetail = async (item) => {
    try {
        const res = await request.get('/want/detail', { params: { wantId: item.id } })
        if (res.code === '200') {
            detailWant.value = res.data.want
            providers.value = res.data.providers || []
            showDetailDialog.value = true
        }
    } catch (err) {
        ElMessage.error('获取详情失败')
    }
}

const showProviderDetail = (item) => {
    currentProvider.value = item
    showProviderDetailDialog.value = true
}

const handleCancel = async (item) => {
    try {
        await ElMessageBox.confirm(
            '确定要取消这个求购吗？取消后所有提供请求都将被拒绝。',
            '确认取消',
            { confirmButtonText: '确定', cancelButtonText: '再想想', type: 'warning' }
        )
    } catch {
        return
    }
    try {
        const res = await request.post('/want/cancel', null, { params: { wantId: item.id } })
        if (res.code === '200') {
            ElMessage.success('已取消求购')
            loadData()
        } else {
            ElMessage.error(res.msg || '取消失败')
        }
    } catch (err) {
        ElMessage.error('取消失败')
    }
}

const handleAccept = async (provider) => {
    try {
        await ElMessageBox.confirm(
            `确定接受「${provider.providerName || '该用户'}」的提供请求吗？确认后求购将标记为已完成。`,
            '确认接受',
            { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
        )
    } catch {
        return
    }
    try {
        const res = await request.post('/want/accept', null, {
            params: { wantId: detailWant.value.id, providerId: provider.id }
        })
        if (res.code === '200') {
            ElMessage.success('已确认交易，求购已完成')
            showDetailDialog.value = false
            loadData()
        } else {
            ElMessage.error(res.msg || '操作失败')
        }
    } catch (err) {
        ElMessage.error('操作失败')
    }
}

onMounted(() => {
    loadData()
})
</script>

<style scoped>
.my-want-page {
    padding: 20px 30px;
    width: 100%;
}

.page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24px;
}

.page-header h2 {
    margin: 0;
    font-size: 22px;
    color: #303133;
}

.loading-wrap, .empty-wrap {
    display: flex;
    justify-content: center;
    padding: 80px 0;
}

.want-list, .provider-list {
    display: flex;
    flex-direction: column;
    gap: 16px;
}

.want-card, .provider-card {
    background: #fff;
    border-radius: 12px;
    padding: 20px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
    cursor: pointer;
    transition: all 0.3s;
}

.want-card:hover, .provider-card:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.want-header, .provider-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;
}

.want-time, .provider-time {
    font-size: 13px;
    color: #909399;
}

.want-desc {
    font-size: 15px;
    color: #303133;
    line-height: 1.6;
    margin-bottom: 12px;
}

.want-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.provider-count {
    font-size: 13px;
    color: #409eff;
}

.provider-want-info, .provider-my-desc {
    margin-bottom: 12px;
}

.provider-want-label, .provider-my-label {
    font-size: 12px;
    color: #909399;
    margin-bottom: 4px;
}

.provider-want-desc, .provider-my-text {
    font-size: 14px;
    color: #303133;
    line-height: 1.5;
}

.provider-user-info {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-top: 12px;
    padding-top: 12px;
    border-top: 1px solid #ebeef5;
}

.provider-user-detail {
    flex: 1;
}

.provider-user-name {
    font-size: 14px;
    font-weight: 500;
    color: #303133;
}

.provider-user-school {
    font-size: 12px;
    color: #909399;
}

/* 详情对话框 */
.detail-content {
    max-height: 60vh;
    overflow-y: auto;
}

.detail-user {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 16px;
}

.detail-user-info {
    flex: 1;
}

.detail-user-name {
    font-size: 16px;
    font-weight: 500;
    color: #303133;
}

.detail-user-school {
    font-size: 13px;
    color: #909399;
}

.detail-desc {
    background: #f5f7fa;
    border-radius: 8px;
    padding: 14px;
}

.detail-label {
    font-size: 14px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 8px;
}

.detail-desc-text, .detail-text {
    font-size: 14px;
    color: #303133;
    line-height: 1.6;
}

.no-provider {
    text-align: center;
    color: #909399;
    padding: 20px;
    font-size: 14px;
}

.provider-list {
    display: flex;
    flex-direction: column;
    gap: 12px;
    margin-top: 8px;
}

.provider-item {
    border: 1px solid #ebeef5;
    border-radius: 8px;
    padding: 14px;
    transition: all 0.3s;
}

.provider-item.accepted {
    border-color: #67c23a;
    background: #f0f9eb;
}

.provider-item.rejected {
    opacity: 0.6;
}

.provider-header {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 8px;
}

.provider-info {
    flex: 1;
}

.provider-name {
    font-size: 14px;
    font-weight: 500;
    color: #303133;
}

.provider-school {
    font-size: 12px;
    color: #909399;
}

.provider-desc {
    font-size: 13px;
    color: #606266;
    line-height: 1.5;
    margin-bottom: 8px;
}

.provider-contact {
    font-size: 12px;
    color: #909399;
}

.provider-actions {
    margin-top: 10px;
    text-align: right;
}

/* 提供请求详情 */
.provider-detail-content {
    max-height: 60vh;
    overflow-y: auto;
}

.detail-status {
    text-align: center;
    margin-bottom: 20px;
}

.detail-section {
    margin-bottom: 16px;
}

.detail-user-row {
    display: flex;
    align-items: center;
    gap: 12px;
}

.detail-user-phone {
    font-size: 12px;
    color: #909399;
    margin-top: 4px;
}
</style>
