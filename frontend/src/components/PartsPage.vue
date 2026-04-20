<script setup>
import { computed, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { createPart, deletePart, listParts, updatePart } from '../api/parts'

const loading = ref(false)
const parts = ref([])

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

const dialog = reactive({
  visible: false,
  mode: 'create', // create | edit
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

const rules = {
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [{ type: 'number', required: true, message: '请输入价格', trigger: 'blur' }],
  stock: [{ type: 'number', required: true, message: '请输入库存', trigger: 'blur' }],
}

const formRef = ref()

const totalStock = computed(() => parts.value.reduce((sum, p) => sum + (Number(p.stock) || 0), 0))
const totalValue = computed(() =>
  parts.value.reduce((sum, p) => sum + (Number(p.stock) || 0) * (Number(p.price) || 0), 0),
)

async function refresh() {
  loading.value = true
  try {
    parts.value = await listParts({
      keyword: query.keyword || undefined,
      category: query.category || undefined,
      minStock: query.minStock ?? undefined,
    })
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
          <span>配件列表</span>
          <el-button link type="primary" @click="refresh">刷新</el-button>
        </div>
      </template>

      <el-table :data="parts" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="name" label="名称" min-width="180" />
        <el-table-column prop="category" label="分类" width="120" />
        <el-table-column prop="brand" label="品牌" width="120" />
        <el-table-column prop="model" label="型号" min-width="160" />
        <el-table-column prop="price" label="单价(¥)" width="120">
          <template #default="{ row }">¥{{ Number(row.price || 0).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="90" />
        <el-table-column prop="location" label="存放位置" min-width="120" />
        <el-table-column prop="updatedAt" label="更新时间" width="180" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="onDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog
      v-model="dialog.visible"
      :title="dialog.mode === 'create' ? '新增配件' : '编辑配件'"
      width="720px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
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

      <template #footer>
        <el-button @click="dialog.visible = false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page {
  max-width: 1200px;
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

.w240 {
  width: 240px;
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

@media (max-width: 760px) {
  .grid2 {
    grid-template-columns: 1fr;
  }
}
</style>

