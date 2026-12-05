<template>
  <div class="profile-page">
    <!-- 头部：用户信息 -->
    <section class="hero">
      <div class="avatar">
        <el-icon :size="36">
          <UserFilled/>
        </el-icon>
      </div>
      <h1>{{ userInfo.nickname || '未设置昵称' }}</h1>
      <p>{{ userInfo.phone || '未绑定手机号' }}</p>
    </section>

    <!-- 基本信息 -->
    <section class="section card">
      <div class="card-header">
        <h2>基本信息</h2>
        <div class="card-actions">
          <el-button link @click="handleEditInfo">编辑</el-button>
          <el-button link @click="openChangePassword">修改密码</el-button>
        </div>
      </div>
      <ul class="info-list">
        <li>
          <span class="label">用户名</span>
          <span class="value">{{ userInfo.username || '—' }}</span>
        </li>
        <li>
          <span class="label">昵称</span>
          <span class="value">{{ userInfo.nickname || '—' }}</span>
        </li>
        <li>
          <span class="label">手机号</span>
          <span class="value">{{ userInfo.phone || '—' }}</span>
        </li>
        <li>
          <span class="label">邮箱</span>
          <span class="value">{{ userInfo.email || '—' }}</span>
        </li>
      </ul>
    </section>

    <!-- Tab 切换 -->
    <section class="section">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <!-- 救援申请 -->
        <el-tab-pane label="救援申请" name="rescue">
          <div
              v-infinite-scroll="() => loadMore('rescue')"
              :infinite-scroll-disabled="isDisabled('rescue')"
              :infinite-scroll-distance="80"
              :infinite-scroll-immediate="false"
              class="scroll-container"
          >
            <div v-if="rescueList.length" class="record-list">
              <div v-for="item in rescueList" :key="item.id" class="record-card">
                <div class="record-body">
                  <div class="record-title">
                    <span class="name">{{ item.location }}</span>
                    <el-tag :type="rescueTagType(item.status)" size="small">
                      {{ rescueStatusText(item.status) }}
                    </el-tag>
                  </div>
                  <div class="record-meta">
                    <span>动物类型：{{ animalTypeText(item.animalType) }}</span>
                    <span>是否受伤：{{ injuredText(item.injured) }}</span>
                  </div>

                  <div v-if="hasRemark(item)" class="record-remark">
                    <span class="remark-label">审核备注：</span>
                    <span class="remark-text">{{ item.reviewRemark }}</span>
                  </div>

                  <div class="record-time">
                    提交于 {{ formatTime(item.createdAt) }}
                  </div>
                </div>
              </div>
            </div>
            <el-empty v-else-if="!rescueLoading" description="还没有救援申请"/>
            <div v-if="rescueLoading" class="load-status">正在加载…</div>
            <div v-else-if="rescueFinished && rescueList.length" class="load-status">没有更多了</div>
          </div>
        </el-tab-pane>

        <!-- 助养申请 -->
        <el-tab-pane label="助养申请" name="sponsorApply">
          <div
              v-infinite-scroll="() => loadMore('sponsorApply')"
              :infinite-scroll-disabled="isDisabled('sponsorApply')"
              :infinite-scroll-distance="80"
              :infinite-scroll-immediate="false"
              class="scroll-container"
          >
            <div v-if="sponsorApplyList.length" class="record-list">
              <div v-for="item in sponsorApplyList" :key="item.id" class="record-card">
                <div class="record-body">
                  <div class="record-title">
                    <span class="name">{{ item.applicantName }}</span>
                    <el-tag :type="applyTagType(item.status)" size="small">
                      {{ applyStatusText(item.status) }}
                    </el-tag>
                  </div>
                  <div class="record-meta">
                    <span>助养方案：{{ planText(item.plan) }}</span>
                    <span>合计金额：¥{{ item.totalAmount }}</span>
                  </div>

                  <div v-if="hasRemark(item)" class="record-remark">
                    <span class="remark-label">审核备注：</span>
                    <span class="remark-text">{{ item.reviewRemark }}</span>
                  </div>

                  <div class="record-time">
                    提交于 {{ formatTime(item.createdAt) }}
                  </div>

                  <div v-if="item.status === 'passed' && item.isPay !== 'paid'" class="record-actions">
                    <el-button
                        class="pay-btn"
                        size="small"
                        :loading="payingId === item.id"
                        @click="handlePay(item)"
                    >
                      立即支付
                    </el-button>
                  </div>
                </div>
              </div>
            </div>
            <el-empty v-else-if="!sponsorLoading" description="还没有助养申请"/>
            <div v-if="sponsorLoading" class="load-status">正在加载…</div>
            <div v-else-if="sponsorFinished && sponsorApplyList.length" class="load-status">没有更多了</div>
          </div>
        </el-tab-pane>

        <!-- 领养申请 -->
        <el-tab-pane label="领养申请" name="adoptionApply">
          <div
              v-infinite-scroll="() => loadMore('adoptionApply')"
              :infinite-scroll-disabled="isDisabled('adoptionApply')"
              :infinite-scroll-distance="80"
              :infinite-scroll-immediate="false"
              class="scroll-container"
          >
            <div v-if="adoptionApplyList.length" class="record-list">
              <div v-for="item in adoptionApplyList" :key="item.id" class="record-card">
                <div class="record-body">
                  <div class="record-title">
                    <span class="name">{{ item.applicantName }}</span>
                    <el-tag :type="applyTagType(item.status)" size="small">
                      {{ applyStatusText(item.status) }}
                    </el-tag>
                  </div>
                  <div class="record-meta">
                    <span>居住城市：{{ item.city || '—' }}</span>
                    <span>职业：{{ item.occupation || '—' }}</span>
                  </div>

                  <div v-if="hasRemark(item)" class="record-remark">
                    <span class="remark-label">审核备注：</span>
                    <span class="remark-text">{{ item.reviewRemark }}</span>
                  </div>

                  <div class="record-time">
                    提交于 {{ formatTime(item.createdAt) }}
                  </div>
                </div>
              </div>
            </div>
            <el-empty v-else-if="!adoptionLoading" description="还没有领养申请"/>
            <div v-if="adoptionLoading" class="load-status">正在加载…</div>
            <div v-else-if="adoptionFinished && adoptionApplyList.length" class="load-status">没有更多了</div>
          </div>
        </el-tab-pane>

        <!-- 救助站申请 -->
        <el-tab-pane label="救助站申请" name="stationApply">
          <div
              v-infinite-scroll="() => loadMore('stationApply')"
              :infinite-scroll-disabled="isDisabled('stationApply')"
              :infinite-scroll-distance="80"
              :infinite-scroll-immediate="false"
              class="scroll-container"
          >
            <div v-if="stationApplyList.length" class="order-list">
              <div v-for="item in stationApplyList" :key="item.id" class="order-card">
                <div class="order-top">
                  <span class="order-no">{{ item.name }}</span>
                  <el-tag :type="applyTagType(item.status)" size="small">
                    {{ applyStatusText(item.status) }}
                  </el-tag>
                </div>
                <div class="order-mid">
                  <div class="order-item">
                    <span class="label">模式</span>
                    <span>{{ modeText(item.mode) }}</span>
                  </div>
                  <div class="order-item">
                    <span class="label">城市</span>
                    <span>{{ item.city || '—' }}</span>
                  </div>
                  <div class="order-item">
                    <span class="label">提交时间</span>
                    <span>{{ formatTime(item.createdAt) }}</span>
                  </div>
                </div>

                <div v-if="hasRemark(item)" class="order-remark">
                  <span class="remark-label">审核备注：</span>
                  <span class="remark-text">{{ item.reviewRemark }}</span>
                </div>
              </div>
            </div>
            <el-empty v-else-if="!stationLoading" description="还没有救助站申请"/>
            <div v-if="stationLoading" class="load-status">正在加载…</div>
            <div v-else-if="stationFinished && stationApplyList.length" class="load-status">没有更多了</div>
          </div>
        </el-tab-pane>

        <!-- 我助养的 -->
        <el-tab-pane label="我助养的" name="mySponsor">
          <div
              v-infinite-scroll="() => loadMore('mySponsor')"
              :infinite-scroll-disabled="isDisabled('mySponsor')"
              :infinite-scroll-distance="80"
              :infinite-scroll-immediate="false"
              class="scroll-container"
          >
            <div v-if="mySponsorList.length" class="record-list">
              <div v-for="item in mySponsorList" :key="item.id" class="record-card">
                <div class="record-cover">
                  <!-- SponsorRelation 没有 animalCover，用占位图标 -->
                  <div class="cover-placeholder">
                    <el-icon :size="28"><Postcard /></el-icon>
                  </div>
                </div>
                <div class="record-body">
                  <div class="record-title">
                    <span class="name">动物 ID：{{ item.animalId }}</span>
                    <el-tag :type="sponsorTagType(item.status)" size="small">
                      {{ sponsorStatusText(item.status) }}
                    </el-tag>
                  </div>
                  <div class="record-meta">
                    <span>助养方案：{{ planText(item.plan) }}</span>
                    <span>每月 ¥{{ item.amount }}</span>
                  </div>
                  <div class="record-time">
                    开始于 {{ formatTime(item.startedAt) }}
                  </div>
                </div>
              </div>
            </div>
            <el-empty v-else-if="!mySponsorLoading" description="还没有助养的动物"/>
            <div v-if="mySponsorLoading" class="load-status">正在加载…</div>
            <div v-else-if="mySponsorFinished && mySponsorList.length" class="load-status">没有更多了</div>
          </div>
        </el-tab-pane>

        <!-- 我的订单 -->
        <el-tab-pane label="我的订单" name="order">
          <div
              v-infinite-scroll="() => loadMore('order')"
              :infinite-scroll-disabled="isDisabled('order')"
              :infinite-scroll-distance="80"
              :infinite-scroll-immediate="false"
              class="scroll-container"
          >
            <div v-if="orderList.length" class="order-list">
              <div v-for="item in orderList" :key="item.id" class="order-card">
                <div class="order-top">
                  <span class="order-no">订单号：{{ item.outTradeNo }}</span>
                  <el-tag :type="payTagType(item.status)" size="small">
                    {{ payStatusText(item.status) }}
                  </el-tag>
                </div>
                <div class="order-mid">
                  <div class="order-item">
                    <span class="label">用途</span>
                    <span>{{ item.subject }}</span>
                  </div>
                  <div class="order-item">
                    <span class="label">金额</span>
                    <span class="amount">¥{{ item.amount }}</span>
                  </div>
                  <div class="order-item">
                    <span class="label">时间</span>
                    <span>{{ formatTime(item.createdAt) }}</span>
                  </div>
                </div>
              </div>
            </div>
            <el-empty v-else-if="!orderLoading" description="还没有支付订单"/>
            <div v-if="orderLoading" class="load-status">正在加载…</div>
            <div v-else-if="orderFinished && orderList.length" class="load-status">没有更多了</div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </section>

    <!-- 编辑信息弹窗 -->
    <el-dialog
        v-model="editVisible"
        title="编辑个人信息"
        width="460px"
        align-center
        destroy-on-close
        class="edit-dialog"
    >
      <el-form
          ref="editFormRef"
          :model="editForm"
          :rules="editRules"
          label-position="top"
          class="edit-form"
      >
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="editForm.nickname" placeholder="请输入昵称" size="large"/>
        </el-form-item>

        <el-form-item label="手机号" prop="phone">
          <el-input v-model="editForm.phone" placeholder="请输入手机号" size="large"/>
        </el-form-item>

        <el-form-item label="邮箱" prop="email">
          <el-input v-model="editForm.email" placeholder="请输入邮箱" size="large"/>
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button size="large" @click="editVisible = false">取消</el-button>
          <el-button
              class="login-btn"
              size="large"
              :loading="editSubmitting"
              @click="handleEditSubmit"
          >
            保存
          </el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 修改密码弹窗（左右布局） -->
    <el-dialog
        v-model="passwordVisible"
        width="720px"
        :close-on-click-modal="false"
        align-center
        destroy-on-close
        class="forgot-dialog"
    >
      <div class="forgot-layout">
        <div class="forgot-left">
          <div class="brand">
            <div class="brand-logo">
              <img src="@/components/icons/kitty_logo.ico" alt="PawOn"/>
            </div>
            <h2>PawOn</h2>
            <p class="brand-slogan">爪安</p>
          </div>
          <div class="brand-footer">
            <h3>修改密码</h3>
            <p>验证身份后，设置新密码</p>
          </div>
        </div>

        <div class="forgot-right">
          <div class="forgot-header">
            <h2>修改密码</h2>
            <p>请输入验证码并设置新密码</p>
          </div>

          <el-form
              ref="passwordFormRef"
              :model="passwordForm"
              :rules="passwordRules"
              label-position="top"
              class="forgot-form"
          >
            <el-form-item label="手机号">
              <el-input v-model="passwordForm.phone" disabled size="large"/>
            </el-form-item>

            <el-form-item label="验证码" prop="code">
              <div class="captcha-row">
                <el-input
                    v-model="passwordForm.code"
                    placeholder="请输入验证码"
                    clearable
                    size="large"
                    style="flex: 1"
                />
                <img
                    v-if="passwordCaptchaImg"
                    :src="passwordCaptchaImg"
                    class="captcha-img"
                    alt="验证码"
                    @click="loadPasswordCaptcha"
                />
                <span v-else class="captcha-placeholder" @click="loadPasswordCaptcha">
                  加载中...
                </span>
              </div>
            </el-form-item>

            <el-form-item label="新密码" prop="newPassword">
              <el-input
                  v-model="passwordForm.newPassword"
                  type="password"
                  placeholder="请输入新密码（6-20 位）"
                  show-password
                  clearable
                  size="large"
              />
            </el-form-item>

            <el-form-item label="确认新密码" prop="confirmPassword">
              <el-input
                  v-model="passwordForm.confirmPassword"
                  type="password"
                  placeholder="请再次输入新密码"
                  show-password
                  clearable
                  size="large"
              />
            </el-form-item>
          </el-form>

          <div class="forgot-footer">
            <el-button size="large" @click="passwordVisible = false">取消</el-button>
            <el-button
                class="login-btn"
                size="large"
                :loading="passwordSubmitting"
                @click="handlePasswordSubmit"
            >
              确认修改
            </el-button>
          </div>
        </div>
      </div>
    </el-dialog>

    <!-- 支付弹窗 -->
    <el-dialog
        v-model="payVisible"
        title="扫码支付"
        width="420px"
        align-center
        destroy-on-close
        class="pay-dialog"
    >
      <div class="pay-body">
        <div class="pay-amount">
          <span class="label">助养金额</span>
          <span class="amount">¥{{ payAmount }}</span>
        </div>

        <div class="qr-code">
          <div class="qr-placeholder">
            <img v-if="qrCodeUrl" :src="qrCodeUrl" alt="支付二维码"/>
            <div v-else class="loading">正在生成二维码…</div>
          </div>
        </div>

        <p class="pay-tip">请使用微信或支付宝扫码支付</p>

        <div class="pay-status">
          <template v-if="payStatus === 'pending'">
            <el-icon class="is-loading">
              <Loading/>
            </el-icon>
            <span>等待支付…</span>
          </template>
          <template v-else-if="payStatus === 'success'">
            <el-icon color="#67c23a">
              <CircleCheck/>
            </el-icon>
            <span class="success">支付成功</span>
          </template>
          <template v-else>
            <el-icon color="#f56c6c">
              <CircleClose/>
            </el-icon>
            <span class="fail">支付失败或超时</span>
          </template>
        </div>
      </div>

      <template #footer>
        <el-button @click="closePayDialog">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref, onUnmounted, computed } from 'vue'
