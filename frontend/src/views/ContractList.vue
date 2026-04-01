<template>
  <div class="contract-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>旅游合同列表</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增旅游合同
          </el-button>
        </div>
      </template>

      <div v-if="!isMobile" class="table-responsive">
        <el-table :data="contracts" style="width: 100%" v-loading="loading" border tooltip-effect="dark tips">
          <el-table-column type="index" label="序号" width="60" align="center" />
          <el-table-column prop="partyARepresentative" label="甲方代表" width="150" align="center" />
          <el-table-column prop="contactPhone" label="联系电话" width="140" align="center" />
          <el-table-column prop="travelPersonCount" label="出行人数" width="100" align="center">
            <template #default="scope">
              {{ scope.row.travelPersonCount || '-' }} 人
            </template>
          </el-table-column>
          <el-table-column prop="travelDate" label="出行日期" width="120" align="center" />
          <el-table-column prop="totalAmount" label="订单总额" width="120" align="center">
            <template #default="scope">
              {{ scope.row.totalAmount ? '¥' + scope.row.totalAmount : '-' }}
            </template>
          </el-table-column>
          <el-table-column label="行程明细" width="100" align="center">
            <template #default="scope">
              <el-tag type="info">{{ scope.row.details ? scope.row.details.length : 0 }} 条</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="280" fixed="right" align="center">
            <template #default="scope">
              <el-button size="small" type="info" @click="handleView(scope.row)">查看</el-button>
              <el-button size="small" type="warning" @click="handleEdit(scope.row)">编辑</el-button>
              <el-button size="small" type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
              <el-button size="small" @click="handleShare(scope.row)">分享</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-container">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50, 100]"
            :total="total"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
      </div>

      <div v-else class="mobile-cards">
        <el-card v-for="item in contracts" :key="item.id" shadow="hover" class="mobile-card">
          <div class="mobile-card__header">
            <div class="mobile-card__title">{{ item.partyARepresentative || '未填写' }}</div>
            <div class="mobile-card__subtitle">出行日期：{{ item.travelDate || '-' }}</div>
            <el-tag type="info">{{ item.details ? item.details.length : 0 }} 条明细</el-tag>
          </div>
          <div class="mobile-card__body">
            <div class="mobile-field"><span class="label">联系电话：</span><span class="value">{{ item.contactPhone || '无' }}</span></div>
            <div class="mobile-field"><span class="label">出行人数：</span><span class="value">{{ item.travelPersonCount || '-' }} 人</span></div>
            <div class="mobile-field"><span class="label">订单总额：</span><span class="value">{{ item.totalAmount ? '¥' + item.totalAmount : '-' }}</span></div>
          </div>
          <div class="mobile-card__actions">
            <el-button size="small" type="info" @click="handleView(item)">查看</el-button>
            <el-button size="small" type="warning" @click="handleEdit(item)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(item.id)">删除</el-button>
            <el-button size="small" @click="handleShare(item)">分享</el-button>
          </div>
        </el-card>
      </div>
    </el-card>

    <!-- 查看合同对话框 -->
    <el-dialog
      v-model="viewDialogVisible"
      title="合同详情"
      width="900px"
      :close-on-click-modal="false"
    >
      <div v-loading="viewLoading" class="view-contract-content">
        <div v-if="viewData" class="custom-info-table">
          <div class="info-row">
            <div class="info-label">甲方代表</div>
            <div class="info-content">{{ viewData.partyARepresentative || '-' }}</div>
          </div>
          <div class="info-row">
            <div class="info-label">预留手机号</div>
            <div class="info-content">{{ viewData.reservedPhone || '-' }}</div>
          </div>
          <div class="info-row">
            <div class="info-label">联系电话</div>
            <div class="info-content">{{ viewData.contactPhone || '-' }}</div>
          </div>
          <div class="info-row">
            <div class="info-label">电子邮箱</div>
            <div class="info-content">{{ viewData.email || '-' }}</div>
          </div>
          <div class="info-row">
            <div class="info-label">出行人数</div>
            <div class="info-content">{{ viewData.travelPersonCount ? viewData.travelPersonCount + ' 人' : '-' }}</div>
          </div>
          <div class="info-row">
            <div class="info-label">出行日期</div>
            <div class="info-content">{{ viewData.travelDate || '-' }}</div>
          </div>
          <div class="info-row">
            <div class="info-label">出行天数</div>
            <div class="info-content">{{ viewData.travelDays ? viewData.travelDays + ' 天' : '-' }}</div>
          </div>
          <div class="info-row">
            <div class="info-label">乙方</div>
            <div class="info-content">{{ viewData.partyB || '-' }}</div>
          </div>
          <div class="info-row">
            <div class="info-label">订单总额</div>
            <div class="info-content">{{ viewData.totalAmount ? '¥' + viewData.totalAmount : '-' }}</div>
          </div>
          <div class="info-row">
            <div class="info-label">金额大写</div>
            <div class="info-content">{{ viewData.amountInWords || '-' }}</div>
          </div>
          <div class="info-row">
            <div class="info-label">已收金额</div>
            <div class="info-content">{{ viewData.receivedAmount ? '¥' + viewData.receivedAmount : '-' }}</div>
          </div>
          <div class="info-row">
            <div class="info-label">未收金额</div>
            <div class="info-content">{{ viewData.unpaidAmount ? '¥' + viewData.unpaidAmount : '-' }}</div>
          </div>
          <div class="info-row full-width">
            <div class="info-label">费用包含</div>
            <div class="info-content">{{ viewData.costIncluded || '-' }}</div>
          </div>
          <div class="info-row full-width">
            <div class="info-label">费用不含</div>
            <div class="info-content">{{ viewData.costExcluded || '-' }}</div>
          </div>
          <div class="info-row full-width">
            <div class="info-label">出行须知</div>
            <div class="info-content">{{ viewData.travelNotes || '-' }}</div>
          </div>
          <div class="info-row full-width">
            <div class="info-label">退改政策</div>
            <div class="info-content">{{ viewData.cancellationPolicy || '-' }}</div>
          </div>
        </div>

        <el-divider content-position="left">行程明细</el-divider>

        <div v-if="viewData.details && viewData.details.length" class="details">
          <el-card
            v-for="(detail, idx) in viewData.details"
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

        <el-divider content-position="left">签署信息</el-divider>

        <div v-if="viewData.signature" class="signed-info">
          <div class="signed-status">
            <el-tag type="success">已签署</el-tag>
          </div>
          <div class="signed-preview">
            <div class="signed-label">电子签名：</div>
            <div class="signature-preview">
              <img :src="viewData.signature" alt="电子签名" style="max-width: 100%; height: auto;" />
            </div>
          </div>
          <div class="signed-preview">
            <div class="signed-label">护照首页：</div>
            <div class="passport-preview">
              <img :src="viewData.passportImage" alt="护照首页" style="max-width: 100%; height: auto;" />
            </div>
          </div>
        </div>
        <div v-else class="signed-status">
          <el-tag type="info">未签署</el-tag>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="viewDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="1000px"
      :close-on-click-modal="false"
    >
      <div style="max-height: 70vh; overflow-y: auto;">
      <el-scrollbar>
        <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="预留手机号">
              <el-input v-model="form.reservedPhone" placeholder="请输入预留手机号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="甲方代表">
              <el-input v-model="form.partyARepresentative" placeholder="请输入甲方代表" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="出行人数">
              <el-input-number
                v-model="form.travelPersonCount"
                :min="0"
                style="width: 100%"
                placeholder="请输入出行人数"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话">
              <el-input v-model="form.contactPhone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="电子邮箱">
              <el-input v-model="form.email" placeholder="请输入电子邮箱" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出行日期">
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

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="出行天数">
              <el-input-number
                v-model="form.travelDays"
                :min="0"
                style="width: 100%"
                placeholder="请输入出行天数"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="乙方">
              <el-input v-model="form.partyB" placeholder="请输入乙方" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="订单总额">
              <el-input-number
                v-model="form.totalAmount"
                :precision="2"
                :step="0.01"
                :min="0"
                style="width: 100%"
                placeholder="请输入订单总额"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="已收金额">
              <el-input-number
                v-model="form.receivedAmount"
                :precision="2"
                :step="0.01"
                :min="0"
                style="width: 100%"
                placeholder="请输入已收金额"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="未收金额">
              <el-input-number
                v-model="form.unpaidAmount"
                :precision="2"
                :step="0.01"
                :min="0"
                style="width: 100%"
                placeholder="请输入未收金额"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="金额大写">
          <el-input v-model="form.amountInWords" placeholder="请输入金额大写" />
        </el-form-item>
        
        <el-form-item label="费用包含">
          <el-input
            v-model="form.costIncluded"
            type="textarea"
            :rows="3"
            placeholder="请输入费用包含"
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="费用不含">
          <el-input
            v-model="form.costExcluded"
            type="textarea"
            :rows="3"
            placeholder="请输入费用不含"
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="出行须知">
          <el-input
            v-model="form.travelNotes"
            type="textarea"
            :rows="3"
            placeholder="请输入出行须知"
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="退改政策">
          <el-input
            v-model="form.cancellationPolicy"
            type="textarea"
            :rows="3"
            placeholder="请输入退改政策"
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="行程明细">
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
                    <el-form-item label="行程日期">
                      <el-date-picker
                        v-model="detail.travelDate"
                        type="date"
                        placeholder="选择行程日期"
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
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { contractApi } from '../api/contract'

