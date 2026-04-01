<template>
  <div class="share-page" v-loading="loading">
    <el-card class="share-card">
      <div class="share-header">
        <div>
          <h2>旅游合同</h2>
        </div>
      </div>

      <!-- 手机号校验表单 -->
      <div v-if="!verified" class="verify-section">
        <el-form :model="verifyForm" ref="verifyFormRef" label-width="100px" class="verify-form">
          <el-form-item label="合同编号" prop="code">
            <el-input v-model="verifyForm.code" disabled />
          </el-form-item>
          <el-form-item label="预留手机号" prop="reservedPhone">
            <el-input v-model="verifyForm.reservedPhone" placeholder="请输入预留手机号" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleVerify" :loading="loading">校验</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 合同详情 -->
      <div v-else class="contract-details">
        <div class="custom-info-table">
          <div class="info-row">
            <div class="info-label">甲方代表</div>
            <div class="info-content">{{ data.partyARepresentative || '-' }}</div>
          </div>
          <div class="info-row">
            <div class="info-label">预留手机号</div>
            <div class="info-content">{{ data.reservedPhone || '-' }}</div>
          </div>
          <div class="info-row">
            <div class="info-label">联系电话</div>
            <div class="info-content">{{ data.contactPhone || '-' }}</div>
          </div>
          <div class="info-row">
            <div class="info-label">电子邮箱</div>
            <div class="info-content">{{ data.email || '-' }}</div>
          </div>
          <div class="info-row">
            <div class="info-label">出行人数</div>
            <div class="info-content">{{ data.travelPersonCount ? data.travelPersonCount + ' 人' : '-' }}</div>
          </div>
          <div class="info-row">
            <div class="info-label">出行日期</div>
            <div class="info-content">{{ data.travelDate || '-' }}</div>
          </div>
          <div class="info-row">
            <div class="info-label">出行天数</div>
            <div class="info-content">{{ data.travelDays ? data.travelDays + ' 天' : '-' }}</div>
          </div>
          <div class="info-row">
            <div class="info-label">乙方</div>
            <div class="info-content">{{ data.partyB || '-' }}</div>
          </div>
          <div class="info-row">
            <div class="info-label">订单总额</div>
            <div class="info-content">{{ data.totalAmount ? '¥' + data.totalAmount : '-' }}</div>
          </div>
          <div class="info-row">
            <div class="info-label">金额大写</div>
            <div class="info-content">{{ data.amountInWords || '-' }}</div>
          </div>
          <div class="info-row">
            <div class="info-label">已收金额</div>
            <div class="info-content">{{ data.receivedAmount ? '¥' + data.receivedAmount : '-' }}</div>
          </div>
          <div class="info-row">
            <div class="info-label">未收金额</div>
            <div class="info-content">{{ data.unpaidAmount ? '¥' + data.unpaidAmount : '-' }}</div>
          </div>
          <div class="info-row full-width">
            <div class="info-label">费用包含</div>
            <div class="info-content">{{ data.costIncluded || '-' }}</div>
          </div>
          <div class="info-row full-width">
            <div class="info-label">费用不含</div>
            <div class="info-content">{{ data.costExcluded || '-' }}</div>
          </div>
          <div class="info-row full-width">
            <div class="info-label">出行须知</div>
            <div class="info-content">{{ data.travelNotes || '-' }}</div>
          </div>
          <div class="info-row full-width">
            <div class="info-label">退改政策</div>
            <div class="info-content">{{ data.cancellationPolicy || '-' }}</div>
          </div>
        </div>

        <el-divider content-position="left">行程明细</el-divider>

        <div v-if="data.details && data.details.length" class="details">
          <el-card
            v-for="(detail, idx) in data.details"
            :key="idx"
            class="detail-card"
            shadow="hover"
          >
            <span class="detail-title">行程 {{ idx + 1 }}</span>
            <div class="custom-info-table">
              <div class="info-row">
                <div class="info-label">行程日期</div>
                <div class="info-content">{{ detail.travelDate || '-' }}</div>
              </div>
              <div class="info-row full-width">
                <div class="info-label">行程详情</div>
                <div class="info-content">{{ detail.itineraryInfo || '无' }}</div>
              </div>
              <div class="info-row">
                <div class="info-label">住宿区域</div>
                <div class="info-content">{{ detail.accommodationArea || '无' }}</div>
              </div>
            </div>
          </el-card>
        </div>
        <div v-else class="empty">暂无行程明细</div>

        <el-divider content-position="left">合同签署</el-divider>

        <div v-if="!data.signature" class="signature-section">
          <el-form :model="signatureForm" ref="signatureFormRef" label-width="120px">
            <el-form-item label="电子签名">
              <div class="signature-pad" ref="signaturePad" @mousedown="startDraw" @mousemove="draw" @mouseup="stopDraw" @touchstart="startDraw" @touchmove="draw" @touchend="stopDraw">
                <canvas ref="canvas" width="600" height="200" class="signature-canvas"></canvas>
              </div>
              <div class="signature-actions">
                <el-button size="small" @click="clearSignature">清空</el-button>
              </div>
            </el-form-item>
            <el-form-item label="护照首页上传">
              <el-upload
                v-model:file-list="fileList"
                :auto-upload="false"
                :show-file-list="true"
                :limit="1"
                accept="image/*"
                drag
              >
                <el-icon class="el-icon--upload"><upload-filled /></el-icon>
                <div class="el-upload__text">
                  将护照首页拖到此处，或<em>点击上传</em>
                </div>
              </el-upload>
            </el-form-item>
          </el-form>
          <div class="submit-section">
            <el-button type="primary" size="large" @click="submitSignature" :loading="loading">提交</el-button>
          </div>
        </div>
        <div v-else class="signed">
          <div class="signed-info">
            <span class="signed-label">签名状态：</span>
            <el-tag type="success">已签署</el-tag>
          </div>
          <div class="signed-preview">
            <div class="signed-label">电子签名：</div>
            <div class="signature-preview">
              <img :src="data.signature" alt="签名" style="max-width: 100%; height: auto;" />
            </div>
          </div>
          <div class="signed-preview">
            <div class="signed-label">护照首页：</div>
            <div class="passport-preview">
              <img :src="data.passportImage" alt="护照首页" style="max-width: 100%; height: auto;" />
            </div>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { useRoute } from 'vue-router'
