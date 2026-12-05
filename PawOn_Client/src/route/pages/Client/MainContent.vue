<template>
  <section style="height: 765px">
    <div class="HomepagePic">
      <img class="HomepagePic"
           src="../../../assets/stray_animals.jpg"
           alt="stray_animals"
      >
      <div>
        <h1 class="text-overlay">爪安&nbsp;&nbsp;&nbsp;早安</h1>
      </div>
    </div>
  </section>
  <section style="height: 830px">
    <div class="Purpose">
      <div class="title">
        <h1>“以爪为媒&nbsp;&nbsp;&nbsp;护佑平安”</h1>
        <h4>致力于为每一只流浪动物提供安全的庇护，让每一个小爪印都能找到温暖的归宿，让每一个生命都被温柔以待</h4>
      </div>
      <div class="content">
        <div class="top_row">
          <div class="left_up">
            <img class="pic"
                 src="../../../assets/cat.jpg"
                 alt="animals"
            >
          </div>
          <div class="left_down">
            <div class="p">
              <p>
                我们相信，每一个流浪的爪印都值得被温柔以待。
              </p>
              <p>
                为他们遮挡风雨，为他们寻觅归途，在人与动物之间架起善意的桥梁，让那些无声的生命，也能被这个世界深情回应。
              </p>
              <p>
                以爪为契，以安为诺——在城市的缝隙里，为流浪的生命点亮一盏灯，让漂泊的爪印找到回家的路，让无声的呼唤被世界听见。
              </p>
            </div>
          </div>
        </div>

        <div class="down_row">
          <div class="right_up">
            <div class="p">
              <p>
                不弃微爪，不违本心。
              </p>
              <p>
                救助是起点，领养是承诺，回访是牵挂。在人与动物的相处中，我们用责任编织一张温柔的网，兜住每一个需要守护的生命。
              </p>
              <p>
                以生命为上，以科学为纲，以责任为诺——在能力所及处给予最优质的救助，在领养之后仍守候每一份承诺，让文明与善意在社区生根。
              </p>
            </div>
          </div>
          <div class="right_down">
            <img class="pic"
                 src="../../../assets/dog.jpg"
                 alt="animals"
            >
          </div>
        </div>
      </div>
    </div>
  </section>
  <section style="height: 600px">
    <div class="card_info">
      <div class="item_1">
        <img class="pic" src="../../../assets/mochawalk_cat.jpg" alt="cat">
      </div>

      <div class="item_2">
        <div class="pic_line">
          <div class="left_pic">
            <img class="pic" src="../../../assets/aruggeri_cat.jpg" alt="dog">
          </div>
          <div class="middle_pic">
            <img class="pic" src="../../../assets/t-p-g-cat.jpg" alt="cat">
          </div>
          <div class="right_pic">
            <img class="pic" src="../../../assets/adithyanr_stray_dog.jpg" alt="dog">
          </div>
        </div>
        <div class="description">
          <h1>“爪安” 这个名字承载着我们对流浪动物最朴素的祝愿</h1>
          <p>
            “爪安”二字，是我们对流浪动物最朴素也最深沉的心愿。<br>
            “爪”，是它们留在城市角落的微小印记，是胆怯却努力求生的脚步。<br>
            “安”，是我们想给予的答案——不再流浪，不再惊惶。<br>
          </p>
          <p>
            &nbsp;&nbsp;&nbsp;我们愿每一个小爪子都能安全，在车流与风雨之间，有一处可躲避的屋檐；<br>
            &nbsp;&nbsp;&nbsp;愿每一个生命都能安心，在冷漠与遗忘之中，感受到温柔与善待；<br>
            &nbsp;&nbsp;&nbsp;愿这个世界对它们安然以待，少一点驱赶，多一点理解，少一点伤害，多一点守候。<br>
          </p>
          <h4>
            &nbsp;&nbsp;爪安，不仅是一个名字，更是一种承诺：让每一个颠沛的小生命，终能踏上归途，安然入梦。
          </h4>
        </div>
      </div>
    </div>
  </section>
  <section style="height: 870px">
    <div class="statistical">
      <div class="divider">
        <span>加入我们&nbsp;&nbsp;&nbsp;&nbsp;一起看见改变发生</span>
      </div>
      <div>
        <div class="content">
          <div class="numbers">
            <el-row :gutter="16">
              <el-col :xs="24" :sm="12" :md="8" class="mb-4">
                <div class="statistic-card">
                  <el-statistic :value="566">
                    <template #title>
                      <div style="display: inline-flex; align-items: center">
                        已经为
                      </div>
                    </template>
                  </el-statistic>
                  <div class="statistic-footer">
                    <div class="footer-item">
                      <span>只流浪动物</span>
                      <span>找到了家</span>
                    </div>
                  </div>
                </div>
              </el-col>
              <el-col :xs="24" :sm="12" :md="8" class="mb-4">
                <div class="statistic-card">
                  <el-statistic :value="899">
                    <template #title>
                      <div style="display: inline-flex; align-items: center">
                        累计救助了
                      </div>
                    </template>
                  </el-statistic>
                  <div class="statistic-footer">
                    <div class="footer-item">
                      <span>只无家可归的它们</span>
                    </div>
                  </div>
                </div>
              </el-col>
              <el-col :xs="24" :sm="12" :md="8" class="mb-4">
                <div class="statistic-card">
                  <el-statistic :value="10">
                    <template #title>
                      <div style="display: inline-flex; align-items: center">
                        累计合并了
                      </div>
                    </template>
                  </el-statistic>
                  <div class="statistic-footer">
                    <div class="footer-item">
                      <span>所流浪动物救助站</span>
                    </div>
                    <div class="footer-item">

                    </div>
                  </div>
                </div>
              </el-col>
            </el-row>
          </div>
          <div class="annotation_card">
            <div class="card_1">
              <img class="pic" src="../../../assets/littleDog.png" alt="">
              <h2>成为志愿者</h2>
              <span>
                在这座城市的角落里，有许多不被注意的小小身影。它们或许正蜷缩在车底，或许在雨夜里寻找一口温热的食物。而你的一次驻足、一次伸手、一次温柔的呼唤，都可能成为它们生命里唯一的光。
              </span>
            </div>
            <div class="card_2">
              <img class="pic" src="../../../assets/matressa-animal.jpg" alt="">
              <h2>带它回家</h2>
              <span>
                当你愿意带它回家，你便成了它世界里唯一的光。它不会问你来处，不会计较条件，只会用一生的陪伴，回应你此刻的温柔。那些曾经漂泊的爪印，从此落在你的地板上、你的生活里，成为最踏实的回响。
              </span>
            </div>
            <div class="card_3">
              <img class="pic" src="../../../assets/thomaspedrazzoli-dog-504343_1920.jpg" alt="">
              <h2>建立收容所</h2>
              <span>
                建立收容所，让无家可归的它们有一个温暖的家。你的每一砖一瓦，每一滴汗水，都可能让它们的世界从此不同。加入我们，让爱传递，让家更温暖。
              </span>
            </div>
            <div class="card_4">
              <img class="pic" src="../../../assets/cats.png" alt="">
              <h2>捐赠</h2>
              <span>
                捐赠，让爱传递。你的每一份捐赠，都可能让一只流浪动物找到家。让爱传递，让家更温暖。
              </span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </section>

