<template>
  <div class="common-layout">
    <el-container>
      <el-header>
        <h2>它们在等一个家</h2>
        <h4>每一只，都值得被认真对待</h4>
      </el-header>

      <el-main>
        <!-- 筛选栏 -->
        <section class="filter-section">
          <div class="select_container">
            <el-select
                v-model="filters.breed"
                placeholder="品种"
                clearable
                style="width: 180px"
                @change="handleFilterChange"
            >
              <el-option
                  v-for="item in optionsBreed"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
              />
            </el-select>

            <el-select
                v-model="filters.gender"
                placeholder="性别"
                clearable
                style="width: 180px"
                @change="handleFilterChange"
            >
              <el-option
                  v-for="item in optionsGender"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
              />
            </el-select>

            <el-select
                v-model="filters.age"
                placeholder="年龄"
                clearable
                style="width: 180px"
                @change="handleFilterChange"
            >
              <el-option label="1 岁以下" value="0-1"/>
              <el-option label="1-3 岁" value="1-3"/>
              <el-option label="3-7 岁" value="3-7"/>
              <el-option label="7 岁以上" value="7-99"/>
            </el-select>

            <el-cascader
                v-model="filters.region"
                :options="regionOptions"
                :props="cascaderProps"
                placeholder="所在地区"
                clearable
                filterable
                style="width: 220px"
                @change="handleFilterChange"
            />

            <el-button @click="handleReset">重置</el-button>
          </div>
        </section>

        <!-- 动物列表（无限滚动，监听整个页面） -->
        <section class="list-section">
          <div
              v-infinite-scroll="loadMore"
              :infinite-scroll-disabled="disabled"
              :infinite-scroll-distance="100"
              :infinite-scroll-immediate="false"
              class="animals-scroll"
          >
            <div v-if="animalList.length" class="animals">
              <div
                  v-for="item in animalList"
                  :key="item.id"
                  class="card"
                  @click="goDetail(item.id)"
              >
                <div class="pic">
                  <img :src="item.cover" :alt="item.name" loading="lazy"/>
                  <span class="status-tag available">待领养</span>
                </div>

                <div class="info">
                  <div class="title">
                    <span class="name">{{ item.name }}</span>
                  </div>

                  <div class="meta">
                    {{ typeText[item.animalType] || '其他' }}
                    <span class="dot">·</span>
                    {{ item.gender === 'male' ? '雄性' : item.gender === 'female' ? '雌性' : '?' }}
                    <span class="dot">·</span>
                    {{ formatAge(item) }}
                    <span class="dot">·</span>
                    {{ item.province || '未知' }}
                    <span class="dot">·</span>
                    {{ item.city || '未知' }}
                    <span class="dot">·</span>
                    {{ item.district || '未知' }}
                  </div>

                  <div class="tags" v-if="item.tags && item.tags.length">
                    <span
                        v-for="tag in item.tags.slice(0, 3)"
                        :key="tag"
                        class="tag"
                    >
                      {{ tag }}
                    </span>
                  </div>
                </div>
              </div>
            </div>

            <el-empty
                v-else-if="!loading"
                description="暂时没有符合条件的它，换个条件看看？"
            />

            <!-- 加载状态 -->
            <div class="load-status">
              <span v-if="loading">正在加载…</span>
              <span v-else-if="finished && animalList.length">没有更多了</span>
            </div>
          </div>
        </section>

        <!-- 动物详情弹窗 -->
        <el-dialog
            v-model="detailVisible"
            :title="animalDetail?.name || '动物详情'"
            width="760px"
            align-center
            destroy-on-close
            class="animal-detail-dialog"
        >
          <div v-if="animalDetail" class="detail-body">
            <!-- 顶部：图片 + 基本信息 -->
            <div class="detail-header">
              <div class="cover">
                <img :src="animalDetail.cover" :alt="animalDetail.name"/>
              </div>

              <div class="basic">
                <h3 class="name">
                  {{ animalDetail.name }}
                  <span class="gender" :class="animalDetail.gender">
                    {{ animalDetail.gender === 'male' ? '♂ 雄性' : animalDetail.gender === 'female' ? '♀ 雌性' : '?' }}
                  </span>
                </h3>

                <div class="tags">
                  <el-tag type="success" effect="plain">
                    {{ animalDetail.animalType === 'cat' ? '🐱 猫' : animalDetail.animalType === 'dog' ? '🐶 狗' : '其他' }}
                  </el-tag>
                  <el-tag v-if="animalDetail.breed" effect="plain">{{ animalDetail.breed }}</el-tag>
                  <el-tag v-if="animalDetail.age && animalDetail.age > 0" effect="plain">
                    {{ animalDetail.age }} 岁
                  </el-tag>
                  <el-tag v-else-if="animalDetail.ageMonth" effect="plain">
                    {{ animalDetail.ageMonth }} 个月
                  </el-tag>
                </div>

                <ul class="meta-list">
                  <li>
                    <span class="label">救助站</span>
                    <span class="value">{{ animalDetail.stationName || '—' }}</span>
                  </li>
                  <li>
                    <span class="label">所在地</span>
                    <span class="value">
                      {{ [animalDetail.province, animalDetail.city, animalDetail.district].filter(Boolean).join(' ') || '—' }}
                    </span>
                  </li>
                  <li>
                    <span class="label">毛色</span>
                    <span class="value">{{ animalDetail.color || '—' }}</span>
                  </li>
                  <li>
                    <span class="label">体重</span>
                    <span class="value">{{ animalDetail.weight ? animalDetail.weight + ' kg' : '—' }}</span>
                  </li>
                </ul>
              </div>
            </div>

            <!-- 健康信息 -->
            <el-divider content-position="left">健康信息</el-divider>
            <div class="health-row">
              <div class="health-item">
                <span class="label">绝育</span>
                <el-tag :type="animalDetail.isSterilized ? 'success' : 'info'" size="small">
                  {{ animalDetail.isSterilized ? '已绝育' : '未绝育' }}
                </el-tag>
              </div>
              <div class="health-item">
                <span class="label">疫苗</span>
                <el-tag :type="animalDetail.isVaccinated ? 'success' : 'info'" size="small">
                  {{ animalDetail.isVaccinated ? '已接种' : '未接种' }}
                </el-tag>
              </div>
              <div class="health-item">
                <span class="label">驱虫</span>
                <el-tag :type="animalDetail.isDewormed ? 'success' : 'info'" size="small">
                  {{ animalDetail.isDewormed ? '已驱虫' : '未驱虫' }}
                </el-tag>
              </div>
              <div class="health-item">
                <span class="label">健康状况</span>
                <el-tag :type="healthTagType(animalDetail.healthStatus)" size="small">
                  {{ animalDetail.healthStatus || '未知' }}
                </el-tag>
              </div>
            </div>

            <div v-if="animalDetail.disability" class="disability">
              <span class="label">特殊情况</span>
              <span>{{ animalDetail.disability }}</span>
            </div>

            <!-- 性格描述 -->
            <el-divider content-position="left">性格描述</el-divider>
            <p class="text-block">{{ animalDetail.characterDesc || '暂无描述' }}</p>

            <!-- 救助故事 -->
            <el-divider content-position="left">它的故事</el-divider>
            <p class="text-block">{{ animalDetail.rescueStory || '暂无故事' }}</p>

            <!-- 领养要求 -->
            <el-divider content-position="left">领养要求</el-divider>
            <p class="text-block require">{{ animalDetail.adoptRequire || '暂无特别要求' }}</p>

            <!-- 底部信息 -->
            <div class="footer-info">
              <span>发布时间：{{ formatTime(animalDetail.publishTime) }}</span>
            </div>
          </div>

          <template #footer>
            <el-button @click="detailVisible = false">关闭</el-button>
            <el-button type="primary" @click="handleAdopt">申请领养</el-button>
          </template>
        </el-dialog>

        <!-- 领养申请弹窗 -->
        <el-dialog
            v-model="applyVisible"
            title="领养申请"
            width="680px"
            align-center
            destroy-on-close
            class="adoption-apply-dialog"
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
                <el-form-item label="称呼" prop="applicantName">
                  <el-input v-model="applyForm.applicantName" placeholder="怎么称呼你"/>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="applyForm.phone" placeholder="方便救助站联系你"/>
                </el-form-item>
              </el-col>
            </el-row>

            <el-row :gutter="16">
              <el-col :span="12">
                <el-form-item label="微信号" prop="wechat">
                  <el-input v-model="applyForm.wechat" placeholder="选填"/>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="年龄" prop="age">
                  <el-input-number v-model="applyForm.age" :min="18" :max="100" style="width: 100px" placeholder="请输入年龄"/>
                </el-form-item>
              </el-col>
            </el-row>

            <el-row :gutter="16">
              <el-col :span="12">
                <el-form-item label="职业" prop="occupation">
                  <el-input v-model="applyForm.occupation" placeholder="请输入职业"/>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="居住城市" prop="city">
                  <el-cascader
                      v-model="applyCityRegion"
                      :options="regionOptions"
                      :props="cascaderProps"
                      placeholder="请选择居住城市"
                      clearable
                      filterable
                      style="width: 100%"
                      @change="handleApplyCityChange"
                  />
                </el-form-item>
              </el-col>
            </el-row>

            <el-form-item label="住房情况" prop="housing">
              <el-radio-group v-model="applyForm.housing">
                <el-radio label="自有">自有</el-radio>
                <el-radio label="租房">租房</el-radio>
                <el-radio label="合租">合租</el-radio>
              </el-radio-group>
            </el-form-item>

            <el-row :gutter="16">
              <el-col :span="12">
                <el-form-item label="养宠经验" prop="hasPetExp">
                  <el-radio-group v-model="applyForm.hasPetExp">
                    <el-radio :label="true">有</el-radio>
                    <el-radio :label="false">无</el-radio>
                  </el-radio-group>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="家人同意" prop="familyAgree">
                  <el-radio-group v-model="applyForm.familyAgree">
                    <el-radio :label="true">同意</el-radio>
                    <el-radio :label="false">不同意</el-radio>
                  </el-radio-group>
                </el-form-item>
              </el-col>
            </el-row>

            <el-form-item label="房东同意" prop="landlordAgree">
              <el-radio-group v-model="applyForm.landlordAgree">
                <el-radio :label="true">同意</el-radio>
                <el-radio :label="false">不同意</el-radio>
              </el-radio-group>
            </el-form-item>

            <el-form-item label="领养理由" prop="reason">
              <el-input
                  v-model="applyForm.reason"
                  type="textarea"
                  :rows="3"
                  maxlength="500"
                  show-word-limit
                  placeholder="说说你为什么想领养它"
              />
            </el-form-item>

            <el-form-item label="审核备注" prop="reviewRemark">
              <el-input
                  v-model="applyForm.reviewRemark"
                  type="textarea"
                  :rows="2"
                  maxlength="300"
                  show-word-limit
                  placeholder="选填"
              />
            </el-form-item>
          </el-form>

          <template #footer>
            <el-button size="small" @click="applyVisible = false">取消</el-button>
            <el-button size="small" type="primary" :loading="applySubmitting" @click="handleApplySubmit">
              提交申请
            </el-button>
          </template>
        </el-dialog>
      </el-main>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import {onMounted, ref, reactive, computed} from 'vue'