import { contractApi } from '../api/contract'
import { ElMessage } from 'element-plus'
import { UploadFilled } from '@element-plus/icons-vue'

const route = useRoute()
const loading = ref(false)
const verified = ref(false)
const data = ref(null)

const verifyFormRef = ref(null)
const verifyForm = ref({
  code: '',
  reservedPhone: ''
})

const signatureFormRef = ref(null)
const signatureForm = ref({
  signature: '',
  passportImage: ''
})
const fileList = ref([])

const signaturePad = ref(null)
const canvas = ref(null)
const ctx = ref(null)
const isDrawing = ref(false)
const lastX = ref(0)
const lastY = ref(0)

const initCanvas = () => {
  if (canvas.value) {
    ctx.value = canvas.value.getContext('2d')
    ctx.value.strokeStyle = '#000'
    ctx.value.lineWidth = 2
    ctx.value.lineCap = 'round'
    ctx.value.lineJoin = 'round'
  }
}

const handleVerify = async () => {
  if (!verifyForm.value.reservedPhone) {
    ElMessage.warning('请输入预留手机号')
    return
  }
  
  loading.value = true
  try {
    const res = await contractApi.verifyContract({
      code: route.params.code,
      reservedPhone: verifyForm.value.reservedPhone
    })
    data.value = res
    verified.value = true
    verifyForm.value.code = res.code
    ElMessage.success('校验成功')
    await nextTick()
    initCanvas()
  } catch (e) {
    ElMessage.error('校验失败: ' + e.message)
  } finally {
    loading.value = false
  }
}

const startDraw = (e) => {
  e.preventDefault()
  isDrawing.value = true
  const rect = canvas.value.getBoundingClientRect()
  const scaleX = canvas.value.width / rect.width
  const scaleY = canvas.value.height / rect.height
  
  if (e.touches) {
    lastX.value = (e.touches[0].clientX - rect.left) * scaleX
    lastY.value = (e.touches[0].clientY - rect.top) * scaleY
  } else {
    lastX.value = (e.clientX - rect.left) * scaleX
    lastY.value = (e.clientY - rect.top) * scaleY
  }
}

const draw = (e) => {
  e.preventDefault()
  if (!isDrawing.value) return
  
  const rect = canvas.value.getBoundingClientRect()
  const scaleX = canvas.value.width / rect.width
  const scaleY = canvas.value.height / rect.height
  
  let currentX, currentY
  if (e.touches) {
    currentX = (e.touches[0].clientX - rect.left) * scaleX
    currentY = (e.touches[0].clientY - rect.top) * scaleY
  } else {
    currentX = (e.clientX - rect.left) * scaleX
    currentY = (e.clientY - rect.top) * scaleY
  }
  
  ctx.value.beginPath()
  ctx.value.moveTo(lastX.value, lastY.value)
  ctx.value.lineTo(currentX, currentY)
  ctx.value.strokeStyle = '#000'
  ctx.value.lineWidth = 2
  ctx.value.lineCap = 'round'
  ctx.value.lineJoin = 'round'
  ctx.value.stroke()
  
  lastX.value = currentX
  lastY.value = currentY
}

