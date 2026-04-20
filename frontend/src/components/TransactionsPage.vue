<script setup>
import { computed, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listTransactions, createTransaction } from '../api/transactions'
import { listParts } from '../api/parts'

const loading = ref(false)
const transactions = ref([])
const parts = ref([])

const query = reactive({
  partName: '',
  type: '',
  operator: '',
  startDate: '',
  endDate: '',
})

const transactionTypes = [
  { value: 'IN', label: '入库' },
  { value: 'OUT', label: '出库' },
  { value: 'RETURN', label: '退货' },
  { value: 'DAMAGED', label: '报损' },
]

const getTypeLabel = (type) => {
  const t = transactionTypes.find(item => item.value === type)
  return t ? t.label : type
}

const getTypeTagType = (type) => {
  switch (type) {
    case 'IN':
      return 'success'
    case 'OUT':
    case 'DAMAGED':
      return 'danger'
    case 'RETURN':
      return 'warning'
    default:
      return ''
  }
}

const getQuantityDisplay = (type, quantity) => {
  switch (type) {
    case 'IN':
      return `+${quantity}`
    case 'OUT':
    case 'RETURN':
    case 'DAMAGED':
      return `-${quantity}`
    default:
      return quantity
  }
}

const dialog = reactive({
  visible: false,
})

const form = reactive({
  partId: '',
  type: '',
  quantity: 1,
  reason: '',
  operator: '',
  remark: '',
})

const rules = {
  partId: [{ required: true, message: '请选择配件', trigger: 'change' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  quantity: [
    { type: 'number', required: true, message: '请输入数量', trigger: 'blur' },
    { type: 'number', min: 1, message: '数量至少为1', trigger: 'blur' },
  ],
}

const formRef = ref()

async function loadParts() {
  try {
    parts.value = await listParts()
  } catch (e) {
    ElMessage.error(e?.response?.data?.message || '加载配件列表失败')
  }
}

async function refresh() {
  loading.value = true
  try {
    const params = {}
    if (query.partName) params.partName = query.partName
    if (query.type) params.type = query.type
    if (query.operator) params.operator = query.operator
    if (query.startDate) params.startDate = query.startDate
    if (query.endDate) params.endDate = query.endDate
    transactions.value = await listTransactions(params)
  } catch (e) {
    ElMessage.error(e?.response?.data?.message || '加载失败')
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  query.partName = ''
  query.type = ''
  query.operator = ''
  query.startDate = ''
  query.endDate = ''
  refresh()
}

function openCreate() {
  dialog.visible = true
  Object.assign(form, {
    partId: '',
    type: '',
    quantity: 1,
    reason: '',
    operator: '',
    remark: '',
  })
  loadParts()
  queueMicrotask(() => formRef.value?.clearValidate?.())
}

async function submit() {
  await formRef.value?.validate?.()
  try {
    await createTransaction(form)
    ElMessage.success('创建成功')
    dialog.visible = false
    await refresh()
  } catch (e) {
    ElMessage.error(e?.response?.data?.message || '创建失败')
  }
}

refresh()
</script>

<template>
  <div class="page">
    <div class="header">
      <div class="title">
        <div class="h1">出入库流水</div>
        <div class="sub">记录所有库存变动操作</div>
      </div>
      <div class="actions">
        <el-button type="primary" @click="openCreate">新增流水</el-button>
      </div>
    </div>

    <el-card shadow="never" class="card">
      <template #header>
        <div class="card-header">
          <span>查询</span>
        </div>
      </template>

      <div class="filters">
        <el-input v-model="query.partName" placeholder="配件名称" clearable class="w200" />
        <el-select v-model="query.type" placeholder="类型" clearable class="w140">
          <el-option v-for="t in transactionTypes" :key="t.value" :label="t.label" :value="t.value" />
        </el-select>
        <el-input v-model="query.operator" placeholder="经手人" clearable class="w140" />
        <el-date-picker
          v-model="query.startDate"
          type="date"
          placeholder="开始日期"
          value-format="YYYY-MM-DD"
          class="w160"
        />
        <el-date-picker
          v-model="query.endDate"
          type="date"
          placeholder="结束日期"
          value-format="YYYY-MM-DD"
          class="w160"
        />
        <el-button @click="refresh">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </div>
    </el-card>

    <el-card shadow="never" class="card">
      <template #header>
        <div class="card-header">
          <span>流水列表</span>
          <el-button link type="primary" @click="refresh">刷新</el-button>
        </div>
      </template>

      <el-table :data="transactions" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="createdAt" label="时间" width="180">
          <template #default="{ row }">{{ row.createdAt?.replace('T', ' ').substring(0, 19) }}</template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.type)">{{ getTypeLabel(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="partName" label="配件名称" min-width="180" />
        <el-table-column prop="partCategory" label="分类" width="100" />
        <el-table-column prop="quantity" label="变动数量" width="100">
          <template #default="{ row }">
            <span :class="row.type === 'IN' ? 'text-success' : 'text-danger'">
              {{ getQuantityDisplay(row.type, row.quantity) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="balanceBefore" label="变动前" width="80" />
        <el-table-column prop="balanceAfter" label="变动后" width="80" />
        <el-table-column prop="reason" label="原因" min-width="120" />
        <el-table-column prop="operator" label="经手人" width="100" />
        <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip />
      </el-table>
    </el-card>

    <el-dialog
      v-model="dialog.visible"
      title="新增流水记录"
      width="600px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="配件" prop="partId">
          <el-select v-model="form.partId" placeholder="选择配件" filterable class="w100p">
            <el-option v-for="p in parts" :key="p.id" :label="`${p.name} (库存: ${p.stock})`" :value="p.id" />
          </el-select>
        </el-form-item>

        <div class="grid2">
          <el-form-item label="类型" prop="type">
            <el-select v-model="form.type" placeholder="选择类型" class="w100p">
              <el-option v-for="t in transactionTypes" :key="t.value" :label="t.label" :value="t.value" />
            </el-select>
          </el-form-item>

          <el-form-item label="数量" prop="quantity">
            <el-input-number v-model="form.quantity" :min="1" :step="1" controls-position="right" class="w100p" />
          </el-form-item>
        </div>

        <el-form-item label="原因">
          <el-input v-model="form.reason" placeholder="如：采购入库、销售出库等" />
        </el-form-item>

        <el-form-item label="经手人">
          <el-input v-model="form.operator" placeholder="可选" />
        </el-form-item>

        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="可选" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialog.visible = false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page {
  max-width: 1400px;
  margin: 0 auto;
  padding: 24px 16px 40px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.header {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 12px;
}

.title .h1 {
  font-size: 22px;
  font-weight: 700;
  line-height: 1.2;
}

.title .sub {
  margin-top: 6px;
  font-size: 13px;
  color: rgba(0, 0, 0, 0.6);
}

.card {
  border-radius: 12px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.filters {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: center;
}

.w200 {
  width: 200px;
}
.w140 {
  width: 140px;
}
.w160 {
  width: 160px;
}
.w100p {
  width: 100%;
}

.grid2 {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.text-success {
  color: #67c23a;
  font-weight: 600;
}

.text-danger {
  color: #f56c6c;
  font-weight: 600;
}

@media (max-width: 760px) {
  .grid2 {
    grid-template-columns: 1fr;
  }
}
</style>
