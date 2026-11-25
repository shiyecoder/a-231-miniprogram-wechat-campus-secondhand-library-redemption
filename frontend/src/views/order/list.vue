<template>
  <div class="page-container">
    <div class="search-bar">
      <el-input v-model="query.orderNo" placeholder="订单号" clearable style="width:200px" @clear="loadData" />
      <el-select v-model="query.status" placeholder="订单状态" clearable @change="loadData">
        <el-option label="申请中" :value="0" />
        <el-option label="待自提" :value="1" />
        <el-option label="已完成" :value="2" />
        <el-option label="已取消" :value="3" />
        <el-option label="已拒绝" :value="4" />
      </el-select>
      <el-button type="primary" @click="loadData">查询</el-button>
      <el-button @click="resetQuery">重置</el-button>
    </div>

    <el-table :data="tableData" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" />
      <el-table-column prop="orderNo" label="订单号" show-overflow-tooltip />
      <el-table-column prop="bookTitle" label="图书" show-overflow-tooltip />
      <el-table-column prop="requesterName" label="兑换人" />
      <el-table-column prop="publisherName" label="发布者" />
      <el-table-column prop="pointsCost" label="积分" />
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
          <el-tag v-if="isAbnormal(row)" type="danger" size="small" style="margin-left:4px">超时</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间">
        <template #default="{ row }">{{ $formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="showDetail(row)">详情</el-button>
          <template v-if="row.status === 0">
            <el-button link type="success" @click="handleApprove(row)">通过</el-button>
            <el-button link type="danger" @click="openReject(row)">拒绝</el-button>
          </template>
          <el-button v-if="row.status === 1" link type="primary" @click="handleComplete(row)">完成</el-button>
          <el-button v-if="row.status === 0 || row.status === 1" link type="warning" @click="handleCancel(row)">取消</el-button>
          <el-button v-if="isAbnormal(row)" link type="danger" @click="openForceCancel(row)">强制取消</el-button>
          <el-button v-if="isAbnormal(row) && row.status === 1" link type="success" @click="handleForceComplete(row)">强制完成</el-button>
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

    <!-- 订单详情弹窗 -->
    <!-- 订单详情弹窗 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="600px" destroy-on-close>
      <template v-if="detailData">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单号">{{ detailData.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="状态"><el-tag :type="statusType(detailData.status)">{{ statusText(detailData.status) }}</el-tag></el-descriptions-item>
          <el-descriptions-item label="图书">{{ detailData.bookTitle }}</el-descriptions-item>
          <el-descriptions-item label="积分">{{ detailData.pointsCost }}</el-descriptions-item>
          <el-descriptions-item label="兑换人">{{ detailData.requesterName }}</el-descriptions-item>
          <el-descriptions-item label="发布者">{{ detailData.publisherName }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ $formatTime(detailData.createTime) }}</el-descriptions-item>
          <el-descriptions-item label="完成时间" v-if="detailData.completeTime">{{ $formatTime(detailData.completeTime) }}</el-descriptions-item>
          <el-descriptions-item label="拒绝原因" v-if="detailData.rejectReason" :span="2">{{ detailData.rejectReason }}</el-descriptions-item>
          <el-descriptions-item label="取消原因" v-if="detailData.cancelReason" :span="2">{{ detailData.cancelReason }}</el-descriptions-item>
        </el-descriptions>
        <div style="margin-top:16px" v-if="detailLogs.length">
          <h4>操作日志</h4>
          <el-timeline>
            <el-timeline-item v-for="log in detailLogs" :key="log.id" :timestamp="$formatTime(log.createTime)">
              <strong>{{ log.operation }}</strong> - {{ log.operatorName }}
              <div style="color:#666;font-size:13px">{{ log.detail }}</div>
            </el-timeline-item>
          </el-timeline>
        </div>
      </template>
    </el-dialog>

    <!-- 强制取消弹窗 -->
    <el-dialog v-model="forceCancelVisible" title="强制取消订单" width="400px" destroy-on-close>
      <el-alert type="warning" :closable="false" show-icon style="margin-bottom:12px">
        此操作将强制取消异常订单并退还积分
      </el-alert>
      <el-input v-model="forceCancelReason" type="textarea" :rows="3" placeholder="请输入强制取消原因" />
      <template #footer>
        <el-button @click="forceCancelVisible = false">取消</el-button>
        <el-button type="danger" @click="submitForceCancel">确定强制取消</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrderList, approveOrder, rejectOrder, completeOrder, cancelOrder, getOrderDetail, getOrderLogs, forceCancelOrder, forceCompleteOrder } from '../../api/order'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = ref({ pageNum: 1, pageSize: 10, orderNo: '', status: '' })