</template>

<script setup lang="ts">
defineOptions({ name: 'MainContent' })

</script>

<style scoped>
section {
  width: auto;
}

.HomepagePic {
  color: white;
  justify-content: center;
  text-align: center;
  height: 100%;
  width: 100%;
  overflow: hidden;
}

.text-overlay {
  position: relative;
  margin-top: -600px;
  top: 25%;
  left: 50%;
  transform: translate(-50%, -50%);
  color: white;
  text-align: center;
  z-index: 10;
  font-size: 60px;
  pointer-events: none;
}

.Purpose {
  height: 100%;
  width: 100%;
  background-color: rgb(241, 241, 241);
  overflow: hidden;
}

.title {
  text-align: center;
  justify-content: center;
  height: 90px;
  margin-top: 20px;
}

.content {
  display: flex;
  flex-direction: row;
  justify-content: center;
  height: 370px;
}

.left_down, .left_up, .right_up, .right_down {
  width: 500px;
  height: 310px;
  margin: 40px;
  text-align: center;
}

.pic {
  width: 100%;
  height: 100%;
}

.left_down, .right_up {
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: small;
}

.card_info {
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 60px;
  background-color: white;
}

.item_1 {
  width: 356px;
  height: 555px;
}

.item_2 {
  width: 1100px;
  height: 555px;
  margin-left: -20px;

  .pic_line {
    width: 100%;
    height: 45%;
    display: flex;
    justify-content: flex-start;
    gap: 20px;

    .left_pic {
      width: 350px;
      height: 230px;
    }

    .middle_pic {
      width: 350px;
      height: 230px;
    }

    .right_pic {
      width: 350px;
      height: 230px;
    }
  }

  .description {
    width: 100%;
    height: 50%;

    p {
      font-size: 15px;
      text-align: left;
    }
  }
}

.statistical {
  width: 100%;
  height: 100%;

  .content {
    display: flex;
    flex-direction: column;
    justify-items: center;
    align-items: center;
    height: 850px;
    width: 100%;
    margin-top: 10px;

    .numbers {
      width: 70%;
      height: 300px;
      display: flex;
      justify-content: space-around;
      align-items: center;
      margin-top: -60px;
    }

    .annotation_card {
      height: 70%;
      width: 100%;
      display: flex;
      flex-direction: row;
      gap: 20px;
      justify-content: center;
      padding-top: 10px;

      .card_1, .card_2, .card_3, .card_4 {
        width: 350px;
        height: 350px;
        background-color: white;
        margin: 10px;
        text-align: center;

        h2 {
          margin-bottom: 10px;
        }

        span {
          font-size: small;
        }
      }
    }
  }
}

.divider {
  display: flex;
  align-items: center;
  color: black;
  font-size: 30px;
  font-weight: bold;
  padding-top: 10px;
}

.divider::before, .divider::after {
  content: '';
  flex: 1;
  border-bottom: 2px solid black;
}

.divider::before {
  margin-right: 15px;
}

.divider::after {
  margin-left: 15px;
}

:global(h2#card-usage ~ .example .example-showcase) {
  background-color: var(--el-fill-color) !important;
}

.el-statistic {
  --el-statistic-content-font-size: 28px;
}

.statistic-card {
  height: 100%;
  width: 300px;
  padding: 20px;
  border-radius: 4px;
  background-color: var(--el-bg-color-overlay);
}

.statistic-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  font-size: 12px;
  color: var(--el-text-color-regular);
  margin-top: 16px;
}

.statistic-footer .footer-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.statistic-footer .footer-item span:last-child {
  display: inline-flex;
  align-items: center;
  margin-left: 4px;
}

</style>