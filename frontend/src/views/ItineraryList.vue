<template>
  <div class="itinerary-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>行程记录列表</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增行程记录
          </el-button>
        </div>
      </template>

      <div v-if="!isMobile" class="table-responsive">
        <el-table :data="itineraries" style="width: 100%" v-loading="loading" border>
          <el-table-column type="index" label="序号" width="60" align="center" />
          <el-table-column prop="customerName" label="客户姓名" width="240" align="center" />
          <el-table-column prop="contactPhone" label="联系电话" width="140" align="center" />
          <el-table-column prop="travelPersonCount" label="出行人数" width="100" align="center">
            <template #default="scope">
              {{ scope.row.travelPersonCount }} 人
            </template>
          </el-table-column>
          <el-table-column prop="travelDate" label="出行日期" width="100" align="center" />
          <el-table-column prop="importantNotes" label="重要提示" min-width="200" show-overflow-tooltip />
          <el-table-column label="行程明细" width="100" align="center">
            <template #default="scope">
              <el-tag type="info">{{ scope.row.details ? scope.row.details.length : 0 }} 条</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="260" fixed="right" align="center">
            <template #default="scope">
              <el-button size="small" type="primary" @click="handleView(scope.row)">查看</el-button>
              <el-button size="small" type="warning" @click="handleEdit(scope.row)">编辑</el-button>
              <el-button size="small" type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
              <el-button size="small" @click="handleShare(scope.row)">分享</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div v-else class="mobile-cards">
        <el-card v-for="item in itineraries" :key="item.id" shadow="hover" class="mobile-card">
          <div class="mobile-card__header">
            <div class="mobile-card__title">{{ item.customerName }}</div>
            <div class="mobile-card__subtitle">出行日期：{{ item.travelDate }}</div>
            <el-tag type="info">{{ item.details ? item.details.length : 0 }} 条明细</el-tag>
          </div>
          <div class="mobile-card__body">
            <div class="mobile-field"><span class="label">联系电话：</span><span class="value">{{ item.contactPhone || '无' }}</span></div>
            <div class="mobile-field"><span class="label">出行人数：</span><span class="value">{{ item.travelPersonCount }} 人</span></div>
            <div class="mobile-field"><span class="label">重要提示：</span><span class="value">{{ item.importantNotes || '无' }}</span></div>
          </div>
          <div class="mobile-card__actions">
            <el-button size="small" type="primary" @click="handleView(item)">查看</el-button>
            <el-button size="small" type="warning" @click="handleEdit(item)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(item.id)">删除</el-button>
            <el-button size="small" @click="handleShare(item)">分享</el-button>
          </div>
        </el-card>
      </div>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="900px"
      :close-on-click-modal="false"
    >
      <div style="max-height: 70vh; overflow-y: auto;">
      <el-scrollbar>
        <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="客户姓名" prop="customerName">
              <el-input v-model="form.customerName" placeholder="请输入客户姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="form.contactPhone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="出行人数" prop="travelPersonCount">
              <el-input-number
                v-model="form.travelPersonCount"
                :min="1"
                style="width: 100%"
                placeholder="请输入出行人数"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出行日期" prop="travelDate">
              <el-date-picker
                v-model="form.travelDate"
                type="date"
                placeholder="选择出行日期"
                style="width: 100%"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="重要提示" prop="importantNotes">
          <el-input
            v-model="form.importantNotes"
            type="textarea"
            :rows="3"
            placeholder="请输入重要提示"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="行程明细" prop="details">
          <div class="details-container">
            <div
              v-for="(detail, index) in form.details"
              :key="index"
              class="detail-item"
            >
              <el-card shadow="hover">
                <template #header>
                  <div class="detail-header">
                    <span>明细 {{ index + 1 }}</span>
                    <el-button
                      type="danger"
                      size="small"
                      text
                      @click="removeDetail(index)"
                    >
                      删除
                    </el-button>
                  </div>
                </template>
                
                <el-row :gutter="20">
                  <el-col :span="12">
                    <el-form-item
                      label="出行日期"
                      :prop="`details.${index}.travelDate`"
                      :rules="{ required: true, message: '请选择出行日期', trigger: 'change' }"
                    >
                      <el-date-picker
                        v-model="detail.travelDate"
                        type="date"
                        placeholder="选择出行日期"
                        style="width: 100%"
                        value-format="YYYY-MM-DD"
                      />
                    </el-form-item>
                  </el-col>
                  <el-col :span="12">
                    <el-form-item label="住宿区域">
                      <el-input
                        v-model="detail.accommodationArea"
                        placeholder="请输入住宿区域"
                      />
                    </el-form-item>
                  </el-col>
                </el-row>
                
                <el-form-item label="行程详情">
                  <el-input
                    v-model="detail.itineraryInfo"
                    type="textarea"
                    :rows="3"
                    placeholder="请输入行程详情"
                    maxlength="500"
                    show-word-limit
                  />
                </el-form-item>
                
                <el-form-item label="相关凭证">
                  <div class="upload-tip">
                    <el-text type="info" size="small">支持上传多张图片，最多5张，单张不超过10MB</el-text>
                  </div>
                  <el-upload
                    :file-list="getFileList(detail.vouchers)"
                    action="/api/v1/itineraries/vouchers/upload"
                    :on-success="(response, file) => handleUploadSuccess(response, index, file)"
                    :on-remove="(file) => handleRemoveFile(file, index)"
                    :before-upload="(file) => handleBeforeUpload(file, index)"
                    multiple
                    list-type="picture-card"
                    :limit="10"
                    accept="image/*"
                    auto-upload="false"
                  >
                    <el-icon><Plus /></el-icon>
                  </el-upload>
                </el-form-item>
                
                <el-form-item label="备注">
                  <el-input
                    v-model="detail.remarks"
                    type="textarea"
                    :rows="2"
                    placeholder="请输入备注"
                    maxlength="200"
                    show-word-limit
                  />
                </el-form-item>
              </el-card>
            </div>
            
            <el-button
              type="dashed"
              style="width: 100%"
              @click="addDetail"
            >
              <el-icon><Plus /></el-icon>
              添加行程明细
            </el-button>
          </div>
        </el-form-item>
      </el-form>
      </el-scrollbar>
      </div>
      
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 查看详情对话框 -->
    <el-dialog
      v-model="viewDialogVisible"
      title="行程记录详情"
      width="900px"
    >
      <div v-if="viewData" class="view-container">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="客户姓名">{{ viewData.customerName }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ viewData.contactPhone }}</el-descriptions-item>
          <el-descriptions-item label="出行人数">{{ viewData.travelPersonCount }} 人</el-descriptions-item>
          <el-descriptions-item label="出行日期">{{ viewData.travelDate }}</el-descriptions-item>
          <el-descriptions-item label="重要提示" :span="2">
            {{ viewData.importantNotes || '无' }}
          </el-descriptions-item>
        </el-descriptions>
        
        <el-divider>行程明细</el-divider>
        
        <div
          v-for="(detail, index) in viewData.details"
          :key="index"
          class="view-detail-item"
        >
          <el-card shadow="hover">
            <el-descriptions :column="1" border>
              <el-descriptions-item label="出行日期">{{ detail.travelDate }}</el-descriptions-item>
              <el-descriptions-item label="行程详情">{{ detail.itineraryInfo || '无' }}</el-descriptions-item>
              <el-descriptions-item label="住宿区域">{{ detail.accommodationArea || '无' }}</el-descriptions-item>
              <el-descriptions-item label="备注">{{ detail.remarks || '无' }}</el-descriptions-item>
              <el-descriptions-item label="相关凭证" v-if="detail.vouchers && detail.vouchers.length > 0">
                <div class="voucher-images">
                  <el-image
                    v-for="(url, idx) in detail.vouchers"
                    :key="idx"
                    :src="getFullImageUrl(url)"
                    :preview-src-list="detail.vouchers.map(u => getFullImageUrl(u))"
                    fit="cover"
                    style="width: 100px; height: 100px; margin-right: 10px; margin-bottom: 10px;"
                  />
                </div>
              </el-descriptions-item>
            </el-descriptions>
          </el-card>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { itineraryApi } from '../api/itinerary'
