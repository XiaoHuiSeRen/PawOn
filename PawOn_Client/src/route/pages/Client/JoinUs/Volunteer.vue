<template>
  <div class="volunteer-page">
    <!-- 头部 -->
    <section class="hero">
      <h1>成为它的那束光</h1>
      <p>每一次伸手，都可能改变一个生命的轨迹</p>
      <el-button class="cta-btn" size="large" round @click="openApply">
        立即报名
      </el-button>
    </section>

    <!-- 为什么需要你 -->
    <section class="section why">
      <h2>为什么需要你</h2>
      <p>救助站里，还有很多等待被看见的眼睛。</p>
      <p>它们需要的，不只是食物和屋檐，还有愿意停下来、伸出手的人。</p>
      <p>每一份时间、每一次转发、每一趟陪伴，都是它们重新相信世界的理由。</p>
    </section>

    <!-- 你可以做什么 -->
    <section class="section roles">
      <h2>你可以做什么</h2>
      <p class="subtitle">选一件你擅长或喜欢的事，就是最好的开始</p>

      <div class="role-grid">
        <div v-for="role in roles" :key="role.title" class="role-card">
          <div class="icon">{{ role.icon }}</div>
          <h3>{{ role.title }}</h3>
          <p>{{ role.desc }}</p>
        </div>
      </div>
    </section>

    <!-- 你会得到 -->
    <section class="section gains">
      <h2>成为志愿者，你会得到</h2>
      <p class="subtitle">除了付出，你也会带走一些东西</p>

      <div class="gain-grid">
        <div v-for="(item, i) in gains" :key="i" class="gain-item">
          <el-icon class="check"><CircleCheck /></el-icon>
          <span>{{ item }}</span>
        </div>
      </div>
    </section>

    <!-- 报名流程 -->
    <section class="section steps">
      <h2>报名流程</h2>
      <el-steps :active="4" align-center finish-status="success">
        <el-step title="填写报名" description="留下你的基本信息和想做的事" />
        <el-step title="审核沟通" description="我们会联系你，了解你的时间和意愿" />
        <el-step title="加入群组" description="拉你进志愿者群，同步最新需求" />
        <el-step title="开始服务" description="根据你的时间安排，参与具体任务" />
      </el-steps>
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

    <!-- 底部 CTA -->
    <section class="cta">
      <h2>如果你愿意，就从这个按钮开始</h2>
      <el-button class="cta-btn" size="large" round @click="openApply">
        立即报名
      </el-button>
    </section>

    <!-- 报名弹窗 -->
    <el-dialog
        v-model="applyVisible"
        title="志愿者报名"
        width="620px"
        align-center
        destroy-on-close
        class="volunteer-apply-dialog"
    >
      <el-form
          ref="applyFormRef"
          :model="applyForm"
          :rules="applyRules"
          label-width="90px"
          label-position="right"
          size="small"
      >
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="称呼" prop="name">
              <el-input v-model="applyForm.name" placeholder="怎么称呼你"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="applyForm.phone" placeholder="方便我们联系你"/>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="微信号" prop="wechat">
              <el-input v-model="applyForm.wechat" placeholder="请输入微信号"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="年龄" prop="age">
              <el-input-number v-model="applyForm.age" :min="16" :max="100" style="width: 100px" placeholder="请输入年龄"/>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="所在城市" prop="city">
              <el-select
                  v-model="applyForm.city"
                  placeholder="请选择所在城市"
                  clearable
                  filterable
                  style="width: 100%"
              >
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
            <el-form-item label="职业" prop="occupation">
              <el-input v-model="applyForm.occupation" placeholder="请输入职业"/>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="服务方向" prop="roles">
          <el-checkbox-group v-model="applyForm.roles">
            <el-checkbox
                v-for="role in roles"
                :key="role.title"
                :label="role.title"
            >
              {{ role.icon }} {{ role.title }}
            </el-checkbox>
          </el-checkbox-group>
        </el-form-item>

        <el-form-item label="可服务时间" prop="availableTime">
          <el-checkbox-group v-model="applyForm.availableTime">
            <el-checkbox label="工作日白天">工作日白天</el-checkbox>
            <el-checkbox label="工作日晚上">工作日晚上</el-checkbox>
            <el-checkbox label="周末">周末</el-checkbox>
            <el-checkbox label="时间灵活">时间灵活</el-checkbox>
          </el-checkbox-group>
        </el-form-item>

        <el-form-item label="个人介绍" prop="intro">
          <el-input
              v-model="applyForm.intro"
              type="textarea"
              :rows="3"
              maxlength="300"
              show-word-limit
              placeholder="简单介绍一下自己，以及为什么想成为志愿者"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button class="footer-btn" @click="applyVisible = false">取消</el-button>
          <el-button class="footer-btn cta-btn" :loading="applySubmitting" @click="handleApplySubmit">
            提交报名
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import {ElMessage, ElNotification} from 'element-plus'
import { CircleCheck } from '@element-plus/icons-vue'
import type {VolunteerApplicationDto} from "@/types/VolunteerApplicationFrom.ts";
import {submitVolunteerApplication} from "@/api/Volunteer.ts";