import {useRouter} from 'vue-router'
import {getAdoptableAnimalDetail, getAdoptableAnimals, getAllBreeds, submitAdoptionApplication} from '@/api/Adoption.ts'
import type {AdoptableAnimal, AdoptAnimalDetail, AnimalListQueryDto, BreedsSelect} from '@/types/Adoption.ts'
import type {AdoptionApplicationFromDto} from '@/types/Adoption.ts'
import {ElNotification} from "element-plus";

const router = useRouter()

// ============ 筛选 ============
const filters = reactive({
  breed: '',
  gender: '',
  age: '',
  region: [] as string[]
})

const optionsBreed = ref<BreedsSelect[]>([])
const optionsGender: BreedsSelect[] = [
  {value: 'male', label: '雄'},
  {value: 'female', label: '雌'}
]

const cascaderProps = reactive({
  value: 'value',
  label: 'label',
  children: 'children',
  checkStrictly: false,
  emitPath: true
})

// ============ 列表数据 ============
const animalList = ref<AdoptableAnimal[]>([])
const page = ref(1)
const pageSize = ref(12)
const loading = ref(false)
const finished = ref(false)

const disabled = computed(() => loading.value || finished.value)

const typeText: Record<string, string> = {
  cat: '🐱',
  dog: '🐶',
}