const loading = ref(false)
const submitting = ref(false)
const contracts = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('新增旅游合同')
const formRef = ref(null)
const currentId = ref(null)
const isMobile = ref(false)

const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 查看相关
const viewDialogVisible = ref(false)
const viewLoading = ref(false)
const viewData = ref(null)

const form = ref({
  reservedPhone: '',
  partyARepresentative: '',
  travelPersonCount: null,
  contactPhone: '',
  email: '',
  travelDate: '',
  travelDays: null,
  partyB: '',
  totalAmount: null,
  amountInWords: '',
  receivedAmount: null,
  unpaidAmount: null,
  costIncluded: '',
  costExcluded: '',
  travelNotes: '',
  cancellationPolicy: '',
  details: []
})

const rules = {}

const loadContracts = async () => {
  loading.value = true
  try {
    const data = await contractApi.getTravelContractsByPage(currentPage.value, pageSize.value)
    contracts.value = data.records
    total.value = data.total
  } catch (error) {
    ElMessage.error('加载旅游合同列表失败: ' + error.message)
  } finally {
    loading.value = false
  }
}

const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
  loadContracts()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  loadContracts()
}

const handleAdd = () => {
  dialogTitle.value = '新增旅游合同'
  currentId.value = null
  form.value = {
    reservedPhone: '',
    partyARepresentative: '',
    travelPersonCount: null,
    contactPhone: '',
    email: '',
    travelDate: '',
    travelDays: null,
    partyB: '',
    totalAmount: null,
    amountInWords: '',
    receivedAmount: null,
    unpaidAmount: null,
    costIncluded: '',
    costExcluded: '',
    travelNotes: '',
    cancellationPolicy: '',
    details: []
  }
  dialogVisible.value = true
}

