<template>
    <div class="want-page">
        <div class="page-header">
            <h2>全部求购信息</h2>
            <el-button type="primary" @click="showPublishDialog = true">
                <el-icon><Plus /></el-icon> 发布求购
            </el-button>
        </div>

        <div v-if="loading" class="loading-wrap">
            <el-icon class="is-loading" :size="30"><Loading /></el-icon>
        </div>

        <div v-else-if="wantList.length === 0" class="empty-wrap">
            <el-empty description="暂无求购信息" />
        </div>

        <div v-else class="card-grid">
            <div v-for="item in wantList" :key="item.id" class="want-card" @click="showDetail(item)">
                <div class="want-header">
                    <el-avatar :size="32" :src="item.userAvatar || defaultAvatar" class="user-avatar">
                        <el-icon v-if="!item.userAvatar"><User /></el-icon>
                    </el-avatar>
                    <span class="user-name">{{ item.userName || item.userPhone || '匿名用户' }}</span>
                    <el-tag size="small" type="success" class="status-tag">发布中</el-tag>
                </div>
                <div class="want-desc">{{ item.description }}</div>
                <div class="want-footer">
                    <span class="want-time">{{ formatTime(item.createTime) }}</span>
                    <el-button size="small" type="primary" @click.stop="showProvideDialog(item)">提供</el-button>
                </div>
            </div>
        </div>

        <!-- 发布求购对话框 -->
        <el-dialog v-model="showPublishDialog" title="发布求购" width="500px">
            <el-form :model="publishForm" label-width="80px">
                <el-form-item label="求购描述">
                    <el-input v-model="publishForm.description" type="textarea" :rows="5"
                        placeholder="请描述你想要的物品，例如：我想要一个二手电动车，要求车无损坏可开，有车牌，价格希望在500左右，可在浙江财经大学交易"
                        maxlength="500" show-word-limit />
                </el-form-item>
            </el-form>
            <template #footer>
                <el-button @click="showPublishDialog = false">取消</el-button>
                <el-button type="primary" @click="handlePublish" :loading="publishing">发布</el-button>
            </template>
        </el-dialog>

        <!-- 发送提供请求对话框 -->
        <el-dialog v-model="showProvideDialogVisible" title="发送提供请求" width="500px">
            <div v-if="currentWant" class="provide-want-info">
                <div class="provide-want-label">求购信息：</div>
                <div class="provide-want-desc">{{ currentWant.description }}</div>
                <div class="provide-want-user">
                    <el-avatar :size="28" :src="currentWant.userAvatar || defaultAvatar" />
                    <span>{{ currentWant.userName || '匿名用户' }}</span>
                </div>
            </div>
            <el-form :model="provideForm" label-width="80px" style="margin-top: 16px;">
                <el-form-item label="提供描述">
                    <el-input v-model="provideForm.description" type="textarea" :rows="4"
                        placeholder="请描述你可以提供的物品情况，例如：我有一辆二手电动车，八成新，无损坏可正常骑行，有车牌，价格450可小刀"
                        maxlength="500" show-word-limit />
                </el-form-item>
            </el-form>
            <template #footer>
                <el-button @click="showProvideDialogVisible = false">取消</el-button>
                <el-button type="primary" @click="handleSendProvide" :loading="providing">发送请求</el-button>
            </template>
        </el-dialog>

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
                        <div v-if="isOwner && detailWant.status === 0 && p.status === 0" class="provider-actions">
                            <el-button type="primary" size="small" @click="handleAccept(p)">接受此请求</el-button>
                        </div>
                    </div>
                </div>
            </div>
            <template #footer>
                <el-button v-if="isAdmin" type="danger" @click="handleAdminDelete">删除此求购</el-button>
                <el-button @click="showDetailDialog = false">关闭</el-button>
            </template>
        </el-dialog>
    </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Loading, User } from '@element-plus/icons-vue'
import request from '@/utils/request'

const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
const currentUser = JSON.parse(localStorage.getItem('user') || '{}')

const wantList = ref([])
const loading = ref(false)
const showPublishDialog = ref(false)
const publishing = ref(false)
const publishForm = reactive({ description: '' })

const showProvideDialogVisible = ref(false)
const providing = ref(false)
const currentWant = ref(null)
const provideForm = reactive({ description: '' })

