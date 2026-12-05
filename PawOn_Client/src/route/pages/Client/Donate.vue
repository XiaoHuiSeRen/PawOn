<template>
  <div class="donate-page">
    <!-- 头部 -->
    <section class="hero">
      <h1>每一份善意，都算数</h1>
      <p>你的支持，让它们过得更好一点</p>
    </section>

    <!-- 捐赠用途 -->
    <section class="section purpose">
      <h2>捐赠用途</h2>
      <p class="subtitle">你的每一笔捐赠，都会用在它们身上</p>

      <div class="purpose-grid">
        <div
            v-for="p in purposes"
            :key="p.value"
            class="purpose-card"
            :class="{ active: selectedPurpose === p.value }"
            @click="selectedPurpose = p.value"
        >
          <div class="purpose-icon">{{ p.icon }}</div>
          <h3>{{ p.label }}</h3>
          <p>{{ p.desc }}</p>
        </div>
      </div>
    </section>

    <!-- 捐赠金额 -->
    <section class="section amount">
      <h2>选择捐赠金额</h2>
      <p class="subtitle">每一份支持，都会变成它的口粮和温暖</p>

      <div class="amount-grid">
        <div
            v-for="a in presetAmounts"
            :key="a"
            class="amount-card"
            :class="{ active: selectedAmount === a && !customMode }"
            @click="selectPresetAmount(a)"
        >
          ¥{{ a }}
        </div>

        <div
            class="amount-card custom"
            :class="{ active: customMode }"
            @click="customMode = true"
        >
          自定义
        </div>
      </div>

      <div v-if="customMode" class="custom-input">
        <el-input-number
            v-model="customAmount"
            :min="1"
            :max="100000"
            :precision="0"
            placeholder="请输入捐赠金额"
            style="width: 240px"
        />
        <span class="unit">元</span>
      </div>
    </section>

    <!-- 选择救助站 -->
    <section class="section station">
      <h2>指定捐赠对象（选填）</h2>
      <p class="subtitle">可以指定捐给某家救助站，不选则由平台统一分配</p>

      <el-select
          v-model="selectedStation"
          placeholder="不指定，由平台统一分配"
          clearable
          filterable
          :loading="stationLoading"
          style="width: 360px"
          @visible-change="handleStationDropdown"
      >
        <el-option
            v-for="station in stationOptions"
            :key="station.id"
            :label="station.name"
            :value="station.id"
        />
      </el-select>
    </section>

    <!-- 捐赠人信息 -->
    <section class="section donor">
      <h2>捐赠人信息</h2>
      <p class="subtitle">方便我们向你反馈捐赠去向</p>

      <el-form
          ref="donateFormRef"
          :model="donateForm"
          :rules="donateRules"
          label-width="90px"
          size="large"
          class="donate-form"
      >
        <el-form-item label="称呼" prop="name">
          <el-input v-model="donateForm.name" placeholder="怎么称呼你" :disabled="donateForm.anonymous"/>
        </el-form-item>

        <el-form-item label="手机号" prop="phone">
          <el-input v-model="donateForm.phone" placeholder="方便联系你"/>
        </el-form-item>

        <el-form-item label="邮箱" prop="email">
          <el-input v-model="donateForm.email" placeholder="选填，用于接收捐赠凭证"/>
        </el-form-item>

        <div class="checkbox-row">
          <el-form-item prop="anonymous">
            <el-checkbox v-model="donateForm.anonymous">
              匿名捐赠
            </el-checkbox>
          </el-form-item>

          <el-form-item prop="agree">
            <el-checkbox v-model="donateForm.agree">
              我已阅读并同意《捐赠说明》
            </el-checkbox>
          </el-form-item>
        </div>
      </el-form>
    </section>

    <!-- 底部结算 -->
    <section class="settle-bar">
      <div class="settle-info">
        <span class="label">捐赠金额</span>
        <span class="total">¥{{ finalAmount }}</span>
      </div>
      <el-button class="cta-btn" round :loading="submitting" @click="handleDonate">
        确认捐赠
      </el-button>
    </section>

    <!-- 捐赠说明 -->
    <section class="section terms">
      <h2>捐赠说明</h2>
      <el-collapse v-model="activeTerms">
        <el-collapse-item
            v-for="(term, i) in terms"
            :key="i"
            :title="term.title"
            :name="i"
        >
          <ol class="term-list">
            <li v-for="(line, j) in term.items" :key="j">{{ line }}</li>
          </ol>
        </el-collapse-item>
      </el-collapse>
    </section>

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
          <span class="label">捐赠金额</span>
          <span class="amount">¥{{ finalAmount }}</span>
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
import { ref, reactive, computed, onUnmounted } from 'vue'
import { ElNotification } from 'element-plus'
import { Loading, CircleCheck, CircleClose } from '@element-plus/icons-vue'
import { createDonationOrder, payOrder, queryPayStatus } from '@/api/Pay.ts'
import { getAllStations } from '@/api/Donation.ts'
import type { DonationOrderDto, PayResultDto } from '@/types/Donation.ts'
import type { PayResultVo } from '@/types/Pay.ts'
import type {StationOption} from "@/types/RescueStation.ts";

