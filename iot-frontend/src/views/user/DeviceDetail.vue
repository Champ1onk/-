<template>
  <div>
    <el-card class="control-card">
      <template #header>
        <div class="card-title">
          <el-button icon="ArrowLeft" circle size="small" @click="$router.push('/user/devices')" />
          <span class="device-title">{{ device.deviceName }}</span>
          <el-tag :type="status?.onlineStatus === 'online' ? 'success' : 'danger'">
            {{ status?.onlineStatus === 'online' ? '在线' : '离线' }}
          </el-tag>
        </div>
      </template>

      <el-row :gutter="24">
        <el-col :span="12">
          <div class="status-panel">
            <div class="panel-title">实时状态</div>
            <div class="status-grid">
              <div class="status-item" v-if="status?.temperature != null">
                <span class="label">温度</span>
                <span class="value" :style="{ color: status.temperature > 30 ? '#f56c6c' : '#67c23a' }">{{ status.temperature }}℃</span>
              </div>
              <div class="status-item" v-if="status?.humidity != null">
                <span class="label">湿度</span>
                <span class="value">{{ status.humidity }}%</span>
              </div>
              <div class="status-item" v-if="status?.brightness != null">
                <span class="label">亮度</span>
                <span class="value">{{ status.brightness }}lux</span>
              </div>
              <div class="status-item" v-if="status?.power != null">
                <span class="label">电源</span>
                <span class="value">{{ status.power === 1 ? '开' : '关' }}</span>
              </div>
            </div>
            <div class="refresh-time">刷新时间: {{ status?.recordTime }}</div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="control-panel">
            <div class="panel-title">远程控制</div>
            <div class="control-group" v-if="device.deviceType === '控制器' || device.deviceType === '传感器'">
              <el-button :type="status?.power === 1 ? 'success' : 'info'" @click="sendPower(status?.power === 1 ? 'power_off' : 'power_on')">
                {{ status?.power === 1 ? '关闭电源' : '开启电源' }}
              </el-button>
            </div>
            <div class="control-group" v-if="device.deviceType === '控制器' || device.deviceType === '传感器'">
              <span class="control-label">温度调节:</span>
              <el-slider v-model="settings.temperature" :min="16" :max="35" :step="0.5" show-input style="width:200px" />
              <el-button type="primary" size="small" @click="sendAdjust('temperature', settings.temperature)">设置</el-button>
            </div>
            <div class="control-group" v-if="device.deviceType === '控制器'">
              <span class="control-label">亮度调节:</span>
              <el-slider v-model="settings.brightness" :min="0" :max="1000" :step="10" show-input style="width:200px" />
              <el-button type="primary" size="small" @click="sendAdjust('brightness', settings.brightness)">设置</el-button>
            </div>
            <div class="control-group" v-if="device.deviceType === '控制器' && status?.humidity != null">
              <span class="control-label">湿度调节:</span>
              <el-slider v-model="settings.humidity" :min="20" :max="90" :step="1" show-input style="width:200px" />
              <el-button type="primary" size="small" @click="sendAdjust('humidity', settings.humidity)">设置</el-button>
            </div>
            <div class="command-log">
              <div class="panel-title" style="margin-top:20px">最近指令</div>
              <el-table :data="commands" size="small">
                <el-table-column prop="commandType" label="类型" :formatter="cmdTypeFormat" />
                <el-table-column prop="commandValue" label="指令值" />
                <el-table-column prop="status" label="状态">
                  <template #default="{ row }">
                    <el-tag :type="row.status === 'success' ? 'success' : 'danger'" size="small">
                      {{ row.status === 'success' ? '成功' : '失败' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="sendTime" label="时间" />
              </el-table>
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <el-card style="margin-top:20px">
      <div ref="chart" style="height:320px"></div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { getDeviceDetail } from '../../api/device'
import { getLatestStatus, getHistory } from '../../api/status'
import { sendCommand, getCommandList } from '../../api/command'

const route = useRoute()
const device = ref({})
const status = ref({})
const commands = ref([])
const chart = ref(null)
let timer = null

const settings = reactive({ temperature: 24, brightness: 500, humidity: 50 })

onMounted(async () => {
  const id = route.params.id
  const d = await getDeviceDetail(id)
  device.value = d.data
  await refreshStatus()
  await loadCommands()
  await loadHistory()
  timer = setInterval(refreshStatus, 3000)
})

onUnmounted(() => { clearInterval(timer) })

async function refreshStatus() {
  try {
    const res = await getLatestStatus(route.params.id)
    if (res.data) {
      status.value = res.data
      if (res.data.temperature) settings.temperature = res.data.temperature
      if (res.data.brightness) settings.brightness = res.data.brightness
      if (res.data.humidity) settings.humidity = res.data.humidity
    }
  } catch (e) { /* skip */ }
}

async function loadCommands() {
  const res = await getCommandList({ pageSize: 10 })
  commands.value = res.data.records.filter(c => c.deviceId == route.params.id)
}

async function loadHistory() {
  const res = await getHistory(route.params.id, { pageSize: 24 })
  if (!chart.value) return
  const data = res.data.records.reverse()
  const myChart = echarts.init(chart.value)
  const timeData = data.map(d => d.recordTime?.substring(11, 16))
  const series = []
  if (data[0]?.temperature != null) {
    series.push({ name: '温度(℃)', type: 'line', data: data.map(d => d.temperature), smooth: true })
  }
  if (data[0]?.humidity != null) {
    series.push({ name: '湿度(%)', type: 'line', data: data.map(d => d.humidity), smooth: true })
  }
  if (data[0]?.brightness != null) {
    series.push({ name: '亮度(lux)', type: 'line', data: data.map(d => d.brightness), smooth: true })
  }
  myChart.setOption({
    title: { text: '设备历史数据', left: 'center' },
    tooltip: { trigger: 'axis' },
    legend: { data: series.map(s => s.name), bottom: 0 },
    grid: { top: 40, bottom: 40, left: 50, right: 20 },
    xAxis: { type: 'category', data: timeData },
    yAxis: { type: 'value' },
    series
  })
}

async function sendPower(type) {
  await sendCommand({ deviceId: device.value.id, commandType: type })
  ElMessage.success('指令已下发')
  refreshStatus()
  loadCommands()
}

async function sendAdjust(param, value) {
  if (param === 'temperature' && (value < 16 || value > 35)) { ElMessage.warning('温度范围16-35℃'); return }
  if (param === 'brightness' && (value < 0 || value > 1000)) { ElMessage.warning('亮度范围0-1000lux'); return }
  if (param === 'humidity' && (value < 20 || value > 90)) { ElMessage.warning('湿度范围20-90%'); return }
  await sendCommand({ deviceId: device.value.id, commandType: 'adjust', commandParam: param, commandValue: String(value) })
  ElMessage.success('参数已调节')
  loadCommands()
}

function cmdTypeFormat(row) {
  return { power_on: '开机', power_off: '关机', adjust: '调节' }[row.commandType] || row.commandType
}
</script>

<style scoped>
.control-card { }
.card-title { display: flex; align-items: center; gap: 12px; }
.device-title { font-size: 18px; font-weight: bold; }
.panel-title { font-size: 14px; font-weight: bold; color: #303133; margin-bottom: 12px; }
.status-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; }
.status-item { padding: 16px; background: #f5f7fa; border-radius: 8px; text-align: center; }
.status-item .label { font-size: 13px; color: #909399; display: block; }
.status-item .value { font-size: 24px; font-weight: bold; display: block; margin-top: 4px; }
.refresh-time { font-size: 12px; color: #c0c4cc; margin-top: 12px; }
.control-panel { }
.control-group { display: flex; align-items: center; gap: 12px; margin-bottom: 16px; }
.control-label { font-size: 13px; color: #606266; white-space: nowrap; min-width: 70px; }
</style>
