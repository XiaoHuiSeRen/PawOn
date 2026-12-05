<template>
  <div class="sponsor-page">
    <!-- 头部 -->
    <section class="hero">
      <h1>云助养，让爱不缺席</h1>
      <p>它留在救助站，你在线陪伴</p>
      <p class="tip">用一份持续的支持，帮它吃得更好、过得更暖</p>
    </section>

    <!-- 什么是助养 -->
    <section class="section intro">
      <h2>什么是云助养</h2>
      <p>
        助养不是领养。它仍然留在救助站，由救助站负责日常照料，
        你通过每月固定的支持，帮助它获得更好的食物、用品和医疗。
      </p>
      <p>
        你可以随时在线查看它的近况，也可以在方便时到救助站看望它。
        一份小小的坚持，就是它日常安稳的来源。
      </p>
    </section>

    <!-- 助养方式 -->
    <section class="section plans">
      <h2>选择助养方式</h2>
      <p class="subtitle">按你的能力选择，每一份都算数</p>

      <div class="plan-grid" v-if="plans.length">
        <div
            v-for="plan in plans"
            :key="plan.value"
            class="plan-card"
            :class="{ active: selectedPlan === plan.value }"
            @click="selectedPlan = plan.value"
        >
          <div class="plan-icon">{{ plan.icon }}</div>
          <h3>{{ plan.label }}</h3>
          <div class="plan-price">
            <span class="amount">¥{{ plan.amount }}</span>
            <span class="unit">/ {{ plan.unit }}</span>
          </div>
          <p class="plan-desc">{{ plan.desc }}</p>
          <ul class="plan-items">
            <li v-for="(item, i) in plan.items" :key="i">{{ item }}</li>
          </ul>
        </div>
      </div>

      <el-empty v-else-if="!planLoading" description="暂时没有可用的助养方案"/>
    </section>

    <!-- 助养人的权益 -->
    <section class="section benefits">
      <h2>成为助养人，你可以</h2>
      <p class="subtitle">不只是付出，也是一段温柔的连接</p>

      <div class="benefit-grid">
        <div v-for="(b, i) in benefits" :key="i" class="benefit-card">
          <div class="benefit-icon">{{ b.icon }}</div>
          <h3>{{ b.title }}</h3>
          <p>{{ b.desc }}</p>
        </div>
      </div>
    </section>

    <!-- 定期近况 -->
    <section class="section updates">
      <h2>定期收到它的近况</h2>
      <p class="subtitle">助养后，你会定期收到它的消息</p>

      <div class="update-list">
        <div v-for="(u, i) in updates" :key="i" class="update-item">
          <div class="update-badge">{{ u.freq }}</div>
          <div class="update-body">
            <h3>{{ u.title }}</h3>
            <p>{{ u.desc }}</p>
          </div>
        </div>
      </div>
    </section>

    <!-- 见面与视频 -->
    <section class="section meet">
      <h2>见面，或隔着屏幕看它一眼</h2>
      <p class="subtitle">助养不是遥远的，你可以真实地参与它的生活</p>

      <div class="meet-grid">
        <div class="meet-card">
          <div class="meet-icon">📹</div>
          <h3>视频通话</h3>
          <p>可随时与救助站预约视频通话，看看它最近的样子。</p>
        </div>
        <div class="meet-card">
          <div class="meet-icon">🏠</div>
          <h3>到站看望</h3>
          <p>方便时，可以提前联系救助站，到站看望它、陪它玩一会儿。</p>
        </div>
        <div class="meet-card">
          <div class="meet-icon">📷</div>
          <h3>实时照片</h3>
          <p>救助站会不定期发来它的照片和短视频，让你不错过它的日常。</p>
        </div>
      </div>
    </section>

    <!-- 助养流程 -->
    <section class="section steps">
      <h2>助养流程</h2>
      <p class="subtitle">从选择到陪伴，一共四步</p>
      <el-steps :active="4" align-center finish-status="success">
        <el-step title="选择动物" description="从等待助养的它中挑选"/>
        <el-step title="选择方案" description="基础 / 标准 / 深度"/>
        <el-step title="提交申请" description="留下联系方式，等待审核"/>
        <el-step title="开始助养" description="审核通过后，救助站与你联系"/>
      </el-steps>
    </section>

    <!-- 待助养动物 -->
    <section class="section animals">
      <h2>等待助养的它们</h2>
      <p class="subtitle">选择你想助养的动物，可多选</p>

      <div v-if="animalList.length" class="animal-grid">
        <div
            v-for="item in animalList"
            :key="item.id"
            class="animal-card"
            :class="{ selected: selectedAnimals.includes(item.id) }"
            @click="toggleAnimal(item.id)"
        >
          <div class="pic">
            <img :src="item.cover" :alt="item.name" loading="lazy"/>
            <div class="check" v-if="selectedAnimals.includes(item.id)">
              <el-icon>
                <Check/>
              </el-icon>
            </div>
            <span class="status-tag">待助养</span>
          </div>
          <div class="info">
            <div class="title">
              <span class="name">{{ item.name }}</span>
              <span class="gender" :class="item.gender">
                {{ item.gender === 'male' ? '♂' : item.gender === 'female' ? '♀' : '?' }}
              </span>
            </div>
            <div class="meta">
              {{ typeText[item.animalType] || '其他' }}
              <span class="dot">·</span>
              {{ formatAge(item) }}
              <span class="dot">·</span>
              {{ item.city || '未知' }}
            </div>
            <div class="tags" v-if="item.tags && item.tags.length">
              <span v-for="tag in item.tags.slice(0, 2)" :key="tag" class="tag">{{ tag }}</span>
            </div>
          </div>
        </div>
      </div>

      <el-empty v-else-if="!loading" description="暂时没有等待助养的它，晚点再来看看？"/>
    </section>

    <!-- 常见问题 -->
    <section class="section faq">
      <h2>常见问题</h2>
      <el-collapse v-model="activeFaq">
        <el-collapse-item
            v-for="(item, i) in faqs"
            :key="i"
            :title="item.q"
            :name="i"
        >
          <p>{{ item.a }}</p>
        </el-collapse-item>
      </el-collapse>
    </section>

    <!-- 云助养服务说明 -->
    <section class="section terms">
      <h2>云助养服务说明</h2>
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

    <!-- 底部结算 -->
    <section class="settle-bar" v-if="selectedAnimals.length > 0">
      <div class="settle-info">
        <span class="count">已选 {{ selectedAnimals.length }} 只</span>
        <span class="divider">·</span>
        <span class="plan-text">{{ selectedPlanLabel }}</span>
        <span class="divider">·</span>
        <span class="total">¥{{ totalAmount }}</span>
      </div>
      <el-button class="cta-btn" round @click="openSponsorDialog">
        提交助养申请
      </el-button>
    </section>

    <!-- 助养申请弹窗 -->
    <el-dialog
        v-model="sponsorVisible"
        title="提交助养申请"
        width="560px"
        align-center
        destroy-on-close
        class="sponsor-dialog"
    >
      <div class="sponsor-summary">
        <div class="row">
          <span class="label">助养方式</span>
          <span class="value">{{ selectedPlanLabel }}</span>
        </div>
        <div class="row">
          <span class="label">助养动物</span>
          <span class="value">{{ selectedAnimalNames }}</span>
        </div>
        <div class="row">
          <span class="label">合计金额</span>
          <span class="value total">¥{{ totalAmount }}</span>
        </div>
      </div>

      <el-form
          ref="sponsorFormRef"
          :model="sponsorForm"
          :rules="sponsorRules"
          label-width="90px"
          size="small"
          class="sponsor-form"
      >
        <el-form-item label="称呼" prop="name">
          <el-input v-model="sponsorForm.name" placeholder="怎么称呼你"/>
        </el-form-item>

        <el-form-item label="手机号" prop="phone">
          <el-input v-model="sponsorForm.phone" placeholder="方便救助站联系你"/>
        </el-form-item>

        <el-form-item label="微信号" prop="wechat">
          <el-input v-model="sponsorForm.wechat" placeholder="请输入微信号"/>
        </el-form-item>

        <el-form-item label="留言" prop="message">
          <el-input
              v-model="sponsorForm.message"
              type="textarea"
              :rows="2"
              maxlength="200"
              show-word-limit
              placeholder="选填，给它的悄悄话"
          />
        </el-form-item>

        <el-form-item prop="agree">
          <el-checkbox v-model="sponsorForm.agree">
            我已阅读并同意《云助养服务说明》，愿意按约定持续支持。
          </el-checkbox>
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button class="footer-btn" @click="sponsorVisible = false">取消</el-button>
          <el-button class="footer-btn cta-btn" :loading="submitting" @click="handleSubmit">
            提交申请
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElNotification } from 'element-plus'
import { Check } from '@element-plus/icons-vue'
import { getAdoptableAnimals } from '@/api/Adoption.ts'
import type { AdoptableAnimal, AnimalListQueryDto } from '@/types/Adoption.ts'
import { getSponsorPlans, submitSponsorApplication } from "@/api/Sponsor.ts"
import type { SponsorApplicationDto, SponsorPlan } from "@/types/Sponsor.ts"

