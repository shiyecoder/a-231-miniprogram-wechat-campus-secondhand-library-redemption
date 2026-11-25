<template>
  <div class="page-container">
    <div class="search-bar">
      <el-input v-model="query.username" placeholder="用户名" clearable style="width:180px" @clear="loadData" />
      <el-select v-model="query.status" placeholder="审核状态" clearable @change="loadData">
        <el-option label="待审核" :value="0" />
        <el-option label="已通过" :value="1" />
        <el-option label="已拒绝" :value="2" />
      </el-select>
      <el-button type="primary" @click="loadData">查询</el-button>
      <el-button @click="resetQuery">重置</el-button>
    </div>

    <el-table :data="tableData" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" />
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="realName" label="真实姓名" />
      <el-table-column prop="studentId" label="学号" />
      <el-table-column prop="school" label="学校" />
      <el-table-column prop="college" label="学院" />
      <el-table-column label="学生证">
        <template #default="{ row }">
          <el-image v-if="row.cardImage" :src="'/uploads/' + row.cardImage" :preview-src-list="['/uploads/' + row.cardImage]" fit="cover" style="width:60px;height:40px;border-radius:4px" preview-teleported />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : row.status === 2 ? 'danger' : 'warning'">
            {{ row.status === 0 ? '待审核' : row.status === 1 ? '已通过' : '已拒绝' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="rejectReason" label="拒绝原因" show-overflow-tooltip />
      <el-table-column label="提交时间">
        <template #default="{ row }">{{ $formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" fixed="right">
        <template #default="{ row }">
          <template v-if="row.status === 0">
            <el-button link type="success" @click="handleReview(row, 1)">通过</el-button>
            <el-button link type="danger" @click="handleReview(row, 2)">拒绝</el-button>
          </template>
          <span v-else style="color:#999">已处理</span>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrap">
      <el-pagination background layout="total, sizes, prev, pager, next, jumper"
        :total="total" v-model:current-page="query.pageNum" v-model:page-size="query.pageSize"
        :page-sizes="[10, 20, 50]" @change="loadData" />
    </div>

    <!-- 拒绝原因对话框 -->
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
import { getCampusAuthList, reviewAuth } from '../../api/campusAuth'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = ref({ pageNum: 1, pageSize: 10, username: '', status: '' })

const loadData = async () => {
  loading.value = true
  try {
    const res = await getCampusAuthList(query.value)
    if (res.code === 200) { tableData.value = res.data.list; total.value = res.data.total }
  } finally { loading.value = false }
}
const resetQuery = () => { query.value = { pageNum: 1, pageSize: 10, username: '', status: '' }; loadData() }

const rejectVisible = ref(false)
const rejectReason = ref('')
const currentRow = ref(null)

const handleReview = async (row, status) => {
  if (status === 1) {
    const res = await reviewAuth({ id: row.id, status: 1 })
    if (res.code === 200) { ElMessage.success('审核通过'); loadData() }
    else ElMessage.error(res.msg)
  } else {
    currentRow.value = row
    rejectReason.value = ''
    rejectVisible.value = true
  }
}
const submitReject = async () => {
  if (!rejectReason.value) { ElMessage.warning('请输入拒绝原因'); return }
  const res = await reviewAuth({ id: currentRow.value.id, status: 2, rejectReason: rejectReason.value })
  if (res.code === 200) { ElMessage.success('已拒绝'); rejectVisible.value = false; loadData() }
  else ElMessage.error(res.msg)
}

onMounted(() => loadData())
</script>

<style scoped>
.page-container { background: #fff; padding: 20px; border-radius: 8px; }
.search-bar { display: flex; gap: 10px; margin-bottom: 16px; flex-wrap: wrap; }
.pagination-wrap { display: flex; justify-content: center; margin-top: 16px; }
</style>