const showDetailDialog = ref(false)
const detailWant = ref(null)
const providers = ref([])
const isOwner = computed(() => detailWant.value && detailWant.value.userId === currentUser.id)
const isAdmin = computed(() => currentUser.role === 'admin')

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

const loadWantList = async () => {
    loading.value = true
    try {
        const res = await request.get('/want/square')
        if (res.code === '200') {
            wantList.value = res.data || []
        }
    } catch (err) {
        console.error(err)
    } finally {
        loading.value = false
    }
}

const handlePublish = async () => {
    if (!publishForm.description.trim()) {
        ElMessage.warning('请填写求购描述')
        return
    }
    publishing.value = true
    try {
        const res = await request.post('/want/publish', { description: publishForm.description })
        if (res.code === '200') {
            ElMessage.success('发布成功')
            showPublishDialog.value = false
            publishForm.description = ''
            loadWantList()
        } else {
            ElMessage.error(res.msg || '发布失败')
        }
    } catch (err) {
        ElMessage.error('发布失败')
    } finally {
        publishing.value = false
    }
}

const showProvideDialog = (item) => {
    if (item.userId === currentUser.id) {
        ElMessage.warning('不能给自己的求购发送提供请求')
        return
    }
    currentWant.value = item
    provideForm.description = ''
    showProvideDialogVisible.value = true
}

const handleSendProvide = async () => {
    if (!provideForm.description.trim()) {
        ElMessage.warning('请填写提供描述')
        return
    }
    providing.value = true
    try {
        const res = await request.post('/want/send-provider', {
            wantId: currentWant.value.id,
            description: provideForm.description
        })
        if (res.code === '200') {
            ElMessage.success('发送成功，等待求购方确认')
            showProvideDialogVisible.value = false
        } else {
            ElMessage.error(res.msg || '发送失败')
        }
    } catch (err) {
        ElMessage.error('发送失败')
    } finally {
        providing.value = false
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
            loadWantList()
        } else {
            ElMessage.error(res.msg || '操作失败')
        }
    } catch (err) {
        ElMessage.error('操作失败')
    }
}

const handleAdminDelete = async () => {
    try {
        await ElMessageBox.confirm(
            '确定要删除这条求购信息吗？删除后不可恢复。',
            '管理员删除',
            { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning' }
        )
    } catch {
        return
    }
    try {
        const res = await request.post('/want/admin-delete', null, { params: { wantId: detailWant.value.id } })
        if (res.code === '200') {
            ElMessage.success('删除成功')
            showDetailDialog.value = false
            loadWantList()
        } else {
            ElMessage.error(res.msg || '删除失败')
        }
    } catch (err) {
        ElMessage.error('删除失败')
    }
}

onMounted(() => {
    loadWantList()
})
</script>

<style scoped>
.want-page {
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

.card-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 16px;
}

.want-card {
    background: #fff;
    border-radius: 12px;
    padding: 16px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
    cursor: pointer;
    transition: all 0.3s;
    display: flex;
    flex-direction: column;
    min-height: 180px;
}

.want-card:hover {
    transform: translateY(-4px);
    box-shadow: 0 6px 20px rgba(0, 0, 0, 0.1);
}

.want-header {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 12px;
}

.user-avatar {
    flex-shrink: 0;
}

.user-name {
    font-size: 13px;
    color: #606266;
    flex: 1;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}

.status-tag {
    flex-shrink: 0;
}

.want-desc {
    font-size: 14px;
    color: #303133;
    line-height: 1.6;
    flex: 1;
    display: -webkit-box;
    -webkit-line-clamp: 3;
    -webkit-box-orient: vertical;
    overflow: hidden;
    margin-bottom: 12px;
}

.want-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.want-time {
    font-size: 12px;
    color: #909399;
}

/* 提供对话框 */
.provide-want-info {
    background: #f5f7fa;
    border-radius: 8px;
    padding: 12px;
}

.provide-want-label {
    font-size: 12px;
    color: #909399;
    margin-bottom: 6px;
}

.provide-want-desc {
    font-size: 14px;
    color: #303133;
    line-height: 1.5;
    margin-bottom: 8px;
}

.provide-want-user {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 13px;
    color: #606266;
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

.detail-desc-text {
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
</style>