// ============ 助养方案（从接口获取） ============
const plans = ref<SponsorPlan[]>([])
const planLoading = ref(false)

const loadPlans = async () => {
  planLoading.value = true
  try {
    const res = await getSponsorPlans()
    plans.value = res
    selectedPlan.value = res[0]?.value || ''
  } catch (e) {
    console.error('加载助养方案失败：', e)
  } finally {
    planLoading.value = false
  }
}

const selectedPlan = ref('')

const selectedPlanLabel = computed(() => {
  return plans.value.find(p => p.value === selectedPlan.value)?.label || ''
})

const selectedPlanAmount = computed(() => {
  return plans.value.find(p => p.value === selectedPlan.value)?.amount || 0
})

// ============ 助养人的权益 ============
const benefits = [
  { icon: '📬', title: '定期近况', desc: '每月收到它的照片和近况，不错过它的成长。' },
  { icon: '📹', title: '视频探视', desc: '可随时与救助站预约视频通话，隔着屏幕看看它。' },
  { icon: '🏠', title: '到站看望', desc: '方便时提前联系救助站，到站陪它玩一会儿。' },
  { icon: '🎁', title: '专属纪念', desc: '助养满 6 个月，可收到一份它的纪念照或小徽章。' },
  { icon: '📊', title: '费用透明', desc: '每月可查看助养费用的使用明细。' },
  { icon: '🔄', title: '随时暂停', desc: '如遇困难，可随时暂停或终止助养，不产生额外费用。' }
]

