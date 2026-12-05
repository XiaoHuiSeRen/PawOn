<template>
  <div class="rescue-page">
    <!-- 头部 -->
    <section class="hero">
      <h1>让每一份善意被看见</h1>
      <p>在这里，成立你的救助站，或让已有的它被更多人找到</p>
    </section>

    <!-- 两个入口 -->
    <section class="section entry">
      <div class="entry-grid">
        <!-- 成立救助站 -->
        <div class="entry-card">
          <div class="icon">🐾</div>
          <h3>我要成立救助站</h3>
          <p>还没有救助站？从零开始，在平台上建立属于你的救助站。</p>
          <el-button class="cta-btn" round @click="openForm('create')">
            立即成立
          </el-button>
        </div>

        <!-- 带站入驻 -->
        <div class="entry-card dark">
          <div class="icon">🏠</div>
          <h3>带我的救助站入驻</h3>
          <p>已有线下救助站？把你的站带到平台上，让更多人看见你。</p>
          <el-button class="cta-btn-white" round @click="openForm('join')">
            申请入驻
          </el-button>
        </div>
      </div>
    </section>

    <!-- 入驻条件 -->
    <section class="section conditions">
      <h2>入驻条件</h2>
      <p class="subtitle">在提交申请之前，请先确认你是否满足以下条件</p>

      <div class="condition-grid">
        <div v-for="(item, i) in conditions" :key="i" class="condition-item">
          <el-icon class="check"><CircleCheck /></el-icon>
          <span>{{ item }}</span>
        </div>
      </div>
    </section>

    <!-- 入驻流程 -->
    <section class="section steps">
      <h2>入驻流程</h2>
      <p class="subtitle">从提交到开通，通常需要 3~5 个工作日</p>
      <el-steps :active="5" align-center finish-status="success">
        <el-step title="提交申请" description="填写救助站基本信息，留下联系方式" />
        <el-step title="资料审核" description="平台会在 3 个工作日内完成初审" />
        <el-step title="实地 / 线上核验" description="根据情况安排实地走访或线上视频核验" />
        <el-step title="签署协议" description="双方确认后签署入驻协议，明确权责" />
        <el-step title="开通账号" description="开通救助站账号，即可发布待领养信息" />
      </el-steps>
    </section>

    <!-- 入驻条款 -->
    <section class="section terms">
      <h2>入驻条款</h2>
      <p class="subtitle">请在提交申请前，仔细阅读以下约定</p>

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

      <div class="term-agree">
        <el-checkbox v-model="agreed">
          我已阅读并同意以上入驻条款
        </el-checkbox>
      </div>
    </section>

    <!-- 底部 CTA -->
    <section class="cta">
      <h2>如果你准备好了，就从这个按钮开始</h2>
      <div class="cta-buttons">
        <el-button class="cta-btn" round @click="openForm('create')">
          立即成立
        </el-button>
        <el-button class="cta-btn-light" round @click="openForm('join')">
          申请入驻
        </el-button>
      </div>
    </section>

    <!-- 入驻表单弹窗 -->
    <el-dialog
        v-model="formVisible"
        :title="formMode === 'create' ? '成立救助站' : '带站入驻申请'"
        width="680px"
        align-center
        destroy-on-close
        class="rescue-form-dialog"
    >
      <el-form
          ref="formRef"
          :model="form"
          :rules="formRules"
          label-width="100px"
          label-position="right"
          size="small"
      >
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="救助站名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入救助站名称"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系人" prop="contactName">
              <el-input v-model="form.contactName" placeholder="请输入联系人称呼"/>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="form.phone" placeholder="方便我们联系你"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="微信号" prop="wechat">
              <el-input v-model="form.wechat" placeholder="请输入微信号"/>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="所在城市" prop="city">
              <el-select v-model="form.city" placeholder="请选择所在城市" clearable filterable style="width: 100%">
                <el-option
                    v-for="city in cityOptions"
                    :key="city"
                    :label="city"
                    :value="city"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="详细地址" prop="address">
              <el-input v-model="form.address" placeholder="请输入详细地址"/>
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 带站入驻才显示 -->
        <template v-if="formMode === 'join'">
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="成立时间" prop="foundYear">
                <el-input-number v-model="form.foundYear" :min="1990" :max="2100" style="width: 100%" placeholder="请输入成立年份"/>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="现有动物数" prop="animalCount">
                <el-input-number v-model="form.animalCount" :min="0" :max="9999" style="width: 100%" placeholder="请输入现有动物数量"/>
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item label="收容场所" prop="venueType">
            <el-radio-group v-model="form.venueType">
              <el-radio label="自有场所">自有场所</el-radio>
              <el-radio label="租赁场所">租赁场所</el-radio>
              <el-radio label="合作寄养点">合作寄养点</el-radio>
            </el-radio-group>
          </el-form-item>
        </template>

        <el-form-item label="救助站简介" prop="intro">
          <el-input
              v-model="form.intro"
              type="textarea"
              :rows="3"
              maxlength="500"
              show-word-limit
              placeholder="简单介绍一下你的救助站"
          />
        </el-form-item>

        <el-form-item label="相关资质" prop="qualificationFiles">
          <el-upload
              ref="uploadRef"
              v-model:file-list="qualificationFiles"
              action="#"
              list-type="picture-card"
              :auto-upload="false"
              :limit="6"
              accept="image/*"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">选填，最多 6 张，如营业执照、动物防疫条件合格证等</div>
        </el-form-item>

        <el-form-item prop="agreeTerm">
          <el-checkbox v-model="form.agreeTerm">
            我已阅读并同意《救助站入驻条款》，所填信息真实有效。
          </el-checkbox>
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button class="footer-btn" @click="formVisible = false">取消</el-button>
          <el-button class="footer-btn cta-btn" :loading="submitting" @click="handleSubmit">
            提交申请
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import {ElMessage, ElNotification} from 'element-plus'
import { CircleCheck, Plus } from '@element-plus/icons-vue'
import {submitRescueApplicationCreate, submitRescueApplicationJoin} from "@/api/RescueStation.ts";

