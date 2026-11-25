<template>
  <div class="page-container">
    <div class="search-bar">
      <el-button type="primary" @click="openAdd">新增角色</el-button>
    </div>

    <el-table :data="tableData" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" />
      <el-table-column prop="roleName" label="角色名称" />
      <el-table-column prop="roleKey" label="角色标识" />
      <el-table-column prop="description" label="备注" show-overflow-tooltip />
      <el-table-column label="创建时间">
        <template #default="{ row }">{{ $formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="warning" @click="openAssign(row)">菜单权限</el-button>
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

    <!-- 新增/编辑角色 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑角色' : '新增角色'" width="460px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="form.roleName" />
        </el-form-item>
        <el-form-item label="角色标识" prop="roleKey">
          <el-input v-model="form.roleKey" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.description" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>

    <!-- 分配菜单权限 -->
    <el-dialog v-model="assignVisible" title="分配菜单权限" width="460px" destroy-on-close>
      <el-tree ref="treeRef" :data="menuTree" :props="{ label: 'menuName', children: 'children' }"
        show-checkbox node-key="id" :default-checked-keys="checkedIds" check-strictly />
      <template #footer>
        <el-button @click="assignVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAssign">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getRoleList, addRole, updateRole, deleteRole } from '../../api/role'
import { getAssignMenuTree, getRoleMenuIds, assignMenus } from '../../api/menu'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = ref({ pageNum: 1, pageSize: 10 })

const loadData = async () => {
  loading.value = true
  try {
    const res = await getRoleList(query.value)
    if (res.code === 200) {
      const d = res.data
      if (Array.isArray(d)) { tableData.value = d; total.value = d.length }
      else { tableData.value = d.list || []; total.value = d.total || 0 }
    }
  } finally { loading.value = false }
}

// 新增/编辑
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const form = ref({ roleName: '', roleKey: '', description: '' })
const rules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleKey: [{ required: true, message: '请输入角色标识', trigger: 'blur' }]
}
const openAdd = () => { isEdit.value = false; form.value = { roleName: '', roleKey: '', description: '' }; dialogVisible.value = true }
const openEdit = (row) => { isEdit.value = true; form.value = { ...row }; dialogVisible.value = true }
const submitForm = async () => {
  await formRef.value.validate()
  const res = isEdit.value ? await updateRole(form.value) : await addRole(form.value)
  if (res.code === 200) { ElMessage.success('操作成功'); dialogVisible.value = false; loadData() } else ElMessage.error(res.msg)
}
const handleDelete = async (row) => {
  const res = await deleteRole(row.id)
  if (res.code === 200) { ElMessage.success('删除成功'); loadData() } else ElMessage.error(res.msg)
}

// 分配菜单
const assignVisible = ref(false)
const treeRef = ref()
const menuTree = ref([])
const checkedIds = ref([])
const currentRoleId = ref(null)
const openAssign = async (row) => {
  currentRoleId.value = row.id
  const [treeRes, idsRes] = await Promise.all([getAssignMenuTree(), getRoleMenuIds(row.id)])
  if (treeRes.code === 200) menuTree.value = treeRes.data
  if (idsRes.code === 200) checkedIds.value = idsRes.data
  assignVisible.value = true
}
const submitAssign = async () => {
  const checked = treeRef.value.getCheckedKeys()
  const half = treeRef.value.getHalfCheckedKeys()
  const res = await assignMenus({ roleId: currentRoleId.value, menuIds: [...checked, ...half] })
  if (res.code === 200) { ElMessage.success('分配成功'); assignVisible.value = false } else ElMessage.error(res.msg)
}

onMounted(() => loadData())
</script>

<style scoped>
.page-container { background: #fff; padding: 20px; border-radius: 8px; }
.search-bar { display: flex; gap: 10px; margin-bottom: 16px; }
.pagination-wrap { display: flex; justify-content: center; margin-top: 16px; }
</style>