// ============ 定期近况 ============
const updates = [
  {
    freq: '每月',
    title: '月度照片与近况',
    desc: '救助站会发来它本月的照片和简短近况，比如吃得好不好、精神如何。'
  },
  {
    freq: '每季',
    title: '视频通话',
    desc: '可与救助站预约视频通话，和它打个招呼、看它一眼。'
  },
  {
    freq: '半年',
    title: '半年报告',
    desc: '包含它的健康状况、体重变化、日常记录，以及助养费用的使用情况。'
  },
  {
    freq: '随时',
    title: '到站看望',
    desc: '方便时，提前联系救助站，可以到站看望它，陪它玩、喂它吃。'
  }
]

// ============ 动物列表 ============
const animalList = ref<AdoptableAnimal[]>([])
const page = ref(1)
const pageSize = ref(12)
const loading = ref(false)
const finished = ref(false)

const typeText: Record<string, string> = {
  cat: '🐱',
  dog: '🐶'
}

const formatAge = (item: any) => {
  if (item.age && item.age > 0) return `${item.age}岁`
  if (item.ageMonth && item.ageMonth > 0) return `${item.ageMonth}个月`
  return '年龄未知'
}

const loadAnimals = async () => {
  loading.value = true
  try {
    const query: AnimalListQueryDto = {
      page: page.value,
      pageSize: pageSize.value
    }
    const res = await getAdoptableAnimals(query)
    animalList.value = [...animalList.value, ...res]
    if (res.length < pageSize.value) {
      finished.value = true
    }
  } catch (e) {
    console.error('加载待助养动物失败：', e)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadPlans()
  loadAnimals()
})

// ============ 选择 ============
const selectedAnimals = ref<number[]>([])

const toggleAnimal = (id: number) => {
  const index = selectedAnimals.value.indexOf(id)
  if (index > -1) {
    selectedAnimals.value.splice(index, 1)
  } else {
    selectedAnimals.value.push(id)
  }
}

const selectedAnimalNames = computed(() => {
  return animalList.value
      .filter(a => selectedAnimals.value.includes(a.id))
      .map(a => a.name)
      .join('、')
})

const totalAmount = computed(() => {
  return selectedPlanAmount.value * selectedAnimals.value.length
})

