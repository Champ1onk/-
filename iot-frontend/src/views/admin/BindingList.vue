<template>
  <div>
    <el-card>
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="deviceName" label="设备名称" />
        <el-table-column prop="deviceCode" label="设备编号" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 'approved' ? 'success' : row.status === 'pending' ? 'warning' : 'danger'">
              {{ { pending: '待审核', approved: '已通过', rejected: '已拒绝' }[row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="applyTime" label="申请时间" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <template v-if="row.status === 'pending'">
              <el-button size="small" type="success" @click="approve(row.id)">通过</el-button>
              <el-button size="small" type="danger" @click="reject(row.id)">拒绝</el-button>
            </template>
            <span v-else style="color:#909399">--</span>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-model:current-page="pageNum" :total="total" :page-size="10" layout="total,prev,next" @current-change="load" style="margin-top:16px;text-align:right" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getBindingList, approveBinding, rejectBinding } from '../../api/binding'

const list = ref([])
const loading = ref(false)
const pageNum = ref(1)
const total = ref(0)

onMounted(() => load())

async function load() {
  loading.value = true
  try {
    const res = await getBindingList({ pageNum: pageNum.value, pageSize: 10 })
    list.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

async function approve(id) {
  await approveBinding(id)
  ElMessage.success('已通过')
  load()
}

async function reject(id) {
  await rejectBinding(id)
  ElMessage.success('已拒绝')
  load()
}
</script>
