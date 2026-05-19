<template>
  <div>
    <el-card>
      <div class="toolbar">
        <el-input v-model="search.name" placeholder="设备名称" style="width:200px" clearable @clear="load" />
        <el-select v-model="search.type" placeholder="设备类型" style="width:150px;margin-left:10px" clearable @change="load">
          <el-option label="传感器" value="传感器" />
          <el-option label="控制器" value="控制器" />
          <el-option label="网关" value="网关" />
          <el-option label="摄像头" value="摄像头" />
        </el-select>
        <el-button type="primary" style="margin-left:10px" @click="load">查询</el-button>
        <el-button type="success" @click="openAdd">添加设备</el-button>
      </div>
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="deviceName" label="设备名称" />
        <el-table-column prop="deviceCode" label="设备编号" />
        <el-table-column prop="deviceType" label="设备类型" />
        <el-table-column prop="groupName" label="所属分组" />
        <el-table-column prop="location" label="安装位置" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 'online' ? 'success' : row.status === 'offline' ? 'info' : 'danger'">
              {{ { online: '在线', offline: '离线', abnormal: '异常' }[row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="openEdit(row)">编辑</el-button>
            <el-popconfirm title="确认删除？" @confirm="handleDelete(row.id)">
              <template #reference><el-button size="small" type="danger">删除</el-button></template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-model:current-page="pageNum" :total="total" :page-size="10" layout="total,prev,next" @current-change="load" style="margin-top:16px;text-align:right" />
    </el-card>

    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="550px">
      <el-form :model="form" ref="formRef" :rules="rules" label-width="90px">
        <el-form-item label="设备名称" prop="deviceName">
          <el-input v-model="form.deviceName" />
        </el-form-item>
        <el-form-item label="设备编号" prop="deviceCode">
          <el-input v-model="form.deviceCode" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="设备类型" prop="deviceType">
          <el-select v-model="form.deviceType" style="width:100%">
            <el-option label="传感器" value="传感器" />
            <el-option label="控制器" value="控制器" />
            <el-option label="网关" value="网关" />
            <el-option label="摄像头" value="摄像头" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属分组" prop="groupId">
          <el-select v-model="form.groupId" style="width:100%">
            <el-option v-for="g in groups" :key="g.id" :label="g.groupName" :value="g.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="安装位置" prop="location">
          <el-input v-model="form.location" />
        </el-form-item>
        <el-form-item label="设备描述" prop="description">
          <el-input v-model="form.description" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getDeviceList, addDevice, updateDevice, deleteDevice } from '../../api/device'
import { getGroupList } from '../../api/group'

const list = ref([])
const loading = ref(false)
const pageNum = ref(1)
const total = ref(0)
const search = reactive({ name: '', type: '' })

const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const saving = ref(false)
const groups = ref([])
const formRef = ref(null)
const form = reactive({
  id: null, deviceName: '', deviceCode: '', deviceType: '传感器', groupId: null, location: '', description: ''
})
const rules = {
  deviceName: [{ required: true, message: '请输入设备名称' }],
  deviceCode: [{ required: true, message: '请输入设备编号' }],
  deviceType: [{ required: true, message: '请选择设备类型' }]
}

onMounted(async () => { await load(); await loadGroups() })

async function load() {
  loading.value = true
  try {
    const res = await getDeviceList({ pageNum: pageNum.value, pageSize: 10, deviceName: search.name, deviceType: search.type })
    list.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

async function loadGroups() {
  const res = await getGroupList()
  groups.value = res.data
}

function openAdd() {
  dialogTitle.value = '添加设备'
  isEdit.value = false
  Object.assign(form, { id: null, deviceName: '', deviceCode: '', deviceType: '传感器', groupId: groups.value[0]?.id, location: '', description: '' })
  dialogVisible.value = true
}

function openEdit(row) {
  dialogTitle.value = '编辑设备'
  isEdit.value = true
  Object.assign(form, { id: row.id, deviceName: row.deviceName, deviceCode: row.deviceCode, deviceType: row.deviceType, groupId: row.groupId, location: row.location, description: row.description })
  dialogVisible.value = true
}

async function handleSave() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    if (isEdit.value) {
      await updateDevice(form.id, form)
    } else {
      await addDevice(form)
    }
    ElMessage.success(isEdit.value ? '修改成功' : '添加成功')
    dialogVisible.value = false
    load()
  } finally { saving.value = false }
}

async function handleDelete(id) {
  await deleteDevice(id)
  ElMessage.success('删除成功')
  load()
}
</script>

<style scoped>
.toolbar { margin-bottom: 16px; display: flex; align-items: center; flex-wrap: wrap; gap: 8px; }
</style>