// ============ 常见问题 ============
const faqs = [
  {
    q: '助养和领养有什么区别？',
    a: '助养不改变动物的生活地点，它仍留在救助站；领养则是把它接回家。两者可以同时存在，助养不影响它被领养。'
  },
  { q: '助养费用会怎么用？', a: '全部用于该动物的口粮、用品、医疗等，平台不收取额外费用，每月可查看使用明细。' },
  { q: '可以助养多只吗？', a: '可以，本页面支持多选，每只动物单独计算助养费用。' },
  { q: '可以随时停止助养吗？', a: '可以，随时可暂停或终止，不产生额外费用，助养期间已花费的费用不退。' },
  { q: '能去看它吗？', a: '当然可以！提前联系救助站预约，到站看望、陪它玩。也可以预约视频通话。' },
  { q: '如果它被领养了呢？', a: '救助站会提前通知你，剩余助养费用会退还，或经你同意转给其他等待助养的动物。' }
]

const activeFaq = ref([0])

// ============ 云助养服务说明 ============
const terms = [
  {
    title: '一、关于云助养',
    items: [
      '云助养不是领养，动物仍留在救助站生活。',
      '你通过每月固定支持，帮助它获得更好的食物、用品和医疗。',
      '助养不影响动物继续被领养，如被领养会提前通知你。'
    ]
  },
  {
    title: '二、关于费用',
    items: [
      '助养费用按月计算，用于动物的口粮、用品、医疗等。',
      '平台不收取额外费用，所有款项直接进入救助站账户。',
      '你可以随时暂停或终止助养，已发生费用不退。'
    ]
  },
  {
    title: '三、关于反馈与见面',
    items: [
      '救助站会定期更新动物的照片或视频。',
      '你可以随时预约视频通话。',
      '如方便，也可以到救助站看望它。'
    ]
  },
  {
    title: '四、关于平台的角色',
    items: [
      '平台是信息发布与对接平台，不直接参与救助站运营。',
      '平台不担保动物的健康状况，不介入你与救助站的纠纷。',
      '平台有权对违规救助站终止合作。'
    ]
  },
  {
    title: '五、关于隐私',
    items: [
      '你的联系方式仅用于助养对接与近况反馈。',
      '平台不会将你的信息用于其他商业用途。'
    ]
  }
]

const activeTerms = ref([0])

// ============ 助养弹窗 ============
const sponsorVisible = ref(false)
const submitting = ref(false)
const sponsorFormRef = ref<any>()

const createEmptyForm = () => ({
  name: '',
  phone: '',
  wechat: '',
  message: '',
  agree: false
})

const sponsorForm = reactive(createEmptyForm())