const handleView = async (row) => {
  viewLoading.value = true
  try {
    const data = await contractApi.getTravelContractById(row.id)
    viewData.value = data
    viewDialogVisible.value = true
  } catch (error) {
    ElMessage.error('加载数据失败: ' + error.message)
  } finally {
    viewLoading.value = false
  }
}

const handleEdit = async (row) => {
  dialogTitle.value = '编辑旅游合同'
  currentId.value = row.id
  try {
    const data = await contractApi.getTravelContractById(row.id)
    const details = data.details || []
    form.value = {
      reservedPhone: data.reservedPhone || '',
      partyARepresentative: data.partyARepresentative || '',
      travelPersonCount: data.travelPersonCount,
      contactPhone: data.contactPhone || '',
      email: data.email || '',
      travelDate: data.travelDate || '',
      travelDays: data.travelDays,
      partyB: data.partyB || '',
      totalAmount: data.totalAmount,
      amountInWords: data.amountInWords || '',
      receivedAmount: data.receivedAmount,
      unpaidAmount: data.unpaidAmount,
      costIncluded: data.costIncluded || '',
      costExcluded: data.costExcluded || '',
      travelNotes: data.travelNotes || '',
      cancellationPolicy: data.cancellationPolicy || '',
      details: details
    }
    dialogVisible.value = true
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
          await contractApi.updateTravelContract(currentId.value, form.value)
          ElMessage.success('更新成功')
        } else {
          await contractApi.createTravelContract(form.value)
          ElMessage.success('创建成功')
        }
        dialogVisible.value = false
        loadContracts()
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
    await ElMessageBox.confirm('确定要删除这份旅游合同吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await contractApi.deleteTravelContract(id)
    ElMessage.success('删除成功')
    
    if (contracts.value.length === 1 && currentPage.value > 1) {
      currentPage.value--
    }
    loadContracts()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败: ' + error.message)
    }
  }
}

const handleShare = async (row) => {
  const shareUrl = `${window.location.origin}/t/c/${row.code}`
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
    accommodationArea: ''
  })
}

const removeDetail = (index) => {
  form.value.details.splice(index, 1)
  if (formRef.value) {
    formRef.value.clearValidate()
  }
}

onMounted(() => {
  loadContracts()
  const check = () => { isMobile.value = window.innerWidth <= 768 }
  check()
  window.addEventListener('resize', check)
  onBeforeUnmount(() => {
    window.removeEventListener('resize', check)
  })
})
</script>

<style>
  .tips {
    max-width: 600px;
  }
</style>

<style scoped>
.contract-list {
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

.table-responsive {
  width: 100%;
  max-height: 75vh;
  overflow: auto;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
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

/* 查看合同样式 */
.view-contract-content {
  max-height: 70vh;
  overflow-y: auto;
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

.signed-info {
  margin-top: 20px;
}

.signed-status {
  margin-bottom: 16px;
}

.signed-label {
  font-weight: 500;
  color: #606266;
  margin-bottom: 8px;
  display: block;
}

.signed-preview {
  margin-bottom: 16px;
}

.passport-preview {
  margin-top: 8px;
}

@media (max-width: 992px) {
  .contract-list {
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
}
</style>
