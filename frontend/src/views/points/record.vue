<template>
  <div class="page-container">
    <div class="search-bar">
      <el-input v-model="query.username" placeholder="用户名" clearable style="width:180px" @clear="loadData" />
      <el-select v-model="query.type" placeholder="类型" clearable @change="loadData">
        <el-option label="捐赠获取" :value="0" />
        <el-option label="兑换消耗" :value="1" />
        <el-option label="活动获取" :value="2" />
        <el-option label="认证奖励" :value="3" />
        <el-option label="完善资料" :value="4" />
        <el-option label="新手任务" :value="5" />
        <el-option label="分享获取" :value="6" />
        <el-option label="退回" :value="7" />
        <el-option label="管理员调整" :value="8" />
      </el-select>
      <el-button type="primary" @click="loadData">查询</el-button>
      <el-button @click="resetQuery">重置</el-button>
    </div>

    <el-table :data="tableData" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" />
      <el-table-column prop="username" label="用户名" />
      <el-table-column label="类型">
        <template #default="{ row }">
          <el-tag :type="[0,2,3,4,5,6].includes(row.type) ? 'success' : 'danger'">{{ typeText(row.type) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="points" label="积分" />
      <el-table-column prop="description" label="描述" show-overflow-tooltip />
      <el-table-column label="时间">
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
import { getPointsRecordList } from '../../api/points'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = ref({ pageNum: 1, pageSize: 10, username: '', type: '' })

const typeText = (t) => ({ 0: '捐赠获取', 1: '兑换消耗', 2: '活动获取', 3: '认证奖励', 4: '完善资料', 5: '新手任务', 6: '分享获取', 7: '退回', 8: '管理员调整' }[t] || '未知')

const loadData = async () => {
  loading.value = true
  try {
    const res = await getPointsRecordList(query.value)
    if (res.code === 200) { tableData.value = res.data.list; total.value = res.data.total }
  } finally { loading.value = false }
}
const resetQuery = () => { query.value = { pageNum: 1, pageSize: 10, username: '', type: '' }; loadData() }

onMounted(() => loadData())
</script>

<style scoped>
.page-container { background: #fff; padding: 20px; border-radius: 8px; }
.search-bar { display: flex; gap: 10px; margin-bottom: 16px; flex-wrap: wrap; }
.pagination-wrap { display: flex; justify-content: center; margin-top: 16px; }
</style>
