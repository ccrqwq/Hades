<template>
  <div class="profile-page">
    <!-- 顶部个人信息横幅 -->
    <div class="profile-header">
      <div class="header-bg"></div>
      <div class="header-content">
        <!-- 左侧：头像和用户信息 -->
        <div class="left-section">
          <div class="avatar-wrapper">
            <el-avatar :size="100" :src="data.form.avatar" @error="handleAvatarError">
              <img src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png" />
            </el-avatar>
            <el-button class="edit-avatar-btn" size="small" circle @click="handleEdit">
              <el-icon>
                <Edit />
              </el-icon>
            </el-button>
          </div>
          <div class="user-info">
            <h2 class="nickname">{{ data.form.name || data.form.username || '未设置昵称' }}</h2>
            <p class="username">@{{ data.form.username || '未知用户' }}</p>
            <el-tag :type="getRoleType()" effect="dark" size="large">
              {{ getRoleName() }}
            </el-tag>
          </div>
        </div>

        <!-- 右侧：余额卡片 -->
        <div class="right-section">
          <div class="balance-card">
            <div class="balance-label">账户余额</div>
            <div class="balance-amount">¥ {{ data.form.money || '0.00' }}</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="profile-main">
      <el-row :gutter="20">
        <!-- 左侧：基本信息 -->
        <el-col :xs="24" :md="12" :lg="8">
          <el-card class="info-card" shadow="hover">
            <template #header>
              <div class="card-title">
                <el-icon>
                  <User />
                </el-icon>
                <span>基本信息</span>
              </div>
            </template>

            <div class="info-list">
              <div class="info-item">
                <div class="info-label">
                  <el-icon>
                    <School />
                  </el-icon>
                  <span>学校</span>
                </div>
                <div class="info-value">{{ data.form.school || '未设置' }}</div>
              </div>

              <el-divider />

              <div class="info-item">
                <div class="info-label">
                  <el-icon>
                    <Phone />
                  </el-icon>
                  <span>电话</span>
                </div>
                <div class="info-value">{{ data.form.phone || '未设置' }}</div>
              </div>

              <el-divider />

              <div class="info-item">
                <div class="info-label">
                  <el-icon>
                    <Avatar />
                  </el-icon>
                  <span>角色</span>
                </div>
                <div class="info-value">
                  <el-tag :type="getRoleType()" size="default">
                    {{ getRoleName() }}
                  </el-tag>
                </div>
              </div>
            </div>
          </el-card>
        </el-col>

        <!-- 右侧：账户安全 -->
        <el-col :xs="24" :md="12" :lg="8">
          <el-card class="info-card" shadow="hover">
            <template #header>
              <div class="card-title">
                <el-icon>
                  <Lock />
                </el-icon>
                <span>账户安全</span>
              </div>
            </template>

            <div class="security-list">
              <div class="security-item">
                <div class="security-info">
                  <div class="security-label">登录密码</div>
                  <div class="security-desc">定期修改密码可以提高账户安全性</div>
                </div>
                <el-button type="primary" @click="showPasswordDialog = true">
                  修改密码
                </el-button>
              </div>

              <el-divider />

              <div class="security-item">
                <div class="security-info">
                  <div class="security-label">账号</div>
                  <div class="security-desc">{{ data.form.username }}</div>
                </div>
                <el-tag type="info" effect="plain">不可修改</el-tag>
              </div>
            </div>
          </el-card>
        </el-col>

        <!-- 快速操作 -->
        <el-col :xs="24" :md="24" :lg="8">
          <el-card class="info-card" shadow="hover">
            <template #header>
              <div class="card-title">
                <el-icon>
                  <Setting />
                </el-icon>
                <span>快速操作</span>
              </div>
            </template>

            <div class="quick-actions">
              <el-button class="action-btn" size="large" @click="handleEdit">
                <el-icon>
                  <Edit />
                </el-icon>
                <span>编辑资料</span>
              </el-button>

              <el-button class="action-btn" size="large" type="success" @click="triggerAvatarUpload">
                <el-icon>
                  <Upload />
                </el-icon>
                <span>更换头像</span>
              </el-button>
              <input ref="avatarInput" type="file" accept="image/*" style="display: none" @change="handleAvatarFileChange" />

              <el-button class="action-btn" size="large" type="warning" @click="handleRecharge">
                <el-icon>
                  <Wallet />
                </el-icon>
                <span>充值余额</span>
              </el-button>

              <el-button class="action-btn" size="large" type="danger" @click="handleAddAdmin" v-if="data.form.role === 'admin'">
                <el-icon>
                  <User />
                </el-icon>
                <span>添加管理员</span>
              </el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 编辑资料对话框 -->
    <el-dialog v-model="showEditDialog" title="编辑资料" width="500px" :close-on-click-modal="false">
      <el-form ref="editFormRef" :model="editForm.form" :rules="editRules" label-width="80px" size="large">
        <el-form-item label="昵称" prop="name">
          <el-input v-model="editForm.form.name" placeholder="请输入昵称" maxlength="5" show-word-limit />
        </el-form-item>

        <el-form-item label="学校" prop="school">
          <el-input v-model="editForm.form.school" placeholder="请输入学校名称" maxlength="50" show-word-limit />
        </el-form-item>

        <el-form-item label="电话" prop="phone">
          <el-input v-model="editForm.form.phone" placeholder="请输入手机号码" maxlength="11" />
        </el-form-item>

        <el-form-item label="头像">
          <el-upload class="avatar-uploader" action="http://localhost:8080/itemchange/upload" :show-file-list="false" :auto-upload="true" :on-success="handleUploadSuccess" :headers="uploadHeaders">
            <img v-if="editForm.form.avatar" :src="editForm.form.avatar" class="avatar-preview" />
            <el-icon v-else class="avatar-uploader-icon">
              <Plus />
            </el-icon>
          </el-upload>
          <div class="upload-tip">点击上传头像，支持jpg、png格式</div>
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showEditDialog = false">取消</el-button>
          <el-button type="primary" @click="handleSaveProfile">保存</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 修改密码对话框 -->
    <el-dialog v-model="showPasswordDialog" title="修改密码" width="450px" :close-on-click-modal="false">
      <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-width="100px" size="large">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入原密码" show-password />
        </el-form-item>

        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码（6-20位）" show-password />
        </el-form-item>

        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showPasswordDialog = false">取消</el-button>
          <el-button type="primary" @click="handleChangePassword">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 充值余额对话框 -->
    <el-dialog v-model="showRechargeDialog" title="充值余额" width="450px" :close-on-click-modal="false">
      <el-form ref="rechargeFormRef" :model="rechargeForm" label-width="100px" size="large">
        <el-form-item label="充值用户">
          <el-input v-model="rechargeForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="充值金额">
          <el-input-number v-model="rechargeForm.amount" :min="1" :max="100000" placeholder="请输入充值金额" style="width: 100%" />
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showRechargeDialog = false">取消</el-button>
          <el-button type="primary" @click="handleConfirmRecharge">确定充值</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 添加管理员对话框 -->
    <el-dialog v-model="showAddAdminDialog" title="添加管理员" width="450px" :close-on-click-modal="false">
      <el-form ref="addAdminFormRef" :model="addAdminForm" label-width="100px" size="large">
        <el-form-item label="用户名">
          <el-input v-model="addAdminForm.username" placeholder="请输入要设为管理员的用户名" />
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showAddAdminDialog = false">取消</el-button>
          <el-button type="primary" @click="handleConfirmAddAdmin">确定添加</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { User, School, Phone, Avatar, Lock, Edit, Setting, Upload, Wallet, Plus, Warning } from '@element-plus/icons-vue'