// ============ 捐赠用途 ============
const purposes = [
  { value: 'food', icon: '🍚', label: '口粮', desc: '帮助它们吃得更好' },
  { value: 'medical', icon: '💊', label: '医疗', desc: '生病时及时就医' },
  { value: 'facility', icon: '🏠', label: '改善环境', desc: '让救助站更温暖' },
  { value: 'any', icon: '❤️', label: '不指定', desc: '由平台统一分配' }
]

const selectedPurpose = ref('any')

// ============ 捐赠金额 ============
const presetAmounts = [10, 30, 50, 100, 200]
const selectedAmount = ref(10)
const customMode = ref(false)
const customAmount = ref(50)

const selectPresetAmount = (a: number) => {
  selectedAmount.value = a
  customMode.value = false
}

const finalAmount = computed(() => {
  return customMode.value ? customAmount.value : selectedAmount.value
})

// 商品标题
const buildSubject = () => {
  const label = purposes.find(p => p.value === selectedPurpose.value)?.label || '捐赠'
  return `流浪动物${label}`
}

// ============ 救助站 ============
const stationOptions = ref<StationOption[]>([])
const stationLoading = ref(false)
const stationLoaded = ref(false)
const selectedStation = ref<number | null>(null)

/** 下拉框展开时触发，加载救助站列表 */
const handleStationDropdown = async (visible: boolean) => {
  if (!visible) return
  if (stationLoaded.value) return

  stationLoading.value = true
  try {
    const res = await getAllStations()
    stationOptions.value = res
    stationLoaded.value = true
  } catch (e) {
    console.error('加载救助站失败：', e)
    ElNotification({
      title: '加载失败',
      message: '救助站列表加载失败，请稍后重试',
      type: 'error',
      zIndex: 9999
    })
  } finally {
    stationLoading.value = false
  }
}

// ============ 捐赠人信息 ============
const donateFormRef = ref()
const donateForm = reactive({
  name: '',
  phone: '',
  email: '',
  anonymous: false,
  agree: false
})

