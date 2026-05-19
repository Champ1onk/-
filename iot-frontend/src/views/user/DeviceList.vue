<template>
  <div>
    <el-row :gutter="20">
      <el-col :span="8" v-for="item in bindings" :key="item.id">
        <el-card class="device-card" shadow="hover" @click="goDetail(item.deviceId)">
          <div class="card-header">
            <span class="device-name">{{ item.deviceName }}</span>
            <el-tag :type="deviceStatus[item.deviceId]?.onlineStatus === 'online' ? 'success' : 'danger'" size="small">
              {{ deviceStatus[item.deviceId]?.onlineStatus === 'online' ? '在线' : '离线' }}
            </el-tag>
          </div>
          <div class="card-body">
            <div class="info-row">编号: {{ item.deviceCode }}</div>
            <div class="info-row" v-if="deviceStatus[item.deviceId]?.temperature">温度: {{ deviceStatus[item.deviceId]?.temperature }}℃</div>
            <div class="info-row" v-if="deviceStatus[item.deviceId]?.humidity">湿度: {{ deviceStatus[item.deviceId]?.humidity }}%</div>
            <div class="info-row" v-if="deviceStatus[item.deviceId]?.brightness">亮度: {{ deviceStatus[item.deviceId]?.brightness }}lux</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-empty v-if="bindings.length === 0" description="暂无绑定设备，请先申请绑定" />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { getBindingList } from '../../api/binding'
import { getLatestStatus } from '../../api/status'

const router = useRouter()
const bindings = ref([])
const deviceStatus = reactive({})
let timer = null

onMounted(async () => {
  const res = await getBindingList({ pageSize: 100 })
  bindings.value = res.data.records.filter(b => b.status === 'approved')
  await refreshStatus()
  timer = setInterval(refreshStatus, 3000)
})

onUnmounted(() => { clearInterval(timer) })

async function refreshStatus() {
  for (const b of bindings.value) {
    try {
      const res = await getLatestStatus(b.deviceId)
      if (res.data) {
        deviceStatus[b.deviceId] = res.data
      }
    } catch (e) { /* skip */ }
  }
}

function goDetail(id) {
  router.push(`/user/device/${id}`)
}
</script>

<style scoped>
.device-card { cursor: pointer; margin-bottom: 16px; }
.device-card:hover { border-color: #409eff; }
.card-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.device-name { font-size: 16px; font-weight: bold; }
.info-row { font-size: 13px; color: #606266; line-height: 1.8; }
</style>
