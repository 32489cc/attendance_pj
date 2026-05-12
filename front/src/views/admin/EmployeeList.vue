<template>
  <div class="fade-in">
    <!-- Search bar -->
    <div class="card mb-6">
      <div class="controls-row">
        <div class="flex items-center gap-3 flex-wrap">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索姓名 / 部门 / 职务"
            clearable
            style="width: 260px"
          >
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
          <el-select v-model="selectedDept" placeholder="部门筛选" clearable style="width: 160px">
            <el-option label="全部部门" value="" />
            <el-option v-for="d in departments" :key="d" :label="d" :value="d" />
          </el-select>
        </div>
        <span class="text-sm text-gray">共 {{ filteredList.length }} 人</span>
      </div>
    </div>

    <!-- Employee table -->
    <div class="card">
      <div class="card-header">
        <span class="card-title">员工一览</span>
      </div>

      <el-table
        :data="pagedList"
        v-loading="loading"
        stripe
        border
        empty-text="暂无员工数据"
        style="width: 100%"
        @sort-change="handleSortChange"
      >
        <el-table-column prop="name" label="姓名" min-width="100" sortable="custom" />
        <el-table-column prop="department" label="部门" min-width="120" sortable="custom" />
        <el-table-column prop="position" label="职务" min-width="120" sortable="custom" />
        <el-table-column prop="email" label="邮箱" min-width="200" show-overflow-tooltip />
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          :total="filteredList.length"
          layout="total, sizes, prev, pager, next"
          background
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { adminEmployeeApi } from '@/api'
import { Search } from '@element-plus/icons-vue'

const loading = ref(false)
const allList = ref([])       // 全量数据
const searchKeyword = ref('') // 搜索关键词
const selectedDept = ref('')  // 部门筛选
const currentPage = ref(1)    // 当前页码
const pageSize = ref(20)      // 每页条数
const sortProp = ref('')      // 排序字段
const sortOrder = ref('')     // ascending | descending

// 部门列表（去重）
const departments = computed(() =>
  [...new Set(allList.value.map(e => e.department).filter(Boolean))]
)

// 过滤后的数据
const filteredList = computed(() => {
  let list = allList.value
  if (selectedDept.value) {
    list = list.filter(e => e.department === selectedDept.value)
  }
  if (searchKeyword.value.trim()) {
    const kw = searchKeyword.value.trim().toLowerCase()
    list = list.filter(e =>
      e.name?.toLowerCase().includes(kw) ||
      e.department?.toLowerCase().includes(kw) ||
      e.position?.toLowerCase().includes(kw)
    )
  }
  if (sortProp.value && sortOrder.value) {
    const dir = sortOrder.value === 'ascending' ? 1 : -1
    list = [...list].sort((a, b) => {
      const av = a[sortProp.value] || ''
      const bv = b[sortProp.value] || ''
      return av.localeCompare(bv, 'ja') * dir
    })
  }
  return list
})

// 当前页数据
const pagedList = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredList.value.slice(start, start + pageSize.value)
})

// 排序变化时重置到第一页
function handleSortChange({ prop, order }) {
  sortProp.value = prop || ''
  sortOrder.value = order || ''
  currentPage.value = 1
}

async function loadEmployees() {
  loading.value = true
  try {
    const data = await adminEmployeeApi.getList()
    console.log('employees:', data)
    allList.value = data
  } catch {
    allList.value = []
  } finally {
    loading.value = false
  }
}

onMounted(loadEmployees)
</script>

<style scoped>
.controls-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
}
.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  padding: 16px 0 4px;
}
</style>