// ============ 入驻条件 ============
const conditions = [
  '年满 18 周岁，具备完全民事行为能力',
  '有固定的收容场所或合作寄养点',
  '能提供基本的喂养、医疗、清洁条件',
  '承诺科学救助，不虐待、不遗弃、不买卖动物',
  '接受平台回访与信息公开'
]

// ============ 入驻条款 ============
const terms = [
  {
    title: '一、关于救助站的基本要求',
    items: [
      '你应确保所填写的救助站信息真实、准确、完整。',
      '你应有固定的收容场所，或与合规寄养点有稳定合作。',
      '你应具备基本的动物喂养、医疗、清洁条件。'
    ]
  },
  {
    title: '二、关于动物福利',
    items: [
      '你承诺科学救助，不虐待、不遗弃、不买卖动物。',
      '你承诺为动物提供适龄绝育、定期疫苗、体内外驱虫。',
      '你承诺生病时及时就医，不因费用问题延误治疗。'
    ]
  },
  {
    title: '三、关于信息真实性',
    items: [
      '你发布的待领养信息应真实、准确，不得虚构或夸大。',
      '你应及时更新动物状态（待领养 / 审核中 / 已领养）。',
      '你不得借平台进行与救助无关的商业行为。'
    ]
  },
  {
    title: '四、关于领养与回访',
    items: [
      '你应认真审核领养人，确保动物进入合适的家庭。',
      '你应建立领养回访机制，了解动物后续生活状况。',
      '你应配合平台处理领养纠纷。'
    ]
  },
  {
    title: '五、关于平台的角色',
    items: [
      '平台是信息发布与对接平台，不直接参与救助与送养。',
      '平台不担保动物健康状况，不介入你与领养人的纠纷。',
      '平台有权对救助站信息进行审核、下架或终止合作。'
    ]
  },
  {
    title: '六、关于违规处理',
    items: [
      '如发现虐待、遗弃、买卖动物等行为，平台有权立即终止合作并举报。',
      '如发现信息造假、诱导捐款等行为，平台有权下架信息并追责。',
      '因救助站自身原因造成的损失，由救助站自行承担。'
    ]
  }
]

