<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import * as api from '../../apis/review'

const list = ref([])
const loading = ref(false)
const query = ref({ keyword: '', rating: '', goodsId: '', userId: '', page: 1, size: 10 })
const total = ref(0)
const detailVisible = ref(false)
const detail = ref({})

const fetchData = async () => {
  loading.value = true
  try {
    const params = { ...query.value }
    if (!params.rating) delete params.rating
    if (!params.goodsId) delete params.goodsId
    if (!params.userId) delete params.userId
    const res = await api.listGoodsReviews(params)
    const data = res.data || res
    list.value = (data.records || []).map(r => ({
      ...r,
      ratingText: r.rating ? `${r.rating}星` : '-',
      imagesArr: r.images ? (JSON.parse(r.images) || []) : [],
      tagsArr: r.tags ? r.tags.split(',').filter(Boolean) : []
    }))
    total.value = data.total || 0
  } catch (err) {
    ElMessage.error('获取评价列表失败')
  } finally {
    loading.value = false
  }
}

const handleView = async (row) => {
  try {
    const res = await api.getGoodsReviewDetail(row.id)
    const data = res.data || res
    detail.value = {
      ...data,
      imagesArr: data.images ? (JSON.parse(data.images) || []) : [],
      tagsArr: data.tags ? data.tags.split(',').filter(Boolean) : []
    }
    detailVisible.value = true
  } catch (err) {
    ElMessage.error('获取评价详情失败')
  }
}

const handleDelete = async (row) => {
  if (!confirm(`确定删除ID为 ${row.id} 的评价吗？`)) return
  try {
    await api.deleteGoodsReview(row.id)
    ElMessage.success('删除成功')
    await fetchData()
  } catch (err) {
    ElMessage.error('删除失败')
  }
}

onMounted(fetchData)
</script>

<template>
  <el-card class="page-card">
    <div style="display:flex; gap:12px; margin-bottom:12px; flex-wrap:wrap;">
      <el-input v-model="query.keyword" placeholder="搜索用户ID/商品ID/订单ID/内容" style="max-width:260px;" />
      <el-input v-model="query.goodsId" placeholder="商品ID" style="width:120px;" />
      <el-input v-model="query.userId" placeholder="用户ID" style="width:120px;" />
      <el-select v-model="query.rating" placeholder="评分" style="width:120px;">
        <el-option label="全部" value="" />
        <el-option label="5星" :value="5" />
        <el-option label="4星" :value="4" />
        <el-option label="3星" :value="3" />
        <el-option label="2星" :value="2" />
        <el-option label="1星" :value="1" />
      </el-select>
      <el-button type="primary" @click="fetchData">搜索</el-button>
    </div>
    <el-table :data="list" v-loading="loading">
      <el-table-column type="index" label="序号" width="80" />
      <el-table-column prop="id" label="评价ID" width="100" />
      <el-table-column prop="userId" label="用户ID" width="100" />
      <el-table-column prop="goodsId" label="商品ID" width="100" />
      <el-table-column prop="orderId" label="订单ID" width="100" />
      <el-table-column prop="ratingText" label="评分" width="100" />
      <el-table-column prop="comment" label="评价内容" min-width="300" show-overflow-tooltip />
      <el-table-column label="标签" width="180">
        <template #default="{ row }">
          <el-tag v-for="(tag, idx) in row.tagsArr" :key="idx" size="small" style="margin-right:4px;">
            {{ tag }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="图片" width="180">
        <template #default="{ row }">
          <div v-if="row.imagesArr && row.imagesArr.length" style="display:flex; gap:4px;">
            <el-image v-for="(img, idx) in row.imagesArr.slice(0, 3)" :key="idx"
                      :src="img" :preview-src-list="row.imagesArr"
                      :preview-teleported="true" :z-index="4000"
                      fit="cover" style="width:40px; height:40px; border-radius:4px;" />
          </div>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="createdTime" label="创建时间" width="180" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleView(row)">查看</el-button>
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

  <el-drawer v-model="detailVisible" size="520px" title="评价详情">
    <div style="line-height:28px;">
      <div><b>评价ID：</b>{{ detail.id }}</div>
      <div><b>用户ID：</b>{{ detail.userId || '-' }}</div>
      <div><b>商品ID：</b>{{ detail.goodsId || '-' }}</div>
      <div><b>订单ID：</b>{{ detail.orderId || '-' }}</div>
      <div><b>评分：</b>{{ detail.rating ? `${detail.rating}星` : '-' }}</div>
      <div><b>评价内容：</b>{{ detail.comment || '-' }}</div>
      <div v-if="detail.tagsArr && detail.tagsArr.length">
        <b>标签：</b>
        <el-tag v-for="(tag, idx) in detail.tagsArr" :key="idx" size="small" style="margin-right:4px;">
          {{ tag }}
        </el-tag>
      </div>
      <div v-if="detail.imagesArr && detail.imagesArr.length">
        <b>图片：</b>
        <div style="display:flex; gap:8px; flex-wrap:wrap; margin-top:8px;">
          <el-image v-for="(img, idx) in detail.imagesArr" :key="idx"
                    :src="img" :preview-src-list="detail.imagesArr"
                    :preview-teleported="true" :z-index="4000"
                    fit="cover" style="width:100px; height:100px; border-radius:6px;" />
        </div>
      </div>
      <div><b>创建时间：</b>{{ (detail.createdTime || '').toString().replace('T', ' ') }}</div>
    </div>
  </el-drawer>
</template>

