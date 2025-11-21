<template>
  <div class="address-edit-container">
    <el-card shadow="never">
      <template #header>
        <h2>编辑地址</h2>
      </template>

      <el-form
        v-if="!loading"
        ref="formRef"
        :model="addressForm"
        :rules="rules"
        label-width="100px"
        label-position="top"
      >
        <el-form-item label="收货人" prop="name">
          <el-input v-model="addressForm.name" placeholder="请输入收货人姓名" />
        </el-form-item>

        <el-form-item label="手机号" prop="phone">
          <el-input v-model="addressForm.phone" placeholder="请输入手机号" />
        </el-form-item>

        <el-form-item label="所在地区" prop="region">
          <el-cascader
            v-model="addressForm.region"
            :options="regionOptions"
            placeholder="请选择省市区"
            style="width: 100%"
            @change="handleRegionChange"
          />
        </el-form-item>

        <el-form-item label="详细地址" prop="address">
          <el-input
            v-model="addressForm.address"
            type="textarea"
            :rows="3"
            placeholder="请输入详细地址，如街道、门牌号等"
          />
        </el-form-item>

        <el-form-item label="邮政编码" prop="postalCode">
          <el-input v-model="addressForm.postalCode" placeholder="请输入邮政编码（选填）" />
        </el-form-item>

        <el-form-item>
          <el-checkbox v-model="addressForm.isDefault">
            设为默认地址
          </el-checkbox>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">
            保存
          </el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>

      <el-skeleton v-else :rows="10" animated />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import addressApi from '@/apis/address'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const formRef = ref(null)
const loading = ref(false)
const submitting = ref(false)

const addressForm = reactive({
  id: null,
  name: '',
  phone: '',
  region: [],
  province: '',
  city: '',
  district: '',
  address: '',
  postalCode: '',
  isDefault: false
})

const rules = {
  name: [{ required: true, message: '请输入收货人姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  region: [{ required: true, message: '请选择所在地区', trigger: 'change' }],
  address: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
}

// 简化版省市区选项（实际应该从接口获取完整数据）
const regionOptions = ref([
  {
    value: '北京市',
    label: '北京市',
    children: [
      { value: '北京市', label: '北京市', children: [
        { value: '东城区', label: '东城区' },
        { value: '西城区', label: '西城区' },
        { value: '朝阳区', label: '朝阳区' },
        { value: '海淀区', label: '海淀区' },
      ]}
    ]
  },
  {
    value: '上海市',
    label: '上海市',
    children: [
      { value: '上海市', label: '上海市', children: [
        { value: '黄浦区', label: '黄浦区' },
        { value: '徐汇区', label: '徐汇区' },
      ]}
    ]
  },
  {
    value: '广东省',
    label: '广东省',
    children: [
      { value: '广州市', label: '广州市', children: [
        { value: '天河区', label: '天河区' },
        { value: '越秀区', label: '越秀区' },
      ]},
      { value: '深圳市', label: '深圳市', children: [
        { value: '南山区', label: '南山区' },
        { value: '福田区', label: '福田区' },
      ]}
    ]
  }
])

const loadAddress = async () => {
  const addressId = route.params.id
  if (!addressId) {
    ElMessage.error('地址ID无效')
    router.push('/address/manage')
    return
  }

  loading.value = true
  try {
    const response = await addressApi.getAddressById(addressId)
    if (response.code === 200 && response.data) {
      const addr = response.data
      addressForm.id = addr.id
      addressForm.name = addr.name || ''
      addressForm.phone = addr.phone || ''
      addressForm.province = addr.province || ''
      addressForm.city = addr.city || ''
      addressForm.district = addr.district || ''
      addressForm.address = addr.address || ''
      // postalCode 字段在实体类中不存在，所以不加载
      addressForm.isDefault = addr.isDefault === 1
      
      // 设置地区选择器值
      if (addr.province && addr.city && addr.district) {
        addressForm.region = [addr.province, addr.city, addr.district]
      }
    } else {
      ElMessage.error(response.message || '获取地址信息失败')
      router.push('/address/manage')
    }
  } catch (error) {
    ElMessage.error('加载失败，请稍后重试')
    router.push('/address/manage')
  } finally {
    loading.value = false
  }
}

const handleRegionChange = (value) => {
  if (value && value.length === 3) {
    addressForm.province = value[0]
    addressForm.city = value[1]
    addressForm.district = value[2]
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    if (!addressForm.region || addressForm.region.length !== 3) {
      ElMessage.warning('请选择完整的省市区')
      return
    }

    submitting.value = true
    try {
      const addressData = {
        id: addressForm.id,
        name: addressForm.name,
        phone: addressForm.phone,
        province: addressForm.province,
        city: addressForm.city,
        district: addressForm.district,
        address: addressForm.address,
        isDefault: addressForm.isDefault ? 1 : 0
      }
      // 移除 postalCode 字段，因为后端实体类中没有这个字段

      const response = await addressApi.updateAddress(addressData)
      if (response.code === 200) {
        ElMessage.success('更新地址成功')
        router.push('/address/manage')
      } else {
        ElMessage.error(response.message || '更新失败')
      }
    } catch (error) {
      ElMessage.error('更新失败，请稍后重试')
    } finally {
      submitting.value = false
    }
  })
}

onMounted(() => {
  if (!authStore.isAuthenticated) {
    router.push('/login')
    return
  }
  loadAddress()
})
</script>

<style scoped>
.address-edit-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.el-form {
  max-width: 600px;
  margin: 0 auto;
}

@media (max-width: 768px) {
  .address-edit-container {
    padding: 10px;
  }
}
</style>
