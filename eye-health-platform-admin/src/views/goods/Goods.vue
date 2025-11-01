<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as api from '../../apis/goods'
import { uploadToMinio } from '../../apis/upload'
import { registerProduct, getProductInfo } from '../../utils/blockchain'
import { getMetaMaskAccount, isWeb3Supported } from '../../utils/wallet'
import { getTransactionUrl } from '../../config/contracts'

const list = ref([])
const loading = ref(false)
const query = ref({ keyword: '', category: '', page: 1, size: 10 })
const total = ref(0)
const drawerVisible = ref(false)
const editingId = ref(null)
const formRef = ref()
const walletAddress = ref('')
const isRegistering = ref(false)

// 区块链溯源详情
const traceDialogVisible = ref(false)
const traceInfo = ref(null)
const traceLoading = ref(false)
const currentTraceProduct = ref(null)

// 表单字段，新增区块链相关字段
const form = ref({
  name: '', categoryId: null, price: null, originalPrice: null, stock: 0, sales: 0,
  description: '', images: '', specifications: '', usageMethod: '', precautions: '',
  traceCode: '', status: 1,
  // 区块链相关字段
  productId: '', // 产品ID（用于区块链）
  manufacturer: '', // 制造商
  batchNumber: '', // 批次号
  productionDate: '', // 生产日期
  expiryDate: '', // 过期日期
  blockchainRegistered: false // 是否已注册到区块链
})
const imageList = ref([]) // 当前编辑的图片数组（url 列表）

// 检查是否有钱包连接
const hasWallet = computed(() => {
  return walletAddress.value !== ''
})

// 检查是否可以注册到区块链
const canRegisterToBlockchain = computed(() => {
  return !editingId.value && // 只有新增时可以注册
         form.value.productId &&
         form.value.name &&
         form.value.manufacturer &&
         form.value.batchNumber &&
         form.value.productionDate &&
         form.value.expiryDate &&
         walletAddress.value
})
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

