<template>
  <div class="page-container">
    <div class="search-bar">
      <el-input v-model="query.title" placeholder="书名" clearable style="width:180px" @clear="loadData" />
      <el-select v-model="query.categoryId" placeholder="分类" clearable @change="loadData">
        <el-option v-for="c in categories" :key="c.id" :label="c.categoryName" :value="c.id" />
      </el-select>
      <el-select v-model="query.status" placeholder="状态" clearable @change="loadData">
        <el-option label="上架中" :value="1" />
        <el-option label="已下架" :value="2" />
        <el-option label="已兑换" :value="3" />
      </el-select>
      <el-button type="primary" @click="loadData">查询</el-button>
      <el-button @click="resetQuery">重置</el-button>
    </div>

    <el-table :data="tableData" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" />
      <el-table-column label="封面">
        <template #default="{ row }">
          <el-image v-if="getFirstImage(row.images)" :src="'/uploads/' + getFirstImage(row.images)" :preview-src-list="['/uploads/' + getFirstImage(row.images)]" fit="cover" style="width:50px;height:66px;border-radius:4px" preview-teleported />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="title" label="书名" show-overflow-tooltip />
      <el-table-column prop="author" label="作者" />
      <el-table-column prop="categoryName" label="分类" />
      <el-table-column prop="publisherName" label="发布者" />
      <el-table-column prop="pointsValue" label="积分价格" />
      <el-table-column prop="conditionDesc" label="成色" />
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag v-if="row.status === 0" type="warning">待审核</el-tag>
          <el-tag v-else-if="row.status === 1" type="success">上架中</el-tag>
          <el-tag v-else-if="row.status === 2" type="info">已下架</el-tag>
          <el-tag v-else-if="row.status === 3">已兑换</el-tag>
          <el-tag v-else-if="row.status === -1" type="danger">审核未通过</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="发布时间">
        <template #default="{ row }">{{ $formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" fixed="right" width="200">
        <template #default="{ row }">
          <el-button v-if="row.status === 0" link type="success" @click="handleReview(row, 1)">通过</el-button>
          <el-button v-if="row.status === 0" link type="danger" @click="handleReview(row, -1)">拒绝</el-button>
          <el-button v-if="row.status === 1" link type="danger" @click="handleTakeDown(row)">下架</el-button>
          <el-button v-if="row.status === 2" link type="success" @click="handlePutOn(row)">上架</el-button>
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrap">
      <el-pagination background layout="total, sizes, prev, pager, next, jumper"
        :total="total" v-model:current-page="query.pageNum" v-model:page-size="query.pageSize"
        :page-sizes="[10, 20, 50]" @change="loadData" />
    </div>

    <!-- 编辑图书弹窗 -->
    <el-dialog v-model="editVisible" title="编辑图书" width="540px" destroy-on-close>
      <el-form ref="editFormRef" :model="editForm" label-width="80px">
        <el-form-item label="书名"><el-input v-model="editForm.title" /></el-form-item>
        <el-form-item label="作者"><el-input v-model="editForm.author" /></el-form-item>
        <el-form-item label="封面图片">
          <ImageUpload v-model="editForm.coverImg" type="book" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="editForm.categoryId">
            <el-option v-for="c in categories" :key="c.id" :label="c.categoryName" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="积分价格"><el-input-number v-model="editForm.pointsValue" :min="1" /></el-form-item>
        <el-form-item label="成色">
          <el-select v-model="editForm.conditionDesc">
            <el-option label="全新" value="全新" />
            <el-option label="九成新" value="九成新" />
            <el-option label="八成新" value="八成新" />
            <el-option label="七成新" value="七成新" />
            <el-option label="六成新以下" value="六成新以下" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="editForm.status">
            <el-option label="待审核" :value="0" />
            <el-option label="上架中" :value="1" />
            <el-option label="已下架" :value="2" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEdit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getBookList, takeDownBook, putOnShelf, reviewBook, updateBook } from '../../api/book'
import { getAllCategories } from '../../api/category'
import ImageUpload from '../../components/ImageUpload.vue'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const categories = ref([])
const query = ref({ pageNum: 1, pageSize: 10, title: '', categoryId: '', status: '' })

const loadData = async () => {
  loading.value = true
  try {
    const res = await getBookList(query.value)
    if (res.code === 200) { tableData.value = res.data.list; total.value = res.data.total }
  } finally { loading.value = false }
}
const resetQuery = () => { query.value = { pageNum: 1, pageSize: 10, title: '', categoryId: '', status: '' }; loadData() }
const handleTakeDown = async (row) => {
  const res = await takeDownBook(row.id)
  if (res.code === 200) { ElMessage.success('已下架'); loadData() } else ElMessage.error(res.msg)
}
const handlePutOn = async (row) => {
  const res = await putOnShelf(row.id)
  if (res.code === 200) { ElMessage.success('已上架'); loadData() } else ElMessage.error(res.msg)
}

const getFirstImage = (images) => {
  if (!images) return ''
  try {
    const arr = JSON.parse(images)
    if (Array.isArray(arr) && arr.length) {
      const img = arr[0]
      return img.startsWith('/uploads/') ? img.substring(9) : img
    }
    return ''
  } catch {
    return images.startsWith('/uploads/') ? images.substring(9) : images
  }
}

const handleReview = async (row, status) => {
  const res = await reviewBook({ id: row.id, status })
  if (res.code === 200) { ElMessage.success(status === 1 ? '审核通过' : '已拒绝'); loadData() } else ElMessage.error(res.msg)
}

const editVisible = ref(false)
const editFormRef = ref()
const editForm = ref({})
const openEdit = (row) => {
  const coverImg = getFirstImage(row.images)
  editForm.value = { ...row, coverImg }
  editVisible.value = true
}
const submitEdit = async () => {
  const data = { ...editForm.value }
  if (data.coverImg) data.images = data.coverImg
  delete data.coverImg
  const res = await updateBook(data)
  if (res.code === 200) { ElMessage.success('更新成功'); editVisible.value = false; loadData() } else ElMessage.error(res.msg)
}

onMounted(async () => {
  const res = await getAllCategories()
  if (res.code === 200) categories.value = res.data
  loadData()
})
</script>

<style scoped>
.page-container { background: #fff; padding: 20px; border-radius: 8px; }
.search-bar { display: flex; gap: 10px; margin-bottom: 16px; flex-wrap: wrap; }
.pagination-wrap { display: flex; justify-content: center; margin-top: 16px; }
</style>
