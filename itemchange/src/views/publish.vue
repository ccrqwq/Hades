<template>
    <div style="width: 280px;display: flex;flex-direction: column;gap: 16px;padding-top: 20px;">
        <!-- Banner 图 -->
        <div class="banner-card">
            <div class="banner-bg"></div>
            <div class="banner-content">
                <div class="banner-title">校园闲置</div>
                <div class="banner-subtitle">让闲置流动起来</div>
                <div class="banner-icon">📦</div>
            </div>
        </div>

        <!-- 发布须知 -->
        <el-card class="info-card" shadow="hover">
            <template #header>
                <div class="card-title">
                    <el-icon><InfoFilled /></el-icon>
                    <span>发布须知</span>
                </div>
            </template>
            <div class="info-list">
                <div class="info-item">
                    <el-icon class="info-icon"><Check /></el-icon>
                    <span>商品需为本人闲置物品</span>
                </div>
                <div class="info-item">
                    <el-icon class="info-icon"><Check /></el-icon>
                    <span>禁止发布违禁品</span>
                </div>
                <div class="info-item">
                    <el-icon class="info-icon"><Check /></el-icon>
                    <span>请如实描述商品状况</span>
                </div>
                <div class="info-item">
                    <el-icon class="info-icon"><Check /></el-icon>
                    <span>交易请当面验货</span>
                </div>
            </div>
        </el-card>

        <!-- 温馨提示 -->
        <el-card class="info-card" shadow="hover">
            <template #header>
                <div class="card-title">
                    <el-icon><Bell /></el-icon>
                    <span>温馨提示</span>
                </div>
            </template>
            <div class="tip-text">
                完成面对面交易后，请买家将面取码提供给卖家，卖家在"交易"页面输入面取码即可完成交易确认。
            </div>
        </el-card>
    </div>
    <div style="display: flex;flex-direction: column;width: 640px;">
        <div style="font-weight: bold;font-size: large;margin-left: 20px;margin-top: 20px;">发布闲置</div>
        <div class="a" style="padding-top: 20px;height: 60px;display: flex;">
            <div style="color: red">*</div>
            商品分类
            <div style="margin-left: 20px;">
                <el-select v-model="data.form.class2" placeholder="请选择商品分类" style="width: 300px;" class="custom-select">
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
        </div>
        <div class="a" style="height:60px;display: flex;">
            <div style="color: red">*</div>
            商品标题
            <div style="margin-left: 20px;">
                <el-input v-model="data.form.title2" style="width:450px" maxlength="30" placeholder="请填写商品标题(30字内)" show-word-limit
                    type="text" />
            </div>
        </div>
        <div class="a" style="height:70px;display: flex;">
            <div style="color: red">*</div>
            商品描述
            <div style="margin-left: 20px;">
                <el-input v-model="data.form.description" style="width:450px" maxlength="200" placeholder="请描述商品成色,功能,使用情况等"
                    show-word-limit type="textarea" />
            </div>
        </div>
        <div class="a" style="height:60px;display: flex;">
            <div style="color: red">*</div>
            商品价格
            <div style="margin-left: 20px;">
                <el-input v-model="data.form.price" style="width:200px" placeholder="请输入价格" type="text" class="price-input">
                    <template #prefix>
                        <span style="color: black; font-size: 14px;">¥</span>
                    </template>
                </el-input>
            </div>
        </div>
        <div class="a" style="height:60px; display: flex;">
            <div style="color: red">*</div>
            新旧程度
            <div style="margin-left: 20px;">
                <el-radio-group v-model="data.form.newold" size="medium" fill="#409eff">
                    <el-radio-button label="全新" value="全新" />
                    <el-radio-button label="九成新" value="九成新" />
                    <el-radio-button label="八成新" value="八成新" />
                    <el-radio-button label="七成新及以下" value="七成新及以下" />
                </el-radio-group>
            </div>
        </div>
        <div class="a" style="height:60px;display: flex;">
            <div style="color: red">*</div>
            所在校区
            <div style="margin-left: 20px;">
                <el-select v-model="data.form.location" placeholder="请选择所在校区" style="width: 300px;" class="custom-select">
                    <el-option label="浙江财经大学下沙校区" value="浙江财经大学下沙校区" />
                    <el-option label="浙江计量大学下沙校区" value="浙江计量大学下沙校区" />
                    <el-option label="浙江理工大学下沙校区" value="浙江理工大学下沙校区" />
                </el-select>
            </div>
        </div>
        <div class="a" style="height:60px;display: flex;">
            <div style="color: red">*</div>
            联系方式
            <div style="margin-left: 20px;">
                <el-input v-model="data.form.phone" style="width:400px" placeholder="请输入手机号码" type="text" class="price-input">
                </el-input>
            </div>
        </div>
        <div class="a" style="height:150px;display: flex;align-items: flex-start;">
            <div style="color: red">*</div>
            上传图片
            <div style="margin-left: 20px;display: flex; flex-direction: column; justify-content: space-between;">
                <div>
                    <el-upload class="upload-demo" action="http://localhost:8080/itemchange/upload" list-type="picture-card" :auto-upload="true" :limit="1" :on-success="handleUploadSuccess" :on-error="handleUploadError" :on-exceed="handleExceed" :headers="uploadHeaders" >
                        <el-icon>
                            <Plus />
                        </el-icon>
                        <div style="font-size: 12px; color: #909399; margin-top: 8px;">
                            添加图片<br />
                        </div>
                    </el-upload>
                </div>
            </div>
        </div>
    </div>
    <div style="width: 280px;display: flex;flex-direction: column;align-items: center;padding-top: 20px;gap: 16px;">
        <el-card style="width: 280px" class="tip-card">
            <div class="card-header">
                <span style="font-weight: bold;font-size: 18px;">发布提示</span>
            </div>
            <div class="tip-row">
                <div class="tip-icon-wrap"><img src="@/assets/书本.png" alt="" class="logo-img"></div>
                <div>
                    <div class="tip-title">真实描述</div>
                    <div class="tip-desc">请如实描述商品情况，避免纠纷</div>
                </div>
            </div>
            <div class="tip-row">
                <div class="tip-icon-wrap"><img src="@/assets/照相机.png" alt="" class="logo-img"></div>
                <div>
                    <div class="tip-title">清晰图片</div>
                    <div class="tip-desc">建议上传多角度清晰图片</div>
                </div>
            </div>
            <div class="tip-row">
                <div class="tip-icon-wrap"><img src="@/assets/商品.png" alt="" class="logo-img"></div>
                <div>
                    <div class="tip-title">合理定价</div>
                    <div class="tip-desc">参考同类商品价格，更易出售</div>
                </div>
            </div>
            <div class="tip-row">
                <div class="tip-icon-wrap"><img src="@/assets/聊天.png" alt="" class="logo-img"></div>
                <div>
                    <div class="tip-title">及时回复</div>
                    <div class="tip-desc">及时回复买家咨询，提高成交率</div>
                </div>
            </div>
        </el-card>
        <el-button type="primary" size="large" class="button" @click="add">
            <img src="@/assets/发布.png" alt="" class="logo2-img">&nbsp;立即发布&nbsp;
        </el-button>
    </div>