import { ElNotification } from 'element-plus'
import { UserFilled, Loading, CircleCheck, CircleClose, Postcard } from '@element-plus/icons-vue'
import type { UpdateUserDto, UserVo, ModifyPassword } from "@/types/Login.ts"
import { getUserInfo, updateUser, modifyPassword, getCode } from "@/api/Authorization.ts"
import type {
  AnimalReport,
  AdoptionApplication,
  SponsorApplication,
  RescueApplication,
  SponsorOrderDto, PayOrder
} from "@/types/PersonCenter.ts"
import type { SponsorRelation } from "@/types/PersonCenter.ts"
import {
  getRescueApplyList,
  getAdoptionApplyList,
  getSponsorApplyList,
  getShelterApplyList,
  createSponsorOrder, getAllOrders
} from "@/api/PersonCenter.ts"
import { getSponsorList } from "@/api/PersonCenter.ts"
import { payOrder, queryPayStatus } from "@/api/Pay.ts"

const PAGE_SIZE = 12

// ============ 审核备注工具 ============
const hasRemark = (item: any): boolean => {
  const remark = item?.reviewRemark
  if (remark === null || remark === undefined) return false
  return String(remark).trim().length > 0
}

// ============ 解析 animalIds ============
const parseAnimalIds = (raw: any): number[] => {
  if (raw === null || raw === undefined) return []

  // 情况1：已经是数组
  if (Array.isArray(raw)) {
    return raw
        .map((v) => Number(v))
        .filter((n) => Number.isFinite(n) && n > 0)
  }

  const str = String(raw).trim()
  if (!str) return []

  // 情况2：字符串形如 "[4, 2]" —— 尝试 JSON.parse
  if (str.startsWith('[') && str.endsWith(']')) {
    try {
      const parsed = JSON.parse(str)
      if (Array.isArray(parsed)) {
        return parsed
            .map((v) => Number(v))
            .filter((n) => Number.isFinite(n) && n > 0)
      }
    } catch {
      // 解析失败，继续走逗号拆分的兜底
    }
  }

  // 情况3：字符串形如 "4,2" 或残留 "[4, 2]"（JSON 解析失败时兜底）
  return str
      .replace(/^\[|\]$/g, '')
      .split(',')
      .map((s) => s.trim())
      .filter((s) => s !== '' && s.toLowerCase() !== 'null' && s.toLowerCase() !== 'undefined')
      .map((s) => Number(s))
      .filter((n) => Number.isFinite(n) && n > 0)
}

