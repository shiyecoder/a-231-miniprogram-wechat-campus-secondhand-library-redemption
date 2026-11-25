<template>
  <div class="profile-page">
    <el-card class="profile-card">
      <template #header><span>个人信息</span></template>
      <div class="avatar-section">
        <ImageUpload v-model="form.avatar" type="avatar" :width="100" :height="100" tip="更换头像" />
      </div>
      <el-form :model="form" label-width="80px" style="max-width:460px;margin:20px auto 0">
        <el-form-item label="用户名">
          <el-input :value="form.username" disabled />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="积分">
          <el-input :value="form.points" disabled />
        </el-form-item>
        <el-form-item label="角色">
          <el-input :value="form.roleName" disabled />
        </el-form-item>
        <el-form-item label="注册时间">
          <el-input :value="$formatTime(form.createTime)" disabled />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSave">保存信息</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../store/index'
import { updateUser, updateAvatar } from '../api/user'
import ImageUpload from '../components/ImageUpload.vue'

const userStore = useUserStore()
const form = ref({})

const loadProfile = () => {
  form.value = { ...userStore.user }
}

// 监听头像变化自动保存
watch(() => form.value.avatar, async (newVal, oldVal) => {
  if (newVal && oldVal !== undefined && newVal !== oldVal) {
    const res = await updateAvatar({ id: form.value.id, avatar: newVal })
    if (res.code === 200) {
      ElMessage.success('头像更新成功')
      userStore.updateAvatar(newVal)
    }
  }
})

const handleSave = async () => {
  const res = await updateUser({ id: form.value.id, nickname: form.value.nickname, phone: form.value.phone })
  if (res.code === 200) {
    ElMessage.success('保存成功')
    await userStore.loadUser()
    loadProfile()
  } else {
    ElMessage.error(res.msg)
  }
}

onMounted(() => {
  userStore.loadUser().then(() => loadProfile())
})
</script>

<style scoped>
.profile-page { max-width: 640px; margin: 0 auto; }
.profile-card { border-radius: 8px; }
.avatar-section { display: flex; justify-content: center; }
</style>
