<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import * as api from '../../apis/chat'

const activeTab = ref('sessions')
const sessions = ref([])
const histories = ref([])
const loading = ref(false)
const sessionQuery = ref({ keyword: '', userId: '', sessionType: '', page: 1, size: 10 })
const historyQuery = ref({ sessionId: '', userId: '', messageType: '', keyword: '', page: 1, size: 10 })
const sessionTotal = ref(0)
const historyTotal = ref(0)
const detailVisible = ref(false)
const detail = ref({})
const sessionHistories = ref([])
const sessionHistoriesVisible = ref(false)
const currentSessionId = ref(null)

const sessionTypeMap = {
  chat: '普通聊天',
  advice: '健康建议',
  vision: '视力检测',
  analysis: '健康分析'
}

const messageTypeMap = {
  user: '用户',
  ai: 'AI助手'
}

const fetchSessions = async () => {
  loading.value = true
  try {
    const params = { ...sessionQuery.value }
    if (!params.userId) delete params.userId
    if (!params.sessionType) delete params.sessionType
    const res = await api.listChatSessions(params)
    const data = res.data || res
    sessions.value = (data.records || []).map(r => ({
      ...r,
      sessionTypeText: sessionTypeMap[r.sessionType] || r.sessionType,
      lastMessageTimeText: r.lastMessageTime ? new Date(r.lastMessageTime).toLocaleString() : '-'
    }))
    sessionTotal.value = data.total || 0
  } catch (err) {
    ElMessage.error('获取会话列表失败')
  } finally {
    loading.value = false
  }
}

const fetchHistories = async () => {
  loading.value = true
  try {
    const params = { ...historyQuery.value }
    if (!params.sessionId) delete params.sessionId
    if (!params.userId) delete params.userId
    if (!params.messageType) delete params.messageType
    const res = await api.listChatHistories(params)
    const data = res.data || res
    histories.value = (data.records || []).map(r => ({
      ...r,
      messageTypeText: messageTypeMap[r.messageType] || r.messageType,
      createdTimeText: r.createdTime ? new Date(r.createdTime).toLocaleString() : '-'
    }))
    historyTotal.value = data.total || 0
  } catch (err) {
    ElMessage.error('获取聊天记录失败')
  } finally {
    loading.value = false
  }
}

const handleViewSession = async (row) => {
  try {
    const res = await api.getChatSessionDetail(row.id)
    const data = res.data || res
    detail.value = {
      ...data,
      sessionTypeText: sessionTypeMap[data.sessionType] || data.sessionType,
      lastMessageTimeText: data.lastMessageTime ? new Date(data.lastMessageTime).toLocaleString() : '-'
    }
    detailVisible.value = true
  } catch (err) {
    ElMessage.error('获取会话详情失败')
  }
}

const handleViewSessionHistories = async (sessionId) => {
  currentSessionId.value = sessionId
  try {
    const res = await api.getHistoriesBySession(sessionId, { page: 1, size: 100 })
    const data = res.data || res
    sessionHistories.value = (data.records || []).map(r => ({
      ...r,
      messageTypeText: messageTypeMap[r.messageType] || r.messageType,
      createdTimeText: r.createdTime ? new Date(r.createdTime).toLocaleString() : '-'
    }))
    sessionHistoriesVisible.value = true
  } catch (err) {
    ElMessage.error('获取会话聊天记录失败')
  }
}

const handleDeleteSession = async (row) => {
  if (!confirm(`确定删除会话「${row.title || row.id}」吗？`)) return
  try {
    await api.deleteChatSession(row.id)
    ElMessage.success('删除成功')
    await fetchSessions()
  } catch (err) {
    ElMessage.error('删除失败')
  }
}

const handleViewHistory = async (row) => {
  try {
    const res = await api.getChatHistoryDetail(row.id)
    const data = res.data || res
    detail.value = {
      ...data,
      messageTypeText: messageTypeMap[data.messageType] || data.messageType,
      createdTimeText: data.createdTime ? new Date(data.createdTime).toLocaleString() : '-'
    }
    detailVisible.value = true
  } catch (err) {
    ElMessage.error('获取聊天记录详情失败')
  }
}

onMounted(() => {
  fetchSessions()
  fetchHistories()
})
</script>