// ============ 用户信息 ============
const userInfo = ref<UserVo>({
  id: '',
  username: '',
  nickname: '',
  email: '',
  phone: '',
  status: 1
})

const loadUserInfo = async () => {
  try {
    userInfo.value = await getUserInfo()
  } catch (e) {
    console.error('加载用户信息失败：', e)
    ElNotification({
      title: '加载失败',
      message: '用户信息加载失败，请稍后重试',
      type: 'error',
      zIndex: 9999
    })
  }
}

// ============ Tab ============
const activeTab = ref('rescue')

const handleTabChange = (name: string) => {
  if (name === 'rescue') {
    loadList('rescue', true)
  } else if (name === 'sponsorApply') {
    loadList('sponsorApply', true)
  } else if (name === 'adoptionApply') {
    loadList('adoptionApply', true)
  } else if (name === 'stationApply') {
    loadList('stationApply', true)
  } else if (name === 'mySponsor') {
    loadList('mySponsor', true)
  } else if (name === 'order') {
    loadList('order', true)
  }
}

// ============ 分页状态 ============
const pages = reactive<Record<string, number>>({
  rescue: 1,
  sponsorApply: 1,
  adoptionApply: 1,
  stationApply: 1,
  mySponsor: 1,
  order: 1
})

const loadingMap = reactive<Record<string, boolean>>({
  rescue: false,
  sponsorApply: false,
  adoptionApply: false,
  stationApply: false,
  mySponsor: false,
  order: false
})

