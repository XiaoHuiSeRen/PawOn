<template>
  <div class="common-layout">
    <el-container>
      <el-header>
        <h1>领养流程</h1>
        <h3>谢谢你愿意给一只曾经流浪的小生命一个家</h3>
      </el-header>
      <el-main>
        <section style="height: 800px">
          <div class="processStep">
            <div class="StepsTitle">
              <h2>领养流程</h2>
            </div>
            <div class="steps">
              <div class="step">
                <div class="stepTitle">
                  <small>Step 1</small>
                  <h4>浏览待领养信息</h4>
                </div>
                <img class="pic" src="../../../../assets/steps/step_1.png" alt="step_1">
                <p>在「待领养」页面，看看有没有让你心动的它。每只动物都有照片、年龄、性别、健康状况和性格描述，也会标注它来自哪家救助站。</p>
              </div>
              <div class="step">
                <div class="stepTitle">
                  <small>Step 2</small>
                  <h4>提交领养申请</h4>
                </div>
                <img class="pic" src="../../../../assets/steps/step_2.png" alt="step_2">
                <p>找到心仪的它，点击「申请领养」，填写你的基本情况、养宠经验、家庭成员是否同意，以及为什么想领养它。请如实填写，救助站希望了解的是真实的你。</p>
              </div>
              <div class="step">
                <div class="stepTitle">
                  <small>Step 3</small>
                  <h4>救助站初审</h4>
                </div>
                <img class="pic" src="../../../../assets/steps/step_3.png" alt="step_3">
                <p>救助站收到申请后，会先做一轮初步审核，确认你的居住条件、经济能力、家庭成员意见等是否符合基本要求。这个过程通常需要几个工作日。</p>
              </div>
              <div class="step">
                <div class="stepTitle">
                  <small>Step 4</small>
                  <h4>线下见面与沟通</h4>
                </div>
                <img class="pic" src="../../../../assets/steps/step_4.png" alt="step_4">
                <p>初审通过后，救助站会联系你约时间到站见面，和它相处看看。你可以进一步了解它的性格、习惯和病史，双方互相确认是否合适。这是双向选择。</p>
              </div>
              <div class="step">
                <div class="stepTitle">
                  <small>Step 5</small>
                  <h4>签署领养协议</h4>
                </div>
                <img class="pic" src="../../../../assets/steps/step_5.png" alt="step_5">
                <p>双方确认后，签署领养协议，明确双方信息、动物基本情况、绝育疫苗回访等约定，以及押金（如有）及退还方式。协议不是不信任，而是对它的保护。</p>
              </div>
              <div class="step">
                <div class="stepTitle">
                  <small>Step 6</small>
                  <h4>带它回家</h4>
                </div>
                <img class="pic" src="../../../../assets/steps/step_6.png" alt="step_6">
                <p>接它回家前，建议提前准备好猫砂盆、猫粮、航空箱，或牵引绳、狗粮、狗窝等。到家后先给它一个安静的小空间，让它慢慢适应。刚到家它可能会躲、会叫、会不吃东西，这很正常，给它一点时间，也给自己一点耐心。</p>
              </div>
            </div>
          </div>
          <div class="footer">
            <el-button type="danger">
              <RouterLink to="/adoption/offline">申请线下领养</RouterLink>
            </el-button>
          </div>
        </section>
      </el-main>
    </el-container>
  </div>
</template>

<script setup lang="ts">

</script>

<style scoped>
.el-header {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-direction: column;
  width: 100%;
  height: 270px;
  background-color: rgb(234, 233, 233);
}

.el-main {
  padding: 0;
  margin: 0;
  height: 100%;
  width: 100%;

  section {
    display: flex;
    align-items: center;
    justify-content: center;
    flex-direction: column;

    .footer {
      display: flex;
      justify-content: flex-end;
      width: 1280px;

      a {
        text-decoration: none;
        color: white;
      }
    }

    .processStep {
      display: flex;
      align-items: center;
      justify-content: center;
      flex-direction: column;
      width: 1300px;
      height: 733px;

      .StepsTitle {
        display: flex;
        align-items: center;
        justify-content: center;
        height: 70px;
        width: 100%;
      }

      .steps {
        display: grid;
        grid-template-columns: repeat(3, 1fr);
        gap: 10px;
        width: 100%;
        height: 100%;
        padding: 10px 20px;
        box-sizing: border-box;

        .step {
          width: 415px;
          height: 300px;
          display: flex;
          align-items: center;
          justify-content: center;
          text-align: center;
          flex-direction: column;
          border: #999999 1px solid;
          background-color: rgb(234, 233, 233);

          p {
            font-size: 14px;
          }

          .stepTitle {
            display: flex;
            align-items: center;
            justify-content: center;
            flex-direction: column;

            h4 {
              margin-top: 5px;
              color: #333333;
            }
          }

          .pic {
            width: 110px;
            height: 70px;
          }
        }
      }
    }
  }
}

</style>