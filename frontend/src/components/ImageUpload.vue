<template>
  <div class="image-upload">
    <el-upload
      :action="uploadUrl"
      :headers="headers"
      :data="{ type: props.type }"
      :show-file-list="false"
      :before-upload="beforeUpload"
      :on-success="onSuccess"
      :on-error="onError"
      accept="image/*"
    >
      <div v-if="imageUrl" class="preview">
        <img :src="imageUrl" class="preview-img" />
        <div class="preview-mask">
          <el-icon :size="20"><Plus /></el-icon>
          <span>更换</span>
        </div>
      </div>
      <div v-else class="upload-placeholder" :style="{ width: width + 'px', height: height + 'px' }">
        <el-icon :size="28"><Plus /></el-icon>
        <span>{{ tip || '上传图片' }}</span>
      </div>
    </el-upload>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { ElMessage } from 'element-plus'
import { getToken } from '../utils/auth'

const props = defineProps({
  modelValue: { type: String, default: '' },
  type: { type: String, default: 'common' },
  tip: { type: String, default: '' },
  width: { type: Number, default: 120 },
  height: { type: Number, default: 120 },
  maxSize: { type: Number, default: 5 }
})
const emit = defineEmits(['update:modelValue'])

const uploadUrl = '/api/file/upload'
const headers = computed(() => ({ Authorization: getToken() || '' }))

const imageUrl = computed(() => {
  if (!props.modelValue) return ''
  return props.modelValue.startsWith('http') ? props.modelValue : `/uploads/${props.modelValue}`
})

const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  if (!isImage) { ElMessage.error('只能上传图片文件'); return false }
  const isLt = file.size / 1024 / 1024 < props.maxSize
  if (!isLt) { ElMessage.error(`图片大小不能超过${props.maxSize}MB`); return false }
  return true
}

const onSuccess = (res) => {
  if (res.code === 200) {
    emit('update:modelValue', res.data)
  } else {
    ElMessage.error(res.msg || '上传失败')
  }
}

const onError = () => { ElMessage.error('上传失败') }
</script>

<style scoped>
.preview {
  position: relative;
  width: v-bind(width + 'px');
  height: v-bind(height + 'px');
  border-radius: 6px;
  overflow: hidden;
  border: 1px solid #dcdfe6;
}
.preview-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.preview-mask {
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 12px;
  gap: 4px;
  opacity: 0;
  transition: opacity 0.3s;
}
.preview:hover .preview-mask { opacity: 1; }
.upload-placeholder {
  border: 1px dashed #dcdfe6;
  border-radius: 6px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #8c939d;
  font-size: 12px;
  gap: 4px;
  cursor: pointer;
  transition: border-color 0.3s;
}
.upload-placeholder:hover { border-color: #1677ff; color: #1677ff; }
</style>