import { useRouter } from 'vue-router'

const loading = ref(false)
const submitting = ref(false)
const itineraries = ref([])
const dialogVisible = ref(false)
const viewDialogVisible = ref(false)
const dialogTitle = ref('新增行程记录')
const formRef = ref(null)
const currentId = ref(null)
const viewData = ref(null)
const router = useRouter()
const isMobile = ref(false)


const form = ref({
  customerName: '',
  contactPhone: '',
  travelPersonCount: 1,
  travelDate: '',
  importantNotes: '',
  details: []
})

const rules = {
  customerName: [
    { required: true, message: '请输入客户姓名', trigger: 'blur' }
  ],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' }
  ],
  travelPersonCount: [
    { required: true, message: '请输入出行人数', trigger: 'blur' },
    { type: 'number', min: 1, message: '出行人数必须大于0', trigger: 'blur' }
  ],
  travelDate: [
    { required: true, message: '请选择出行日期', trigger: 'change' }
  ]
}

const loadItineraries = async () => {
  loading.value = true
  try {
    const data = await itineraryApi.getAllItineraries()
    itineraries.value = data
  } catch (error) {
    ElMessage.error('加载行程记录列表失败: ' + error.message)
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  dialogTitle.value = '新增行程记录'
  currentId.value = null
  form.value = {
    customerName: '',
    contactPhone: '',
    travelPersonCount: 1,
    travelDate: '',
    importantNotes: '',
    details: []
  }
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  dialogTitle.value = '编辑行程记录'
  currentId.value = row.id
  try {
    const data = await itineraryApi.getItineraryById(row.id)
    // 确保details中的vouchers是数组格式，并为每个明细项添加唯一ID
    const details = data.details || []
    form.value = {
      customerName: data.customerName,
      contactPhone: data.contactPhone,
      travelPersonCount: data.travelPersonCount,
      travelDate: data.travelDate,
      importantNotes: data.importantNotes || '',
      details: details
    }
    dialogVisible.value = true
  } catch (error) {
    ElMessage.error('加载数据失败: ' + error.message)
  }
}

const handleView = async (row) => {
  try {
    const data = await itineraryApi.getItineraryById(row.id)
    viewData.value = data
    viewDialogVisible.value = true
  } catch (error) {
    ElMessage.error('加载数据失败: ' + error.message)
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        if (currentId.value) {
          await itineraryApi.updateItinerary(currentId.value, form.value)
          ElMessage.success('更新成功')
        } else {
          await itineraryApi.createItinerary(form.value)
          ElMessage.success('创建成功')
        }
        dialogVisible.value = false
        loadItineraries()
      } catch (error) {
        ElMessage.error('操作失败: ' + error.message)
      } finally {
        submitting.value = false
      }
    }
  })
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这条行程记录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await itineraryApi.deleteItinerary(id)
    ElMessage.success('删除成功')
    loadItineraries()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败: ' + error.message)
    }
  }
}