const activeTerms = ref([0])
const agreed = ref(false)

// ============ 城市选项 ============
const cityOptions = [
  '北京市', '上海市', '广州市', '深圳市', '佛山市', '东莞市',
  '珠海市', '中山市', '惠州市', '江门市', '杭州市', '宁波市',
  '南京市', '苏州市', '成都市', '重庆市', '武汉市', '长沙市',
  '西安市', '其他'
]

// ============ 表单 ============
const formVisible = ref(false)
const submitting = ref(false)
const formRef = ref()
const uploadRef = ref()
const formMode = ref<'create' | 'join'>('create')

// 资质图片文件列表
const qualificationFiles = ref<any[]>([])

const createEmptyForm = () => ({
  name: '',
  contactName: '',
  phone: '',
  wechat: '',
  city: '',
  address: '',
  foundYear: new Date().getFullYear(),
  animalCount: 0,
  venueType: '',
  intro: '',
  agreeTerm: false
})

const form = reactive(createEmptyForm())

const formRules = {
  name: [{ required: true, message: '请填写救助站名称', trigger: 'blur' }],
  contactName: [{ required: true, message: '请填写联系人', trigger: 'blur' }],
  phone: [
    { required: true, message: '请填写手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  wechat: [{ required: true, message: '请填写微信号', trigger: 'blur' }],
  city: [{ required: true, message: '请选择所在城市', trigger: 'change' }],
  address: [{ required: true, message: '请填写详细地址', trigger: 'blur' }],
  intro: [{ required: true, message: '请填写救助站简介', trigger: 'blur' }],
  agreeTerm: [
    {
      validator: (_rule: any, value: boolean, callback: (e?: Error) => void) => {
        if (!value) callback(new Error('请先阅读并同意入驻条款'))
        else callback()
      },
      trigger: 'change'
    }
  ]
}

const openForm = (mode: 'create' | 'join') => {
  if (!agreed.value) {
    ElMessage.warning('请先在下方阅读并同意入驻条款')
    document.querySelector('.terms')?.scrollIntoView({ behavior: 'smooth' })
    return
  }

  formMode.value = mode
  Object.assign(form, createEmptyForm())
  qualificationFiles.value = []
  uploadRef.value?.clearFiles()
  formVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()
  } catch {
    return
  }

  submitting.value = true
  try {
    const fd = new FormData()
    fd.append('mode', formMode.value)
    fd.append('name', form.name)
    fd.append('contactName', form.contactName)
    fd.append('phone', form.phone)
    fd.append('wechat', form.wechat)
    fd.append('city', form.city)
    fd.append('address', form.address)
    fd.append('foundYear', String(form.foundYear))
    fd.append('animalCount', String(form.animalCount))
    fd.append('venueType', form.venueType)
    fd.append('intro', form.intro)
    fd.append('agreeTerm', String(form.agreeTerm))
    qualificationFiles.value.forEach((file) => {
      if (file.raw) fd.append('qualificationFiles', file.raw)
    })

    if (formMode.value === 'create') {
      await submitRescueApplicationCreate(fd)
    } else {
      await submitRescueApplicationJoin(fd)
    }

    formVisible.value = false
    formRef.value.resetFields()
    qualificationFiles.value = []
    uploadRef.value?.clearFiles()

    ElNotification({
      title: '提交成功',
      message: '申请已提交，救助站会尽快联系你',
      type: 'success',
      zIndex: 9999
    })
  } catch (e) {
    ElNotification({
      title: '提交失败',
      message: '申请提交失败，请稍后再试',
      type: 'error',
      zIndex: 9999
    })
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.rescue-page {
  min-height: 100vh;
  background: #fafafa;
}

/* 头部 */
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

/* 通用区块 */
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

/* 主按钮 */
.cta-btn {
  background: #1a1a1a !important;
  border-color: #1a1a1a !important;
  color: #ffffff !important;
  padding: 20px 36px !important;
  font-size: 15px !important;
}

.cta-btn:hover {
  background: #333333 !important;
  border-color: #333333 !important;
}

/* 深色卡片里的白色按钮 */
.cta-btn-white {
  background: #ffffff !important;
  border: 1px solid #ffffff !important;
  color: #1a1a1a !important;
  padding: 20px 36px !important;
  font-size: 15px !important;
}

.cta-btn-white:hover {
  background: #f0f0f0 !important;
  border-color: #f0f0f0 !important;
  color: #1a1a1a !important;
}

/* 底部 CTA 的浅色描边按钮 */
.cta-btn-light {
  background: transparent !important;
  border: 1px solid #1a1a1a !important;
  color: #1a1a1a !important;
  padding: 20px 36px !important;
  font-size: 15px !important;
}

.cta-btn-light:hover {
  background: #1a1a1a !important;
  color: #ffffff !important;
}

/* 两个入口 */
.entry-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 32px;
  margin-top: 20px;
}

.entry-card {
  background: #ffffff;
  border-radius: 16px;
  padding: 48px 32px;
  text-align: center;
  border: 1px solid #eeeeee;
  transition: transform 0.2s, box-shadow 0.2s, border-color 0.2s;
}

.entry-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06);
  border-color: #d0d0d0;
}

