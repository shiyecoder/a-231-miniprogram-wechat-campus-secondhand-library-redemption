<template>
  <div class="page-container">
    <div class="search-bar">
      <el-button type="primary" @click="openAdd">新增分类</el-button>
    </div>

    <el-table :data="tableData" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" />
      <el-table-column prop="categoryName" label="分类名称" />
      <el-table-column prop="sortOrder" label="排序" />
      <el-table-column label="创建时间">
        <template #default="{ row }">{{ $formatTime(row.createTime) }}</template>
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑分类' : '新增分类'" width="420px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="分类名" prop="categoryName">
          <el-input v-model="form.categoryName" />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="0" />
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
import { getCategoryList, addCategory, updateCategory, deleteCategory } from '../../api/category'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = ref({ pageNum: 1, pageSize: 10 })
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const form = ref({ categoryName: '', sortOrder: 0 })
const rules = { categoryName: [{ required: true, message: '请输入分类名称', trigger: 'blur' }] }

const loadData = async () => {
  loading.value = true
  try {
    const res = await getCategoryList(query.value)
    if (res.code === 200) {
      const d = res.data
      if (Array.isArray(d)) { tableData.value = d; total.value = d.length }
      else { tableData.value = d.list || []; total.value = d.total || 0 }
    }
  } finally { loading.value = false }
}
const openAdd = () => { isEdit.value = false; form.value = { categoryName: '', sortOrder: 0 }; dialogVisible.value = true }
const openEdit = (row) => { isEdit.value = true; form.value = { ...row }; dialogVisible.value = true }
const submitForm = async () => {
  await formRef.value.validate()
  const res = isEdit.value ? await updateCategory(form.value) : await addCategory(form.value)
  if (res.code === 200) { ElMessage.success('操作成功'); dialogVisible.value = false; loadData() }
  else ElMessage.error(res.msg)
}
const handleDelete = async (row) => {
  const res = await deleteCategory(row.id)
  if (res.code === 200) { ElMessage.success('删除成功'); loadData() } else ElMessage.error(res.msg)
}

onMounted(() => loadData())
</script>

<style scoped>
.page-container { background: #fff; padding: 20px; border-radius: 8px; }
.search-bar { display: flex; gap: 10px; margin-bottom: 16px; }
.pagination-wrap { display: flex; justify-content: center; margin-top: 16px; }
</style>
