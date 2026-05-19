<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card"><div class="stat-value" style="color:#409eff">{{ data.totalDevices }}</div><div class="stat-label">设备总数</div></el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card"><div class="stat-value" style="color:#67c23a">{{ data.onlineCount }}</div><div class="stat-label">在线设备</div></el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card"><div class="stat-value" style="color:#909399">{{ data.offlineCount }}</div><div class="stat-label">离线设备</div></el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card"><div class="stat-value" style="color:#f56c6c">{{ data.abnormalCount }}</div><div class="stat-label">异常设备</div></el-card>
      </el-col>
    </el-row>
    <el-row :gutter="20" style="margin-top:20px">
      <el-col :span="12">
        <el-card><div ref="pieChart" style="height:360px"></div></el-card>
      </el-col>
      <el-col :span="12">
        <el-card><div ref="barChart" style="height:360px"></div></el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, watch, nextTick } from 'vue'
import * as echarts from 'echarts'
import { getDashboard } from '../../api/statistics'

const data = ref({ totalDevices: 0, onlineCount: 0, offlineCount: 0, abnormalCount: 0, typeDistribution: [] })
const pieChart = ref(null)
const barChart = ref(null)

async function loadData() {
  const res = await getDashboard()
  data.value = res.data
  await nextTick()
  renderCharts()
}

function renderCharts() {
  if (pieChart.value) {
    const pie = echarts.init(pieChart.value)
    pie.setOption({
      title: { text: '设备类型分布', left: 'center' },
      tooltip: { trigger: 'item' },
      series: [{
        type: 'pie', radius: ['40%', '70%'], center: ['50%', '55%'],
        data: data.value.typeDistribution || [],
        label: { formatter: '{b}\n{d}%' }
      }]
    })
  }
  if (barChart.value) {
    const bar = echarts.init(barChart.value)
    bar.setOption({
      title: { text: '设备状态统计', left: 'center' },
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: ['在线', '离线', '异常'] },
      yAxis: { type: 'value' },
      series: [{
        type: 'bar', barWidth: '50%',
        data: [
          { value: data.value.onlineCount, itemStyle: { color: '#67c23a' } },
          { value: data.value.offlineCount, itemStyle: { color: '#909399' } },
          { value: data.value.abnormalCount, itemStyle: { color: '#f56c6c' } }
        ]
      }]
    })
  }
}

onMounted(() => loadData())
</script>

<style scoped>
.stat-card { text-align: center; }
.stat-value { font-size: 36px; font-weight: bold; }
.stat-label { font-size: 14px; color: #909399; margin-top: 8px; }
</style>