const statusText = (s) => ({ 0: '申请中', 1: '待自提', 2: '已完成', 3: '已取消', 4: '已拒绝' }[s] || '未知')
const statusType = (s) => ({ 0: 'warning', 1: 'primary', 2: 'success', 3: 'info', 4: 'danger' }[s] || '')

const loadData = async () => {
  loading.value = true
  try {
    const res = await getOrderList(query.value)
    if (res.code === 200) { tableData.value = res.data.list; total.value = res.data.total }
  } finally { loading.value = false }
}
const resetQuery = () => { query.value = { pageNum: 1, pageSize: 10, orderNo: '', status: '' }; loadData() }

const handleApprove = async (row) => {
  const res = await approveOrder(row.id)
  if (res.code === 200) { ElMessage.success('已通过'); loadData() } else ElMessage.error(res.msg)
}
const handleComplete = async (row) => {
  await ElMessageBox.confirm('确定完成此订单？')
  const res = await completeOrder(row.id)
  if (res.code === 200) { ElMessage.success('已完成'); loadData() } else ElMessage.error(res.msg)
}
const handleCancel = async (row) => {
  await ElMessageBox.confirm('确定取消此订单？积分将退还。')
  const res = await cancelOrder(row.id, '管理员取消')
  if (res.code === 200) { ElMessage.success('已取消'); loadData() } else ElMessage.error(res.msg)
}

const isAbnormal = (row) => {
  if (!row.createTime) return false
  const now = Date.now()
  const created = new Date(row.createTime).getTime()
  const updated = row.updateTime ? new Date(row.updateTime).getTime() : created
  if (row.status === 0 && now - created > 7 * 86400000) return true
  if (row.status === 1 && now - updated > 14 * 86400000) return true
  return false
}

const forceCancelReason = ref('')
const forceCancelVisible = ref(false)
const forceCancelRow = ref(null)
const openForceCancel = (row) => { forceCancelRow.value = row; forceCancelReason.value = ''; forceCancelVisible.value = true }
const submitForceCancel = async () => {
  if (!forceCancelReason.value) { ElMessage.warning('请输入原因'); return }
  const res = await forceCancelOrder(forceCancelRow.value.id, forceCancelReason.value)
  if (res.code === 200) { ElMessage.success('已强制取消'); forceCancelVisible.value = false; loadData() } else ElMessage.error(res.msg)
}
const handleForceComplete = async (row) => {
  await ElMessageBox.confirm('确定强制完成此订单？将直接标记为已完成。')
  const res = await forceCompleteOrder(row.id)
  if (res.code === 200) { ElMessage.success('已强制完成'); loadData() } else ElMessage.error(res.msg)
}

const detailVisible = ref(false)
const detailData = ref(null)
const detailLogs = ref([])
const showDetail = async (row) => {
  const res = await getOrderDetail(row.id)
  if (res.code === 200) { detailData.value = res.data }
  const logRes = await getOrderLogs(row.id)
  if (logRes.code === 200) { detailLogs.value = logRes.data || [] }
  detailVisible.value = true
}

const rejectVisible = ref(false)
const rejectReason = ref('')
const currentRow = ref(null)
const openReject = (row) => { currentRow.value = row; rejectReason.value = ''; rejectVisible.value = true }
const submitReject = async () => {
  if (!rejectReason.value) { ElMessage.warning('请输入拒绝原因'); return }
  const res = await rejectOrder(currentRow.value.id, rejectReason.value)
  if (res.code === 200) { ElMessage.success('已拒绝'); rejectVisible.value = false; loadData() } else ElMessage.error(res.msg)
}

onMounted(() => loadData())
</script>

<style scoped>
.page-container { background: #fff; padding: 20px; border-radius: 8px; }
.search-bar { display: flex; gap: 10px; margin-bottom: 16px; flex-wrap: wrap; }
.pagination-wrap { display: flex; justify-content: center; margin-top: 16px; }
</style>