const openCreate = async () => {
  editingId.value = null
  form.value = { 
    name: '', categoryId: null, price: null, originalPrice: null, stock: 0, sales: 0,
    description: '', images: '', specifications: '', usageMethod: '', precautions: '', 
    traceCode: '', status: 1,
    productId: '', manufacturer: '', batchNumber: '', productionDate: '', expiryDate: '',
    blockchainRegistered: false
  }
  imageList.value = []
  
  // 检查钱包连接
  await checkWallet()
  
  drawerVisible.value = true
}
const openEdit = async (row) => {
  const res = await api.getGoodsDetail(row.id)
  const d = res.data || res
  editingId.value = row.id
  form.value = { ...d }
  // 解析已有图片为数组
  imageList.value = getImages(d.images)
  drawerVisible.value = true
}
const submit = async () => {
  try {
    const data = { ...form.value }
    // 将图片数组写入 images（JSON 数组字符串），后端也可直接接收数组
    data.images = JSON.stringify(imageList.value)
    
    // 处理区块链字段：如果有区块链信息，一起在创建时保存
    if (form.value.productId && form.value.manufacturer && form.value.batchNumber) {
      // 将区块链信息添加到创建数据中
      data.productId = form.value.productId
      data.manufacturer = form.value.manufacturer
      data.batchNumber = form.value.batchNumber
      data.traceCode = form.value.productId // 溯源码使用产品ID
      
      if (form.value.productionDate) {
        // 将日期字符串转换为Unix时间戳
        data.productionDate = Math.floor(new Date(form.value.productionDate).getTime() / 1000)
      }
      if (form.value.expiryDate) {
        // 将日期字符串转换为Unix时间戳
        data.expiryDate = Math.floor(new Date(form.value.expiryDate).getTime() / 1000)
      }
      
      // blockchainRegistered 和 blockchainTxHash 在注册成功后更新
      data.blockchainRegistered = 0 // 初始状态为未注册
    }
    
    if (editingId.value) {
      await api.updateGoods(editingId.value, data)
      ElMessage.success('商品更新成功')
    } else {
      // 新增商品：如果填写了区块链信息，先保存基本信息，然后保存区块链信息
      const savedGoods = await api.createGoods(data)
      
      // 多种方式尝试获取 goodsId
      let goodsId = null
      
      // 先尝试直接获取
      if (savedGoods?.data?.id) {
        goodsId = savedGoods.data.id
      } else if (savedGoods?.id) {
        goodsId = savedGoods.id
      } else if (savedGoods?.data && typeof savedGoods.data === 'object') {
        // 如果 data 是 Goods 对象，直接取 id
        goodsId = savedGoods.data.id
      }
      
      // 如果还没获取到，尝试深层解析
      if (!goodsId) {
        // 尝试从嵌套的 data.data.id 获取
        if (savedGoods?.data?.data?.id) {
          goodsId = savedGoods.data.data.id
        }
        // 尝试从返回的 Goods 对象本身获取
        else if (savedGoods?.data && savedGoods.data instanceof Object) {
          // 遍历 data 对象的属性查找 id
          for (const key in savedGoods.data) {
            if (key === 'id' && savedGoods.data[key]) {
              goodsId = savedGoods.data[key]
              break
            }
          }
        }
      }
      
      console.log('创建商品返回结果:', savedGoods)
      console.log('解析得到的 goodsId:', goodsId)
      
      if (!goodsId) {
        // 如果返回错误，检查是否是数据库字段问题
        if (savedGoods?.code === 500) {
          ElMessage.error('创建商品失败：' + (savedGoods.message || '系统异常，可能数据库字段未创建，请先执行SQL脚本更新数据库'))
          console.error('创建商品失败，返回数据:', savedGoods)
          drawerVisible.value = false
          await fetchData()
          return
        } else {
          ElMessage.error('无法获取商品ID，请刷新页面重试')
          console.error('无法获取商品ID，返回数据:', savedGoods)
          drawerVisible.value = false
          await fetchData()
          return
        }
      }
      
      // 注意：区块链基本信息已经在创建时一起保存了，这里只需要在注册成功后更新交易哈希和注册状态
      
      // 如果填写了区块链信息且钱包已连接，注册到区块链
      if (form.value.productId && walletAddress.value && canRegisterToBlockchain.value) {
        try {
          ElMessage.info('正在注册到区块链...')
          await registerToBlockchain(goodsId)
        } catch (error) {
          console.error('区块链注册失败:', error)
          ElMessage.warning('商品已创建，区块链信息已保存，但区块链注册失败：' + (error.message || '未知错误'))
        }
      } else {
        ElMessage.success('商品创建成功' + (form.value.productId ? '（区块链信息已保存）' : ''))
      }
    }
    
    drawerVisible.value = false
    await fetchData()
  } catch (error) {
    console.error('保存商品失败:', error)
    ElMessage.error(error.message || '保存失败')
  }
}