const finishedMap = reactive<Record<string, boolean>>({
  rescue: false,
  sponsorApply: false,
  adoptionApply: false,
  stationApply: false,
  mySponsor: false,
  order: false
})

const isDisabled = (key: string) => loadingMap[key] || finishedMap[key]

// ============ 列表数据 ============
const rescueList = ref<AnimalReport[]>([])
const sponsorApplyList = ref<SponsorApplication[]>([])
const adoptionApplyList = ref<AdoptionApplication[]>([])
const stationApplyList = ref<RescueApplication[]>([])
const mySponsorList = ref<SponsorRelation[]>([])
const orderList = ref<PayOrder[]>([])

const rescueLoading = computed(() => loadingMap.rescue)
const sponsorLoading = computed(() => loadingMap.sponsorApply)
const adoptionLoading = computed(() => loadingMap.adoptionApply)
const stationLoading = computed(() => loadingMap.stationApply)
const mySponsorLoading = computed(() => loadingMap.mySponsor)
const orderLoading = computed(() => loadingMap.order)

const rescueFinished = computed(() => finishedMap.rescue)
const sponsorFinished = computed(() => finishedMap.sponsorApply)
const adoptionFinished = computed(() => finishedMap.adoptionApply)
const stationFinished = computed(() => finishedMap.stationApply)
const mySponsorFinished = computed(() => finishedMap.mySponsor)
const orderFinished = computed(() => finishedMap.order)

