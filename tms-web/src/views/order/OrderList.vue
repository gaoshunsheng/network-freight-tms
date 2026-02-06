<template>
  <div class="order-list-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>{{ pageTitle }}</span>
          <el-button type="primary" @click="fetchOrders">刷新列表</el-button>
        </div>
      </template>
      <el-table :data="tableData" style="width: 100%" v-loading="loading">
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="startAddress" label="发货地" />
        <el-table-column prop="endAddress" label="收货地" />
        <el-table-column prop="goodsName" label="货物" width="120" />
        <el-table-column prop="goodsWeight" label="重量(吨)" width="100" />
        <el-table-column prop="freightPrice" label="运费(元)" width="120">
          <template #default="scope">
            <span style="color: red; font-weight: bold">¥{{ scope.row.freightPrice }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">{{ getStatusText(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" v-if="userStore.userInfo.userType === 2">
          <template #default="scope">
            <el-button 
              v-if="scope.row.status === 1" 
              type="primary" 
              size="small" 
              @click="handleLoad(scope.row)"
            >确认装货</el-button>
            <el-button 
              v-if="scope.row.status === 2" 
              type="success" 
              size="small" 
              @click="handleArrive(scope.row)"
            >确认送达</el-button>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" v-if="userStore.userInfo.userType === 1">
          <template #default="scope">
            <el-button 
              v-if="scope.row.status === 3" 
              type="primary" 
              size="small" 
              @click="handlePay(scope.row)"
            >支付运费</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
      </el-table>
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          layout="prev, pager, next"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { getOrderList, loadOrder, arriveOrder, payOrder, type Order } from '../../api/order'
import { useUserStore } from '../../store/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const userStore = useUserStore()
const loading = ref(false)
const tableData = ref<Order[]>([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const pageTitle = computed(() => {
  return userStore.userInfo.userType === 2 ? '我的运单' : '我的货源'
})

const getStatusType = (status: number) => {
  switch (status) {
    case 0: return 'info'
    case 1: return 'warning'
    case 2: return 'primary'
    case 3: return 'success'
    case 4: return 'success'
    case 5: return 'danger'
    default: return ''
  }
}

const getStatusText = (status: number) => {
  switch (status) {
    case 0: return '待接单'
    case 1: return '已接单'
    case 2: return '运输中'
    case 3: return '已送达/待支付'
    case 4: return '已完成'
    case 5: return '已取消'
    default: return '未知'
  }
}

const handleLoad = (row: Order) => {
  ElMessageBox.confirm(
    '确认开始装货吗？订单状态将变为“运输中”',
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(async () => {
    try {
      await loadOrder({
        orderId: row.id,
        driverId: userStore.userInfo.id
      })
      ElMessage({
        type: 'success',
        message: '操作成功',
      })
      fetchOrders()
    } catch (error) {
      console.error(error)
    }
  })
}

const handleArrive = (row: Order) => {
  ElMessageBox.confirm(
    '确认货物已送达吗？订单状态将变为“已完成”',
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(async () => {
    try {
      await arriveOrder({
        orderId: row.id,
        driverId: userStore.userInfo.id
      })
      ElMessage({
        type: 'success',
        message: '操作成功',
      })
      fetchOrders()
    } catch (error) {
      console.error(error)
    }
  })
}

const handlePay = (row: Order) => {
  ElMessageBox.confirm(
    '确认支付运费吗？订单状态将变为“已完成”',
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(async () => {
    try {
      await payOrder({
        orderId: row.id,
        shipperId: userStore.userInfo.id
      })
      ElMessage({
        type: 'success',
        message: '支付成功',
      })
      fetchOrders()
    } catch (error) {
      console.error(error)
    }
  })
}

const fetchOrders = async () => {
  loading.value = true
  try {
    const params: any = {
      page: currentPage.value,
      size: pageSize.value
    }

    if (userStore.userInfo.userType === 2) {
      // Driver: only show orders accepted by this driver
      params.driverId = userStore.userInfo.id
    } else {
      // Shipper: only show orders published by this shipper
      params.shipperId = userStore.userInfo.id
    }

    const res = await getOrderList(params)
    if (res.data && res.data.data) {
      const pageData = res.data.data
      tableData.value = pageData.records
      total.value = pageData.total
    }
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleCurrentChange = (val: number) => {
  currentPage.value = val
  fetchOrders()
}

onMounted(() => {
  fetchOrders()
})
</script>

<style scoped>
.order-list-container {
  padding: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
