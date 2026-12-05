<template>
  <el-dialog v-model="dialogTableVisible" title="谢谢你愿意为一只流浪的小生命停下脚步" width="800">
    <el-scrollbar height="530px">
      <section>
        <h4>一、关于你提供的信息</h4>
        <p>请尽量如实填写你看到的：它在哪、什么时候发现的、现在状况怎么样、有没有受伤。你描述的每一个细节，都可能帮救助人更快找到它。</p>
        <p>请留下能联系到你的方式。如果联系不上，这份求助可能会错过最佳的救助时机。</p>
        <p>如果你不是第一个发现它的人，也请告诉我们信息来源，不要替别人“代发”或使用不属于你的照片。</p>

        <h4>二、关于平台能做什么、不能做什么</h4>
        <p>我们是一个信息对接平台，负责把你的求助传递给有能力的救助人、志愿者和合作机构。但我们无法亲自赶到现场，也不能保证一定有人能响应。</p>
        <p>每只动物的处境、每个地区的资源都不一样，救助结果和响应时间我们无法承诺。如果它情况危急，请优先联系附近的动物医院、公安或当地流浪动物管理部门，不要只依赖平台。</p>
        <p>我们理解你着急，但请也给救助人一点时间。他们大多是利用自己的休息时间在帮忙。</p>

        <h4>三、关于你和救助人之间</h4>
        <p>如果你暂时能照看它，请在保证自身安全的前提下，给它一点水、一点遮挡。哪怕只是让它在原地少受一点罪，也很重要。</p>
        <p>救助人联系你之后，交接的时间、地点、方式请你们互相商量。平台不介入线下交接，如果过程中有分歧，需要你们自行沟通解决。</p>
        <p>涉及医疗费、运输费、寄养费等，由你和救助人/机构自行协商。平台不垫付、不担保，也请不要借救助名义向他人索要财物或诱导捐款。</p>
        <p>如果它攻击性较强、疑似有传染病或伤势严重，请不要徒手去抓，联系专业人员处理。你的安全同样重要。</p>

        <h4>四、关于公共安全和法律</h4>
        <p>救助过程中请遵守当地的养犬、养猫及野生动物管理规定。</p>
        <p>如果它出现在小区、商场、他人院落等地方，请先和物业或权利人打个招呼，避免不必要的误会。</p>
        <p>请不要在求助信息里泄露他人的住址、电话、身份证号等隐私。</p>

        <h4>五、关于你的信息会被怎么用</h4>
        <p>你提交的照片、视频、地点和联系方式，会被用于救助信息展示和志愿者对接。</p>
        <p>你的联系方式我们会尽量保护，只在救助对接需要时提供给响应方。</p>
        <p>请不要在信息里发布虐待、伤害动物的内容，也不要借求助做引流、营销或诈骗。一经发现，我们会删除信息并保留追责权利。</p>

        <h4>六、想提前告诉你的一些风险</h4>
        <p>流浪动物救助本身存在风险：可能被咬伤、抓伤，可能接触到传染病，也可能在运输或救助过程中出现意外。请在行动前评估自己的能力，不要勉强，也不要冒险。</p>
        <p>因不可抗力、第三方行为或动物自身状况造成的损失，平台在法律允许范围内不承担责任。</p>

      </section>
    </el-scrollbar>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="router.push('/')">不同意</el-button>
        <el-button type="primary" @click="dialogTableVisible = false">
          同意
        </el-button>
      </div>
    </template>
  </el-dialog>

  <div class="report-page">
    <!-- 顶部引导 -->
    <div class="page-header">
      <h1>给它一个被看见的机会</h1>
      <p>填写下面的信息，我们会把它传递给愿意伸出援手的救助人。</p>
      <p class="tip">请尽量如实填写，每一个细节都可能帮它更快获救。</p>
    </div>

    <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
        label-position="top"
        class="report-form"
    >
      <!-- 一、发现信息 -->
      <el-divider content-position="left">一、发现信息</el-divider>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="发现地点" prop="location">
            <el-input
                v-model="form.location"
                placeholder="请填写城市、区域及具体位置"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="发现时间" prop="foundTime">
            <el-date-picker
                v-model="form.foundTime"
                type="datetime"
                placeholder="选择发现时间"
                style="width: 100%"
            />
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="是否仍在原地" prop="stillThere">
        <el-radio-group v-model="form.stillThere">
          <el-radio label="yes">是，还在原地</el-radio>
          <el-radio label="no">否，已离开</el-radio>
          <el-radio label="unsure">不确定</el-radio>
        </el-radio-group>
      </el-form-item>

      <!-- 二、动物情况 -->
      <el-divider content-position="left">二、动物情况</el-divider>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="动物类型" prop="animalType">
            <el-select v-model="form.animalType" placeholder="请选择" style="width: 100%">
              <el-option label="猫" value="cat"/>
              <el-option label="狗" value="dog"/>
              <el-option label="其他" value="other"/>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="是否受伤" prop="injured">
            <el-radio-group v-model="form.injured">
              <el-radio label="yes">受伤</el-radio>
              <el-radio label="no">未见明显外伤</el-radio>
              <el-radio label="unsure">不确定</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="伤情 / 身体状况描述" prop="condition">
        <el-input
            v-model="form.condition"
            type="textarea"
            :rows="4"
            maxlength="500"
            show-word-limit
            placeholder="例如：后腿疑似骨折、精神萎靡、有血迹、疑似皮肤病等"
        />
      </el-form-item>

      <el-form-item label="上传照片/视频 最多 6 项，建议包含全身照和伤情特写" prop="photos">
        <el-upload
            action="#"
            list-type="picture-card"
            :auto-upload="false"
            v-model:file-list="form.photos"
            :limit="6"
            :on-change="handleUploadChange"
            :on-remove="handleUploadRemove"
        >
          <el-icon>
            <Plus/>
          </el-icon>
        </el-upload>
      </el-form-item>

      <!-- 三、你的联系方式 -->
      <el-divider content-position="left">三、你的联系方式</el-divider>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="称呼" prop="name">
            <el-input v-model="form.name" placeholder="怎么称呼你"/>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="form.phone" placeholder="方便救助人联系你"/>
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="微信号（选填）" prop="wechat">
        <el-input v-model="form.wechat" placeholder="选填，方便后续沟通"/>
      </el-form-item>

      <el-form-item label="是否愿意现场协助" prop="canHelp">
        <el-radio-group v-model="form.canHelp">
          <el-radio label="yes">愿意，可到场协助</el-radio>
          <el-radio label="no">不方便到场</el-radio>
          <el-radio label="maybe">视情况而定</el-radio>
        </el-radio-group>
      </el-form-item>

      <!-- 四、补充说明 -->
      <el-divider content-position="left">四、补充说明</el-divider>

      <el-form-item label="备注" prop="remark">
        <el-input
            v-model="form.remark"
            type="textarea"
            :rows="3"
            maxlength="300"
            show-word-limit
            placeholder="例如：附近有居民投喂、白天人流量大、它比较怕人等"
        />
      </el-form-item>

      <!-- 五、条款确认 -->
      <el-divider content-position="left">五、提交前请确认</el-divider>

      <el-form-item prop="agree">
        <el-checkbox v-model="form.agree">
          我已阅读并同意《报告与援助请求约定》，所填信息真实有效，愿意配合后续救助对接。
        </el-checkbox>
      </el-form-item>

      <el-form-item class="form-actions">
        <el-button type="primary" size="large" :loading="submitting" @click="handleSubmit">
          提交求助信息
        </el-button>
        <el-button size="large" @click="handleReset">重新填写</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import {ref, reactive, onMounted} from 'vue'