const formatAge = (item: any) => {
  if (item.age && item.age > 0) return `${item.age}岁`
  if (item.ageMonth && item.ageMonth > 0) return `${item.ageMonth}个月`
  return '年龄未知'
}

const animalDetail = ref<AdoptAnimalDetail>()
const detailVisible = ref(false)

const goDetail = async (id: number) => {
  try {
    const res = await getAdoptableAnimalDetail(id)
    animalDetail.value = res
    detailVisible.value = true
  } catch (e) {
    console.error('获取详情失败：', e)
  }
}

const healthTagType = (status: string) => {
  if (status === '健康') return 'success'
  if (status === '亚健康') return 'warning'
  if (status === '患病中') return 'danger'
  return 'info'
}

const formatTime = (t: string) => {
  if (!t) return '—'
  return t.replace('T', ' ').slice(0, 16)
}

// ============ 列表请求 ============
const loadList = async () => {
  page.value = 1
  finished.value = false
  animalList.value = []
  await fetchPage()
}

const loadMore = async () => {
  if (disabled.value) return
  page.value += 1
  await fetchPage()
}

const fetchPage = async () => {
  loading.value = true
  try {
    const query: AnimalListQueryDto = {
      page: page.value,
      pageSize: pageSize.value,
      breed: filters.breed || undefined,
      gender: filters.gender || undefined,
      age: filters.age || undefined,
      region: filters.region || undefined
    }

    getAdoptableAnimals(query).then((res) => {
      animalList.value = [...animalList.value, ...res]
    })

  } catch (e) {
    console.error('加载列表失败：', e)
  } finally {
    loading.value = false
  }
}