const sponsorRules = {
  name: [{ required: true, message: '请填写称呼', trigger: 'blur' }],
  phone: [
    { required: true, message: '请填写手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  wechat: [{ required: true, message: '请填写微信号', trigger: 'blur' }],
  agree: [
    {
      validator: (_rule: any, value: boolean, callback: (e?: Error) => void) => {
        if (!value) callback(new Error('请先阅读并同意云助养服务说明'))
        else callback()
      },
      trigger: 'change'
    }
  ]
}

const openSponsorDialog = () => {
  if (selectedAnimals.value.length === 0) {
    ElNotification({
      title: '提交失败',
      message: '请先选择想助养的动物',
      type: 'warning',
      zIndex: 9999
    })
    return
  }
  if (!selectedPlan.value) {
    ElNotification({
      title: '提交失败',
      message: '请先选择助养方式',
      type: 'warning',
      zIndex: 9999
    })
    return
  }
  Object.assign(sponsorForm, createEmptyForm())
  sponsorVisible.value = true
}

const handleSubmit = async () => {
  if (!sponsorFormRef.value) return

  try {
    await sponsorFormRef.value.validate()
  } catch {
    return
  }

  submitting.value = true
  try {
    const payload: SponsorApplicationDto = {
      plan: selectedPlan.value,
      animalIds: selectedAnimals.value,
      name: sponsorForm.name,
      phone: sponsorForm.phone,
      wechat: sponsorForm.wechat,
      message: sponsorForm.message || undefined,
      agree: sponsorForm.agree,
      totalAmount: totalAmount.value
    }

    await submitSponsorApplication(payload)

    sponsorVisible.value = false
    sponsorFormRef.value.resetFields()
    selectedAnimals.value = []

    ElNotification({
      title: '申请已提交',
      message: '我们会在 1~3 个工作日内联系你，请保持手机畅通',
      type: 'success',
      zIndex: 9999
    })
  } catch (e) {
    console.error('提交失败：', e)
    ElNotification({
      title: '提交失败',
      message: '提交失败，请稍后重试',
      type: 'error',
      zIndex: 9999
    })
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.sponsor-page {
  min-height: 100vh;
  background: #fafafa;
  padding-bottom: 100px;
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
  margin-bottom: 6px;
}

.hero .tip {
  font-size: 14px;
  color: #999999;
}

.section {
  max-width: 1100px;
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

.intro {
  text-align: center;
  max-width: 800px;
}

.intro p {
  font-size: 15px;
  color: #666666;
  line-height: 2;
  margin: 6px 0;
}

.plan-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}

.plan-card {
  background: #fff;
  border: 2px solid #eeeeee;
  border-radius: 16px;
  padding: 32px 24px;
  text-align: center;
  cursor: pointer;
  transition: all 0.2s;
}

.plan-card:hover {
  border-color: #d0d0d0;
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06);
}

.plan-card.active {
  border-color: #1a1a1a;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
}

.plan-card .plan-icon {
  font-size: 36px;
  margin-bottom: 12px;
}

.plan-card h3 {
  font-size: 18px;
  color: #1a1a1a;
  margin-bottom: 16px;
  font-weight: 600;
}

.plan-price {
  margin-bottom: 12px;
}

.plan-price .amount {
  font-size: 32px;
  font-weight: 700;
  color: #1a1a1a;
}

.plan-price .unit {
  font-size: 14px;
  color: #999999;
}

.plan-desc {
  font-size: 13px;
  color: #888888;
  margin-bottom: 16px;
}

.plan-items {
  list-style: none;
  padding: 0;
  margin: 0;
  text-align: left;
}

.plan-items li {
  font-size: 13px;
  color: #666666;
  padding: 4px 0;
  padding-left: 18px;
  position: relative;
}

.plan-items li::before {
  content: '✓';
  position: absolute;
  left: 0;
  color: #1a1a1a;
  font-weight: 600;
}

.benefit-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.benefit-card {
  background: #fff;
  border: 1px solid #eeeeee;
  border-radius: 12px;
  padding: 28px 22px;
  text-align: center;
  transition: all 0.2s;
}

.benefit-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06);
  border-color: #d0d0d0;
}

.benefit-card .benefit-icon {
  font-size: 32px;
  margin-bottom: 12px;
}

.benefit-card h3 {
  font-size: 16px;
  color: #1a1a1a;
  margin-bottom: 8px;
  font-weight: 600;
}

.benefit-card p {
  font-size: 13px;
  color: #888888;
  line-height: 1.7;
}

.update-list {
  max-width: 800px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.update-item {
  display: flex;
  gap: 20px;
  background: #fff;
  border: 1px solid #eeeeee;
  border-radius: 12px;
  padding: 20px 24px;
  align-items: center;
}

.update-badge {
  flex-shrink: 0;
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: #1a1a1a;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 600;
}

.update-body h3 {
  font-size: 16px;
  color: #1a1a1a;
  margin-bottom: 6px;
  font-weight: 600;
}

.update-body p {
  font-size: 13px;
  color: #888888;
  line-height: 1.7;
  margin: 0;
}

.meet-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.meet-card {
  background: #fff;
  border: 1px solid #eeeeee;
  border-radius: 12px;
  padding: 32px 24px;
  text-align: center;
  transition: all 0.2s;
}

.meet-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06);
  border-color: #d0d0d0;
}

.meet-card .meet-icon {
  font-size: 36px;
  margin-bottom: 14px;
}

.meet-card h3 {
  font-size: 16px;
  color: #1a1a1a;
  margin-bottom: 10px;
  font-weight: 600;
}

.meet-card p {
  font-size: 13px;
  color: #888888;
  line-height: 1.7;
}

.steps {
  padding-bottom: 40px;
}

.steps :deep(.el-step__title) {
  font-size: 14px;
  font-weight: 600;
  color: #1a1a1a;
}

.steps :deep(.el-step__description) {
  font-size: 12px;
  line-height: 1.6;
  color: #999999;
}

.steps :deep(.el-step__head.is-finish) {
  color: #1a1a1a;
  border-color: #1a1a1a;
}

.steps :deep(.el-step__head.is-finish .el-step__line) {
  background-color: #cccccc;
}

.steps :deep(.el-step__head.is-finish .el-step__icon) {
  background: #1a1a1a;
  border-color: #1a1a1a;
  color: #ffffff;
}

.animal-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.animal-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  border: 2px solid #eeeeee;
  cursor: pointer;
  transition: all 0.2s;
}

.animal-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06);
  border-color: #d0d0d0;
}

.animal-card.selected {
  border-color: #1a1a1a;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
}

.animal-card .pic {
  position: relative;
  width: 100%;
  aspect-ratio: 4 / 3;
  overflow: hidden;
  background: #f5f7fa;
}