import request from '@/utils/request'
// 页面数据
const data = reactive({
  // 与数据库交互的表单数据
  form: JSON.parse(localStorage.getItem('user'))        // 余额
})
// 计算属性：获取角色显示名称
const getRoleName = () => {
  if (data.form.role === 'user') {
    return '学生'
  } else if (data.form.role === 'admin') {
    return '管理员'
  }
  return '未知'
}

// 计算属性：获取角色标签类型
const getRoleType = () => {
  const roleMap = {
    '学生': 'success',
    '管理员': 'danger'
  }
  return roleMap[getRoleName()] || 'info'
}

// 修改密码相关
const showPasswordDialog = ref(false)
const passwordFormRef = ref(null)
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 密码验证规则
const validateConfirmPassword = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

// 编辑资料相关
const showEditDialog = ref(false)
const editFormRef = ref(null)
const editForm = reactive({
  form: JSON.parse(localStorage.getItem('user')) 
})
// 上传请求头（携带 token）
const uploadHeaders = computed(() => {
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  return {
    'token': user.token || ''
  }
})
const handleUploadSuccess = (res) => {
  // 后端返回的是相对路径，需要加上后端服务器地址
  editForm.form.avatar = 'http://localhost:8080' + res.data  
  console.log(res.data)
  ElMessage.success('图片上传成功！')
}
// 编辑表单验证规则
const editRules = {
  name: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { min: 2, max: 5, message: '昵称长度为2-5位', trigger: 'blur' }
  ],
  school: [
    { required: true, message: '请输入学校名称', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号码', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ]
}

// 处理头像加载错误
const handleAvatarError = () => {
  data.form.avatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
}

// 编辑资料
const handleEdit = () => {
  // 填充编辑表单
  editForm.form.name = data.form.name
  editForm.form.school = data.form.school || ''
  editForm.form.phone = data.form.phone || ''
  editForm.form.avatar = data.form.avatar
  showEditDialog.value = true
}
const emit = defineEmits(['updateUser'])
// 保存个人资料
const handleSaveProfile = async () => {
  const valid = await editFormRef.value.validate().catch(() => false)
  if (!valid) return
  request.put('/update', editForm.form).then(res => {
    if (res.code === '200') {
      ElMessage.success("编辑资料成功")
      showEditDialog.value = false
      localStorage.setItem('user', JSON.stringify(data.form))
      emit('updateUser')
    } else {
      ElMessage.error(res.msg)
    }
  })
  data.form.name = editForm.form.name
  data.form.school = editForm.form.school
  data.form.phone = editForm.form.phone
  if (editForm.form.avatar) {
    data.form.avatar = editForm.form.avatar
  }

  ElMessage.success('保存成功')
  showEditDialog.value = false
}

// 处理头像上传
const handleAvatarChange = (file) => {
  const reader = new FileReader()
  reader.onload = (e) => {
    editForm.form.avatar = e.target.result
  }
  reader.readAsDataURL(file.raw)
}

// 修改密码
const handleChangePassword = async () => {
  const valid = await passwordFormRef.value.validate().catch(() => false)
  if (!valid ) return
  if(data.form.password != passwordForm.oldPassword){
    ElMessage.success("原密码错误")
    return
  }
  data.form.password = passwordForm.newPassword
  request.put('/update', data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success("密码修改成功")
      showPasswordDialog.value = false
      passwordForm.oldPassword = ''
      passwordForm.newPassword = ''
      passwordForm.confirmPassword = ''
      localStorage.setItem('user', JSON.stringify(data.form))
      load()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 头像上传相关
const avatarInput = ref(null)
const triggerAvatarUpload = () => {
  avatarInput.value.click()
}
const handleAvatarFileChange = async (e) => {
  const file = e.target.files[0]
  if (!file) return
  const formData = new FormData()
  formData.append('file', file)
  try {
    const res = await request.post('/itemchange/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    if (res.code === '200') {
      const avatarUrl = 'http://localhost:8080' + res.data
      data.form.avatar = avatarUrl
      // 更新用户信息
      const updateData = { ...data.form, avatar: avatarUrl }
      await request.put('/update', updateData)
      localStorage.setItem('user', JSON.stringify(data.form))
      ElMessage.success('头像更换成功')
    } else {
      ElMessage.error(res.msg || '头像上传失败')
    }
  } catch (err) {
    ElMessage.error('头像上传失败')
  }
  // 清空 input，允许重复选择同一文件
  e.target.value = ''
}

// 充值余额相关
const showRechargeDialog = ref(false)
const rechargeFormRef = ref(null)
const rechargeForm = reactive({
  username: '',
  amount: 100
})

// 添加管理员相关
const showAddAdminDialog = ref(false)
const addAdminFormRef = ref(null)
const addAdminForm = reactive({
  username: ''
})

const handleRecharge = () => {
  if (data.form.role !== 'admin') {
    ElMessage.error('无权使用，仅管理员可操作')
    return
  }
  rechargeForm.username = ''
  rechargeForm.amount = 100
  showRechargeDialog.value = true
}
const handleConfirmRecharge = async () => {
  if (!rechargeForm.username) {
    ElMessage.error('请输入用户名')
    return
  }
  if (!rechargeForm.amount || rechargeForm.amount <= 0) {
    ElMessage.error('请输入有效的充值金额')
    return
  }
  try {
    const res = await request.post('/recharge', null, {
      params: { username: rechargeForm.username, amount: rechargeForm.amount }
    })
    if (res.code === '200') {
      ElMessage.success('充值成功')
      showRechargeDialog.value = false
      // 如果是给自己充值，更新本地余额
      if (rechargeForm.username === data.form.username) {
        data.form.money = (data.form.money || 0) + rechargeForm.amount
        localStorage.setItem('user', JSON.stringify(data.form))
      }
    } else {
      ElMessage.error(res.msg || '充值失败')
    }
  } catch (err) {
    ElMessage.error('充值失败')
  }
}

// 添加管理员
const handleAddAdmin = () => {
  if (data.form.role !== 'admin') {
    ElMessage.error('无权使用，仅管理员可操作')
    return
  }
  addAdminForm.username = ''
  showAddAdminDialog.value = true
}

const handleConfirmAddAdmin = async () => {
  if (!addAdminForm.username) {
    ElMessage.error('请输入用户名')
    return
  }
  try {
    const res = await request.post('/add-admin', null, {
      params: { username: addAdminForm.username }
    })
    if (res.code === '200') {
      ElMessage.success('添加管理员成功')
      showAddAdminDialog.value = false
    } else {
      ElMessage.error(res.msg || '添加管理员失败')
    }
  } catch (err) {
    ElMessage.error('添加管理员失败')
  }
}

// 页面加载时获取用户信息
onMounted(() => {
  if (!data.form.name) {
    data.form.name = ""
    data.form.avatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
    data.form.school = ''
    data.form.phone = ''
    data.form.money = 0
  }
})
</script>

<style scoped>
.profile-page {
  height: 100%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 0;
  margin: 0;
  border-radius: 16px;
}

/* 顶部横幅 */
.profile-header {
  position: relative;
  height: 280px;
  overflow: hidden;
}

.header-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 1;
}

.header-content {
  position: relative;
  z-index: 2;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  /* 居中对齐 */
  color: white;
  width: 1200px;
  margin: 0 auto;
  gap: 80px;
  /* 左右区域之间的间距 */
}

.left-section {
  display: flex;
  align-items: center;
}

.right-section {
  display: flex;
  align-items: center;
}

.avatar-wrapper {
  position: relative;
  flex-shrink: 0;
}

.edit-avatar-btn {
  position: absolute;
  bottom: 0;
  right: 0;
  background: white;
  color: #667eea;
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.user-info {
  flex: 1;
  margin-left: 20px;
}

.nickname {
  font-size: 32px;
  font-weight: bold;
  margin: 0 0 8px 0;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.username {
  font-size: 16px;
  margin: 0 0 12px 0;
  opacity: 0.9;
}

.balance-card {
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(10px);
  padding: 20px 40px;
  border-radius: 12px;
  text-align: center;
  min-width: 180px;
}

.balance-label {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 8px;
}

.balance-amount {
  font-size: 36px;
  font-weight: bold;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

/* 主要内容区域 */
.profile-main {
  padding: 30px 60px;
  max-width: 1400px;
  margin: 0 auto;
  width: 100%;
  box-sizing: border-box;
}

.info-card {
  border-radius: 12px;
  margin-bottom: 20px;
  border: none;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  transition: all 0.3s;
  height: 100%;
  /* 让卡片高度一致 */
}

.info-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
}

.card-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}

.card-title .el-icon {
  font-size: 20px;
  color: #667eea;
}

/* 信息列表 */
.info-list {
  padding: 10px 0;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
}

.info-label {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #606266;
  font-size: 14px;
}

.info-label .el-icon {
  color: #909399;
}

.info-value {
  color: #303133;
  font-size: 15px;
  font-weight: 500;
}

/* 安全列表 */
.security-list {
  padding: 10px 0;
}

.security-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 0;
}

.security-info {
  flex: 1;
}

.security-label {
  font-size: 15px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
}

.security-desc {
  font-size: 13px;
  color: #909399;
}

/* 快速操作 */
.quick-actions {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 10px 0;
}

.action-btn {
  width: 100% !important;
  height: 50px !important;
  display: flex !important;
  align-items: center !important;
  justify-content: flex-start !important;
  gap: 8px !important;
  font-size: 15px !important;
  text-align: left !important;
  padding: 0 20px !important;
  margin: 0 !important;
}

.action-btn:first-child {
  background-color: #409EFF !important;
  border-color: #409EFF !important;
  color: white !important;
}

.action-btn:first-child:hover {
  background-color: #66b1ff !important;
  border-color: #66b1ff !important;
}

.action-btn:first-child .el-icon {
  color: white !important;
}

/* 对话框样式 */
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

/* 头像上传 */
.avatar-uploader {
  border: 2px dashed #dcdfe6;
  border-radius: 8px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: all 0.3s;
  width: 120px;
  height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar-uploader:hover {
  border-color: #667eea;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
}

.avatar-preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.upload-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .header-content {
    padding: 0 30px;
  }

  .profile-main {
    padding: 20px 30px;
  }

  .nickname {
    font-size: 24px;
  }

  .balance-amount {
    font-size: 28px;
  }
}

@media (max-width: 768px) {
  .profile-header {
    height: auto;
    padding: 30px 0;
  }

  .header-content {
    flex-direction: column;
    text-align: center;
    padding: 0 20px;
    gap: 20px;
  }

  .user-info {
    margin-left: 0;
  }

  .profile-main {
    padding: 20px;
  }

  .nickname {
    font-size: 20px;
  }

  .balance-card {
    width: 100%;
  }
}
</style>
