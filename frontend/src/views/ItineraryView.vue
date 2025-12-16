<template>
  <div class="share-page" v-loading="loading">
    <el-card v-if="data" class="share-card">
      <div class="share-header">
        <div>
          <h2>行程详情</h2>
        </div>
      </div>

      <div class="custom-info-table">
        <div class="info-row">
          <div class="info-label">客户姓名</div>
          <div class="info-content">{{ data.customerName }}</div>
        </div>
        <div class="info-row">
          <div class="info-label">联系电话</div>
          <div class="info-content">{{ data.contactPhone || '无' }}</div>
        </div>
        <div class="info-row">
          <div class="info-label">出行人数</div>
          <div class="info-content">{{ data.travelPersonCount }} 人</div>
        </div>
        <div class="info-row">
          <div class="info-label">出行日期</div>
          <div class="info-content">{{ data.travelDate }}</div>
        </div>
        <div class="info-row full-width">
          <div class="info-label">重要提示</div>
          <div class="info-content">{{ data.importantNotes || '-' }}</div>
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
              <div class="info-label">出行日期</div>
              <div class="info-content">{{ detail.travelDate }}</div>
            </div>
            <div class="info-row">
              <div class="info-label">行程详情</div>
              <div class="info-content">{{ detail.itineraryInfo || '无' }}</div>
            </div>
            <div class="info-row">
              <div class="info-label">住宿区域</div>
              <div class="info-content">{{ detail.accommodationArea || '无' }}</div>
            </div>
            <div class="info-row">
              <div class="info-label">备注</div>
              <div class="info-content">{{ detail.remarks || '无' }}</div>
            </div>
            <div class="info-row" v-if="detail.vouchers && detail.vouchers.length > 0">
              <div class="info-label">相关凭证</div>
              <div class="info-content">
                <div class="voucher-images">
                  <el-image
                    v-for="(url, j) in detail.vouchers"
                    :key="j"
                    :src="getFullImageUrl(detail.vouchers[j])"
                    :preview-src-list="[getFullImageUrl(detail.vouchers[j])]"
                    fit="cover"
                    style="width: 120px; height: 120px; margin-right: 10px; margin-bottom: 10px;"
                  />
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </div>
      <div v-else class="empty">暂无行程明细</div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { itineraryApi } from '../api/itinerary'
import { ElMessage } from 'element-plus'

const route = useRoute()
const loading = ref(false)
const data = ref(null)

const getFullImageUrl = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  if (url.startsWith('/api')) return url
  return `/api/v1/itineraries/vouchers?voucher=${url}`
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await itineraryApi.getItineraryByCode(route.params.code)
    data.value = res
  } catch (e) {
    ElMessage.error('加载失败: ' + e.message)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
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

.sub {
  color: #909399;
  margin: 0;
}

.details {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.detail-card {
  width: 100%;
}

.voucher-images {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.empty {
  color: #909399;
  padding: 10px 0;
}

/* 自定义信息表格样式 */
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

/* 特别针对重要提示内容的换行设置 */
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
  .voucher-images el-image {
    width: 100px;
    height: 100px;
  }
}
</style>