.animal-card .pic img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.animal-card .check {
  position: absolute;
  top: 10px;
  left: 10px;
  width: 26px;
  height: 26px;
  border-radius: 50%;
  background: #1a1a1a;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
}

.status-tag {
  position: absolute;
  top: 10px;
  right: 10px;
  padding: 2px 10px;
  border-radius: 10px;
  font-size: 12px;
  color: #fff;
  background: rgba(26, 26, 26, 0.8);
}

.animal-card .info {
  padding: 14px 16px 16px;
}

.animal-card .title {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 6px;
}

.animal-card .name {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
}

.animal-card .gender {
  font-size: 14px;
  font-weight: 600;
}

.animal-card .gender.male {
  color: #409eff;
}

.animal-card .gender.female {
  color: #f56c6c;
}

.animal-card .meta {
  font-size: 13px;
  color: #909399;
  display: flex;
  align-items: center;
  gap: 4px;
  margin-bottom: 8px;
}

.animal-card .meta .dot {
  color: #dcdfe6;
}

.animal-card .tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.animal-card .tag {
  font-size: 12px;
  color: #1a1a1a;
  background: #f0f0f0;
  padding: 2px 8px;
  border-radius: 8px;
}

.faq {
  max-width: 800px;
}

.faq :deep(.el-collapse-item__header) {
  font-size: 15px;
  color: #1a1a1a;
  font-weight: 500;
}

.faq :deep(.el-collapse-item__content) {
  font-size: 14px;
  color: #666666;
  line-height: 1.8;
}

.faq :deep(.el-collapse),
.faq :deep(.el-collapse-item__wrap),
.faq :deep(.el-collapse-item__header) {
  border-color: #eeeeee;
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
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #666;
}

.settle-info .count {
  color: #1a1a1a;
  font-weight: 600;
}

.settle-info .divider {
  color: #dcdfe6;
}

.settle-info .total {
  font-size: 18px;
  font-weight: 700;
  color: #1a1a1a;
}

.cta-btn {
  background: #1a1a1a !important;
  border-color: #1a1a1a !important;
  color: #ffffff !important;
  padding: 12px 32px !important;
  font-size: 15px !important;
}

.cta-btn:hover {
  background: #333333 !important;
  border-color: #333333 !important;
}

.sponsor-dialog .sponsor-summary {
  background: #fafafa;
  border-radius: 10px;
  padding: 16px 20px;
  margin-bottom: 20px;
}

.sponsor-dialog .row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 6px 0;
  font-size: 14px;
}

.sponsor-dialog .row .label {
  color: #909399;
}

.sponsor-dialog .row .value {
  color: #1a1a1a;
  font-weight: 500;
}

.sponsor-dialog .row .value.total {
  font-size: 18px;
  font-weight: 700;
}

.sponsor-dialog :deep(.el-form-item) {
  margin-bottom: 14px;
}

.sponsor-dialog :deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
  background-color: #1a1a1a;
  border-color: #1a1a1a;
}

.sponsor-dialog :deep(.el-checkbox__input.is-checked + .el-checkbox__label) {
  color: #1a1a1a;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.footer-btn {
  width: 100px;
  height: 34px;
  padding: 0;
  font-size: 14px;
}

.footer-btn.cta-btn {
  background: #1a1a1a !important;
  border-color: #1a1a1a !important;
  color: #ffffff !important;
}

.footer-btn.cta-btn:hover {
  background: #333333 !important;
  border-color: #333333 !important;
}

@media (max-width: 1100px) {
  .animal-grid {
    grid-template-columns: repeat(3, 1fr);
  }

  .benefit-grid,
  .meet-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .hero {
    padding: 60px 20px;
  }

  .hero h1 {
    font-size: 26px;
  }

  .hero p {
    font-size: 14px;
  }

  .section {
    padding: 40px 16px;
  }

  .section h2 {
    font-size: 20px;
  }

  .plan-grid {
    grid-template-columns: 1fr;
  }

  .benefit-grid,
  .meet-grid {
    grid-template-columns: 1fr;
  }

  .animal-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }

  .update-item {
    flex-direction: column;
    text-align: center;
    gap: 12px;
  }

  .settle-bar {
    flex-direction: column;
    gap: 12px;
    padding: 12px 16px;
  }

  .settle-info {
    font-size: 13px;
  }
}

@media (max-width: 480px) {
  .animal-grid {
    grid-template-columns: 1fr;
  }
}
</style>