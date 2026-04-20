<script setup>
import { computed, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { createPart, deletePart, listParts, updatePart } from '../api/parts'
import { createTransaction, batchDelete, batchAdjustStock, batchUpdateField } from '../api/transactions'

const loading = ref(false)
const parts = ref([])
const selectedParts = ref([])

const query = reactive({
  keyword: '',
  category: '',
  minStock: undefined,
})

const categories = [
  'CPU',
  '主板',
  '内存',
  '显卡',
  '硬盘/SSD',
  '电源',
  '机箱',
  '散热器',
  '显示器',
  '键鼠',
  '其他',
]

const transactionTypes = [
  { value: 'IN', label: '入库' },
  { value: 'OUT', label: '出库' },
  { value: 'RETURN', label: '退货' },
  { value: 'DAMAGED', label: '报损' },
]

const dialog = reactive({
  visible: false,
  mode: 'create', // create | edit | stock | batchStock | batchCategory | batchLocation
})

const form = reactive({
  id: null,
  name: '',
  category: '',
  brand: '',
  model: '',
  price: 0,
  stock: 0,
  location: '',
  remark: '',
})

const stockForm = reactive({
  partId: '',
  partName: '',
  type: 'IN',
  quantity: 1,
  reason: '',
  operator: '',
  remark: '',
})

const batchForm = reactive({
  ids: [],
  stock: 0,
  category: '',
  location: '',
  operator: '',
  remark: '',
})

const rules = {
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [{ type: 'number', required: true, message: '请输入价格', trigger: 'blur' }],
  stock: [{ type: 'number', required: true, message: '请输入库存', trigger: 'blur' }],
}

const stockRules = {
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  quantity: [
    { type: 'number', required: true, message: '请输入数量', trigger: 'blur' },
    { type: 'number', min: 1, message: '数量至少为1', trigger: 'blur' },
  ],
}

const formRef = ref()
const stockFormRef = ref()
const tableRef = ref()

const totalStock = computed(() => parts.value.reduce((sum, p) => sum + (Number(p.stock) || 0), 0))
const totalValue = computed(() =>
  parts.value.reduce((sum, p) => sum + (Number(p.stock) || 0) * (Number(p.price) || 0), 0),
)

const hasSelection = computed(() => selectedParts.value.length > 0)

async function refresh() {
  loading.value = true
  try {
    parts.value = await listParts({
      keyword: query.keyword || undefined,
      category: query.category || undefined,
      minStock: query.minStock ?? undefined,
    })
    clearSelection()
  } catch (e) {
    ElMessage.error(e?.response?.data?.message || '加载失败')
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  query.keyword = ''
  query.category = ''
  query.minStock = undefined
  refresh()
}

function clearSelection() {
  selectedParts.value = []
  tableRef.value?.clearSelection?.()
}

function handleSelectionChange(selection) {
  selectedParts.value = selection
}

function openCreate() {
  dialog.mode = 'create'
  dialog.visible = true
  Object.assign(form, {
    id: null,
    name: '',
    category: '',
    brand: '',
    model: '',
    price: 0,
    stock: 0,
    location: '',
    remark: '',
  })
  queueMicrotask(() => formRef.value?.clearValidate?.())
}

function openEdit(row) {
  dialog.mode = 'edit'
  dialog.visible = true
  Object.assign(form, JSON.parse(JSON.stringify(row)))
  queueMicrotask(() => formRef.value?.clearValidate?.())
}

function openStockAdjust(row) {
  dialog.mode = 'stock'
  dialog.visible = true
  Object.assign(stockForm, {
    partId: row.id,
    partName: row.name,
    type: 'IN',
    quantity: 1,
    reason: '',
    operator: '',
    remark: '',
  })
  queueMicrotask(() => stockFormRef.value?.clearValidate?.())
}

function openBatchStock() {
  if (selectedParts.value.length === 0) {
    ElMessage.warning('请先选择要调整的配件')
    return
  }
  dialog.mode = 'batchStock'
  dialog.visible = true
  Object.assign(batchForm, {
    ids: selectedParts.value.map(p => p.id),
    stock: 0,
    operator: '',
    remark: '',
  })
}

function openBatchCategory() {
  if (selectedParts.value.length === 0) {
    ElMessage.warning('请先选择要调整的配件')
    return
  }
  dialog.mode = 'batchCategory'
  dialog.visible = true
  Object.assign(batchForm, {
    ids: selectedParts.value.map(p => p.id),
    category: '',
    operator: '',
    remark: '',
  })
}

function openBatchLocation() {
  if (selectedParts.value.length === 0) {
    ElMessage.warning('请先选择要调整的配件')
    return
  }
  dialog.mode = 'batchLocation'
  dialog.visible = true
  Object.assign(batchForm, {
    ids: selectedParts.value.map(p => p.id),
    location: '',
    operator: '',
    remark: '',
  })
}

async function submit() {
  await formRef.value?.validate?.()
  try {
    if (dialog.mode === 'create') {
      await createPart(form)
      ElMessage.success('新增成功')
    } else {
      await updatePart(form.id, form)
      ElMessage.success('更新成功')
    }
    dialog.visible = false
    await refresh()
  } catch (e) {
    ElMessage.error(e?.response?.data?.message || '保存失败')
  }
}

async function submitStock() {
  await stockFormRef.value?.validate?.()
  try {
    await createTransaction({
      partId: stockForm.partId,
      type: stockForm.type,
      quantity: stockForm.quantity,
      reason: stockForm.reason,
      operator: stockForm.operator,
      remark: stockForm.remark,
    })
    ElMessage.success('库存调整成功')
    dialog.visible = false
    await refresh()
  } catch (e) {
    ElMessage.error(e?.response?.data?.message || '操作失败')
  }
}

async function submitBatchStock() {
  try {
    const result = await batchAdjustStock(batchForm.ids, batchForm.stock, batchForm.operator, batchForm.remark)
    ElMessage.success(`成功调整 ${result.successCount} 个配件的库存`)
    dialog.visible = false
    await refresh()
  } catch (e) {
    ElMessage.error(e?.response?.data?.message || '操作失败')
  }
}

async function submitBatchCategory() {
  if (!batchForm.category) {
    ElMessage.warning('请选择分类')
    return
  }
  try {
    const result = await batchUpdateField(batchForm.ids, 'category', batchForm.category, batchForm.operator, batchForm.remark)
    ElMessage.success(`成功调整 ${result.successCount} 个配件的分类`)
    dialog.visible = false
    await refresh()
  } catch (e) {
    ElMessage.error(e?.response?.data?.message || '操作失败')
  }
}

async function submitBatchLocation() {
  try {
    const result = await batchUpdateField(batchForm.ids, 'location', batchForm.location, batchForm.operator, batchForm.remark)
    ElMessage.success(`成功调整 ${result.successCount} 个配件的位置`)
    dialog.visible = false
    await refresh()
  } catch (e) {
    ElMessage.error(e?.response?.data?.message || '操作失败')
  }
}

async function onDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除「${row.name}」吗？`, '提示', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消',
    })
  } catch {
    return
  }

  try {
    await deletePart(row.id)
    ElMessage.success('删除成功')
    await refresh()
  } catch (e) {
    ElMessage.error(e?.response?.data?.message || '删除失败')
  }
}

async function onBatchDelete() {
  if (selectedParts.value.length === 0) {
    ElMessage.warning('请先选择要删除的配件')
    return
  }
  try {
    await ElMessageBox.confirm(`确定删除选中的 ${selectedParts.value.length} 个配件吗？`, '提示', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消',
    })
  } catch {
    return
  }

  try {
    const ids = selectedParts.value.map(p => p.id)
    const result = await batchDelete(ids)
    ElMessage.success(`成功删除 ${result.successCount} 个配件`)
    await refresh()
  } catch (e) {
    ElMessage.error(e?.response?.data?.message || '删除失败')
  }
}

refresh()
</script>

<template>
  <div class="page">
    <div class="header">
      <div class="title">
        <div class="h1">电脑配件管理系统</div>
        <div class="sub">无数据库版本：后端 JSON 文件持久化</div>
      </div>
      <div class="actions">
        <el-button type="primary" @click="openCreate">新增配件</el-button>
      </div>
    </div>

    <el-card shadow="never" class="card">
      <template #header>
        <div class="card-header">
          <span>查询</span>
          <div class="metrics">
            <span>总库存：{{ totalStock }}</span>
            <span>库存总值：¥{{ totalValue.toFixed(2) }}</span>
          </div>
        </div>
      </template>

      <div class="filters">
        <el-input v-model="query.keyword" placeholder="关键词：名称/品牌/型号" clearable class="w240" />
        <el-select v-model="query.category" placeholder="分类" clearable class="w180">
          <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
        </el-select>
        <el-input-number
          v-model="query.minStock"
          :min="0"
          :step="1"
          placeholder="最低库存"
          controls-position="right"
          class="w160"
        />
        <el-button @click="refresh">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </div>
    </el-card>

    <el-card shadow="never" class="card">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <span>配件列表</span>
            <el-button link type="primary" @click="refresh">刷新</el-button>
          </div>
          <div class="batch-actions" v-if="hasSelection">
            <span class="selection-info">已选择 {{ selectedParts.length }} 项</span>
            <el-button size="small" type="danger" @click="onBatchDelete">批量删除</el-button>
            <el-button size="small" @click="openBatchStock">批量调库存</el-button>
            <el-button size="small" @click="openBatchCategory">批量调分类</el-button>
            <el-button size="small" @click="openBatchLocation">批量调位置</el-button>
            <el-button size="small" link @click="clearSelection">取消选择</el-button>
          </div>
        </div>
      </template>

      <el-table
        ref="tableRef"
        :data="parts"
        v-loading="loading"
        stripe
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="50" align="center" />
        <el-table-column prop="name" label="名称" min-width="180" />
        <el-table-column prop="category" label="分类" width="100" />
        <el-table-column prop="brand" label="品牌" width="100" />
        <el-table-column prop="model" label="型号" min-width="140" />
        <el-table-column prop="price" label="单价(¥)" width="100">
          <template #default="{ row }">¥{{ Number(row.price || 0).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="100">
          <template #default="{ row }">
            <span :class="Number(row.stock) === 0 ? 'stock-zero' : Number(row.stock) < 10 ? 'stock-low' : ''">
              {{ row.stock }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="location" label="存放位置" width="120" />
        <el-table-column prop="updatedAt" label="更新时间" width="160">
          <template #default="{ row }">{{ row.updatedAt?.replace('T', ' ').substring(0, 19) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="openStockAdjust(row)">调库存</el-button>
            <el-button link type="primary" size="small" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" size="small" @click="onDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog
      v-model="dialog.visible"
      :title="
        dialog.mode === 'create' ? '新增配件' :
        dialog.mode === 'edit' ? '编辑配件' :
        dialog.mode === 'stock' ? '调整库存 - ' + stockForm.partName :
        dialog.mode === 'batchStock' ? '批量调整库存' :
        dialog.mode === 'batchCategory' ? '批量调整分类' :
        '批量调整位置'
      "
      width="720px"
      destroy-on-close
    >
      <el-form
        v-if="dialog.mode === 'create' || dialog.mode === 'edit'"
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="如：金士顿 DDR5 32GB" />
        </el-form-item>

        <div class="grid2">
          <el-form-item label="分类" prop="category">
            <el-select v-model="form.category" placeholder="选择分类" filterable>
              <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
            </el-select>
          </el-form-item>

          <el-form-item label="品牌">
            <el-input v-model="form.brand" placeholder="如：Kingston" />
          </el-form-item>
        </div>

        <div class="grid2">
          <el-form-item label="型号">
            <el-input v-model="form.model" placeholder="如：FURY Beast" />
          </el-form-item>

          <el-form-item label="存放位置">
            <el-input v-model="form.location" placeholder="如：A1-货架" />
          </el-form-item>
        </div>

        <div class="grid2">
          <el-form-item label="价格(¥)" prop="price">
            <el-input-number v-model="form.price" :min="0" :step="1" controls-position="right" class="w100p" />
          </el-form-item>

          <el-form-item label="库存" prop="stock">
            <el-input-number v-model="form.stock" :min="0" :step="1" controls-position="right" class="w100p" />
          </el-form-item>
        </div>

        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="可选" />
        </el-form-item>
      </el-form>

      <el-form
        v-else-if="dialog.mode === 'stock'"
        ref="stockFormRef"
        :model="stockForm"
        :rules="stockRules"
        label-width="100px"
      >
        <div class="grid2">
          <el-form-item label="类型" prop="type">
            <el-select v-model="stockForm.type" placeholder="选择类型" class="w100p">
              <el-option v-for="t in transactionTypes" :key="t.value" :label="t.label" :value="t.value" />
            </el-select>
          </el-form-item>

          <el-form-item label="数量" prop="quantity">
            <el-input-number v-model="stockForm.quantity" :min="1" :step="1" controls-position="right" class="w100p" />
          </el-form-item>
        </div>

        <el-form-item label="原因">
          <el-input v-model="stockForm.reason" placeholder="如：采购入库、销售出库等" />
        </el-form-item>

        <el-form-item label="经手人">
          <el-input v-model="stockForm.operator" placeholder="可选" />
        </el-form-item>

        <el-form-item label="备注">
          <el-input v-model="stockForm.remark" type="textarea" :rows="2" placeholder="可选" />
        </el-form-item>
      </el-form>

      <el-form v-else-if="dialog.mode === 'batchStock'" :model="batchForm" label-width="100px">
        <el-form-item label="目标库存">
          <el-input-number v-model="batchForm.stock" :min="0" :step="1" controls-position="right" class="w200" />
        </el-form-item>
        <el-form-item label="经手人">
          <el-input v-model="batchForm.operator" placeholder="可选" class="w200" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="batchForm.remark" type="textarea" :rows="2" placeholder="可选" />
        </el-form-item>
        <el-form-item>
          <el-alert type="info" :closable="false" show-icon>
            将把选中的 {{ batchForm.ids.length }} 个配件的库存统一设置为指定值
          </el-alert>
        </el-form-item>
      </el-form>

      <el-form v-else-if="dialog.mode === 'batchCategory'" :model="batchForm" label-width="100px">
        <el-form-item label="目标分类">
          <el-select v-model="batchForm.category" placeholder="选择分类" filterable class="w200">
            <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
          </el-select>
        </el-form-item>
        <el-form-item label="经手人">
          <el-input v-model="batchForm.operator" placeholder="可选" class="w200" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="batchForm.remark" type="textarea" :rows="2" placeholder="可选" />
        </el-form-item>
        <el-form-item>
          <el-alert type="info" :closable="false" show-icon>
            将把选中的 {{ batchForm.ids.length }} 个配件的分类统一设置为指定值
          </el-alert>
        </el-form-item>
      </el-form>

      <el-form v-else-if="dialog.mode === 'batchLocation'" :model="batchForm" label-width="100px">
        <el-form-item label="目标位置">
          <el-input v-model="batchForm.location" placeholder="如：A1-货架" class="w200" />
        </el-form-item>
        <el-form-item label="经手人">
          <el-input v-model="batchForm.operator" placeholder="可选" class="w200" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="batchForm.remark" type="textarea" :rows="2" placeholder="可选" />
        </el-form-item>
        <el-form-item>
          <el-alert type="info" :closable="false" show-icon>
            将把选中的 {{ batchForm.ids.length }} 个配件的位置统一设置为指定值
          </el-alert>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialog.visible = false">取消</el-button>
        <el-button
          type="primary"
          @click="
            dialog.mode === 'create' || dialog.mode === 'edit' ? submit() :
            dialog.mode === 'stock' ? submitStock() :
            dialog.mode === 'batchStock' ? submitBatchStock() :
            dialog.mode === 'batchCategory' ? submitBatchCategory() :
            submitBatchLocation()
          "
        >保存</el-button>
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

.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.metrics {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: rgba(0, 0, 0, 0.6);
}

.filters {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: center;
}

.batch-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.selection-info {
  font-size: 13px;
  color: #409eff;
  margin-right: 8px;
}

.w240 {
  width: 240px;
}
.w200 {
  width: 200px;
}
.w180 {
  width: 180px;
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

.stock-zero {
  color: #f56c6c;
  font-weight: 600;
}

.stock-low {
  color: #e6a23c;
  font-weight: 600;
}

@media (max-width: 760px) {
  .grid2 {
    grid-template-columns: 1fr;
  }
}
</style>
