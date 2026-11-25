<template>
  <div class="page-container">
    <div class="search-bar">
      <el-input v-model="query.username" placeholder="用户名" clearable style="width:180px" @clear="loadData" />
      <el-input v-model="query.nickname" placeholder="昵称" clearable style="width:180px" @clear="loadData" />
      <el-select v-model="query.status" placeholder="状态" clearable @change="loadData">
        <el-option label="正常" :value="1" />
        <el-option label="禁用" :value="0" />
      </el-select>
      <el-button type="primary" @click="loadData">查询</el-button>
      <el-button @click="resetQuery">重置</el-button>
    </div>

    <el-table :data="tableData" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" />
      <el-table-column label="头像">
        <template #default="{ row }">
          <el-avatar :size="36" :src="row.avatar ? '/uploads/' + row.avatar : ''">
            <el-icon><UserFilled /></el-icon>
          </el-avatar>
        </template>
      </el-table-column>
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="nickname" label="昵称" />
      <el-table-column prop="phone" label="手机号" />
      <el-table-column prop="points" label="积分" />
      <el-table-column prop="creditLevel" label="信用等级">
        <template #default="{ row }">
          <el-tag :type="row.creditLevel >= 80 ? 'success' : row.creditLevel >= 60 ? 'warning' : 'danger'">
            {{ row.creditLevel || 0 }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="roleName" label="角色" />
      <el-table-column label="认证">
        <template #default="{ row }">
          <el-tag v-if="row.authStatus === 1" type="success">已认证</el-tag>
          <el-tag v-else type="info">未认证</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '正常' : '禁用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="注册时间">
        <template #default="{ row }">{{ $formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="warning" @click="openAdjustPoints(row)">调整积分</el-button>
          <el-button link type="primary" @click="openAssignRole(row)">分配角色</el-button>
          <el-button link :type="row.status === 1 ? 'danger' : 'success'" @click="toggleStatus(row)">
            {{ row.status === 1 ? '禁用' : '启用' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrap">
      <el-pagination background layout="total, sizes, prev, pager, next, jumper"
        :total="total" v-model:current-page="query.pageNum" v-model:page-size="query.pageSize"
        :page-sizes="[10, 20, 50]" @change="loadData" />
    </div>

    <!-- 编辑对话框 -->
    <el-dialog v-model="editVisible" title="编辑用户" width="500px" destroy-on-close>
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="昵称">
          <el-input v-model="editForm.nickname" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="editForm.phone" />
        </el-form-item>
        <el-form-item label="信用等级">
          <el-input-number v-model="editForm.creditLevel" :min="0" :max="100" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="editForm.status">
            <el-radio :value="1">正常</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEdit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 分配角色对话框 -->
    <el-dialog v-model="roleVisible" title="分配角色" width="400px" destroy-on-close>
      <el-form label-width="80px">
        <el-form-item label="用户">{{ currentUser.username }}</el-form-item>
        <el-form-item label="角色">
          <el-select v-model="selectedRoleId" placeholder="选择角色">
            <el-option v-for="r in roleList" :key="r.id" :label="r.roleName" :value="r.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="roleVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRole">确定</el-button>
      </template>
    </el-dialog>

    <!-- 调整积分对话框 -->
    <el-dialog v-model="pointsVisible" title="调整积分" width="450px" destroy-on-close>
      <el-form :model="pointsForm" label-width="80px">
        <el-form-item label="用户">{{ pointsForm.username }}（当前积分：{{ pointsForm.currentPoints }}）</el-form-item>
        <el-form-item label="调整类型">
          <el-radio-group v-model="pointsForm.action">
            <el-radio value="add">增加</el-radio>
            <el-radio value="reduce">扣减</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="积分数量">
          <el-input-number v-model="pointsForm.amount" :min="1" :max="9999" />
        </el-form-item>
        <el-form-item label="原因">
          <el-input v-model="pointsForm.description" placeholder="请输入调整原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pointsVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAdjustPoints">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getUserList, updateUser, adjustPoints } from '../../api/user'
import { getAllRoles, assignRole } from '../../api/role'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = ref({ pageNum: 1, pageSize: 10, username: '', nickname: '', status: '' })

const loadData = async () => {
  loading.value = true
  try {
    const res = await getUserList(query.value)
    if (res.code === 200) {
      tableData.value = res.data.list
      total.value = res.data.total
    }
  } finally { loading.value = false }
}
const resetQuery = () => {
  query.value = { pageNum: 1, pageSize: 10, username: '', nickname: '', status: '' }
  loadData()
}

// 编辑
const editVisible = ref(false)
const editForm = ref({})
const openEdit = (row) => {
  editForm.value = { id: row.id, nickname: row.nickname, phone: row.phone, creditLevel: row.creditLevel || 100, status: row.status }
  editVisible.value = true
}
const submitEdit = async () => {
  const res = await updateUser(editForm.value)
  if (res.code === 200) { ElMessage.success('更新成功'); editVisible.value = false; loadData() }
  else ElMessage.error(res.msg)
}
const toggleStatus = async (row) => {
  const res = await updateUser({ id: row.id, status: row.status === 1 ? 0 : 1 })
  if (res.code === 200) { ElMessage.success('操作成功'); loadData() }
  else ElMessage.error(res.msg)
}

// 分配角色
const roleVisible = ref(false)
const roleList = ref([])
const currentUser = ref({})
const selectedRoleId = ref('')
const openAssignRole = async (row) => {
  currentUser.value = row
  selectedRoleId.value = row.roleId || ''
  if (!roleList.value.length) {
    const res = await getAllRoles()
    if (res.code === 200) roleList.value = res.data
  }
  roleVisible.value = true
}
const submitRole = async () => {
  const res = await assignRole({ userId: currentUser.value.id, roleId: selectedRoleId.value })
  if (res.code === 200) { ElMessage.success('分配成功'); roleVisible.value = false; loadData() }
  else ElMessage.error(res.msg)
}

onMounted(() => loadData())

// 调整积分
const pointsVisible = ref(false)
const pointsForm = ref({ userId: null, username: '', currentPoints: 0, action: 'add', amount: 10, description: '' })
const openAdjustPoints = (row) => {
  pointsForm.value = { userId: row.id, username: row.username, currentPoints: row.points || 0, action: 'add', amount: 10, description: '' }
  pointsVisible.value = true
}
const submitAdjustPoints = async () => {
  const pts = pointsForm.value.action === 'add' ? pointsForm.value.amount : -pointsForm.value.amount
  const res = await adjustPoints({ userId: pointsForm.value.userId, points: pts, description: pointsForm.value.description })
  if (res.code === 200) { ElMessage.success('积分调整成功'); pointsVisible.value = false; loadData() }
  else ElMessage.error(res.msg)
}
</script>

<style scoped>
.page-container { background: #fff; padding: 20px; border-radius: 8px; }
.search-bar { display: flex; gap: 10px; margin-bottom: 16px; flex-wrap: wrap; }
.pagination-wrap { display: flex; justify-content: center; margin-top: 16px; }
</style>