const handleFilterChange = () => {
  loadList()
}

const handleReset = () => {
  filters.breed = ''
  filters.gender = ''
  filters.age = ''
  filters.region = []
  loadList()
}

// ============ 初始化 ============
onMounted(async () => {
  try {
    const breeds = await getAllBreeds()
    optionsBreed.value = breeds.map((breed: string) => ({
      value: breed,
      label: breed
    }))
  } catch (e) {
    console.error('获取品种失败：', e)
  }

  loadList()
})

// ============ 领养申请 ============
const applyVisible = ref(false)
const applySubmitting = ref(false)
const applyFormRef = ref()

// 申请表单的居住城市级联选择
const applyCityRegion = ref<string[]>([])

const createEmptyApplyForm = (): AdoptionApplicationFromDto => ({
  animalId: 0,
  stationId: 0,
  applicantName: '',
  phone: '',
  wechat: '',
  age: 18,
  occupation: '',
  city: '',
  housing: '',
  hasPetExp: false,
  familyAgree: false,
  landlordAgree: false,
  reason: '',
  reviewRemark: ''
})

const applyForm = reactive<AdoptionApplicationFromDto>(createEmptyApplyForm())

const applyRules = {
  applicantName: [{required: true, message: '请填写称呼', trigger: 'blur'}],
  phone: [
    {required: true, message: '请填写手机号', trigger: 'blur'},
    {pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur'}
  ],
  age: [{required: true, message: '请填写年龄', trigger: 'change'}],
  occupation: [{required: true, message: '请填写职业', trigger: 'blur'}],
  city: [{required: true, message: '请选择居住城市', trigger: 'change'}],
  housing: [{required: true, message: '请选择住房情况', trigger: 'change'}],
  hasPetExp: [{required: true, message: '请选择是否有养宠经验', trigger: 'change'}],
  familyAgree: [{required: true, message: '请选择家人是否同意', trigger: 'change'}],
  landlordAgree: [{required: true, message: '请选择房东是否同意', trigger: 'change'}],
  reason: [{required: true, message: '请填写领养理由', trigger: 'blur'}]
}

const handleApplyCityChange = (val: string[] | null) => {
  // 取到市一级即可，比如 ['广东省', '广州市'] → '广州市'
  if (val && val.length >= 2) {
    applyForm.city = val[1]
  } else {
    applyForm.city = ''
  }
}

const handleAdopt = () => {
  console.log('handleAdopt 被调用')
  if (!animalDetail.value) return

  detailVisible.value = false
  applyVisible.value = true

  Object.assign(applyForm, createEmptyApplyForm(), {
    animalId: animalDetail.value.id,
    stationId: animalDetail.value.stationId
  })

  applyCityRegion.value = []
}

const handleApplySubmit = async () => {
  if (!applyFormRef.value) return

  await applyFormRef.value.validate(async (valid: boolean) => {
    if (!valid) return

    applySubmitting.value = true
    try {
      await submitAdoptionApplication(applyForm)
      applyVisible.value = false
      applyFormRef.value.resetFields()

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
      applySubmitting.value = false
    }
  })
}

// ============ 地区数据 ============
const regionOptions = [
  {
    value: '广东省',
    label: '广东省',
    children: [
      {
        value: '广州市',
        label: '广州市',
        children: [
          {value: '越秀区', label: '越秀区'},
          {value: '海珠区', label: '海珠区'},
          {value: '荔湾区', label: '荔湾区'},
          {value: '天河区', label: '天河区'},
          {value: '白云区', label: '白云区'},
          {value: '黄埔区', label: '黄埔区'},
          {value: '番禺区', label: '番禺区'},
          {value: '花都区', label: '花都区'},
          {value: '南沙区', label: '南沙区'},
          {value: '从化区', label: '从化区'},
          {value: '增城区', label: '增城区'}
        ]
      },
      {
        value: '深圳市',
        label: '深圳市',
        children: [
          {value: '福田区', label: '福田区'},
          {value: '罗湖区', label: '罗湖区'},
          {value: '南山区', label: '南山区'},
          {value: '宝安区', label: '宝安区'},
          {value: '龙岗区', label: '龙岗区'},
          {value: '龙华区', label: '龙华区'},
          {value: '盐田区', label: '盐田区'},
          {value: '坪山区', label: '坪山区'},
          {value: '光明区', label: '光明区'},
          {value: '大鹏新区', label: '大鹏新区'}
        ]
      },
      {
        value: '佛山市',
        label: '佛山市',
        children: [
          {value: '禅城区', label: '禅城区'},
          {value: '南海区', label: '南海区'},
          {value: '顺德区', label: '顺德区'},
          {value: '三水区', label: '三水区'},
          {value: '高明区', label: '高明区'}
        ]
      },
      {
        value: '东莞市',
        label: '东莞市',
        children: [
          {value: '莞城街道', label: '莞城街道'},
          {value: '南城街道', label: '南城街道'},
          {value: '东城街道', label: '东城街道'},
          {value: '万江街道', label: '万江街道'},
          {value: '虎门镇', label: '虎门镇'},
          {value: '长安镇', label: '长安镇'}
        ]
      },
      {
        value: '珠海市',
        label: '珠海市',
        children: [
          {value: '香洲区', label: '香洲区'},
          {value: '斗门区', label: '斗门区'},
          {value: '金湾区', label: '金湾区'}
        ]
      },
      {
        value: '中山市',
        label: '中山市',
        children: [
          {value: '石岐街道', label: '石岐街道'},
          {value: '东区街道', label: '东区街道'},
          {value: '西区街道', label: '西区街道'},
          {value: '南区街道', label: '南区街道'},
          {value: '火炬开发区', label: '火炬开发区'}
        ]
      },
      {
        value: '惠州市',
        label: '惠州市',
        children: [
          {value: '惠城区', label: '惠城区'},
          {value: '惠阳区', label: '惠阳区'},
          {value: '博罗县', label: '博罗县'},
          {value: '惠东县', label: '惠东县'},
          {value: '龙门县', label: '龙门县'}
        ]
      },
      {
        value: '江门市',
        label: '江门市',
        children: [
          {value: '蓬江区', label: '蓬江区'},
          {value: '江海区', label: '江海区'},
          {value: '新会区', label: '新会区'},
          {value: '台山市', label: '台山市'},
          {value: '开平市', label: '开平市'}
        ]
      }
    ]
  },
  {
    value: '北京市',
    label: '北京市',
    children: [
      {
        value: '北京市',
        label: '北京市',
        children: [
          {value: '东城区', label: '东城区'},
          {value: '西城区', label: '西城区'},
          {value: '朝阳区', label: '朝阳区'},
          {value: '海淀区', label: '海淀区'},
          {value: '丰台区', label: '丰台区'},
          {value: '石景山区', label: '石景山区'},
          {value: '通州区', label: '通州区'},
          {value: '昌平区', label: '昌平区'},
          {value: '大兴区', label: '大兴区'},
          {value: '顺义区', label: '顺义区'}
        ]
      }
    ]
  },
  {
    value: '上海市',
    label: '上海市',
    children: [
      {
        value: '上海市',
        label: '上海市',
        children: [
          {value: '黄浦区', label: '黄浦区'},
          {value: '徐汇区', label: '徐汇区'},
          {value: '长宁区', label: '长宁区'},
          {value: '静安区', label: '静安区'},
          {value: '普陀区', label: '普陀区'},
          {value: '虹口区', label: '虹口区'},
          {value: '杨浦区', label: '杨浦区'},
          {value: '闵行区', label: '闵行区'},
          {value: '宝山区', label: '宝山区'},
          {value: '浦东新区', label: '浦东新区'}
        ]
      }
    ]
  },
  {
    value: '浙江省',
    label: '浙江省',
    children: [
      {
        value: '杭州市',
        label: '杭州市',
        children: [
          {value: '上城区', label: '上城区'},
          {value: '拱墅区', label: '拱墅区'},
          {value: '西湖区', label: '西湖区'},
          {value: '滨江区', label: '滨江区'},
          {value: '萧山区', label: '萧山区'},
          {value: '余杭区', label: '余杭区'}
        ]
      },
      {
        value: '宁波市',
        label: '宁波市',
        children: [
          {value: '海曙区', label: '海曙区'},
          {value: '江北区', label: '江北区'},
          {value: '鄞州区', label: '鄞州区'},
          {value: '镇海区', label: '镇海区'}
        ]
      }
    ]
  },
  {
    value: '江苏省',
    label: '江苏省',
    children: [
      {
        value: '南京市',
        label: '南京市',
        children: [
          {value: '玄武区', label: '玄武区'},
          {value: '秦淮区', label: '秦淮区'},
          {value: '鼓楼区', label: '鼓楼区'},
          {value: '江宁区', label: '江宁区'},
          {value: '浦口区', label: '浦口区'}
        ]
      },
      {
        value: '苏州市',
        label: '苏州市',
        children: [
          {value: '姑苏区', label: '姑苏区'},
          {value: '吴中区', label: '吴中区'},
          {value: '相城区', label: '相城区'},
          {value: '工业园区', label: '工业园区'},
          {value: '高新区', label: '高新区'}
        ]
      }
    ]
  }
]
</script>

<style scoped>
.common-layout {
  min-height: 100vh;
  background: #f5f7fa;
}

/* 头部 */
.el-header {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-direction: column;
  width: 100%;
  height: 240px;
  background: linear-gradient(135deg, #f1f1f1 0%, #e8f5e9 100%);
}

.el-header h2 {
  font-size: 30px;
  color: #2c3e50;
  margin-bottom: 12px;
  letter-spacing: 2px;
}

.el-header h4 {
  font-size: 15px;
  color: #909399;
  font-weight: 400;
}

/* 主体 */
.el-main {
  padding: 0;
  margin: 0;
  width: 100%;
  overflow: visible;
  height: auto;
}

/* 筛选栏 */
.filter-section {
  background: #fff;
  padding: 20px 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  position: sticky;
  top: 0;
  z-index: 10;
}

.select_container {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-wrap: wrap;
  gap: 12px;
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
}

/* 列表 */
.list-section {
  padding: 20px 0;
}

.animals-scroll {
  min-height: 400px;
  padding-bottom: 20px;
}

.animals {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 25px;
  padding: 20px;
  max-width: 1200px;
  margin: 0 130px;
}

/* 卡片 */
.card {
  display: flex;
  flex-direction: column;
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  width: 340px;
}

.card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

.card .pic {
  position: relative;
  width: 100%;
  aspect-ratio: 4 / 3;
  background: #f5f7fa;
  overflow: hidden;
}

.card .pic img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
  transition: transform 0.3s;
}

.card:hover .pic img {
  transform: scale(1.05);
}

.status-tag {
  position: absolute;
  top: 10px;
  right: 10px;
  padding: 2px 10px;
  border-radius: 10px;
  font-size: 12px;
  color: #fff;
  backdrop-filter: blur(4px);
}

.status-tag.available {
  background: rgba(103, 194, 58, 0.9);
}

.card .info {
  padding: 14px 16px 16px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.card .title {
  display: flex;
  align-items: center;
  gap: 6px;
}

.card .title .name {
  font-size: 16px;
  font-weight: 600;
  color: #2c3e50;
}

.card .title .gender {
  font-size: 15px;
  font-weight: 600;
}

.card .title .gender.male {
  color: #409eff;
}

.card .title .gender.female {
  color: #f56c6c;
}

.card .meta {
  font-size: 13px;
  color: #909399;
  display: flex;
  align-items: center;
  gap: 4px;
}

.card .meta .dot {
  color: #dcdfe6;
}

.card .tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  min-height: 22px;
}

.card .tags .tag {
  font-size: 12px;
  color: #67c23a;
  background: rgba(103, 194, 58, 0.1);
  padding: 2px 8px;
  border-radius: 8px;
}

/* 加载状态 */
.load-status {
  text-align: center;
  color: #909399;
  font-size: 13px;
  padding: 20px 0 60px;
}

/* 详情弹窗 */
.animal-detail-dialog .detail-body {
  max-height: 68vh;
  overflow-y: auto;
  padding-right: 8px;
}

.detail-header {
  display: flex;
  gap: 20px;
}

.detail-header .cover {
  width: 240px;
  height: 180px;
  border-radius: 12px;
  overflow: hidden;
  background: #f5f7fa;
  flex-shrink: 0;
}

.detail-header .cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.detail-header .basic {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.detail-header .name {
  font-size: 22px;
  color: #2c3e50;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.detail-header .name .gender {
  font-size: 14px;
  font-weight: 500;
}

.detail-header .name .gender.male {
  color: #409eff;
}

.detail-header .name .gender.female {
  color: #f56c6c;
}

.detail-header .tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.meta-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px 16px;
}

.meta-list li {
  display: flex;
  font-size: 13px;
}

.meta-list .label {
  color: #909399;
  width: 60px;
  flex-shrink: 0;
}

.meta-list .value {
  color: #2c3e50;
}

.health-row {
  display: flex;
  flex-wrap: wrap;
  gap: 24px;
}

.health-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
}