// ============ 加载列表 ============
const loadList = async (key: string, reset = false) => {
  if (loadingMap[key]) return
  if (reset) {
    pages[key] = 1
    finishedMap[key] = false

    if (key === 'rescue') rescueList.value = []
    else if (key === 'sponsorApply') sponsorApplyList.value = []
    else if (key === 'adoptionApply') adoptionApplyList.value = []
    else if (key === 'stationApply') stationApplyList.value = []
    else if (key === 'mySponsor') mySponsorList.value = []
    else if (key === 'order') orderList.value = []
  } else {
    if (finishedMap[key]) return
    pages[key] = (pages[key] as number) + 1
  }

  loadingMap[key] = true
  try {
    const page = pages[key] as number
    if (key === 'rescue') {
      const res = await getRescueApplyList(page)
      rescueList.value = reset ? res : [...rescueList.value, ...res]
      if (res.length < PAGE_SIZE) finishedMap[key] = true
    } else if (key === 'sponsorApply') {
      const res = await getSponsorApplyList(page)
      sponsorApplyList.value = reset ? res : [...sponsorApplyList.value, ...res]
      if (res.length < PAGE_SIZE) finishedMap[key] = true
    } else if (key === 'adoptionApply') {
      const res = await getAdoptionApplyList(page)
      adoptionApplyList.value = reset ? res : [...adoptionApplyList.value, ...res]
      if (res.length < PAGE_SIZE) finishedMap[key] = true
    } else if (key === 'stationApply') {
      const res = await getShelterApplyList(page)
      stationApplyList.value = reset ? res : [...stationApplyList.value, ...res]
      if (res.length < PAGE_SIZE) finishedMap[key] = true
    } else if (key === 'mySponsor') {
      const res = await getSponsorList(page)
      mySponsorList.value = reset ? res : [...mySponsorList.value, ...res]
      if (res.length < PAGE_SIZE) finishedMap[key] = true
    } else if (key === 'order') {
      const res = await getAllOrders(page)
      const list = Array.isArray(res) ? res : (res as any).data ?? []
      orderList.value = reset ? list : [...orderList.value, ...list]
      if (list.length < PAGE_SIZE) finishedMap[key] = true
    }
  } catch (e) {
    console.error(`加载 ${key} 失败：`, e)
    ElNotification({
      title: '加载失败',
      message: '数据加载失败，请稍后重试',
      type: 'error',
      zIndex: 9999
    })
  } finally {
    loadingMap[key] = false
  }
}

const loadMore = (key: string) => {
  if (isDisabled(key)) return
  loadList(key, false)
}

// ============ 状态文案 ============
const rescueStatusText = (status: number) => {
  const map: Record<number, string> = {
    0: '待处理',
    1: '已对接',
    2: '救助中',
    3: '已完成',
    4: '已关闭'
  }
  return map[status] || '未知'
}

const rescueTagType = (status: number) => {
  const map: Record<number, string> = {
    0: 'warning',
    1: 'primary',
    2: 'primary',
    3: 'success',
    4: 'info'
  }
  return map[status] || 'info'
}

const animalTypeText = (type: string) => {
  const map: Record<string, string> = {
    cat: '猫',
    dog: '狗',
    other: '其他'
  }
  return map[type] || type
}

const injuredText = (injured: string) => {
  const map: Record<string, string> = {
    yes: '受伤',
    no: '未见明显外伤',
    unsure: '不确定'
  }
  return map[injured] || injured
}

const planText = (plan: string) => {
  const map: Record<string, string> = {
    basic: '基础助养',
    standard: '标准助养',
    premium: '深度助养'
  }
  return map[plan] || plan
}

const modeText = (mode: string) => {
  const map: Record<string, string> = {
    create: '成立救助站',
    join: '带站入驻'
  }
  return map[mode] || mode
}

const sponsorStatusText = (status: string) => {
  const map: Record<string, string> = {
    active: '助养中',
    paused: '已暂停',
    ended: '已结束'
  }
  return map[status] || status
}

const sponsorTagType = (status: string) => {
  const map: Record<string, string> = {
    active: 'success',
    paused: 'warning',
    ended: 'info'
  }
  return map[status] || 'info'
}

const applyStatusText = (status: string) => {
  const map: Record<string, string> = {
    pending: '待审核',
    passed: '已通过',
    rejected: '已拒绝',
    canceled: '已取消'
  }
  return map[status] || status
}

const applyTagType = (status: string) => {
  const map: Record<string, string> = {
    pending: 'warning',
    passed: 'success',
    rejected: 'danger',
    canceled: 'info'
  }
  return map[status] || 'info'
}

const payStatusText = (status: string) => {
  const map: Record<string, string> = {
    paid: '已支付',
    unpaid: '待支付',
    failed: '支付失败',
    refunded: '已退款'
  }
  return map[status] || status
}

const payTagType = (status: string) => {
  const map: Record<string, string> = {
    paid: 'success',
    unpaid: 'warning',
    failed: 'danger',
    refunded: 'info'
  }
  return map[status] || 'info'
}

// ============ 修改密码 ============
const passwordVisible = ref(false)
const passwordSubmitting = ref(false)
const passwordCaptchaImg = ref('')
const passwordFormRef = ref()

const passwordForm = reactive({
  id: '',
  phone: '',
  code: '',
  newPassword: '',
  confirmPassword: ''
})