const stopDraw = () => {
  isDrawing.value = false
  signatureForm.value.signature = canvas.value.toDataURL()
}

const clearSignature = () => {
  if (ctx.value) {
    ctx.value.clearRect(0, 0, canvas.value.width, canvas.value.height)
  }
  signatureForm.value.signature = ''
}

const submitSignature = async () => {
  console.log('开始提交签名')
  if (!signatureForm.value.signature) {
    ElMessage.warning('请先绘制电子签名')
    return
  }
  
  if (fileList.value.length === 0) {
    ElMessage.warning('请上传护照首页')
    return
  }
  
  const file = fileList.value[0].raw
  
  try {
    console.log('开始读取护照文件')
    signatureForm.value.passportImage = await new Promise((resolve, reject) => {
      const reader = new FileReader()
      reader.onload = (e) => {
        console.log('文件读取完成，大小:', e.target.result.length)
        resolve(e.target.result)
      }
      reader.onerror = () => {
        reject(new Error('文件读取失败'))
      }
      reader.readAsDataURL(file)
    })
    
    console.log('准备提交签名:', {
      signatureLength: signatureForm.value.signature.length,
      passportImageLength: signatureForm.value.passportImage.length
    })
    
    loading.value = true
    console.log('调用 signContract API')
    await contractApi.signContract(route.params.code, signatureForm.value)
    console.log('签名提交成功')
    ElMessage.success('签署成功')
    fileList.value = []
    signatureForm.value.signature = ''
    await loadData()
  } catch (e) {
    console.error('签名提交失败:', e)
    ElMessage.error('签署失败: ' + e.message)
  } finally {
    loading.value = false
  }
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await contractApi.getTravelContractByCode(route.params.code)
    data.value = res
    verifyForm.value.code = res.code
  } catch (e) {
    console.error('Load error:', e)
    ElMessage.error('加载失败: ' + (e.message || '未知错误'))
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  await loadData()
})
</script>

<style scoped>
.share-page {
  max-width: 1100px;
  margin: 0 auto;
  padding: 20px;
}

.share-card {
  width: 100%;
}

.share-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.verify-section {
  padding: 20px;
}

.verify-form {
  max-width: 500px;
  margin: 0 auto;
}

.details {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.detail-card {
  width: 100%;
}

.empty {
  color: #909399;
  padding: 10px 0;
}

.custom-info-table {
  border: 1px solid #ebeef5;
  border-radius: 4px;
  overflow: hidden;
  margin-bottom: 16px;
  width: 100%;
  display: block;
}

.info-row {
  display: flex;
  border-bottom: 1px solid #ebeef5;
}

.info-row:last-child {
  border-bottom: none;
}

.info-label {
  width: 120px;
  padding: 12px 16px;
  background-color: #fafafa;
  border-right: 1px solid #ebeef5;
  text-align: right;
  font-weight: 500;
  color: #303133;
  white-space: nowrap;
}

.info-content {
  flex: 1;
  width: 100%;
  padding: 12px 16px;
  color: #606266;
  word-break: break-word;
  white-space: pre-wrap;
  overflow-wrap: break-word;
  word-wrap: break-word;
  hyphens: auto;
}

.info-row.full-width .info-content {
  border-left: none;
  width: 100%;
  min-height: 20px;
  display: block;
  overflow: visible;
  white-space: pre-wrap;
  hyphens: auto;
}

.info-row.full-width {
  flex-direction: column;
}

.info-row.full-width .info-label {
  width: 100%;
  border-right: none;
  border-bottom: 1px solid #ebeef5;
  text-align: left;
}

.info-row.full-width .info-content {
  border-left: none;
}

.detail-title {
  font-weight: 500;
  margin-bottom: 12px;
  display: block;
}

.signature-section {
  margin-top: 20px;
}

.signature-pad {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  cursor: crosshair;
  margin-bottom: 12px;
}

.signature-canvas {
  display: block;
  width: 100%;
}

.signature-actions {
  display: flex;
  gap: 12px;
  margin-top: 12px;
}

.submit-section {
  display: flex;
  justify-content: center;
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.signed {
  margin-top: 20px;
}

.signed-info {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;
}

.signed-label {
  font-weight: 500;
  color: #606266;
}

.signed-preview {
  margin-bottom: 16px;
}

.passport-preview {
  margin-top: 8px;
}

@media (max-width: 768px) {
  .share-page {
    padding: 12px 10px;
  }
  .share-header h2 {
    font-size: 18px;
  }
  .share-card {
    padding: 8px;
  }
  .detail-card {
    padding: 8px;
  }
  .signature-pad {
    width: 100%;
  }
  .signature-actions {
    flex-wrap: wrap;
  }
}
</style>
