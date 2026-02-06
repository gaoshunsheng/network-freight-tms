<template>
  <div class="order-hall-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>接单大厅</span>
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
        <el-table-column label="操作" width="120">
          <template #default="scope">
            <el-button link type="primary" size="small" @click="handleAccept(scope.row)">抢单</el-button>
          </template>
        </el-table-column>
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

    <!-- 接单确认弹窗 -->
    <el-dialog v-model="dialogVisible" title="确认抢单" width="30%">
      <span>确定要抢这个订单吗？</span>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmAccept">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getOrderList, acceptOrder, type Order } from '../../api/order'
import { useUserStore } from '../../store/user'

const userStore = useUserStore()
const loading = ref(false)
const tableData = ref<Order[]>([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const selectedOrder = ref<Order | null>(null)

const fetchOrders = async () => {
  loading.value = true
  try {
    const res = await getOrderList({
      page: currentPage.value,
      size: pageSize.value,
      status: 0 // Only show Pending orders
    })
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

const handleAccept = (row: Order) => {
  // TODO: Check if user is a driver
  selectedOrder.value = row
  dialogVisible.value = true
}

const confirmAccept = async () => {
  if (!selectedOrder.value) return
  
  // Mock Driver ID and Vehicle ID for now as per plan
  // Ideally these should come from user profile/driver profile
  const mockDriverId = userStore.userInfo.id // Assuming current user is driver
  const mockVehicleId = 1234567890 // Mock vehicle ID

  try {
    await acceptOrder({
      orderId: selectedOrder.value.id,
      driverId: mockDriverId,
      vehicleId: mockVehicleId
    })
    ElMessage.success('抢单成功')
    dialogVisible.value = false
    fetchOrders() // Refresh list
  } catch (error) {
    console.error(error)
  }
}

onMounted(() => {
  fetchOrders()
})
</script>

<style scoped>
.order-hall-container {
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
