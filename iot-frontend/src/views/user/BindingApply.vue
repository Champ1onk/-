<template>
  <div>
    <el-card>
      <div class="toolbar">
        <el-button type="primary" @click="openApply">申请绑定设备</el-button>
      </div>
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="60" />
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
      </el-table>
      <el-pagination v-model:current-page="pageNum" :total="total" :page-size="10" layout="total,prev,next" @current-change="load" style="margin-top:16px;text-align:right" />
    </el-card>

    <el-dialog title="申请绑定设备" v-model="dialogVisible" width="450px">
      <el-form :model="form" ref="formRef" :rules="rules" label-width="80px">
        <el-form-item label="选择设备" prop="deviceId">
          <el-select v-model="form.deviceId" style="width:100%" placeholder="请选择要绑定的设备">
            <el-option v-for="d in devices" :key="d.id" :label="d.deviceName + ' (' + d.deviceCode + ')'" :value="d.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleApply">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getBindingList, applyBinding } from '../../api/binding'
import { getDeviceList } from '../../api/device'

const list = ref([])
const loading = ref(false)
const pageNum = ref(1)
const total = ref(0)
const dialogVisible = ref(false)
const saving = ref(false)
const devices = ref([])
const formRef = ref(null)
const form = reactive({ deviceId: null })
const rules = { deviceId: [{ required: true, message: '请选择设备' }] }

onMounted(async () => {
  await load()
  const res = await getDeviceList({ pageSize: 100 })
  devices.value = res.data.records
})

async function load() {
  loading.value = true
  try {
    const res = await getBindingList({ pageNum: pageNum.value, pageSize: 10 })
    list.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

function openApply() {
  form.deviceId = null
  dialogVisible.value = true
}

async function handleApply() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    await applyBinding({ deviceId: form.deviceId })
    ElMessage.success('申请已提交，等待管理员审核')
    dialogVisible.value = false
    load()
  } finally { saving.value = false }
}
</script>

<style scoped>
.toolbar { margin-bottom: 16px; }
</style>