import {ElNotification} from 'element-plus'
import {Plus} from '@element-plus/icons-vue'
import {submitFromData} from "@/api/Aid.ts";
import router from "@/route/index.ts";

let dialogTableVisible = ref(false)
const formRef = ref(null)
const submitting = ref(false)

const form = reactive({
  location: '',
  foundTime: '',
  stillThere: '',
  animalType: '',
  injured: '',
  condition: '',
  photos: [],
  name: '',
  phone: '',
  wechat: '',
  canHelp: '',
  remark: '',
  agree: false
})

const rules = {
  location: [{required: true, message: '请填写发现地点', trigger: 'blur'}],
  foundTime: [{required: true, message: '请选择发现时间', trigger: 'change'}],
  stillThere: [{required: true, message: '请选择是否仍在原地', trigger: 'change'}],
  animalType: [{required: true, message: '请选择动物类型', trigger: 'change'}],
  injured: [{required: true, message: '请选择是否受伤', trigger: 'change'}],
  condition: [{required: true, message: '请简单描述它的状况', trigger: 'blur'}],
  name: [{required: true, message: '请填写称呼', trigger: 'blur'}],
  phone: [
    {required: true, message: '请填写手机号', trigger: 'blur'},
    {pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur'}
  ],
  canHelp: [{required: true, message: '请选择是否愿意现场协助', trigger: 'change'}],
  agree: [
    {
      validator: (rule, value, callback) => {
        if (!value) callback(new Error('请先阅读并同意相关约定'))
        else callback()
      },
      trigger: 'change'
    }
  ]
}

// 图片上传（本地暂存，提交时随表单一起上传）
const handleUploadChange = (file, fileList) => {
  form.photos = fileList
}

const handleUploadRemove = (file, fileList) => {
  form.photos = fileList
}

onMounted(() => {
  dialogTableVisible.value = true
})

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) {
      ElNotification({
        title: '还有必填项未填写',
        message: '请填写所有必填项',
        type: 'warning',
        zIndex: 9999
      })
      return
    }
    submitting.value = true
    try {
      const fd = new FormData()
      fd.append('location', form.location)
      fd.append('foundTime', formatDateTime(form.foundTime))
      fd.append('stillThere', form.stillThere)
      fd.append('animalType', form.animalType)
      fd.append('injured', form.injured)
      fd.append('condition', form.condition)

      form.photos.forEach((photo, index) => {
        if (photo.raw) fd.append(`photos[${index}]`, photo.raw)
      })

      fd.append('name', form.name)
      fd.append('phone', form.phone)
      fd.append('wechat', form.wechat)
      fd.append('canHelp', form.canHelp)
      fd.append('remark', form.remark)
      fd.append('agree', form.agree)

      await submitFromData(fd)
      await new Promise((r) => setTimeout(r, 800))
      ElNotification({
        title: '提交成功',
        message: '已收到你的求助，我们会尽快传递出去，谢谢你。',
        type: 'success',
        zIndex: 99999
      })
      formRef.value.resetFields()
      form.photos = []
    } catch (e) {
      ElNotification.error('提交失败，请稍后重试')
    } finally {
      submitting.value = false
    }
  })
}

const formatDateTime = (date) => {
  if (!date) return ''
  const d = new Date(date)
  const pad = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ` +
      `${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`
}

const handleReset = () => {
  formRef.value?.resetFields()
  form.photos = []
}
</script>

<style scoped>
.form-actions :deep(.el-form-item__content) {
  justify-content: flex-end;
}

.report-page {
  max-width: 1100px;
  margin: 0 auto;
  padding: 32px 20px 60px;
}

.page-header {
  text-align: center;
  margin-bottom: 24px;
}

.page-header h1 {
  font-size: 26px;
  color: #2c3e50;
  margin-bottom: 12px;
}

.page-header p {
  color: #606266;
  font-size: 14px;
  line-height: 1.8;
  margin: 4px 0;
}

.page-header .tip {
  color: #909399;
  font-size: 13px;
}

.report-form {
  background: #fff;
  padding: 24px 28px 8px;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.upload-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 6px;
}
</style>