<template>
  <el-card class="page-card">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="会话管理" name="sessions">
        <div style="display:flex; gap:12px; margin-bottom:12px; flex-wrap:wrap;">
          <el-input v-model="sessionQuery.keyword" placeholder="搜索会话标题/ID" style="max-width:260px;" />
          <el-input v-model="sessionQuery.userId" placeholder="用户ID" style="width:120px;" />
          <el-select v-model="sessionQuery.sessionType" placeholder="会话类型" style="width:140px;">
            <el-option label="全部" value="" />
            <el-option label="普通聊天" value="chat" />
            <el-option label="健康建议" value="advice" />
            <el-option label="视力检测" value="vision" />
            <el-option label="健康分析" value="analysis" />
          </el-select>
          <el-button type="primary" @click="fetchSessions">搜索</el-button>
        </div>
        <el-table :data="sessions" v-loading="loading">
          <el-table-column type="index" label="序号" width="80" />
          <el-table-column prop="id" label="会话ID" width="100" />
          <el-table-column prop="userId" label="用户ID" width="100" />
          <el-table-column prop="title" label="会话标题" min-width="200" show-overflow-tooltip />
          <el-table-column prop="sessionTypeText" label="类型" width="120" />
          <el-table-column prop="messageCount" label="消息数" width="100" />
          <el-table-column prop="lastMessageTimeText" label="最后消息时间" width="180" />
          <el-table-column prop="createdTime" label="创建时间" width="180" />
          <el-table-column label="操作" width="240" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="handleViewSession(row)">查看</el-button>
              <el-button link type="info" @click="handleViewSessionHistories(row.id)">聊天记录</el-button>
              <el-button link type="danger" @click="handleDeleteSession(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div style="display:flex; justify-content:flex-end; margin-top:12px;">
          <el-pagination
            background
            layout="prev, pager, next"
            :total="sessionTotal"
            :page-size="sessionQuery.size"
            v-model:current-page="sessionQuery.page"
            @current-change="fetchSessions"
          />
        </div>
      </el-tab-pane>

      <el-tab-pane label="聊天记录" name="histories">
        <div style="display:flex; gap:12px; margin-bottom:12px; flex-wrap:wrap;">
          <el-input v-model="historyQuery.keyword" placeholder="搜索消息内容" style="max-width:260px;" />
          <el-input v-model="historyQuery.sessionId" placeholder="会话ID" style="width:120px;" />
          <el-input v-model="historyQuery.userId" placeholder="用户ID" style="width:120px;" />
          <el-select v-model="historyQuery.messageType" placeholder="消息类型" style="width:120px;">
            <el-option label="全部" value="" />
            <el-option label="用户" value="user" />
            <el-option label="AI助手" value="ai" />
          </el-select>
          <el-button type="primary" @click="fetchHistories">搜索</el-button>
        </div>
        <el-table :data="histories" v-loading="loading">
          <el-table-column type="index" label="序号" width="80" />
          <el-table-column prop="id" label="记录ID" width="100" />
          <el-table-column prop="sessionId" label="会话ID" width="100" />
          <el-table-column prop="userId" label="用户ID" width="100" />
          <el-table-column prop="messageTypeText" label="类型" width="100" />
          <el-table-column prop="content" label="消息内容" min-width="400" show-overflow-tooltip />
          <el-table-column prop="createdTimeText" label="创建时间" width="180" />
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="handleViewHistory(row)">查看</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div style="display:flex; justify-content:flex-end; margin-top:12px;">
          <el-pagination
            background
            layout="prev, pager, next"
            :total="historyTotal"
            :page-size="historyQuery.size"
            v-model:current-page="historyQuery.page"
            @current-change="fetchHistories"
          />
        </div>
      </el-tab-pane>
    </el-tabs>
  </el-card>

  <el-drawer v-model="detailVisible" size="520px" title="详情">
    <div style="line-height:28px;">
      <div v-if="detail.id"><b>ID：</b>{{ detail.id }}</div>
      <div v-if="detail.userId"><b>用户ID：</b>{{ detail.userId }}</div>
      <div v-if="detail.sessionId"><b>会话ID：</b>{{ detail.sessionId }}</div>
      <div v-if="detail.title"><b>会话标题：</b>{{ detail.title }}</div>
      <div v-if="detail.sessionTypeText"><b>会话类型：</b>{{ detail.sessionTypeText }}</div>
      <div v-if="detail.messageTypeText"><b>消息类型：</b>{{ detail.messageTypeText }}</div>
      <div v-if="detail.messageCount"><b>消息数量：</b>{{ detail.messageCount }}</div>
      <div v-if="detail.content"><b>内容：</b><div style="white-space:pre-wrap; margin-top:8px;">{{ detail.content }}</div></div>
      <div v-if="detail.lastMessageTimeText"><b>最后消息时间：</b>{{ detail.lastMessageTimeText }}</div>
      <div v-if="detail.createdTime"><b>创建时间：</b>{{ (detail.createdTime || '').toString().replace('T', ' ') }}</div>
    </div>
  </el-drawer>

  <el-drawer v-model="sessionHistoriesVisible" size="600px" :title="`会话 ${currentSessionId} 的聊天记录`">
    <el-timeline>
      <el-timeline-item
        v-for="(item, idx) in sessionHistories"
        :key="idx"
        :timestamp="item.createdTimeText"
        placement="top"
      >
        <el-card>
          <div><b>{{ item.messageTypeText }}：</b></div>
          <div style="white-space:pre-wrap; margin-top:8px;">{{ item.content }}</div>
        </el-card>
      </el-timeline-item>
    </el-timeline>
  </el-drawer>
</template>