</template>
<script setup>
import { ref, computed } from 'vue'
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { Plus, InfoFilled, Check, Bell } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import request from "@/utils/request.js";
const router = useRouter();
const data=reactive({
  form:{},
})

// 页面加载时，自动填充用户的联系方式和学校
const user = JSON.parse(localStorage.getItem('user') || '{}')
if (user.phone) {
    data.form.phone = user.phone
}
if (user.school) {
    data.form.location = user.school
}
// 上传请求头，携带 token
const uploadHeaders = computed(() => {
    const user = JSON.parse(localStorage.getItem('user') || '{}')
    return { 'token': user.token || '' }
})
const handleExceed = () => {
    ElMessage.warning('最多只能上传1张图片')
}
const handleUploadSuccess = (res) => {
  // el-upload 返回的 res 可能是字符串，需要解析
  let result = res
  if (typeof res === 'string') {
    try {
      result = JSON.parse(res)
    } catch (e) {
      ElMessage.error('图片上传失败：响应格式错误')
      return
    }
  }
  if (result.code === '200' && result.data) {
    data.form.image = result.data
    ElMessage.success('图片上传成功！')
  } else {
    ElMessage.error(result.msg || '图片上传失败')
  }
}

const handleUploadError = (err) => {
  console.error('图片上传失败:', err)
  ElMessage.error('图片上传失败，请检查网络连接后重试')
}

// 表单校验函数
const validateForm = () => {
    // 校验商品分类
    if (!data.form.class2) {
        ElMessage.error('请选择商品分类')
        return false
    }
    
    // 校验商品标题
    if (!data.form.title2 || data.form.title2.trim() === '') {
        ElMessage.error('请填写商品标题')
        return false
    }
    
    // 校验商品价格
    if (!data.form.price || data.form.price.trim() === '') {
        ElMessage.error('请输入商品价格')
        return false
    }
    
    // 校验价格是否为有效数字
    const price = parseFloat(data.form.price)
    if (isNaN(price) || price <= 0) {
        ElMessage.error('请输入有效的商品价格（大于0）')
        return false
    }
    
    // 校验联系方式
    if (!data.form.phone || data.form.phone.trim() === '') {
        ElMessage.error('请输入联系方式')
        return false
    }
    
    // 校验手机号格式（11位数字）
    const phoneRegex = /^1[3-9]\d{9}$/
    if (!phoneRegex.test(data.form.phone)) {
        ElMessage.error('请输入正确的手机号码')
        return false
    }
    
    // 校验图片
    if (!data.form.image) {
        ElMessage.error('请上传商品图片')
        return false
    }
    
    return true
}

