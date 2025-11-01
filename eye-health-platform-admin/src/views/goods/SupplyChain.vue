<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import * as api from '../../apis/goods'
import { addSupplyChainStep } from '../../utils/blockchain'
import { getMetaMaskAccount, isWeb3Supported } from '../../utils/wallet'

// 已注册到区块链的商品列表
const blockchainGoodsList = ref([])
const loading = ref(false)

// 选择的商品
const selectedGoods = ref(null)

// 表单数据
const form = ref({
  stepName: '',
  location: '',
  operator: '',
  notes: ''
})

// 钱包地址
const walletAddress = ref('')

// 添加状态
const isAdding = ref(false)

// 检查钱包连接
const checkWallet = async () => {
  if (isWeb3Supported()) {
    try {
      const account = await getMetaMaskAccount()
      walletAddress.value = account || ''
      if (account) {
        console.log('当前钱包地址:', account)
      }
    } catch (error) {
      console.log('未检测到已连接的钱包')
      walletAddress.value = ''
    }
  }
}

// 获取已注册到区块链的商品列表
const fetchBlockchainGoods = async () => {
  loading.value = true
  try {
    const res = await api.getBlockchainGoodsList()
    blockchainGoodsList.value = res.data || res || []
    
    if (blockchainGoodsList.value.length === 0) {
      ElMessage.warning('暂无已注册到区块链的商品，请先创建并注册商品')
    }
  } catch (error) {
    console.error('获取商品列表失败:', error)
    ElMessage.error('获取商品列表失败')
  } finally {
    loading.value = false
  }
}

// 提交表单 - 添加到区块链
const submit = async () => {
  // 验证表单
  if (!selectedGoods.value) {
    ElMessage.warning('请选择产品')
    return
  }
  
  if (!form.value.stepName || !form.value.location || !form.value.operator) {
    ElMessage.warning('请填写完整的环节信息（环节名称、位置、操作员）')
    return
  }
  
  if (!walletAddress.value) {
    ElMessage.warning('请连接钱包')
    return
  }
  
  const selected = blockchainGoodsList.value.find(g => g.id === selectedGoods.value)
  if (!selected || !selected.productId) {
    ElMessage.warning('所选商品没有产品ID')
    return
  }
  
  isAdding.value = true
  
  try {
    // 1. 先保存到数据库
    const stepData = {
      productId: selected.productId,
      stepName: form.value.stepName,
      location: form.value.location,
      operator: form.value.operator,
      notes: form.value.notes || '',
      walletAddress: walletAddress.value
    }
    
    ElMessage.info('正在保存到数据库...')
    const saveResult = await api.addSupplyChainStepData(stepData)
    const stepId = saveResult.data?.stepId || saveResult.stepId
    
    if (!stepId) {
      throw new Error('保存到数据库失败，未获取到环节ID')
    }
    
    ElMessage.success('已保存到数据库，正在添加到区块链...')
    
    // 2. 添加到区块链
    const blockchainResult = await addSupplyChainStep(
      selected.productId,
      form.value.stepName,
      form.value.location,
      form.value.operator,
      form.value.notes || ''
    )
    
    ElMessage.success('供应链环节已成功添加到区块链！交易哈希: ' + blockchainResult.txHash.slice(0, 10) + '...')
    
    // 3. 更新数据库中的区块链信息
    try {
      await api.updateSupplyChainStepBlockchain(stepId, {
        blockchainTxHash: blockchainResult.txHash,
        blockchainRegistered: 1
      })
      console.log('区块链信息已更新到数据库')
    } catch (updateError) {
      console.error('更新区块链信息到数据库失败:', updateError)
      ElMessage.warning('已添加到区块链，但更新数据库失败，请手动更新')
    }
    
    // 4. 重置表单
    form.value = {
      stepName: '',
      location: '',
      operator: '',
      notes: ''
    }
    selectedGoods.value = null
    
    ElMessage.success('添加成功！')
    
  } catch (error) {
    console.error('添加供应链环节失败:', error)
    ElMessage.error('添加失败：' + (error.message || '未知错误'))
  } finally {
    isAdding.value = false
  }
}

onMounted(async () => {
  await checkWallet()
  await fetchBlockchainGoods()
})
</script>

