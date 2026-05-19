<template>
  <div>
    <el-card>
      <div class="toolbar">
        <el-date-picker v-model="timeRange" type="datetimerange" range-separator="至"
          start-placeholder="开始时间" end-placeholder="结束时间" format="YYYY-MM-DD HH:mm:ss"
          value-format="YYYY-MM-DD HH:mm:ss" @change="load" style="width:360px" />
      </div>
      <div ref="chart" style="height:360px;margin-bottom:20px"></div>
      <el-table :data="list" v-loading="loading" stripe>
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
          <template #default="{ row }">{{ row.power === 1 ? '开' : row.power === 0 ? '关' : '--' }}</template>
        </el-table-column>
        <el-table-column prop="recordTime" label="记录时间" />
      </el-table>
      <el-pagination v-model:current-page="pageNum" :total="total" :page-size="20" layout="total,prev,next" @current-change="load" style="margin-top:16px;text-align:right" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { useRoute } from 'vue-router'
import * as echarts from 'echarts'
import { getHistory } from '../../api/status'

const route = useRoute()
const deviceId = ref(route.params.id)
const timeRange = ref(null)
const list = ref([])
const loading = ref(false)
const pageNum = ref(1)
const total = ref(0)
const chart = ref(null)

onMounted(() => load())

async function load() {
  loading.value = true
  try {
    const params = { pageNum: pageNum.value, pageSize: 20 }
    if (timeRange.value) {
      params.startTime = timeRange.value[0]
      params.endTime = timeRange.value[1]
    }
    const res = await getHistory(deviceId.value, params)
    list.value = res.data.records
    total.value = res.data.total
    await nextTick()
    renderChart()
  } finally { loading.value = false }
}

function renderChart() {
  if (!chart.value || list.value.length === 0) return
  const data = [...list.value].reverse()
  const myChart = echarts.init(chart.value)
  const timeData = data.map(d => d.recordTime?.substring(11, 16))
  const series = []
  if (data[0]?.temperature != null) series.push({ name: '温度(℃)', type: 'line', data: data.map(d => d.temperature), smooth: true })
  if (data[0]?.humidity != null) series.push({ name: '湿度(%)', type: 'line', data: data.map(d => d.humidity), smooth: true })
  if (data[0]?.brightness != null) series.push({ name: '亮度(lux)', type: 'line', data: data.map(d => d.brightness), smooth: true })
  myChart.setOption({
    title: { text: '历史数据趋势', left: 'center' },
    tooltip: { trigger: 'axis' },
    legend: { data: series.map(s => s.name), bottom: 0 },
    grid: { top: 40, bottom: 40, left: 50, right: 20 },
    xAxis: { type: 'category', data: timeData },
    yAxis: { type: 'value' },
    series
  })
}
</script>

<style scoped>
.toolbar { margin-bottom: 16px; }
</style>