const add=()=>{
  // 先进行表单校验
  if (!validateForm()) {
      return
  }
  // 获取当前用户ID作为卖家ID
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  data.form.sellerId = user.id
  
  request.post('itemchange/add',data.form).then(res =>{ 
    if(res.code==='200'){
      ElMessage.success("操作成功")
      data.form={}
      router.push('/home/class');
    }else{
      ElMessage.error(res.msg)
      data.form={}
    }
  })
}
</script>
<style scoped>
.button {
    border-radius: 10px;
    width: 200px;
    height: 50px;
}
.tip-card.el-card {
  background: linear-gradient(180deg, #f7faff 0%, #f2f5fb 100%);
  border: 1px solid #e6ebf2;
  border-radius: 12px;
  box-shadow: none;
}
.tip-card .el-card__header {
  background: transparent;
  border-bottom: 1px solid #e6ebf2;
  font-weight: 600;
}
.tip-card .el-card__body {
  padding: 20px 24px;
}
.container {
  width: 1200px;
  margin: 20px auto;
  background: #fff;
  border-radius: 16px;
  padding: 0px;
  box-shadow: 0 8px 30px rgba(0,0,0,0.05);
}
.logo-img {
    width: 60%;
    /* 填满容器宽度 */
    height: 60%;
    /* 填满容器高度 */
    object-fit: contain;
    /* 保持比例，不被拉伸 */
}
.logo2-img {
    padding-left: 27px;
    width: 20%;
    /* 填满容器宽度 */
    height: 20%;
    /* 填满容器高度 */
    object-fit: contain;
    /* 保持比例，不被拉伸 */
}
.im {
    height: 40px;
    width: 40px;
    border-radius: 60px;
    align-items: center;
    display: flex;
    justify-content: center;
}

.im2 {
    height: 40px;
    width: 40px;
    border-radius: 60px;
    align-items: center;
    display: flex;
    justify-content: center;
}

.im3 {
    height: 40px;
    width: 40px;
    border-radius: 60px;
    align-items: center;
    display: flex;
    justify-content: center;
}

.im4 {
    height: 40px;
    width: 40px;
    border-radius: 60px;
    align-items: center;
    display: flex;
    justify-content: center;
}

.a {
    margin-top: 5px;
    font-weight: bold;
    font-size: 14px;
    margin-left: 20px;
}

/* 美化选择框样式 */
:deep(.el-select__wrapper) {
    border-radius: 5px;
    border: 1px solid #dcdfe6;
    box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
    transition: all 0.3s ease;
}

:deep(.el-select__placeholder) {
    font-weight: 400
}

:deep(.el-select__wrapper:hover) {
    border-color: blue;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

:deep(.el-input__wrapper) {
    border-radius: 5px;
    border: 1px solid #dcdfe6;
    box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
    transition: all 0.3s ease;
}

:deep(.el-input__wrapper:hover) {
    border-color: blue;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

:deep(.el-textarea__inner) {
    border-radius: 5px;
    border: 1px solid #dcdfe6;
    box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
    transition: all 0.3s ease;
}

:deep(.el-textarea__inner:hover) {
    border-color: blue;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

/* 图片上传样式 */
:deep(.el-upload--picture-card) {
    width: 120px;
    height: 120px;
    border-radius: 8px;
    border: 1px solid #d9d9d9;
    background-color: #fafafa;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    transition: all 0.3s ease;
}

:deep(.el-upload--picture-card:hover) {
    border-color: #409eff;
    background-color: #f5f7fa;
}

:deep(.el-upload--picture-card .el-icon) {
    font-size: 28px;
    color: #8c939d;
}

/* Banner 卡片 */
.banner-card {
    position: relative;
    width: 100%;
    height: 160px;
    border-radius: 12px;
    overflow: hidden;
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.banner-bg {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.banner-content {
    position: relative;
    z-index: 1;
    height: 100%;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    color: white;
    text-align: center;
}

.banner-title {
    font-size: 24px;
    font-weight: bold;
    margin-bottom: 4px;
    text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.banner-subtitle {
    font-size: 13px;
    opacity: 0.9;
    margin-bottom: 8px;
}

.banner-icon {
    font-size: 32px;
}

/* 信息卡片 */
.info-card.el-card {
    border-radius: 12px;
    border: none;
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
}

.info-card .el-card__header {
    background: transparent;
    border-bottom: 1px solid #ebeef5;
    padding: 12px 16px;
}

.info-card .el-card__body {
    padding: 12px 16px;
}

.card-title {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 15px;
    font-weight: 600;
    color: #303133;
}

.card-title .el-icon {
    color: #667eea;
}

.info-list {
    display: flex;
    flex-direction: column;
    gap: 8px;
}

.info-item {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 13px;
    color: #606266;
}

.info-icon {
    color: #67c23a;
    font-size: 14px;
}

.tip-text {
    font-size: 13px;
    color: #606266;
    line-height: 1.6;
}

/* 右侧提示卡片优化 */
.tip-card .tip-row {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 10px 0;
}

.tip-card .tip-icon-wrap {
    width: 36px;
    height: 36px;
    border-radius: 50%;
    background: #f0f2f5;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
}

.tip-card .tip-title {
    font-size: 14px;
    font-weight: 500;
    color: #303133;
}

.tip-card .tip-desc {
    font-size: 11px;
    color: #909399;
    margin-top: 2px;
}
</style>
