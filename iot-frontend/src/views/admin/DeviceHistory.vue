<template>
  <div>
    <el-card>
      <div class="toolbar">
        <el-select v-model="selectedDevice" placeholder="选择设备" style="width:250px" @change="load">
          <el-option v-for="d in devices" :key="d.id" :label="d.deviceName + ' (' + d.deviceCode + ')'" :value="d.id" />
        </el-select>
        <el-date-picker v-model="timeRange" type="datetimerange" range-separator="至"
          start-placeholder="开始时间" end-placeholder="结束时间" format="YYYY-MM-DD HH:mm:ss"
          value-format="YYYY-MM-DD HH:mm:ss" @change="load" style="margin-left:10px;width:360px" />
      </div>
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="deviceName" label="设备名称" />
        <el-table-column prop="temperature" label="温度(℃)">
          <template #default="{ row }">{{ row.temperature ?? '--' }}</template>
        </el-table-column>
        <el-table-column prop="humidity" label="湿度(%)">
          <template #default="{ row }">{{ row.humidity ?? '--' }}</template>
        </el-table-column>
        <el-table-column prop="brightness" label="亮度(lux)">
          <template #default="{ row }">{{ row.brightness ?? '--' }}</template>
        </el-table-column>
        <el-table-column prop="power" label="电源">
          <template #default="{ row }">{{ row.power === 1 ? '开' : '关' }}</template>
        </el-table-column>
        <el-table-column prop="onlineStatus" label="在线状态" />
        <el-table-column prop="recordTime" label="记录时间" />
      </el-table>
      <el-pagination v-model:current-page="pageNum" :total="total" :page-size="20" layout="total,prev,next" @current-change="load" style="margin-top:16px;text-align:right" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getDeviceList } from '../../api/device'
import { getHistory } from '../../api/status'

const devices = ref([])
const selectedDevice = ref(null)
const timeRange = ref(null)
const list = ref([])
const loading = ref(false)
const pageNum = ref(1)
const total = ref(0)

onMounted(async () => {
  const res = await getDeviceList({ pageSize: 100 })
  devices.value = res.data.records
})

async function load() {
  if (!selectedDevice.value) return
  loading.value = true
  try {
    const params = { pageNum: pageNum.value, pageSize: 20 }
    if (timeRange.value) {
      params.startTime = timeRange.value[0]
      params.endTime = timeRange.value[1]
    }
    const res = await getHistory(selectedDevice.value, params)
    list.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}
</script>

<style scoped>
.toolbar { margin-bottom: 16px; display: flex; align-items: center; }
</style>
