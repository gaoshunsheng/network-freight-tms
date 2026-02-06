<template>
  <div class="order-publish-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>发布货源</span>
        </div>
      </template>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
        <el-form-item label="发货地址" prop="startAddress">
          <el-input v-model="form.startAddress" placeholder="请输入发货地址" />
        </el-form-item>
        <el-form-item label="收货地址" prop="endAddress">
          <el-input v-model="form.endAddress" placeholder="请输入收货地址" />
        </el-form-item>
        <el-form-item label="货物名称" prop="goodsName">
          <el-input v-model="form.goodsName" placeholder="请输入货物名称" />
        </el-form-item>
        <el-form-item label="货物重量(吨)" prop="goodsWeight">
          <el-input-number v-model="form.goodsWeight" :precision="2" :step="0.1" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="运费(元)" prop="freightPrice">
          <el-input-number v-model="form.freightPrice" :precision="2" :step="100" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="订单类型" prop="orderType">
          <el-select v-model="form.orderType" placeholder="请选择订单类型">
            <el-option label="普通订单" :value="1" />
            <el-option label="加急订单" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="onSubmit">立即发布</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { publishOrder, type OrderPublishDTO } from '../../api/order'
import { useUserStore } from '../../store/user'
import { useRouter } from 'vue-router'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref<FormInstance>()

const form = reactive<OrderPublishDTO>({
  shipperId: userStore.userInfo.id,
  startAddress: '',
  endAddress: '',
  goodsName: '',
  goodsWeight: 0,
  freightPrice: 0,
  orderType: 1
})

const rules = reactive<FormRules>({
  startAddress: [{ required: true, message: '请输入发货地址', trigger: 'blur' }],
  endAddress: [{ required: true, message: '请输入收货地址', trigger: 'blur' }],
  goodsName: [{ required: true, message: '请输入货物名称', trigger: 'blur' }],
  goodsWeight: [{ required: true, message: '请输入货物重量', trigger: 'blur' }],
  freightPrice: [{ required: true, message: '请输入运费', trigger: 'blur' }]
})

const onSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        // Ensure shipperId is set from store just in case
        form.shipperId = userStore.userInfo.id
        await publishOrder(form)
        ElMessage.success('发布成功')
        router.push('/order/list')
      } catch (error) {
        console.error(error)
      }
    }
  })
}

const resetForm = () => {
  if (!formRef.value) return
  formRef.value.resetFields()
}
</script>

<style scoped>
.order-publish-container {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}
</style>
