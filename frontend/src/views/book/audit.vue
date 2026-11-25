<template>
  <div class="page-container">
    <div class="search-bar">
      <el-input v-model="query.title" placeholder="书名" clearable style="width:180px" @clear="loadData" />
      <el-button type="primary" @click="loadData">查询</el-button>
      <el-button @click="resetQuery">重置</el-button>
    </div>

    <el-table :data="tableData" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" />
      <el-table-column label="封面">
        <template #default="{ row }">
          <el-image v-if="row.coverImage" :src="'/uploads/' + row.coverImage" :preview-src-list="['/uploads/' + row.coverImage]" fit="cover" style="width:50px;height:66px;border-radius:4px" preview-teleported />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="title" label="书名" show-overflow-tooltip />
      <el-table-column prop="author" label="作者" />
      <el-table-column prop="publisherName" label="发布者" />
      <el-table-column prop="pointsPrice" label="积分价格" />
      <el-table-column label="提交时间">
        <template #default="{ row }">{{ $formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" fixed="right">
        <template #default="{ row }">
          <el-button link type="success" @click="handleReview(row, 1)">通过</el-button>
          <el-button link type="danger" @click="handleReview(row, -1)">拒绝</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrap">
      <el-pagination background layout="total, sizes, prev, pager, next, jumper"
        :total="total" v-model:current-page="query.pageNum" v-model:page-size="query.pageSize"
        :page-sizes="[10, 20, 50]" @change="loadData" />
    </div>

    <el-dialog v-model="rejectVisible" title="拒绝原因" width="400px" destroy-on-close>
      <el-input v-model="rejectReason" type="textarea" :rows="3" placeholder="请输入拒绝原因" />
      <template #footer>
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReject">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getBookList, reviewBook } from '../../api/book'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = ref({ pageNum: 1, pageSize: 10, title: '', status: 0 })

const loadData = async () => {
  loading.value = true
  try {
    const res = await getBookList(query.value)
    if (res.code === 200) { tableData.value = res.data.list; total.value = res.data.total }
  } finally { loading.value = false }
}
const resetQuery = () => { query.value = { pageNum: 1, pageSize: 10, title: '', status: 0 }; loadData() }

const rejectVisible = ref(false)
const rejectReason = ref('')
const currentRow = ref(null)

const handleReview = async (row, status) => {
  if (status === 1) {
    const res = await reviewBook({ id: row.id, status: 1 })
    if (res.code === 200) { ElMessage.success('审核通过'); loadData() } else ElMessage.error(res.msg)
  } else {
    currentRow.value = row; rejectReason.value = ''; rejectVisible.value = true
  }
}
const submitReject = async () => {
  if (!rejectReason.value) { ElMessage.warning('请输入拒绝原因'); return }
  const res = await reviewBook({ id: currentRow.value.id, status: -1, rejectReason: rejectReason.value })
  if (res.code === 200) { ElMessage.success('已拒绝'); rejectVisible.value = false; loadData() } else ElMessage.error(res.msg)
}

onMounted(() => loadData())
</script>

<style scoped>
.page-container { background: #fff; padding: 20px; border-radius: 8px; }
.search-bar { display: flex; gap: 10px; margin-bottom: 16px; flex-wrap: wrap; }
.pagination-wrap { display: flex; justify-content: center; margin-top: 16px; }
</style>
