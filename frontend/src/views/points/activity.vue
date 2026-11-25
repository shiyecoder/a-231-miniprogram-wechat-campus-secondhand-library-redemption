<template>
  <div class="page-container">
    <div class="search-bar">
      <el-button type="primary" @click="openAdd">新增活动</el-button>
    </div>

    <el-table :data="tableData" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" />
      <el-table-column prop="title" label="活动名称" show-overflow-tooltip />
      <el-table-column prop="multiplier" label="积分倍率" />
      <el-table-column prop="description" label="描述" show-overflow-tooltip />
      <el-table-column label="开始时间">
        <template #default="{ row }">{{ $formatTime(row.startTime) }}</template>
      </el-table-column>
      <el-table-column label="结束时间">
        <template #default="{ row }">{{ $formatTime(row.endTime) }}</template>
      </el-table-column>
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '进行中' : '已结束' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-popconfirm title="确定删除？" @confirm="handleDelete(row)">
            <template #reference><el-button link type="danger">删除</el-button></template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrap">
      <el-pagination background layout="total, sizes, prev, pager, next, jumper"
        :total="total" v-model:current-page="query.pageNum" v-model:page-size="query.pageSize"
        :page-sizes="[10, 20, 50]" @change="loadData" />
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑活动' : '新增活动'" width="540px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="活动名称" prop="title">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="积分倍率" prop="multiplier">
          <el-input-number v-model="form.multiplier" :min="0.1" :step="0.1" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="时间范围" prop="timeRange">
          <el-date-picker v-model="form.timeRange" type="datetimerange" start-placeholder="开始时间" end-placeholder="结束时间" value-format="YYYY-MM-DD HH:mm:ss" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">进行中</el-radio>
            <el-radio :value="0">已结束</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getActivityList, addActivity, updateActivity, deleteActivity } from '../../api/activity'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = ref({ pageNum: 1, pageSize: 10 })
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const form = ref({ title: '', multiplier: 1.0, description: '', timeRange: [], status: 1 })
const rules = {
  title: [{ required: true, message: '请输入活动名称', trigger: 'blur' }],
  multiplier: [{ required: true, message: '请设置积分倍率', trigger: 'change' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getActivityList(query.value)
    if (res.code === 200) {
      const d = res.data
      if (Array.isArray(d)) { tableData.value = d; total.value = d.length }
      else { tableData.value = d.list || []; total.value = d.total || 0 }
    }
  } finally { loading.value = false }
}
const openAdd = () => { isEdit.value = false; form.value = { title: '', multiplier: 1.0, description: '', timeRange: [], status: 1 }; dialogVisible.value = true }
const openEdit = (row) => {
  isEdit.value = true
  form.value = { ...row, timeRange: row.startTime && row.endTime ? [row.startTime, row.endTime] : [] }
  dialogVisible.value = true
}
const submitForm = async () => {
  await formRef.value.validate()
  const data = { ...form.value }
  if (data.timeRange && data.timeRange.length === 2) {
    data.startTime = data.timeRange[0]; data.endTime = data.timeRange[1]
  }
  delete data.timeRange
  const res = isEdit.value ? await updateActivity(data) : await addActivity(data)
  if (res.code === 200) { ElMessage.success('操作成功'); dialogVisible.value = false; loadData() } else ElMessage.error(res.msg)
}
const handleDelete = async (row) => {
  const res = await deleteActivity(row.id)
  if (res.code === 200) { ElMessage.success('删除成功'); loadData() } else ElMessage.error(res.msg)
}

onMounted(() => loadData())
</script>

<style scoped>
.page-container { background: #fff; padding: 20px; border-radius: 8px; }
.search-bar { display: flex; gap: 10px; margin-bottom: 16px; }
.pagination-wrap { display: flex; justify-content: center; margin-top: 16px; }
</style>