.health-item .label {
  color: #909399;
}

.disability {
  margin-top: 12px;
  font-size: 13px;
  display: flex;
  gap: 8px;
}

.disability .label {
  color: #909399;
  width: 60px;
  flex-shrink: 0;
}

.text-block {
  font-size: 14px;
  color: #606266;
  line-height: 1.8;
  margin: 0;
  white-space: pre-wrap;
}

.text-block.require {
  background: #f0f9eb;
  border-left: 3px solid #67c23a;
  padding: 12px 14px;
  border-radius: 6px;
}

.footer-info {
  margin-top: 20px;
  font-size: 12px;
  color: #c0c4cc;
  text-align: right;
}

.animal-detail-dialog :deep(.el-divider__text) {
  font-size: 14px;
  color: #2c3e50;
  font-weight: 600;
}

/* 申请弹窗 */
.adoption-apply-dialog .el-input-number {
  width: 100%;
}

.adoption-apply-dialog .el-dialog__body {
  max-height: 60vh;
  overflow-y: auto;
  padding: 16px 20px;
}

.adoption-apply-dialog :deep(.el-form-item) {
  margin-bottom: 14px;
}

.adoption-apply-dialog :deep(.el-form-item__label) {
  font-weight: 500;
}

.adoption-apply-dialog :deep(.el-radio-group) {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

/* 响应式 */
@media (max-width: 1100px) {
  .animals {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .animals {
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
    padding: 16px 16px 32px;
  }

  .el-header {
    height: 180px;
  }

  .el-header h2 {
    font-size: 22px;
  }
}

@media (max-width: 480px) {
  .animals {
    grid-template-columns: 1fr;
    gap: 12px;
  }

  .select_container {
    padding: 0 12px;
  }

  .select_container .el-select,
  .select_container .el-cascader {
    width: 100% !important;
  }
}
</style>