// ============ 角色数据 ============
const roles = [
  { icon: '🐾', title: '日常照料', desc: '喂食、清洁、陪伴，让它们知道被照顾的感觉。' },
  { icon: '📸', title: '拍摄记录', desc: '帮它们拍一张好照片，让更多人看见它们的好。' },
  { icon: '🚗', title: '运输接送', desc: '接送动物往返医院或救助站，路上有你不孤单。' },
  { icon: '💬', title: '领养回访', desc: '回访领养家庭，了解它们过得好不好。' },
  { icon: '📢', title: '宣传推广', desc: '转发、科普、传播，让更多人了解领养代替购买。' },
  { icon: '🎨', title: '活动策划', desc: '线下活动策划与执行，让更多人参与进来。' },
  { icon: '💻', title: '技术支持', desc: '平台开发、设计、运维，用专业能力帮上忙。' },
  { icon: '📦', title: '物资募集', desc: '募集粮、药品、用品，让救助站运转得更好。' }
]

// ============ 收获数据（8 条）============
const gains = [
  '一群同样温柔的人',
  '与动物相处的治愈时光',
  '志愿服务时长证明（如需）',
  '参与线下活动、培训的机会',
  '优先参与领养、救助行动',
  '志愿者专属纪念徽章',
  '定期团建与分享会',
  '一段值得回味的经历'
]

// ============ 城市选项 ============
const cityOptions = [
  '北京市',
  '上海市',
  '广州市',
  '深圳市',
  '佛山市',
  '东莞市',
  '珠海市',
  '中山市',
  '惠州市',
  '江门市',
  '杭州市',
  '宁波市',
  '南京市',
  '苏州市',
  '成都市',
  '重庆市',
  '武汉市',
  '长沙市',
  '西安市',
  '其他'
]

// ============ 常见问题 ============
const faqs = [
  { q: '需要固定时间吗？', a: '不需要，按你的空闲时间来，哪怕每月一次也很好。' },
  { q: '没有经验可以吗？', a: '可以，我们会提供简单培训，也会有人带你。' },
  { q: '可以只做线上吗？', a: '可以，转发、设计、开发、文案都是很重要的支持。' },
  { q: '有年龄限制吗？', a: '年满 18 周岁可独立参与，未成年人需监护人同意。' }
]

const activeFaq = ref([0])

// ============ 报名弹窗 ============
const applyVisible = ref(false)
const applySubmitting = ref(false)
const applyFormRef = ref()

const createEmptyApplyForm = () => ({
  name: '',
  phone: '',
  wechat: '',
  age: 18,
  city: '',
  occupation: '',
  roles: [] as string[],
  availableTime: [] as string[],
  intro: ''
})

const applyForm: VolunteerApplicationDto = reactive(createEmptyApplyForm())