// 注册产品到区块链
const registerToBlockchain = async (goodsId) => {
  // 验证 goodsId
  if (!goodsId) {
    throw new Error('商品ID不存在，无法保存区块链数据')
  }
  
  console.log('开始注册到区块链，goodsId:', goodsId)
  
  if (!form.value.productId || !form.value.manufacturer || !form.value.batchNumber) {
    throw new Error('请填写完整的产品区块链信息（产品ID、制造商、批次号）')
  }
  
  if (!form.value.productionDate || !form.value.expiryDate) {
    throw new Error('请填写生产日期和过期日期')
  }
  
  // 转换日期为Unix时间戳
  const productionTimestamp = Math.floor(new Date(form.value.productionDate).getTime() / 1000)
  const expiryTimestamp = Math.floor(new Date(form.value.expiryDate).getTime() / 1000)
  
  if (expiryTimestamp <= productionTimestamp) {
    throw new Error('过期日期必须晚于生产日期')
  }
  
  isRegistering.value = true
  
  try {
    const result = await registerProduct(
      form.value.productId,
      form.value.name || form.value.productName,
      form.value.manufacturer,
      form.value.batchNumber,
      productionTimestamp,
      expiryTimestamp
    )
    
    ElMessage.success('产品已成功注册到区块链！交易哈希: ' + result.txHash.slice(0, 10) + '...')
    
    // 更新数据库：保存区块链相关信息
    if (goodsId) {
      const blockchainData = {
        traceCode: form.value.productId, // 溯源码使用产品ID
        productId: form.value.productId,
        manufacturer: form.value.manufacturer,
        batchNumber: form.value.batchNumber,
        productionDate: productionTimestamp,
        expiryDate: expiryTimestamp,
        blockchainTxHash: result.txHash,
        blockchainRegistered: 1
      }
      
      console.log('准备保存区块链数据到数据库:', {
        goodsId,
        blockchainData
      })
      
      try {
        const updateResult = await api.updateGoods(goodsId, blockchainData)
        console.log('区块链数据保存结果:', updateResult)
        
        // 检查更新是否成功
        if (updateResult && (updateResult.code === 200 || updateResult.data)) {
          ElMessage.success('区块链数据已保存到数据库')
        } else {
          throw new Error('更新返回结果异常')
        }
      } catch (updateError) {
        console.error('保存区块链数据到数据库失败:', {
          error: updateError,
          message: updateError.message,
          response: updateError.response,
          status: updateError.response?.status,
          data: updateError.response?.data
        })
        
        // 显示更详细的错误信息
        const errorMsg = updateError.response?.data?.message || 
                        updateError.message || 
                        '未知错误'
        
        ElMessage.error({
          message: '区块链注册成功，但保存到数据库失败：' + errorMsg,
          duration: 5000,
          showClose: true
        })
        
        // 提供重试选项
        try {
          await ElMessageBox.confirm(
            '区块链注册已成功，但数据库保存失败。是否重试保存？\n\n错误信息：' + errorMsg,
            '数据库保存失败',
            {
              confirmButtonText: '重试',
              cancelButtonText: '取消',
              type: 'warning'
            }
          )
          
          // 用户选择重试
          const retryResult = await api.updateGoods(goodsId, blockchainData)
          if (retryResult && (retryResult.code === 200 || retryResult.data)) {
            ElMessage.success('重试保存成功！')
          }
        } catch (retryError) {
          // 用户取消或重试失败
          if (retryError !== 'cancel') {
            console.error('重试保存失败:', retryError)
          }
        }
      }
    } else {
      console.warn('goodsId 不存在，无法保存区块链数据')
      ElMessage.warning('商品ID不存在，无法保存区块链数据')
    }
    
    form.value.blockchainRegistered = true
    form.value.blockchainTxHash = result.txHash
    return result
  } catch (error) {
    console.error('区块链注册失败:', error)
    throw error
  } finally {
    isRegistering.value = false
  }
}
const handleDelete = async (row) => {
  if (confirm(`确定删除「${row.name}」吗？`)) {
    await api.deleteGoods(row.id)
    await fetchData()
  }
}

// 查看区块链溯源详情
const viewTraceInfo = async (row) => {
  if (!row.productId) {
    ElMessage.warning('该商品未设置产品ID，无法查询区块链溯源信息')
    return
  }
  
  currentTraceProduct.value = row
  traceDialogVisible.value = true
  traceInfo.value = null
  traceLoading.value = true
  
  try {
    // 先从数据库获取基本信息
    const dbInfo = {
      productId: row.productId,
      manufacturer: row.manufacturer,
      batchNumber: row.batchNumber,
      productionDate: row.productionDate,
      expiryDate: row.expiryDate,
      blockchainTxHash: row.blockchainTxHash,
      blockchainRegistered: row.blockchainRegistered
    }
    
    // 如果已注册到区块链，从区块链获取详细信息
    if (row.blockchainRegistered === 1 && row.productId) {
      try {
        const blockchainInfo = await getProductInfo(row.productId)
        traceInfo.value = {
          ...dbInfo,
          blockchainInfo: blockchainInfo.productInfo,
          supplyChainSteps: blockchainInfo.steps,
          isValid: blockchainInfo.productInfo.isValid,
          fromBlockchain: true
        }
      } catch (blockchainError) {
        console.error('从区块链获取信息失败:', blockchainError)
        // 如果区块链查询失败，只显示数据库信息
        traceInfo.value = {
          ...dbInfo,
          fromBlockchain: false,
          blockchainError: blockchainError.message || '无法连接区块链'
        }
      }
    } else {
      // 未注册到区块链，只显示数据库信息
      traceInfo.value = {
        ...dbInfo,
        fromBlockchain: false
      }
    }
  } catch (error) {
    console.error('获取溯源信息失败:', error)
    ElMessage.error('获取溯源信息失败：' + (error.message || '未知错误'))
    traceInfo.value = null
  } finally {
    traceLoading.value = false
  }
}