const handleShare = async (row) => {
  const shareUrl = `${window.location.origin}/t/s/${row.code}`
  try {
    await navigator.clipboard.writeText(shareUrl)
    ElMessage.success('分享链接已复制')
  } catch (e) {
    ElMessage.error('复制失败，请手动复制：' + shareUrl)
  }
}

const addDetail = () => {
  form.value.details.push({
    id: '',
    travelDate: '',
    itineraryInfo: '',
    accommodationArea: '',
    vouchers: [],
    remarks: ''
  })
}

const removeDetail = (index) => {
  form.value.details.splice(index, 1)
  // 删除后，如果表单验证引用了已删除的项，需要重新验证
  if (formRef.value) {
    formRef.value.clearValidate()
  }
}

const handleBeforeUpload = (file, detailIndex) => {
  const isImage = file.type.startsWith('image/')
  const isLt10M = file.size / 1024 / 1024 < 10

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt10M) {
    ElMessage.error('图片大小不能超过 10MB!')
    return false
  }
  return true
}

const handleCustomUpload = async (options, detailIndex) => {
  try {
    const formData = new FormData()
    formData.append('files', options.file)
    
    const response = await itineraryApi.uploadVouchers([options.file])
    if (response && Array.isArray(response) && response.length > 0) {
      const uploadedUrl = response[response.length - 1]
      if (!form.value.details[detailIndex].vouchers) {
        form.value.details[detailIndex].vouchers = []
      }
      form.value.details[detailIndex].vouchers.push(uploadedUrl)
      ElMessage.success('上传成功')
    }
  } catch (error) {
    ElMessage.error('上传失败: ' + error.message)
    options.onError(error)
  }
}