const passwordRules = {
  code: [{ required: true, message: '请输入验证码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为 6-20 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (_rule: any, value: string, callback: (e?: Error) => void) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const openChangePassword = () => {
  passwordForm.id = ''
  passwordForm.phone = userInfo.value.phone
  passwordForm.code = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
  passwordVisible.value = true
  loadPasswordCaptcha()
}

const loadPasswordCaptcha = async () => {
  try {
    const res: any = await getCode()
    passwordForm.id = res.id
    passwordCaptchaImg.value = res.codeImg
    passwordForm.code = ''
  } catch (e) {
    console.error('获取验证码失败', e)
    ElNotification({
      title: '操作失败',
      message: '获取验证码失败',
      type: 'error',
      zIndex: 9999
    })
  }
}

const handlePasswordSubmit = async () => {
  if (!passwordFormRef.value) return

  try {
    await passwordFormRef.value.validate()
  } catch {
    return
  }

  passwordSubmitting.value = true
  try {
    const payload: ModifyPassword = {
      phone: passwordForm.phone,
      id: passwordForm.id,
      code: passwordForm.code,
      password: passwordForm.newPassword,
      type: 'ROLE_USER'
    }

    await modifyPassword(payload)

    passwordVisible.value = false

    ElNotification({
      title: '修改成功',
      message: '密码已更新，请重新登录',
      type: 'success',
      zIndex: 9999
    })

    localStorage.removeItem('token')
    setTimeout(() => {
      window.location.href = '/'
    }, 1500)
  } catch (e: any) {
    ElNotification({
      title: '操作失败',
      message: e?.response?.data?.message || '修改失败',
      type: 'error',
      zIndex: 9999
    })
    loadPasswordCaptcha()
  } finally {
    passwordSubmitting.value = false
  }
}

// ============ 助养支付 ============
const payVisible = ref(false)
const qrCodeUrl = ref('')
const payAmount = ref(0)
const payStatus = ref<'pending' | 'success' | 'failed'>('pending')
const payingId = ref<number | null>(null)
const currentOrderNo = ref('')

let pollTimer: number | null = null

const handlePay = async (item: SponsorApplication) => {
  payingId.value = item.id
  try {
    // 关键修复：解析 animalIds
    const animalIds = parseAnimalIds((item as any).animalIds)

    console.log('[handlePay] raw animalIds =', (item as any).animalIds, '→ parsed =', animalIds)

    if (animalIds.length === 0) {
      ElNotification({
        title: '无法发起支付',
        message: '助养动物信息缺失，请稍后重试',
        type: 'error',
        zIndex: 9999
      })
      return
    }

    const dto: SponsorOrderDto = {
      applicationId: item.id,
      plan: item.plan,
      animalIds,
      totalAmount: item.totalAmount
    }

    const orderNo: string = await createSponsorOrder(dto)
    currentOrderNo.value = orderNo
    payAmount.value = item.totalAmount

    const payRes = await payOrder({
      outTradeNo: orderNo,
      totalAmount: String(item.totalAmount),
      subject: `助养申请 - ${planText(item.plan)}`
    })

    qrCodeUrl.value = payRes.qrCodeUrl
    payStatus.value = 'pending'
    payVisible.value = true

    startPolling()
  } catch (e) {
    console.error('发起支付失败：', e)
    ElNotification({
      title: '发起支付失败',
      message: '请稍后重试',
      type: 'error',
      zIndex: 9999
    })
  } finally {
    payingId.value = null
  }
}

const startPolling = () => {
  stopPolling()
  pollTimer = window.setInterval(async () => {
    try {
      const status = await queryPayStatus(currentOrderNo.value)
      if (status === 'paid') {
        payStatus.value = 'success'
        stopPolling()
        setTimeout(() => {
          payVisible.value = false
          loadList('sponsorApply', true)
          ElNotification({
            title: '支付成功',
            message: '谢谢你愿意陪着它',
            type: 'success',
            zIndex: 9999
          })
        }, 1500)
      } else if (status === 'failed') {
        payStatus.value = 'failed'
        stopPolling()
      }
    } catch (e) {
      console.error('查询支付状态失败：', e)
    }
  }, 2000)
}

const stopPolling = () => {
  if (pollTimer) {
    clearInterval(pollTimer)
    pollTimer = null
  }
}

const closePayDialog = () => {
  payVisible.value = false
  stopPolling()
}

onUnmounted(() => {
  stopPolling()
})

// ============ 编辑信息 ============
const editVisible = ref(false)
const editSubmitting = ref(false)
const editFormRef = ref()

const editForm = reactive<UpdateUserDto>({
  nickname: '',
  phone: '',
  email: ''
})

const editRules = {
  nickname: [{ required: true, message: '请填写昵称', trigger: 'blur' }],
  phone: [
    { required: true, message: '请填写手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ]
}

const handleEditInfo = () => {
  editForm.nickname = userInfo.value.nickname
  editForm.phone = userInfo.value.phone
  editForm.email = userInfo.value.email
  editVisible.value = true
}

const handleEditSubmit = async () => {
  if (!editFormRef.value) return

  try {
    await editFormRef.value.validate()
  } catch {
    return
  }

  editSubmitting.value = true
  try {
    await updateUser({
      nickname: editForm.nickname,
      phone: editForm.phone,
      email: editForm.email
    })

    userInfo.value.nickname = editForm.nickname
    userInfo.value.phone = editForm.phone
    userInfo.value.email = editForm.email

    editVisible.value = false

    ElNotification({
      title: '保存成功',
      message: '个人信息已更新',
      type: 'success',
      zIndex: 9999
    })
  } catch (e) {
    console.error('更新失败：', e)
    ElNotification({
      title: '保存失败',
      message: '请稍后重试',
      type: 'error',
      zIndex: 9999
    })
  } finally {
    editSubmitting.value = false
  }
}

// ============ 工具 ============
const formatTime = (t: string) => {
  if (!t) return '—'
  return t.replace('T', ' ').slice(0, 16)
}

// ============ 初始化 ============
onMounted(() => {
  loadUserInfo()
  loadList('rescue', true)
})
</script>

<style scoped>
.profile-page {
  min-height: 100vh;
  background: #fafafa;
  padding-bottom: 60px;
}

.hero {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  padding: 60px 20px 40px;
  background: linear-gradient(135deg, #f5f5f5 0%, #e8e8e8 100%);
}

.avatar {
  width: 72px;
  height: 72px;
  border-radius: 50%;
  background: #1a1a1a;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 16px;
}

.hero h1 {
  font-size: 22px;
  color: #1a1a1a;
  margin-bottom: 8px;
  font-weight: 600;
}

.hero p {
  font-size: 14px;
  color: #666;
}

.section {
  max-width: 800px;
  margin: 0 auto;
  padding: 24px 20px;
}

.card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  margin-top: 32px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.card-header h2 {
  font-size: 16px;
  color: #1a1a1a;
  font-weight: 600;
}

.card-actions {
  display: flex;
  gap: 12px;
}

.info-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.info-list li {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
  font-size: 14px;
}

.info-list li:last-child {
  border-bottom: none;
}

.info-list .label {
  color: #999;
}

.info-list .value {
  color: #1a1a1a;
  font-weight: 500;
}

:deep(.el-tabs__item) {
  font-size: 15px;
}

:deep(.el-tabs__item.is-active) {
  color: #1a1a1a;
  font-weight: 600;
}

:deep(.el-tabs__active-bar) {
  background-color: #1a1a1a;
}

.scroll-container {
  max-height: 520px;
  overflow-y: auto;
  padding-right: 4px;
}

.record-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-top: 16px;
}

.record-card {
  display: flex;
  gap: 16px;
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.record-cover {
  width: 80px;
  height: 80px;
  border-radius: 10px;
  overflow: hidden;
  flex-shrink: 0;
  background: #f5f7fa;
}

.record-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

/* SponsorRelation 没有 cover 字段时的占位图标 */
.cover-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #c0c4cc;
  background: #f5f7fa;
}

.record-body {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.record-title {
  display: flex;
  align-items: center;
  gap: 8px;
}

.record-title .name {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
}

.record-meta {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: #666;
  flex-wrap: wrap;
}

.record-time {
  font-size: 12px;
  color: #999;
}

.record-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 4px;
}

/* ============ 审核备注（有值才显示） ============ */
.record-remark {
  font-size: 13px;
  color: #606266;
  background: #f7f8fa;
  border-left: 3px solid #f5a623;
  border-radius: 6px;
  padding: 8px 10px;
  line-height: 1.5;
  word-break: break-word;
}

.record-remark .remark-label {
  color: #909399;
  font-size: 12px;
}

.record-remark .remark-text {
  color: #303133;
}

/* 订单/救助站卡片里的审核备注 */
.order-remark {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px dashed #f0f0f0;
  font-size: 13px;
  color: #606266;
  background: #f7f8fa;
  border-radius: 6px;
  padding: 8px 10px;
  line-height: 1.5;
  word-break: break-word;
}

.order-remark .remark-label {
  color: #909399;
  font-size: 12px;
}

.order-remark .remark-text {
  color: #303133;
}

.pay-btn {
  background: #1a1a1a !important;
  border-color: #1a1a1a !important;
  color: #fff !important;
}

.pay-btn:hover {
  background: #333 !important;
  border-color: #333 !important;
}

.order-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-top: 16px;
}

.order-card {
  background: #fff;
  border-radius: 12px;
  padding: 16px 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.order-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.order-no {
  font-size: 13px;
  color: #666;
}

.order-mid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  padding-top: 12px;
}

.order-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.order-item .label {
  font-size: 12px;
  color: #999;
}

.order-item .amount {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
}

.load-status {
  text-align: center;
  color: #999;
  font-size: 13px;
  padding: 16px 0;
}

/* ============ 编辑弹窗 ============ */
.edit-dialog :deep(.el-dialog) {
  border-radius: 16px;
  overflow: hidden;
}

.edit-dialog :deep(.el-dialog__header) {
  padding: 20px 24px;
  border-bottom: 1px solid #f0f0f0;
  margin-right: 0;
}

.edit-dialog :deep(.el-dialog__title) {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
}

.edit-dialog :deep(.el-dialog__body) {
  padding: 24px;
}

.edit-form :deep(.el-form-item__label) {
  font-size: 13px;
  color: #606266;
  font-weight: 500;
  padding-bottom: 6px;
}

.edit-form :deep(.el-input__wrapper) {
  border-radius: 10px;
  padding: 4px 14px;
}

.dialog-footer {
  display: flex;
  gap: 12px;
  padding: 0 24px 24px;
}

.dialog-footer .el-button {
  flex: 1;
  border-radius: 10px;
  height: 44px;
}

/* ============ 验证码 ============ */
.captcha-row {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
}

.captcha-img {
  height: 40px;
  border-radius: 8px;
  cursor: pointer;
  border: 1px solid #dcdfe6;
}

.captcha-placeholder {
  height: 40px;
  line-height: 40px;
  padding: 0 12px;
  font-size: 12px;
  color: #909399;
  border: 1px dashed #dcdfe6;
  border-radius: 8px;
  cursor: pointer;
}

/* ============ 修改密码弹窗（左右布局） ============ */
.forgot-dialog :deep(.el-dialog) {
  border-radius: 16px;
  overflow: hidden;
}

.forgot-dialog :deep(.el-dialog__header) {
  display: none;
}

.forgot-dialog :deep(.el-dialog__body) {
  padding: 0;
}

.forgot-layout {
  display: flex;
  min-height: 520px;
}

.forgot-left {
  width: 260px;
  flex-shrink: 0;
  background: linear-gradient(160deg, #1a1a1a 0%, #333 100%);
  color: #fff;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 40px 28px 32px;
}

.forgot-left .brand {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.forgot-left .brand-logo {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 16px;
}

.forgot-left .brand-logo img {
  width: 32px;
  height: 32px;
  object-fit: contain;
}

.forgot-left .brand h2 {
  font-size: 20px;
  font-weight: 600;
  margin: 0 0 4px;
  letter-spacing: 1px;
}

.forgot-left .brand-slogan {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.6);
  margin: 0;
  letter-spacing: 3px;
}

.forgot-left .brand-footer h3 {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 6px;
}

.forgot-left .brand-footer p {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.6);
  margin: 0;
  line-height: 1.6;
}

.forgot-right {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: 32px 32px 24px;
  background: #fff;
}

.forgot-header {
  margin-bottom: 20px;
}

.forgot-header h2 {
  font-size: 20px;
  color: #1a1a1a;
  font-weight: 600;
  margin: 0 0 6px;
}

.forgot-header p {
  font-size: 13px;
  color: #909399;
  margin: 0;
}

.forgot-form {
  flex: 1;
}

.forgot-form :deep(.el-form-item__label) {
  font-size: 13px;
  color: #606266;
  font-weight: 500;
  padding-bottom: 6px;
}

.forgot-form :deep(.el-input__wrapper) {
  border-radius: 10px;
  padding: 4px 14px;
}

.forgot-form :deep(.el-input__inner) {
  font-size: 14px;
}

.forgot-footer {
  display: flex;
  gap: 12px;
  margin-top: 8px;
}

.forgot-footer .el-button {
  flex: 1;
  border-radius: 10px;
  height: 44px;
}

.login-btn {
  background: #1a1a1a !important;
  border-color: #1a1a1a !important;
  color: #fff !important;
}

.login-btn:hover {
  background: #333 !important;
  border-color: #333 !important;
}

/* ============ 支付弹窗 ============ */
.pay-dialog .pay-body {
  text-align: center;
}

.pay-amount {
  margin-bottom: 24px;
}

.pay-amount .label {
  font-size: 13px;
  color: #999;
}

.pay-amount .amount {
  font-size: 32px;
  font-weight: 700;
  color: #1a1a1a;
  margin-left: 8px;
}

.qr-code {
  display: flex;
  justify-content: center;
  margin-bottom: 20px;
}

.qr-placeholder {
  width: 220px;
  height: 220px;
  border: 1px solid #eeeeee;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  background: #fafafa;
}

.qr-placeholder img {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.qr-placeholder .loading {
  color: #999;
  font-size: 13px;
}

.pay-tip {
  font-size: 14px;
  color: #666;
  margin-bottom: 16px;
}

.pay-status {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  font-size: 14px;
  color: #666;
}

.pay-status .success {
  color: #67c23a;
}

.pay-status .fail {
  color: #f56c6c;
}

/* ============ 响应式 ============ */
@media (max-width: 768px) {
  .hero {
    padding: 40px 16px 30px;
  }

  .section {
    padding: 16px;
  }

  .record-card {
    flex-direction: column;
  }

  .record-cover {
    width: 100%;
    height: 160px;
  }

  .order-mid {
    grid-template-columns: 1fr;
  }

  :deep(.el-tabs__item) {
    font-size: 13px;
    padding: 0 10px;
  }

  .scroll-container {
    max-height: 420px;
  }

  .forgot-dialog :deep(.el-dialog) {
    width: 90% !important;
  }

  .forgot-layout {
    flex-direction: column;
    min-height: auto;
  }

  .forgot-left {
    width: 100%;
    padding: 24px 20px;
    flex-direction: row;
    align-items: center;
    justify-content: space-between;
  }

  .forgot-left .brand {
    flex-direction: row;
    align-items: center;
    gap: 12px;
  }

  .forgot-left .brand-logo {
    width: 40px;
    height: 40px;
    margin-bottom: 0;
  }

  .forgot-left .brand-logo img {
    width: 24px;
    height: 24px;
  }

  .forgot-left .brand h2 {
    font-size: 16px;
    margin: 0;
  }

  .forgot-left .brand-slogan,
  .forgot-left .brand-footer {
    display: none;
  }

  .forgot-right {
    padding: 24px 20px 20px;
  }
}
</style>