const donateRules = {
  name: [
    {
      validator: (_rule: any, value: string, callback: (e?: Error) => void) => {
        if (!donateForm.anonymous && !value) callback(new Error('请填写称呼'))
        else callback()
      },
      trigger: 'blur'
    }
  ],
  phone: [
    { required: true, message: '请填写手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  agree: [
    {
      validator: (_rule: any, value: boolean, callback: (e?: Error) => void) => {
        if (!value) callback(new Error('请先阅读并同意捐赠说明'))
        else callback()
      },
      trigger: 'change'
    }
  ]
}

// ============ 捐赠说明 ============
const terms = [
  {
    title: '一、关于捐赠',
    items: [
      '你的捐赠将用于流浪动物的口粮、医疗、用品等。',
      '可以指定救助站，也可以由平台统一分配。',
      '本次为单次捐赠，不涉及自动续费。'
    ]
  },
  {
    title: '二、关于费用',
    items: [
      '平台不收取手续费，全部款项用于救助。',
      '捐赠一经完成，不支持退款。',
      '如需捐赠凭证，请填写邮箱，我们会发送电子凭证。'
    ]
  },
  {
    title: '三、关于反馈',
    items: [
      '我们会在每季度公布捐赠使用情况。',
      '指定救助站的捐赠，由该救助站定期反馈。',
      '你可以随时联系客服查询捐赠去向。'
    ]
  },
  {
    title: '四、关于隐私',
    items: [
      '你的联系方式仅用于捐赠对接与凭证发送。',
      '如选择匿名，我们不会公开你的信息。',
      '平台不会将你的信息用于商业用途。'
    ]
  }
]

const activeTerms = ref([0])

// ============ 支付 ============
const payVisible = ref(false)
const qrCodeUrl = ref('')
const payStatus = ref<'pending' | 'success' | 'failed'>('pending')
const submitting = ref(false)
const orderNo = ref('')

let pollTimer: number | null = null

const handleDonate = async () => {
  if (!donateFormRef.value) return

  try {
    await donateFormRef.value.validate()
  } catch {
    return
  }

  submitting.value = true
  try {
    // 1. 创建捐赠订单，返回订单号
    const payload: DonationOrderDto = {
      purpose: selectedPurpose.value,
      amount: finalAmount.value,
      stationId: selectedStation.value,
      name: donateForm.name,
      phone: donateForm.phone,
      email: donateForm.email,
      anonymous: donateForm.anonymous
    }

    const res: string = await createDonationOrder(payload)
    orderNo.value = res

    // 2. 用订单号 + 金额 + 标题，调支付接口
    const payPayload: PayResultDto = {
      outTradeNo: res,
      totalAmount: String(finalAmount.value),
      subject: buildSubject()
    }

    const payRes: PayResultVo = await payOrder(payPayload)

    // 3. 拿二维码，展示弹窗
    orderNo.value = payRes.outTradeNo
    qrCodeUrl.value = payRes.qrCodeUrl
    payStatus.value = 'pending'
    payVisible.value = true

    // 4. 轮询支付状态
    startPolling()
  } catch (e) {
    console.error('创建订单失败：', e)
    ElNotification({
      title: '创建订单失败',
      message: '请稍后重试',
      type: 'error',
      zIndex: 9999
    })
  } finally {
    submitting.value = false
  }
}

const startPolling = () => {
  stopPolling()
  pollTimer = window.setInterval(async () => {
    try {
      const status: string = await queryPayStatus(orderNo.value)

      if (status === 'paid') {
        payStatus.value = 'success'
        stopPolling()
        setTimeout(() => {
          payVisible.value = false
          ElNotification({
            title: '捐赠成功',
            message: '谢谢你，你的善意已经抵达',
            type: 'success',
            zIndex: 9999
          })
        }, 1500)
      } else if (status === 'failed') {
        payStatus.value = 'failed'
        stopPolling()
      }
    } catch (e) {
      console.error('查询订单失败：', e)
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
</script>

<style scoped>
.donate-page {
  min-height: 100vh;
  background: #fafafa;
  padding-bottom: 120px;
}

.hero {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  padding: 100px 20px;
  background: linear-gradient(135deg, #f5f5f5 0%, #e8e8e8 100%);
}

.hero h1 {
  font-size: 38px;
  color: #1a1a1a;
  margin-bottom: 16px;
  letter-spacing: 2px;
  font-weight: 600;
}

.hero p {
  font-size: 16px;
  color: #666666;
}

.section {
  max-width: 900px;
  margin: 0 auto;
  padding: 60px 20px;
}

.section h2 {
  text-align: center;
  font-size: 26px;
  color: #1a1a1a;
  margin-bottom: 12px;
  font-weight: 600;
}

.section .subtitle {
  text-align: center;
  color: #999999;
  font-size: 14px;
  margin-bottom: 40px;
}

.purpose-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.purpose-card {
  background: #fff;
  border: 2px solid #eeeeee;
  border-radius: 16px;
  padding: 28px 20px;
  text-align: center;
  cursor: pointer;
  transition: all 0.2s;
}

.purpose-card:hover {
  border-color: #d0d0d0;
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06);
}

.purpose-card.active {
  border-color: #1a1a1a;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
}

.purpose-card .purpose-icon {
  font-size: 36px;
  margin-bottom: 12px;
}

.purpose-card h3 {
  font-size: 16px;
  color: #1a1a1a;
  margin-bottom: 8px;
  font-weight: 600;
}

.purpose-card p {
  font-size: 13px;
  color: #888888;
  line-height: 1.6;
}

.amount-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.amount-card {
  background: #fff;
  border: 2px solid #eeeeee;
  border-radius: 12px;
  padding: 20px 12px;
  text-align: center;
  font-size: 18px;
  font-weight: 600;
  color: #1a1a1a;
  cursor: pointer;
  transition: all 0.2s;
}

.amount-card:hover {
  border-color: #d0d0d0;
  transform: translateY(-4px);
}

.amount-card.active {
  border-color: #1a1a1a;
  background: #1a1a1a;
  color: #fff;
}

.amount-card.custom {
  font-size: 14px;
  color: #666;
}

.amount-card.custom.active {
  color: #fff;
}

.custom-input {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
}

.custom-input .unit {
  font-size: 15px;
  color: #666;
}

.station {
  text-align: center;
}

.station .el-select {
  margin: 0 auto;
}

.donate-form {
  max-width: 560px;
  margin: 0 auto;
}

.donate-form :deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
  background-color: #1a1a1a;
  border-color: #1a1a1a;
}

.donate-form :deep(.el-checkbox__input.is-checked + .el-checkbox__label) {
  color: #1a1a1a;
}

.checkbox-row {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 32px;
  flex-wrap: wrap;
}

.checkbox-row :deep(.el-form-item) {
  margin-bottom: 12px;
}

.checkbox-row :deep(.el-form-item__content) {
  margin-left: 0 !important;
}

.settle-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: #fff;
  border-top: 1px solid #eeeeee;
  box-shadow: 0 -4px 20px rgba(0, 0, 0, 0.04);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 32px;
  padding: 16px 24px;
  z-index: 100;
}

.settle-info {
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.settle-info .label {
  font-size: 14px;
  color: #999;
}

.settle-info .total {
  font-size: 26px;
  font-weight: 700;
  color: #1a1a1a;
}

.cta-btn {
  background: #1a1a1a !important;
  border-color: #1a1a1a !important;
  color: #ffffff !important;
  padding: 14px 40px !important;
  font-size: 15px !important;
}

.cta-btn:hover {
  background: #333333 !important;
  border-color: #333333 !important;
}

.terms {
  max-width: 800px;
}

.terms :deep(.el-collapse-item__header) {
  font-size: 15px;
  color: #1a1a1a;
  font-weight: 500;
}

.terms :deep(.el-collapse),
.terms :deep(.el-collapse-item__wrap),
.terms :deep(.el-collapse-item__header) {
  border-color: #eeeeee;
}

.term-list {
  padding-left: 20px;
  margin: 0;
}

.term-list li {
  font-size: 14px;
  color: #666666;
  line-height: 1.9;
  margin-bottom: 4px;
}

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

@media (max-width: 768px) {
  .hero {
    padding: 60px 20px;
  }

  .hero h1 {
    font-size: 26px;
  }

  .section {
    padding: 40px 16px;
  }

  .section h2 {
    font-size: 20px;
  }

  .purpose-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }

  .amount-grid {
    grid-template-columns: repeat(3, 1fr);
    gap: 12px;
  }

  .settle-bar {
    flex-direction: column;
    gap: 12px;
    padding: 12px 16px;
  }

  .checkbox-row {
    gap: 16px;
  }
}
</style>