.entry-card.dark {
  background: #1a1a1a;
  border-color: #1a1a1a;
}

.entry-card.dark h3 {
  color: #ffffff;
}

.entry-card.dark p {
  color: #cccccc;
}

.entry-card .icon {
  font-size: 44px;
  margin-bottom: 18px;
}

.entry-card h3 {
  font-size: 20px;
  color: #1a1a1a;
  margin-bottom: 12px;
  font-weight: 600;
}

.entry-card p {
  font-size: 14px;
  color: #888888;
  line-height: 1.7;
  margin-bottom: 28px;
}

/* 入驻条件 */
.condition-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 14px 48px;
  max-width: 800px;
  margin: 0 auto;
}

.condition-item {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 15px;
  color: #666666;
  padding: 10px 0;
}

.condition-item .check {
  color: #1a1a1a;
  font-size: 18px;
  flex-shrink: 0;
}

/* 入驻流程 */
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

/* 入驻条款 */
.terms {
  max-width: 800px;
}

.terms :deep(.el-collapse-item__header) {
  font-size: 15px;
  color: #1a1a1a;
  font-weight: 500;
}

.terms :deep(.el-collapse) {
  border-color: #eeeeee;
}

.terms :deep(.el-collapse-item__wrap) {
  border-color: #eeeeee;
}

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

.term-agree {
  margin-top: 24px;
  text-align: center;
}

.term-agree :deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
  background-color: #1a1a1a;
  border-color: #1a1a1a;
}

.term-agree :deep(.el-checkbox__input.is-checked + .el-checkbox__label) {
  color: #1a1a1a;
}

/* 底部 CTA */
.cta {
  text-align: center;
  padding: 60px 20px 100px;
}

.cta h2 {
  font-size: 24px;
  color: #1a1a1a;
  margin-bottom: 28px;
  font-weight: 600;
}

.cta-buttons {
  display: flex;
  justify-content: center;
  gap: 16px;
  flex-wrap: wrap;
}

/* 入驻弹窗 */
.rescue-form-dialog .el-dialog__body {
  max-height: 62vh;
  overflow-y: auto;
  padding: 16px 20px;
}

.rescue-form-dialog :deep(.el-form-item) {
  margin-bottom: 14px;
}

.rescue-form-dialog :deep(.el-form-item__label) {
  font-weight: 500;
  color: #333333;
}

.rescue-form-dialog :deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
  background-color: #1a1a1a;
  border-color: #1a1a1a;
}

.rescue-form-dialog :deep(.el-checkbox__input.is-checked + .el-checkbox__label) {
  color: #1a1a1a;
}

/* 上传提示 */
.upload-tip {
  font-size: 12px;
  color: #999999;
  margin-top: 6px;
  line-height: 1.6;
}

/* 弹窗底部按钮 */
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

/* 响应式 */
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

  .entry-grid {
    grid-template-columns: 1fr;
    gap: 20px;
  }

  .entry-card {
    padding: 32px 20px;
  }

  .condition-grid {
    grid-template-columns: 1fr;
    gap: 8px;
  }
}
</style>