<template>
  <el-card class="page-card">
    <div style="margin-bottom: 24px;">
      <h2 style="margin: 0; display: flex; align-items: center; gap: 8px;">
        <el-icon style="font-size: 24px;"><i class="el-icon-link"></i></el-icon>
        <span>添加产品溯源环节</span>
      </h2>
      <p style="color: #666; margin-top: 8px; font-size: 14px;">
        为已注册到区块链的产品添加供应链追踪环节
      </p>
    </div>

    <el-form :model="form" label-width="120px" style="max-width: 800px;">
      <!-- 选择产品 -->
      <el-form-item label="选择产品 *" required>
        <el-select 
          v-model="selectedGoods" 
          placeholder="-- 请选择产品 --"
          style="width: 100%;"
          filterable
          @change="(val) => {
            const selected = blockchainGoodsList.find(g => g.id === val)
            if (selected) {
              console.log('已选择产品:', selected)
            }
          }"
        >
          <el-option
            v-for="goods in blockchainGoodsList"
            :key="goods.id"
            :label="`${goods.name} (${goods.productId})`"
            :value="goods.id"
          >
            <div style="display: flex; justify-content: space-between; align-items: center;">
              <span>{{ goods.name }}</span>
              <el-tag 
                v-if="goods.blockchainRegistered === 1" 
                type="success" 
                size="small"
                style="margin-left: 8px;"
              >
                已注册
              </el-tag>
            </div>
            <div style="font-size: 12px; color: #999; margin-top: 4px;">
              产品ID: {{ goods.productId }} | 制造商: {{ goods.manufacturer || '-' }} | 批次号: {{ goods.batchNumber || '-' }}
            </div>
          </el-option>
        </el-select>
        <div style="font-size: 12px; color: #999; margin-top: 4px;">
          只显示已注册到区块链的商品
        </div>
      </el-form-item>

      <!-- 钱包状态 -->
      <el-form-item label="钱包连接" v-if="!walletAddress">
        <el-alert type="warning" :closable="false">
          <template #default>
            <span>未检测到钱包连接。如果已使用钱包登录，将自动使用该钱包地址。</span>
          </template>
        </el-alert>
      </el-form-item>
      <el-form-item label="当前钱包" v-else>
        <el-tag type="success">{{ walletAddress.slice(0, 10) }}...{{ walletAddress.slice(-8) }}</el-tag>
      </el-form-item>

      <!-- 分割线 -->
      <el-divider>
        <span style="color: #999; font-size: 14px;">添加新环节</span>
      </el-divider>

      <!-- 环节名称 -->
      <el-form-item label="环节名称 *" required>
        <el-input
          v-model="form.stepName"
          placeholder="例如:原料采购、生产制造、质量检测、包装入库、发货配送等"
          clearable
        />
        <div style="font-size: 12px; color: #999; margin-top: 4px;">
          常用环节：原料采购、生产制造、质量检测、包装入库、发货配送
        </div>
      </el-form-item>

      <!-- 位置和操作员 -->
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="位置 *" required>
            <el-input
              v-model="form.location"
              placeholder="例如:北京市朝阳区XX仓库"
              clearable
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="操作员 *" required>
            <el-input
              v-model="form.operator"
              placeholder="例如:张三"
              clearable
            />
          </el-form-item>
        </el-col>
      </el-row>

      <!-- 备注信息 -->
      <el-form-item label="备注信息">
        <el-input
          v-model="form.notes"
          type="textarea"
          :rows="4"
          placeholder="可选:添加环节的详细信息"
          clearable
        />
      </el-form-item>

      <!-- 提交按钮 -->
      <el-form-item>
        <el-button 
          type="primary" 
          @click="submit"
          :loading="isAdding"
          :disabled="!selectedGoods || !form.stepName || !form.location || !form.operator || !walletAddress"
          style="width: 200px;"
        >
          <el-icon v-if="!isAdding" style="margin-right: 4px;"><i class="el-icon-link"></i></el-icon>
          {{ isAdding ? '添加中...' : '添加到区块链' }}
        </el-button>
      </el-form-item>
    </el-form>

    <!-- 提示信息 -->
    <el-alert 
      type="info" 
      :closable="false"
      style="margin-top: 24px;"
    >
      <template #title>
        <span>💡 使用说明</span>
      </template>
      <template #default>
        <div style="line-height: 1.8;">
          <p><strong>步骤：</strong></p>
          <ol style="margin: 8px 0; padding-left: 20px;">
            <li>选择已注册到区块链的产品</li>
            <li>填写环节信息（环节名称、位置、操作员）</li>
            <li>点击"添加到区块链"按钮</li>
            <li>系统会自动保存到数据库并注册到区块链</li>
          </ol>
          <p style="margin-top: 8px;">
            <strong>注意：</strong>环节信息会先保存到数据库，然后自动注册到区块链，确保数据完整性。
          </p>
        </div>
      </template>
    </el-alert>
  </el-card>
</template>

<style scoped>
.page-card {
  margin: 20px;
}
</style>