const applyRules = {
  name: [{ required: true, message: '请填写称呼', trigger: 'blur' }],
  phone: [
    { required: true, message: '请填写手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  wechat: [{ required: true, message: '请填写微信号', trigger: 'blur' }],
  age: [{ required: true, message: '请填写年龄', trigger: 'change' }],
  city: [{ required: true, message: '请选择所在城市', trigger: 'change' }],
  occupation: [{ required: true, message: '请填写职业', trigger: 'blur' }],
  roles: [{ required: true, type: 'array', message: '请至少选择一项服务方向', trigger: 'change' }],
  availableTime: [{ required: true, type: 'array', message: '请选择可服务时间', trigger: 'change' }],
  intro: [{ required: true, message: '请简单介绍一下自己', trigger: 'blur' }]
}

const openApply = () => {
  Object.assign(applyForm, createEmptyApplyForm())
  applyVisible.value = true
}

const handleApplySubmit = async () => {
  if (!applyFormRef.value) return

  try {
    await applyFormRef.value.validate()
  } catch {
    return
  }

  applySubmitting.value = true
  try {

    await submitVolunteerApplication(applyForm)
    applyVisible.value = false
    applyFormRef.value.resetFields()

    ElNotification({
      title: '提交成功',
      message: '申请已提交，平台会尽快联系你',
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
    applySubmitting.value = false
  }
}
</script>

<style scoped>
.volunteer-page {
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
  margin-bottom: 32px;
}

/* 主按钮 */
.cta-btn {
  background: #1a1a1a !important;
  border-color: #1a1a1a !important;
  color: #ffffff !important;
  padding: 22px 40px !important;
  font-size: 15px !important;
}

.cta-btn:hover {
  background: #333333 !important;
  border-color: #333333 !important;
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

/* 为什么需要你 */
.why {
  text-align: center;
}

.why p {
  font-size: 15px;
  color: #666666;
  line-height: 2;
  margin: 6px 0;
}

/* 角色网格 */
.role-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-top: 20px;
}

.role-card {
  background: #ffffff;
  border-radius: 12px;
  padding: 28px 20px;
  text-align: center;
  border: 1px solid #eeeeee;
  transition: transform 0.2s, box-shadow 0.2s, border-color 0.2s;
}

.role-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06);
  border-color: #d0d0d0;
}

.role-card .icon {
  font-size: 32px;
  margin-bottom: 12px;
}

.role-card h3 {
  font-size: 16px;
  color: #1a1a1a;
  margin-bottom: 8px;
  font-weight: 600;
}

.role-card p {
  font-size: 13px;
  color: #888888;
  line-height: 1.7;
}

.gain-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px 48px;
  max-width: 720px;
  margin: 0 auto;
  justify-items: center;
}

.gain-item {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  font-size: 15px;
  color: #666666;
  padding: 10px 0;
  width: 100%;
}

.gain-item .check {
  color: #1a1a1a;
  font-size: 18px;
  flex-shrink: 0;
}

/* 报名流程 */
.steps {
  padding-bottom: 40px;
}

.steps :deep(.el-step__title) {
  font-size: 15px;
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

/* 常见问题 */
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

.faq :deep(.el-collapse) {
  border-color: #eeeeee;
}

.faq :deep(.el-collapse-item__wrap) {
  border-color: #eeeeee;
}

.faq :deep(.el-collapse-item__header) {
  border-color: #eeeeee;
}

/* 底部 CTA */
.cta {
  text-align: center;
  padding: 80px 20px 100px;
}

.cta h2 {
  font-size: 24px;
  color: #1a1a1a;
  margin-bottom: 24px;
  font-weight: 600;
}

/* 报名弹窗 */
.volunteer-apply-dialog .el-dialog__body {
  max-height: 62vh;
  overflow-y: auto;
  padding: 16px 20px;
}

.volunteer-apply-dialog :deep(.el-form-item) {
  margin-bottom: 14px;
}

.volunteer-apply-dialog :deep(.el-form-item__label) {
  font-weight: 500;
  color: #333333;
}

.volunteer-apply-dialog :deep(.el-checkbox-group) {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 16px;
}

.volunteer-apply-dialog :deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
  background-color: #1a1a1a;
  border-color: #1a1a1a;
}

.volunteer-apply-dialog :deep(.el-checkbox__input.is-checked + .el-checkbox__label) {
  color: #1a1a1a;
}

/* 弹窗底部按钮 */
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.footer-btn {
  width: 100px;
  height: 45px;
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
@media (max-width: 1100px) {
  .role-grid {
    grid-template-columns: repeat(3, 1fr);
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

  .role-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }

  .role-card {
    padding: 20px 14px;
  }

  .role-card .icon {
    font-size: 26px;
  }

  .gain-grid {
    grid-template-columns: 1fr;
    gap: 8px;
    max-width: 100%;
  }
}

@media (max-width: 480px) {
  .role-grid {
    grid-template-columns: 1fr;
  }
}
</style>