// 格式化日期时间戳
const formatDate = (timestamp) => {
  if (!timestamp) return '-'
  return new Date(timestamp * 1000).toLocaleString('zh-CN')
}

// 上传相关
const uploadHeaders = { }
const handleUpload = async (options) => {
  const fd = new FormData()
  fd.append('file', options.file)
  const res = await uploadToMinio(fd)
  const resp = res?.data ?? res
  let url = ''
  if (typeof resp === 'string') {
    url = resp
  } else if (typeof resp?.data === 'string') {
    url = resp.data
  } else {
    url = resp?.url || resp?.data?.url || resp?.data?.path || ''
  }
  if (url) imageList.value.push(url)
  options.onSuccess?.(resp)
}
const removeImageAt = (idx) => { imageList.value.splice(idx, 1) }
const getCover = (images) => {
  if (!images) return ''
  // 兼容 JSON 数组 / 逗号分隔 / 单一字符串
  try {
    const arr = JSON.parse(images)
    if (Array.isArray(arr) && arr.length) return arr[0]
  } catch {}
  if (typeof images === 'string') {
    const parts = images.split(',').map(s => s.trim()).filter(Boolean)
    return parts[0] || images
  }
  return ''
}
const getImages = (images) => {
  if (!images) return []
  try { const arr = JSON.parse(images); if (Array.isArray(arr)) return arr.filter(Boolean) } catch {}
  if (typeof images === 'string') return images.split(',').map(s => s.trim()).filter(Boolean)
  return []
}
const categoryText = (id) => {
  // 若后端仅返回 categoryId，这里做一个简单映射；未知则展示原值
  const map = {
    1: '营养补充剂',
    2: '护眼设备',
    3: '眼药水',
    4: '护理用品',
    5: '其他'
  }
  return map[id] || id || '-'
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await api.listGoods({ ...query.value })
    const data = res.data || res
    const records = data.records || []
    list.value = records.map(r => ({ 
      ...r,
      cover: getCover(r.images),
      imagesArr: getImages(r.images),
      categoryText: categoryText(r.categoryId),
      statusText: (r.status === 1 || r.status === '1') ? '上架' : '下架',
      // 区块链状态
      blockchainStatus: r.blockchainRegistered === 1 ? '已注册' : (r.productId ? '未注册' : '-'),
      blockchainStatusType: r.blockchainRegistered === 1 ? 'success' : (r.productId ? 'warning' : 'info')
    }))
    total.value = data.total || 0
  } finally { loading.value = false }
}
onMounted(async () => {
  await fetchData()
  // 检查钱包连接
  await checkWallet()
})
</script>

