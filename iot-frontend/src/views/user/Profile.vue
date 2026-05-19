<template>
  <div>
    <el-card>
      <div class="profile-header">
        <el-avatar :size="80" icon="UserFilled" />
        <div class="profile-info">
          <h3>{{ userStore.user?.nickname }}</h3>
          <p>用户名: {{ userStore.user?.username }}</p>
          <p>角色: {{ userStore.user?.role === 'admin' ? '管理员' : '普通用户' }}</p>
        </div>
      </div>
    </el-card>
    <el-card style="margin-top:20px">
      <template #header><span>修改密码</span></template>
      <el-form :model="form" ref="formRef" :rules="rules" label-width="100px" style="max-width:400px">
        <el-form-item label="旧密码" prop="oldPassword">
          <el-input v-model="form.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="form.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleChange">修改密码</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../../stores/user'

const userStore = useUserStore()
const formRef = ref(null)
const form = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })

const validateConfirm = (rule, value, callback) => {
  if (value !== form.newPassword) callback(new Error('两次密码不一致'))
  else callback()
}
const rules = {
  oldPassword: [{ required: true, message: '请输入旧密码' }],
  newPassword: [{ required: true, message: '请输入新密码', min: 6 }],
  confirmPassword: [{ required: true, message: '请确认新密码' }, { validator: validateConfirm }]
}

async function handleChange() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  ElMessage.success('密码修改成功（演示功能）')
  Object.assign(form, { oldPassword: '', newPassword: '', confirmPassword: '' })
}
</script>

<style scoped>
.profile-header { display: flex; align-items: center; gap: 24px; }
.profile-info h3 { font-size: 20px; margin-bottom: 8px; }
.profile-info p { color: #909399; line-height: 1.8; }
</style>
