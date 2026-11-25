<template>
  <div class="page-container">
    <div class="search-bar">
      <el-button type="primary" @click="openAdd">新增推荐</el-button>
    </div>

    <el-table :data="tableData" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" />
      <el-table-column label="封面">
        <template #default="{ row }">
          <el-image v-if="getFirstImage(row.bookImages)" :src="'/uploads/' + getFirstImage(row.bookImages)" :preview-src-list="['/uploads/' + getFirstImage(row.bookImages)]" fit="cover" style="width:50px;height:66px;border-radius:4px" preview-teleported />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="bookTitle" label="书名" show-overflow-tooltip />
      <el-table-column prop="bookAuthor" label="作者" />
      <el-table-column prop="sortOrder" label="排序" />
      <el-table-column label="置顶">
        <template #default="{ row }">
          <el-tag :type="row.isTop === 1 ? 'success' : 'info'">{{ row.isTop === 1 ? '是' : '否' }}</el-tag>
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑推荐' : '新增推荐'" width="480px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="选择图书" prop="bookId">
          <el-select v-model="form.bookId" filterable placeholder="搜索并选择图书" style="width:100%">
            <el-option v-for="b in bookList" :key="b.id" :label="b.title + ' - ' + b.author" :value="b.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="置顶">
          <el-radio-group v-model="form.isTop">
            <el-radio :value="1">是</el-radio>
            <el-radio :value="0">否</el-radio>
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
import { getRecommendList, addRecommend, updateRecommend, deleteRecommend } from '../../api/recommend'
import { getBookList } from '../../api/book'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = ref({ pageNum: 1, pageSize: 10 })
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const form = ref({ bookId: '', sortOrder: 0, isTop: 0 })
const bookList = ref([])
const rules = {
  bookId: [{ required: true, message: '请选择图书', trigger: 'change' }]
}

const getFirstImage = (images) => {
  if (!images) return ''
  try { const arr = JSON.parse(images); return Array.isArray(arr) && arr.length ? arr[0] : images } catch { return images }
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getRecommendList(query.value)
    if (res.code === 200) {
      const d = res.data
      if (Array.isArray(d)) { tableData.value = d; total.value = d.length }
      else { tableData.value = d.list || []; total.value = d.total || 0 }
    }
  } finally { loading.value = false }
}
const loadBooks = async () => {
  const res = await getBookList({ pageNum: 1, pageSize: 200, status: 1 })
  if (res.code === 200) bookList.value = res.data.list || []
}
const openAdd = () => { isEdit.value = false; form.value = { bookId: '', sortOrder: 0, isTop: 0 }; dialogVisible.value = true }
const openEdit = (row) => { isEdit.value = true; form.value = { id: row.id, bookId: row.bookId, sortOrder: row.sortOrder, isTop: row.isTop }; dialogVisible.value = true }
const submitForm = async () => {
  await formRef.value.validate()
  const res = isEdit.value ? await updateRecommend(form.value) : await addRecommend(form.value)
  if (res.code === 200) { ElMessage.success('操作成功'); dialogVisible.value = false; loadData() } else ElMessage.error(res.msg)
}
const handleDelete = async (row) => {
  const res = await deleteRecommend(row.id)
  if (res.code === 200) { ElMessage.success('删除成功'); loadData() } else ElMessage.error(res.msg)
}

onMounted(() => { loadData(); loadBooks() })
</script>

<style scoped>
.page-container { background: #fff; padding: 20px; border-radius: 8px; }
.search-bar { display: flex; gap: 10px; margin-bottom: 16px; }
.pagination-wrap { display: flex; justify-content: center; margin-top: 16px; }
</style>