<template>
  <el-card class="page-card">
    <div style="display:flex; gap:12px; margin-bottom:12px;">
      <el-input v-model="query.keyword" placeholder="搜索商品名称/编号" style="max-width:280px;" />
      <el-select v-model="query.category" placeholder="分类" style="width:160px;">
        <el-option label="全部" value=""/>
        <el-option label="营养补充剂" value="supplement"/>
        <el-option label="护眼设备" value="equipment"/>
        <el-option label="眼药水" value="medicine"/>
      </el-select>
      <el-button type="primary" @click="fetchData">搜索</el-button>
      <el-button type="success" @click="openCreate">新增商品</el-button>
    </div>
    <el-table :data="list" v-loading="loading">
      <el-table-column  type="index" label="序号" width="80" />

      <el-table-column label="图片" width="220">
        <template #default="{ row }">
          <div style="display:flex; gap:6px; align-items:center;">
            <template v-if="row.imagesArr && row.imagesArr.length">
              <el-image v-for="(img, idx) in row.imagesArr.slice(0,3)" :key="idx"
                        :src="img" :preview-src-list="row.imagesArr"
                        :preview-teleported="true" :z-index="4000"
                        fit="cover" style="width:56px; height:56px; border-radius:6px;"/>
            </template>
            <div v-else style="width:56px; height:56px; background:#f2f3f5; border-radius:6px;"></div>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="name" label="商品名称" />
      <el-table-column prop="categoryText" label="分类" width="140" />
      <el-table-column label="价格" width="120">
        <template #default="{ row }">¥{{ row.price }}</template>
      </el-table-column>
      <el-table-column prop="stock" label="库存" width="100" />
      <el-table-column prop="sales" label="销量" width="100" />
      <el-table-column prop="description" label="描述" min-width="240" show-overflow-tooltip />
      <el-table-column prop="usageMethod" label="使用方法" min-width="180" show-overflow-tooltip />
      <el-table-column prop="traceCode" label="溯源码" width="160" show-overflow-tooltip />
      <el-table-column label="区块链状态" width="120">
        <template #default="{ row }">
          <el-tag :type="row.blockchainStatusType" size="small">
            {{ row.blockchainStatus }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="statusText" label="上架" width="100" />
      <el-table-column prop="createdTime" label="创建时间" width="180" />
      <el-table-column label="操作" width="280">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="success" @click="viewTraceInfo(row)" v-if="row.productId">
            溯源详情
          </el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div style="display:flex; justify-content:flex-end; margin-top:12px;">
      <el-pagination
        background
        layout="prev, pager, next"
        :total="total"
        :page-size="query.size"
        v-model:current-page="query.page"
        @current-change="fetchData"
      />
    </div>
  </el-card>

  <el-drawer v-model="drawerVisible" size="620px" :title="editingId ? '编辑商品' : '新增商品'">
    <el-form ref="formRef" :model="form" label-width="96px">
      <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
      <el-form-item label="分类ID"><el-input v-model.number="form.categoryId" /></el-form-item>
      <el-form-item label="价格"><el-input v-model.number="form.price" /></el-form-item>
      <el-form-item label="原价"><el-input v-model.number="form.originalPrice" /></el-form-item>
      <el-form-item label="库存"><el-input v-model.number="form.stock" /></el-form-item>
      <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item>
      <el-form-item label="商品图片">
        <el-upload
          class="upload-block"
          :http-request="handleUpload"
          :headers="uploadHeaders"
          list-type="picture-card"
          :show-file-list="false">
          <div>上传</div>
        </el-upload>
        <div style="display:flex; flex-wrap:wrap; gap:8px;">
          <div v-for="(url,idx) in imageList" :key="idx" style="position:relative;">
            <img :src="url" style="width:92px; height:92px; object-fit:cover; border-radius:6px;"/>
            <el-icon style="position:absolute; right:4px; top:4px; cursor:pointer; color:#f56c6c;" @click="removeImageAt(idx)">
              <i class="el-icon-close"></i>
            </el-icon>
          </div>
        </div>
      </el-form-item>
      <el-form-item label="描述"><el-input v-model="form.description" type="textarea" /></el-form-item>
      <el-form-item label="使用方法"><el-input v-model="form.usageMethod" type="textarea" /></el-form-item>
      <el-form-item label="注意事项"><el-input v-model="form.precautions" type="textarea" /></el-form-item>
      <el-form-item label="溯源码"><el-input v-model="form.traceCode" placeholder="自动生成或手动输入" /></el-form-item>
      
      <!-- 区块链注册区域 -->
      <el-divider>区块链产品注册（可选）</el-divider>
      
      <!-- 钱包状态 -->
      <el-form-item v-if="!hasWallet" label="钱包连接">
        <el-alert type="info" :closable="false">
          <template #default>
            <span>未检测到钱包连接。如果已使用钱包登录，将自动使用该钱包地址进行区块链注册。</span>
          </template>
        </el-alert>
      </el-form-item>
      <el-form-item v-else label="当前钱包">
        <el-tag type="success">{{ walletAddress.slice(0, 10) }}...{{ walletAddress.slice(-8) }}</el-tag>
      </el-form-item>
      
      <el-form-item label="产品ID *" v-if="!editingId">
        <el-input v-model="form.productId" placeholder="如：EYE-2025-001" />
        <div style="font-size:12px; color:#999; margin-top:4px;">产品唯一标识，用于区块链注册</div>
      </el-form-item>
      
      <el-form-item label="制造商 *" v-if="!editingId">
        <el-input v-model="form.manufacturer" placeholder="如：某某制药有限公司" />
      </el-form-item>
      
      <el-form-item label="批次号 *" v-if="!editingId">
        <el-input v-model="form.batchNumber" placeholder="如：BATCH-2025-001" />
      </el-form-item>
      
      <el-form-item label="生产日期 *" v-if="!editingId">
        <el-date-picker
          v-model="form.productionDate"
          type="date"
          placeholder="选择生产日期"
          value-format="YYYY-MM-DD"
          style="width:100%"
        />
      </el-form-item>
      
      <el-form-item label="过期日期 *" v-if="!editingId">
        <el-date-picker
          v-model="form.expiryDate"
          type="date"
          placeholder="选择过期日期"
          value-format="YYYY-MM-DD"
          style="width:100%"
        />
      </el-form-item>
      
      <el-form-item v-if="!editingId && form.productId && form.manufacturer && form.batchNumber && form.productionDate && form.expiryDate && hasWallet">
        <el-alert type="success" :closable="false">
          <template #default>
            <span>✅ 区块链信息完整，保存时将自动注册到区块链</span>
          </template>
        </el-alert>
      </el-form-item>
      
      <div style="text-align:right; margin-top:8px;">
        <el-button @click="drawerVisible=false">取消</el-button>
        <el-button 
          type="primary" 
          @click="submit"
          :loading="isRegistering"
        >
          {{ isRegistering ? '注册中...' : editingId ? '保存' : '保存并注册' }}
        </el-button>
      </div>
    </el-form>
  </el-drawer>

  <!-- 区块链溯源详情对话框 -->
  <el-dialog 
    v-model="traceDialogVisible" 
    title="区块链产品溯源详情" 
    width="800px"
    :close-on-click-modal="false"
  >
    <div v-loading="traceLoading">
      <template v-if="traceInfo">
        <!-- 数据库信息 -->
        <el-card shadow="never" style="margin-bottom: 20px;">
          <template #header>
            <div style="display: flex; align-items: center; gap: 8px;">
              <span>📦 产品基本信息</span>
              <el-tag v-if="traceInfo.blockchainRegistered === 1" type="success" size="small">已注册到区块链</el-tag>
              <el-tag v-else-if="traceInfo.productId" type="warning" size="small">未注册到区块链</el-tag>
            </div>
          </template>
          
          <el-descriptions :column="2" border>
            <el-descriptions-item label="产品ID">{{ traceInfo.productId || '-' }}</el-descriptions-item>
            <el-descriptions-item label="制造商">{{ traceInfo.manufacturer || '-' }}</el-descriptions-item>
            <el-descriptions-item label="批次号">{{ traceInfo.batchNumber || '-' }}</el-descriptions-item>
            <el-descriptions-item label="产品名称">{{ currentTraceProduct?.name || '-' }}</el-descriptions-item>
            <el-descriptions-item label="生产日期">
              {{ formatDate(traceInfo.productionDate) }}
            </el-descriptions-item>
            <el-descriptions-item label="过期日期">
              {{ formatDate(traceInfo.expiryDate) }}
            </el-descriptions-item>
            <el-descriptions-item label="区块链交易哈希" v-if="traceInfo.blockchainTxHash">
              <a 
                :href="getTransactionUrl(traceInfo.blockchainTxHash)" 
                target="_blank"
                style="color: #409eff; text-decoration: none;"
              >
                {{ traceInfo.blockchainTxHash.slice(0, 10) }}...{{ traceInfo.blockchainTxHash.slice(-8) }}
                <el-icon style="vertical-align: middle;"><i class="el-icon-link"></i></el-icon>
              </a>
            </el-descriptions-item>
          </el-descriptions>
        </el-card>

        <!-- 区块链信息（如果已注册） -->
        <el-card shadow="never" v-if="traceInfo.fromBlockchain && traceInfo.blockchainInfo">
          <template #header>
            <div style="display: flex; align-items: center; gap: 8px;">
              <span>🔗 区块链验证信息</span>
              <el-tag :type="traceInfo.isValid ? 'success' : 'danger'" size="small">
                {{ traceInfo.isValid ? '产品有效' : '产品无效' }}
              </el-tag>
            </div>
          </template>
          
          <el-descriptions :column="2" border>
            <el-descriptions-item label="注册地址">
              <span style="font-family: monospace; font-size: 12px;">
                {{ traceInfo.blockchainInfo.registrar || '-' }}
              </span>
            </el-descriptions-item>
            <el-descriptions-item label="产品有效性">
              <el-tag :type="traceInfo.blockchainInfo.isValid ? 'success' : 'danger'">
                {{ traceInfo.blockchainInfo.isValid ? '有效' : '无效' }}
              </el-tag>
            </el-descriptions-item>
          </el-descriptions>

          <!-- 供应链步骤 -->
          <div v-if="traceInfo.supplyChainSteps && traceInfo.supplyChainSteps.length > 0" style="margin-top: 20px;">
            <h4 style="margin-bottom: 12px;">📋 供应链追踪记录</h4>
            <el-timeline>
              <el-timeline-item 
                v-for="(step, index) in traceInfo.supplyChainSteps" 
                :key="index"
                :timestamp="formatDate(step.timestamp)"
                placement="top"
              >
                <el-card>
                  <h4>{{ step.stepName }}</h4>
                  <p><strong>位置：</strong>{{ step.location }}</p>
                  <p><strong>操作员：</strong>{{ step.operator }}</p>
                  <p v-if="step.notes"><strong>备注：</strong>{{ step.notes }}</p>
                </el-card>
              </el-timeline-item>
            </el-timeline>
          </div>
          <el-empty v-else description="暂无供应链追踪记录" :image-size="100" />
        </el-card>

        <!-- 未注册提示 -->
        <el-alert 
          v-else-if="!traceInfo.fromBlockchain && traceInfo.productId"
          type="warning" 
          :closable="false"
          style="margin-top: 20px;"
        >
          <template #title>
            <span>⚠️ 产品未注册到区块链</span>
          </template>
          <template #default>
            <p>该产品已填写区块链信息，但尚未注册到区块链。</p>
            <p>如需注册，请在编辑商品时使用钱包连接并完成区块链注册。</p>
          </template>
        </el-alert>

        <!-- 区块链查询错误 -->
        <el-alert 
          v-if="traceInfo.blockchainError"
          type="error" 
          :closable="false"
          style="margin-top: 20px;"
        >
          <template #title>
            <span>❌ 区块链查询失败</span>
          </template>
          <template #default>
            <p>无法从区块链获取详细信息：{{ traceInfo.blockchainError }}</p>
            <p>以上显示的是数据库中的信息。</p>
          </template>
        </el-alert>
      </template>

      <el-empty v-else-if="!traceLoading" description="暂无溯源信息" :image-size="100" />
    </div>

    <template #footer>
      <el-button @click="traceDialogVisible = false">关闭</el-button>
    </template>
  </el-dialog>
</template>

