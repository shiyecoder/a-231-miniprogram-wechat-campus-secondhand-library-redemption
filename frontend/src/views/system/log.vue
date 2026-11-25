<template>
  <div class="page-container">
    <div class="search-bar">
      <el-input v-model="query.username" placeholder="操作人" clearable style="width:180px" @clear="loadData" />
      <el-input v-model="query.operation" placeholder="操作类型" clearable style="width:180px" @clear="loadData" />
      <el-button type="primary" @click="loadData">查询</el-button>
      <el-button @click="resetQuery">重置</el-button>
    </div>

    <el-table :data="tableData" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" />
      <el-table-column prop="username" label="操作人" />
      <el-table-column prop="operation" label="操作类型" />
      <el-table-column prop="method" label="方法" show-overflow-tooltip />
      <el-table-column prop="params" label="参数" show-overflow-tooltip />
      <el-table-column prop="ip" label="IP地址" />
      <el-table-column label="操作时间">
        <template #default="{ row }">{{ $formatTime(row.createTime) }}</template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrap">
      <el-pagination background layout="total, sizes, prev, pager, next, jumper"
        :total="total" v-model:current-page="query.pageNum" v-model:page-size="query.pageSize"
        :page-sizes="[10, 20, 50]" @change="loadData" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getSystemLogList } from '../../api/system'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = ref({ pageNum: 1, pageSize: 10, username: '', operation: '' })

const loadData = async () => {
  loading.value = true
  try {
    const res = await getSystemLogList(query.value)
    if (res.code === 200) { tableData.value = res.data.list; total.value = res.data.total }
  } finally { loading.value = false }
}
const resetQuery = () => { query.value = { pageNum: 1, pageSize: 10, username: '', operation: '' }; loadData() }

onMounted(() => loadData())
</script>

<style scoped>
.page-container { background: #fff; padding: 20px; border-radius: 8px; }
.search-bar { display: flex; gap: 10px; margin-bottom: 16px; flex-wrap: wrap; }
.pagination-wrap { display: flex; justify-content: center; margin-top: 16px; }
</style>