const handleUploadSuccess = (response, detailIndex, file) => {
    if (response) {
      const uploadedUrl = response
      if (!form.value.details[detailIndex].vouchers) {
        form.value.details[detailIndex].vouchers = []
      }
      form.value.details[detailIndex].vouchers.push(uploadedUrl)
      ElMessage.success('上传成功')
    }
}

const handleRemoveFile = (file, detailIndex) => {
  const urls = form.value.details[detailIndex].vouchers || []
  // 从file.url中提取相对路径，匹配vouchers中的URL
  let urlToRemove = file.url
  // 移除/api前缀以便匹配
  if (urlToRemove && urlToRemove.startsWith('/api')) {
    urlToRemove = urlToRemove.replace('/api', '')
  }
  // 查找匹配的URL（支持带/api和不带/api的格式）
  const index = urls.findIndex(url => {
    let cleanUrl = url
    if (url && url.startsWith('/api')) {
      cleanUrl = url.replace('/api', '')
    }
    return cleanUrl === urlToRemove || url === urlToRemove || url === file.url
  })
  if (index > -1) {
    urls.splice(index, 1)
  }
}

const getFileList = (urls) => {
  if (!urls || urls.length === 0) return []
  return urls.map(url => ({
    url: getFullImageUrl(url),
    name: url.split('/').pop()
  }))
}

const getFullImageUrl = (url) => {
  return `/api/v1/itineraries/vouchers?voucher=${url}`
}

onMounted(() => {
  loadItineraries()
  const check = () => { isMobile.value = window.innerWidth <= 768 }
  check()
  window.addEventListener('resize', check)
  onBeforeUnmount(() => {
    window.removeEventListener('resize', check)
  })
})
</script>

<style scoped>
.itinerary-list {
  width: 1800px;
  min-width: 900px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.details-container {
  width: 100%;
}

.detail-item {
  margin-bottom: 20px;
}

.detail-item .el-form-item {
  margin-bottom: 15px;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.view-container {
  padding: 10px;
}

.view-detail-item {
  margin-bottom: 20px;
}

.voucher-images {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.upload-tip {
  margin-bottom: 10px;
}

.table-responsive {
  width: 100%;
  max-height: 75vh;
  overflow: auto;
}

.mobile-cards {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.mobile-card__header {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 4px;
  margin-bottom: 6px;
}

.mobile-card__title {
  font-weight: 600;
  font-size: 16px;
}

.mobile-card__subtitle {
  color: #909399;
  font-size: 13px;
}

.mobile-field {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
  margin: 4px 0;
}

.mobile-field .label {
  color: #606266;
  font-weight: 600;
}

.mobile-field .value {
  color: #303133;
  word-break: break-all;
}

.mobile-card__actions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 8px;
}

@media (max-width: 992px) {
  .itinerary-list {
    padding: 0 4px;
  }
  .detail-header {
    flex-wrap: wrap;
    gap: 8px;
  }
  .dialog-footer {
    flex-wrap: wrap;
    justify-content: center;
  }
}

@media (max-width: 768px) {
  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  .table-responsive {
    margin: 0 -8px;
    padding: 0 8px;
  }
  .el-dialog {
    width: 95% !important;
  }
  .detail-item {
    margin-bottom: 12px;
  }
  .detail-item .el-form-item {
    margin-bottom: 12px;
  }
  .details-container .el-card {
    margin-left: 0;
    margin-right: 0;
  }
  .voucher-images {
    gap: 6px;
  }
}
</style>

