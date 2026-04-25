<template>
  <div class="laboratory-list-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <h3>实验室列表</h3>
          <el-button v-if="isAdmin" type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            添加实验室
          </el-button>
        </div>
      </template>

      <!-- 搜索和筛选 -->
      <div class="search-bar">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="实验室名称">
            <el-input
              v-model="searchForm.labName"
              placeholder="请输入实验室名称"
              clearable
              @clear="handleSearch"
              @keyup.enter="handleSearch"
            />
          </el-form-item>
          <el-form-item label="位置">
            <el-input
              v-model="searchForm.location"
              placeholder="请输入位置"
              clearable
              @clear="handleSearch"
            />
          </el-form-item>
          <el-form-item label="状态">
            <el-select
              v-model="searchForm.status"
              placeholder="请选择状态"
              clearable
              style="width: 150px"
            >
              <el-option label="开放" :value="1" />
              <el-option label="关闭" :value="0" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 视图切换 -->
      <div class="view-toggle">
        <el-radio-group v-model="viewMode" size="small">
          <el-radio-button label="card">卡片视图</el-radio-button>
          <el-radio-button label="table">表格视图</el-radio-button>
        </el-radio-group>
      </div>

      <!-- 卡片视图 -->
      <div v-if="viewMode === 'card'" class="card-view" v-loading="loading">
        <el-row :gutter="20">
          <el-col
            v-for="lab in laboratoryList"
            :key="lab.id"
            :xs="24"
            :sm="12"
            :md="8"
            :lg="6"
            class="lab-card-col"
          >
            <el-card class="lab-card" shadow="hover" @click="handleViewDetail(lab.id)">
              <template #header>
                <div class="lab-card-header">
                  <h4>{{ lab.labName }}</h4>
                  <el-tag :type="lab.status === 1 ? 'success' : 'danger'" size="small">
                    {{ lab.status === 1 ? '开放' : '关闭' }}
                  </el-tag>
                </div>
              </template>
              <div class="lab-card-content">
                <p><strong>编号：</strong>{{ lab.labNumber }}</p>
                <p><strong>容量：</strong>{{ lab.capacity }}人</p>
                <p v-if="lab.location"><strong>位置：</strong>{{ lab.location }}</p>
                <p v-if="lab.availableTime"><strong>开放时间：</strong>{{ lab.availableTime }}</p>
              </div>
              <template #footer>
                <div class="lab-card-footer">
                  <el-button type="primary" link @click.stop="handleViewDetail(lab.id)">
                    查看详情
                  </el-button>
                  <el-button
                    v-if="isAdmin"
                    type="warning"
                    link
                    @click.stop="handleEdit(lab.id)"
                  >
                    编辑
                  </el-button>
                  <el-button
                    v-if="isAdmin"
                    type="danger"
                    link
                    @click.stop="handleDelete(lab)"
                  >
                    删除
                  </el-button>
                </div>
              </template>
            </el-card>
          </el-col>
        </el-row>
        <el-empty v-if="!loading && laboratoryList.length === 0" description="暂无数据" />
      </div>

      <!-- 表格视图 -->
      <div v-else>
        <el-table :data="laboratoryList" v-loading="loading" border stripe>
          <el-table-column type="index" label="序号" width="60" align="center" />
          <el-table-column prop="labName" label="实验室名称" width="150" />
          <el-table-column prop="labNumber" label="编号" width="120" />
          <el-table-column prop="capacity" label="容量" width="80" align="center" />
          <el-table-column prop="location" label="位置" width="180" />
          <el-table-column prop="availableTime" label="开放时间" width="150" />
          <el-table-column prop="status" label="状态" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'danger'">
                {{ row.status === 1 ? '开放' : '关闭' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="250" align="center" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link size="small" @click="handleViewDetail(row.id)">
                查看详情
              </el-button>
              <el-button
                v-if="isAdmin"
                type="warning"
                link
                size="small"
                @click="handleEdit(row.id)"
              >
                编辑
              </el-button>
              <el-button
                v-if="isAdmin"
                type="danger"
                link
                size="small"
                @click="handleDelete(row)"
              >
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :page-sizes="[12, 24, 48, 96]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { laboratoryApi } from '@/api/laboratory'
import { useUserStore } from '@/stores'
import type { LaboratoryDetailDTO, LaboratoryQueryParams } from '@/types/laboratory'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const viewMode = ref<'card' | 'table'>('card')
const laboratoryList = ref<LaboratoryDetailDTO[]>([])
const pagination = reactive({
  page: 1,
  size: 12,
  total: 0
})

const searchForm = reactive({
  labName: '',
  location: '',
  status: undefined as number | undefined
})

const isAdmin = computed(() => {
  return userStore.userInfo?.roleCode === 'ADMIN'
})

// 加载实验室列表
const loadLaboratoryList = async () => {
  loading.value = true
  try {
    const params: LaboratoryQueryParams = {
      page: pagination.page - 1,
      size: pagination.size,
      labName: searchForm.labName || undefined,
      location: searchForm.location || undefined,
      status: searchForm.status
    }
    const res = await laboratoryApi.getList(params)
    if (res.data) {
      laboratoryList.value = res.data.content
      pagination.total = res.data.totalElements
    }
  } catch (error: any) {
    ElMessage.error(error.message || '获取实验室列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  loadLaboratoryList()
}

// 重置搜索
const handleReset = () => {
  searchForm.labName = ''
  searchForm.location = ''
  searchForm.status = undefined
  handleSearch()
}

// 分页大小改变
const handleSizeChange = () => {
  loadLaboratoryList()
}

// 页码改变
const handlePageChange = () => {
  loadLaboratoryList()
}

// 查看详情
const handleViewDetail = (id: number) => {
  router.push(`/laboratories/${id}`)
}

// 编辑
const handleEdit = (id: number) => {
  router.push(`/laboratories/${id}/edit`)
}

// 添加
const handleAdd = () => {
  router.push('/laboratories/new')
}

// 删除
const handleDelete = async (lab: LaboratoryDetailDTO) => {
  try {
    await ElMessageBox.confirm(`确定要删除实验室 "${lab.labName}" 吗？`, '提示', {
      type: 'warning'
    })
    await laboratoryApi.delete(lab.id)
    ElMessage.success('删除成功')
    loadLaboratoryList()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
    }
  }
}

onMounted(() => {
  loadLaboratoryList()
})
</script>

<style lang="scss" scoped>
.laboratory-list-container {
  padding: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    h3 {
      margin: 0;
    }
  }

  .search-bar {
    margin-bottom: 20px;

    .search-form {
      margin: 0;
    }
  }

  .view-toggle {
    margin-bottom: 20px;
    display: flex;
    justify-content: flex-end;
  }

  .card-view {
    min-height: 400px;

    .lab-card-col {
      margin-bottom: 20px;
    }

    .lab-card {
      cursor: pointer;
      transition: all 0.3s;

      &:hover {
        transform: translateY(-5px);
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
      }

      .lab-card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;

        h4 {
          margin: 0;
          font-size: 16px;
        }
      }

      .lab-card-content {
        p {
          margin: 8px 0;
          font-size: 14px;
          color: #606266;
        }
      }

      .lab-card-footer {
        display: flex;
        justify-content: space-around;
      }
    }
  }

  .pagination {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>

