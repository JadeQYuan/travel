<template>
  <div class="share-page" v-loading="loading">
    <el-card v-if="data" class="share-card">
      <div class="share-header">
        <div>
          <h2>行程详情</h2>
        </div>
      </div>

      <el-descriptions :column="1" border>
        <el-descriptions-item label="客户姓名">{{ data.customerName }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ data.contactPhone || '无' }}</el-descriptions-item>
        <el-descriptions-item label="出行人数">{{ data.travelPersonCount }} 人</el-descriptions-item>
        <el-descriptions-item label="出行日期">{{ data.travelDate }}</el-descriptions-item>
        <el-descriptions-item label="重要提示" :span="2">
          {{ data.importantNotes || '-' }}
        </el-descriptions-item>
      </el-descriptions>

      <el-divider content-position="left">行程明细</el-divider>

      <div v-if="data.details && data.details.length" class="details">
        <el-card
          v-for="(detail, idx) in data.details"
          :key="idx"
          class="detail-card"
          shadow="hover"
        >
          <span class="detail-title">行程 {{ idx + 1 }}</span>
          <el-descriptions :column="1" :label-width="80" border>
            <el-descriptions-item label="出行日期">{{ detail.travelDate }}</el-descriptions-item>
            <el-descriptions-item label="行程详情">{{ detail.itineraryInfo || '无' }}</el-descriptions-item>
            <el-descriptions-item label="住宿区域">{{ detail.accommodationArea || '无' }}</el-descriptions-item>
            <el-descriptions-item label="备注">{{ detail.remarks || '无' }}</el-descriptions-item>
            <el-descriptions-item label="相关凭证" v-if="detail.vouchers && detail.vouchers.length > 0">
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
            </el-descriptions-item>
          </el-descriptions>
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

