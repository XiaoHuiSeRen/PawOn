<template>
  <div class="encyclopedia-page">
    <el-scrollbar height="900px" @end-reached="loadMore">
      <!-- 搜索和筛选区 -->
      <div class="search-section">
        <div class="left_pic">
          <img
              src="../../../assets/cartoon_cat.png"
              style="height: 330px; width: 330px;"
              alt="cartoon_cat">
        </div>

        <div class="info_section">
          <h1>猫犬种类百科</h1>
          <p>了解不同品种的特点，找到最适合你的伙伴</p>

          <div class="search-bar">
            <el-input
                ref="input"
                autofocus
                @keyup.enter="search"
                v-model="searchText"
                placeholder="搜索品种名称..."
                :suffix-icon="Search"
                clearable
            />
          </div>

          <div class="filter-buttons">
            <el-button
                @click="filteredAnimals('all')"
            >
              全部
            </el-button>
            <el-button
                @click="filteredAnimals('cat')"
            >
              <img
                  src="../../../components/icons/cat-seating.png"
                  alt="cat"
                  style="height: 20px; width: 20px;"
              >
            </el-button>
            <el-button
                @click="filteredAnimals('dog')"
            >
              <img
                  src="../../../components/icons/dog-seating.png"
                  alt="dog"
                  style="height: 20px; width: 20px;"
              >
            </el-button>
          </div>
        </div>

        <div class="right_pic">
          <img
              src="../../../assets/cartoon_dog.png"
              style="height: 330px; width: 330px;"
              alt="cartoon_dog">
        </div>

      </div>

      <!-- 动物卡片网格 -->
      <div class="animal-grid">
        <div
            v-for="animal in selectedAnimals"
            :key="animal.id"
            class="animal-card"
            @click="showDetail(animal)"
        >
          <div class="card-image">
            <span class="animal-emoji">{{ animal.pic }}</span>
          </div>
          <div class="card-info">
            <h3>{{ animal.name }}</h3>
            <p class="english-name">{{ animal.englishName }}</p>
            <div class="tags">
            <span class="tag" v-for="tag in animal.tagName" :key="tag">
              {{ tag }}
            </span>
            </div>
            <p class="description">{{ animal.shortDesc }}</p>
          </div>
        </div>
      </div>

      <!-- 详情弹窗 -->
      <el-dialog
          v-model="dialogVisible"
          width="600px"
      >
        <div v-if="selectedAnimal" class="detail-content">
          <div class="detail-header">
            <div>
              <h2>{{ selectedAnimal.name }}</h2>
              <p>{{ selectedAnimal.englishName }}</p>
            </div>
          </div>

          <div class="detail-section">
            <h3>品种特点</h3>
            <template v-for="(tag, index) in selectedAnimal.tagName" :key="index">
              {{ tag }}
              <span v-if="index < selectedAnimal.tagName.length - 1">、</span>
            </template>
          </div>

          <div class="detail-section">
            <h3>饲养建议</h3>
            <ul>
              <li v-for="tip in selectedAnimal.tipContent" :key="tip">
                {{ tip }}
              </li>
            </ul>
          </div>

          <div class="detail-section">
            <h3>适合人群</h3>
            <p>{{ selectedAnimal.suitableFor }}</p>
          </div>
        </div>
      </el-dialog>
    </el-scrollbar>
  </div>
</template>

<script lang="ts" setup>
import {computed, onMounted, ref, watch} from 'vue'
import {getCatAndDogSpecies, getCatAndDogSpeciesByName} from "@/api/CatAndDogSpecies.ts";
import {type AnimalBreeds} from "@/types/AnimalBreeds.ts";
import type {ScrollbarDirection} from 'element-plus'
import {Search} from "@element-plus/icons-vue"

const num = ref(12)
const pageNum = ref(1)
const dialogVisible = ref(false)
const selectedAnimal = ref<AnimalBreeds>()
const type = ref('all')
let animals = ref<AnimalBreeds[]>([])

onMounted(() => {
  getCatAndDogSpecies(pageNum.value++).then(response => {
    animals.value = response
  })
})

const searchText = ref('')
let animal = ref<AnimalBreeds[]>()
const search = () => {
  if (searchText.value.trim() === '') return
  getCatAndDogSpeciesByName(searchText.value).then(response => {
    animal.value = response
  })
}

const selectedAnimals = computed(() => {
  let result = animals.value
  if (type.value != 'all') {
    result = result.filter(animal => animal.type === type.value)
  } else {
    result = result.filter(animal => animal.type === 'cat' || animal.type === 'dog')
  }
  if (searchText.value) result = result.filter(animal => animal.name.includes(searchText.value))

  if (animal.value) result = animal.value
  return result
})

watch(searchText, () => {
  if (searchText.value.trim() === '') {
    location.reload()
  }
})


const loadMore = (direction: ScrollbarDirection) => {
  if (direction === 'bottom') {
    getCatAndDogSpecies(pageNum.value++).then(response => {
      animals.value = [...animals.value, ...response]
    })

    num.value += 8
  }
}

const filteredAnimals = (animalType: string) => {
  type.value = animalType
}

const showDetail = (animal: AnimalBreeds) => {
  selectedAnimal.value = animal
  dialogVisible.value = true
}

</script>

<style scoped>
.left_pic, .right_pic {
  height: 330px;
  width: 550px;
}

.info_section {
  height: 330px;
  width: 550px;
}

.encyclopedia-page {
  min-height: 100vh;
  background: #FAFAFA;
}

.nav a {
  text-decoration: none;
  color: #666;
  font-size: 15px;
}

.nav a:hover {
  color: #FF8C42;
}

.search-section {
  display: flex;
  flex-direction: row;
  align-items: center;
  text-align: center;
  padding: 60px 20px 0;
  background-color: rgb(241, 241, 241);
  overflow: hidden;
}

.search-section h1 {
  font-size: 36px;
  color: black;
  margin-bottom: 10px;
}

.search-section p {
  color: #8B7D6B;
  font-size: 16px;
  margin-bottom: 30px;
}

.search-bar {
  max-width: 400px;
  margin: 0 auto 20px;
}

.filter-buttons {
  display: flex;
  justify-content: center;
  gap: 10px;
}

.animal-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 25px;
  padding: 40px;
  max-width: 1200px;
  margin: 0 auto;
}

.animal-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.08);
  cursor: pointer;
  transition: all 0.3s;
}

.animal-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
}

.card-image {
  height: 180px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.animal-emoji {
  font-size: 80px;
}

.card-info {
  padding: 20px;
}

.card-info h3 {
  margin: 0 0 5px;
  color: #333;
  font-size: 18px;
}

.english-name {
  margin: 0 0 10px;
  color: #999;
  font-size: 13px;
}

.tags {
  display: flex;
  gap: 5px;
  margin-bottom: 10px;
}

.tag {
  background: #FFF3E0;
  color: #E65100;
  padding: 3px 8px;
  border-radius: 10px;
  font-size: 12px;
}

.description {
  margin: 0;
  color: #666;
  font-size: 14px;
}

.detail-content {
  padding: 10px;
}

.detail-header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 20px;
}

.large-emoji {
  font-size: 60px;
}

.detail-section {
  margin-bottom: 20px;
}

.detail-section h3 {
  color: #E65100;
  margin-bottom: 10px;
}

.detail-section p {
  color: #666;
  line-height: 1.8;
}

.detail-section ul {
  padding-left: 20px;
}

.detail-section li {
  color: #666;
  margin-bottom: 5px;
}
</style>