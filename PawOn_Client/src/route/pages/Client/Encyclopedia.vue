<template>
  <div class="common-layout">
    <el-container>
      <el-header>
        <div class="header_info">
          <h1>科学养宠指南</h1>
          <h5>养宠不是一时兴起，而是一份十几年的承诺</h5>
        </div>
      </el-header>
      <el-container>
        <el-main>
          <div class="encyclopedia_container">
            <!-- 目录区 -->
            <section class="toc-section">
              <div class="toc-box">
                <div class="uls">
                  <ul>
                    <li><a href="#diet_management">饮食管理</a></li>
                    <li><a href="#vaccine">疫苗免疫</a></li>
                    <li><a href="#deworming">驱虫管理</a></li>
                    <li><a href="#daily_care">日常护理</a></li>
                  </ul>
                  <ul>
                    <li><a href="#neuter">绝育科普</a></li>
                    <li><a href="#checkup">定期体检</a></li>
                    <li><a href="#adapt">新环境适应</a></li>
                    <li><a href="#signals">常见健康信号</a></li>
                  </ul>
                  <ul>
                    <li><a href="#taboo">禁忌清单</a></li>
                    <li><a href="#emergency">紧急处理</a></li>
                    <li><a href="#faq">常见问答</a></li>
                    <li><a href="#responsibility">关于责任</a></li>
                  </ul>
                </div>
              </div>
            </section>

            <!-- 一、饮食管理 -->
            <section id="diet_management" class="content-section">
              <div class="inner">
                <h2 class="section-title">
                  <span class="emoji">🍚</span>
                  一、饮食管理
                </h2>

                <p class="lead">
                  猫和狗的营养需求不同，不能混喂，也不能用人吃的饭菜代替主食。
                </p>

                <h3 class="sub-title">
                  <span class="emoji">🐱</span> 猫咪
                </h3>
                <p>
                  猫是纯肉食动物，对蛋白质需求很高，无法有效消化植物性食物。日常应以优质猫粮为主，干粮和湿粮搭配喂养。幼猫每日喂三到四餐，成猫每日两到三餐。要保证充足饮水，建议使用流动饮水机，能有效预防泌尿系统疾病。猫不能吃巧克力、洋葱、大蒜、葡萄、生鸡蛋，多数猫乳糖不耐，牛奶也要避免。
                </p>

                <h3 class="sub-title">
                  <span class="emoji">🐶</span> 狗狗
                </h3>
                <p>
                  狗是杂食偏肉食动物，需要均衡营养。日常以优质狗粮为主，可以适量添加水煮鸡胸肉、胡萝卜、南瓜。幼犬每日喂三到四餐，成犬每日一到两餐。狗绝对不能吃巧克力、葡萄、洋葱、木糖醇、澳洲坚果和尖锐骨头。
                </p>

                <h3 class="sub-title">
                  <span class="emoji">🔄</span> 换粮方法
                </h3>
                <p>
                  如果更换新粮，要用七天渐进法。第一天到第二天新粮占四分之一，第三天到第四天占一半，第五天到第六天占四分之三，第七天完全替换。突然换粮容易引起腹泻呕吐。
                </p>

                <h3 class="sub-title">
                  <span class="emoji">💊</span> 流浪动物肠胃调理
                </h3>
                <p>
                  刚从外面带回来的流浪猫狗，肠胃往往比较脆弱，建议前一个月持续添加宠物专用益生菌，少食多餐，不要立刻喂大鱼大肉。
                </p>

                <div class="notice">
                  <span class="notice-icon">⚠️</span>
                  <div class="notice-content">
                    <strong>特别提醒</strong>
                    <p>刚到家的流浪猫狗，请先驱虫，适应环境一周后再考虑洗澡，疫苗期间不要洗澡。</p>
                  </div>
                </div>
              </div>
            </section>

            <!-- 二、疫苗免疫 -->
            <section id="vaccine" class="content-section">
              <div class="inner">
                <h2 class="section-title">
                  <span class="emoji">💉</span>
                  二、疫苗免疫
                </h2>

                <p class="lead">
                  疫苗是预防致命传染病最有效的手段。
                </p>

                <h3 class="sub-title">
                  <span class="emoji">🐱</span> 幼年接种
                </h3>
                <p>
                  幼猫和幼犬的首针疫苗通常在六到八周龄接种。幼猫需要接种猫三联，预防猫瘟、猫鼻支和猫杯状病毒，之后每隔三到四周接种一针，共三针。幼犬需要接种犬联苗，预防犬瘟、细小、副流感、腺病毒等，之后每隔二到四周接种一针，共三针。无论是猫还是狗，最后一针联苗打完后，间隔一周接种狂犬疫苗。
                </p>

                <h3 class="sub-title">
                  <span class="emoji">🐶</span> 成年加强
                </h3>
                <p>
                  成年猫狗如果此前免疫史不明，建议先做抗体检测。抗体不足的话，需要接种两针联苗加一针狂犬。之后每年加强一针联苗和一针狂犬，具体听从兽医建议，抗体检测合格可以适当延长间隔。
                </p>

                <div class="notice">
                  <span class="notice-icon">⚠️</span>
                  <div class="notice-content">
                    <strong>注意事项</strong>
                    <p>接种疫苗前，要确保猫狗健康，没有腹泻、发烧、精神萎靡等情况。接种后要在医院观察三十分钟再离开。疫苗期间不要洗澡，不要外出，不要换粮，也不要接触其他来历不明的动物。</p>
                  </div>
                </div>
              </div>
            </section>

            <!-- 三、驱虫管理 -->
            <section id="deworming" class="content-section">
              <div class="inner">
                <h2 class="section-title">
                  <span class="emoji">🐛</span>
                  三、驱虫管理
                </h2>

                <p class="lead">
                  流浪过的猫狗极易携带寄生虫，驱虫是到家后的第一要务。
                </p>

                <h3 class="sub-title">
                  <span class="emoji">💊</span> 体内驱虫
                </h3>
                <p>
                  幼猫幼犬每月一次，成年后每三个月一次，主要预防蛔虫、绦虫等。
                </p>

                <h3 class="sub-title">
                  <span class="emoji">🧴</span> 体外驱虫
                </h3>
                <p>
                  无论猫狗，无论是否出门，都建议每月一次，预防跳蚤、蜱虫。人出门鞋底和衣物也可能带回虫卵，所以不出门的宠物同样需要驱虫。
                </p>

                <div class="notice">
                  <span class="notice-icon">⚠️</span>
                  <div class="notice-content">
                    <strong>特别提醒</strong>
                    <p>刚到家的流浪猫狗，请先驱虫，适应环境一周后再考虑洗澡，疫苗期间不要洗澡。</p>
                  </div>
                </div>
              </div>
            </section>

            <!-- 四、日常护理 -->
            <section id="daily_care" class="content-section">
              <div class="inner">
                <h2 class="section-title">
                  <span class="emoji">🧼</span>
                  四、日常护理
                </h2>

                <p class="lead">
                  梳毛、剪指甲、刷牙、耳朵清洁、洗澡，每一项都需要耐心和正确的方法。
                </p>

                <h3 class="sub-title">
                  <span class="emoji">🪮</span> 梳毛
                </h3>
                <p>
                  短毛猫每周两次，长毛猫每日一次，预防毛球症。短毛犬每周两到三次，长毛犬每日一次。梳毛不仅能减少掉毛，还能增进感情，及时发现皮肤问题。
                </p>

                <h3 class="sub-title">
                  <span class="emoji">✂️</span> 剪指甲
                </h3>
                <p>
                  每两到三周一次，注意避开血线，只剪透明尖端部分。
                </p>

                <h3 class="sub-title">
                  <span class="emoji">🪥</span> 刷牙
                </h3>
                <p>
                  理想状态是每天一次，使用宠物专用牙膏，不要用人用牙膏。
                </p>

                <h3 class="sub-title">
                  <span class="emoji">👂</span> 耳朵清洁
                </h3>
                <p>
                  每周检查一次。流浪猫狗容易有耳螨，如果发现频繁甩头、抓耳，或者耳道有黑褐色分泌物，需要用洗耳液清洗。垂耳犬需要更频繁地检查。
                </p>

                <h3 class="sub-title">
                  <span class="emoji">🛁</span> 洗澡
                </h3>
                <p>
                  猫不需要频繁洗澡，一般两到三个月一次即可，猫会自己清洁。狗每两到四周洗一次，使用宠物专用沐浴露，人用洗发水会破坏皮肤屏障。
                </p>

                <h3 class="sub-title">
                  <span class="emoji">🚽</span> 猫砂盆与遛狗
                </h3>
                <p>
                  猫砂盆要每日铲屎，每周彻底换砂清洗。狗狗需要每日遛，小型犬每次二十到三十分钟，大型犬每次四十五到六十分钟，每天至少两次。
                </p>
              </div>
            </section>

            <!-- 五、绝育科普 -->
            <section id="neuter" class="content-section">
              <div class="inner">
                <h2 class="section-title">
                  <span class="emoji">✂️</span>
                  五、绝育科普
                </h2>

                <p class="lead">
                  适龄绝育对猫狗的健康和流浪动物数量控制都非常重要。
                </p>

                <p>
                  最佳绝育时间是六到八月龄，体重达标、疫苗完成、身体健康即可进行。绝育能预防母猫子宫蓄脓、乳腺肿瘤，预防公狗前列腺疾病，也能减少发情期的行为问题，从根本上减少流浪动物的产生。
                </p>

                <p>
                  术前需要禁食八小时、禁水四小时。术后需要佩戴伊丽莎白圈，限制剧烈运动，遵医嘱复查。
                </p>
              </div>
            </section>

            <!-- 六、定期体检 -->
            <section id="checkup" class="content-section">
              <div class="inner">
                <h2 class="section-title">
                  <span class="emoji">🏥</span>
                  六、定期体检
                </h2>

                <p class="lead">
                  定期体检能及早发现潜在问题，防患于未然。
                </p>

                <p>
                  成年猫狗建议每年做一次基础体检。七岁以上的老年猫狗建议每半年一次。体检项目包括血常规、生化、粪便检查、传染病筛查等。
                </p>

                <p>
                  刚从外面带回来的流浪猫狗，建议到家后先做一次全面传染病筛查，确认健康后再接触家中其他宠物。
                </p>
              </div>
            </section>

            <!-- 七、新环境适应 -->
            <section id="adapt" class="content-section">
              <div class="inner">
                <h2 class="section-title">
                  <span class="emoji">🏠</span>
                  七、新环境适应
                </h2>

                <p class="lead">
                  刚接回家的猫狗，无论之前是流浪还是来自其他家庭，都需要一个适应过程。
                </p>

                <p>
                  准备一个安静独立的空间，放上水和食物，猫还需要猫砂盆，狗需要尿垫。不要强行抱它、逗它，让它自己探索。如果家中有其他宠物，务必隔离七到十天，不仅为了防止打架，更是为了隔离潜在的传染病。
                </p>

                <p>
                  前一个月建议持续添加益生菌，帮助调理肠胃。不要立刻换粮，不要立刻洗澡，不要带出门接触其他动物。
                </p>
              </div>
            </section>

            <!-- 八、常见健康信号 -->
            <section id="signals" class="content-section">
              <div class="inner">
                <h2 class="section-title">
                  <span class="emoji">🚨</span>
                  八、常见健康信号
                </h2>

                <p class="lead">
                  猫狗不会说话，身体不适往往通过行为变化表现出来。以下信号需要警惕。
                </p>

                <h3 class="sub-title">
                  <span class="emoji">🐱</span> 猫咪
                </h3>
                <p>
                  频繁进出猫砂盆但尿少，可能是泌尿系统疾病，需要立即就医。持续呕吐腹泻，可能是肠胃炎、寄生虫或传染病。打喷嚏流眼泪，可能是猫鼻支或杯状病毒。频繁抓耳甩头，可能是耳螨。食欲骤降、精神萎靡，往往是多种疾病的前兆，要及时就诊。
                </p>

                <h3 class="sub-title">
                  <span class="emoji">🐶</span> 狗狗
                </h3>
                <p>
                  频繁抓挠掉毛，可能是皮肤病或寄生虫。呕吐腹泻带血，可能是细小或肠胃炎，要立即就医。咳嗽流鼻涕，可能是犬窝咳或呼吸道感染。跛行不愿走动，可能是关节问题或外伤。饮水量突然大增，可能是糖尿病或肾病。
                </p>
              </div>
            </section>

            <!-- 九、绝对禁忌清单 -->
            <section id="taboo" class="content-section">
              <div class="inner">
                <h2 class="section-title">
                  <span class="emoji">🚫</span>
                  九、绝对禁忌清单
                </h2>

                <p class="lead">
                  以下物品对猫狗有毒，务必远离。
                </p>

                <h3 class="sub-title">
                  <span class="emoji">🍫</span> 食物
                </h3>
                <p>
                  巧克力、葡萄、洋葱、大蒜、木糖醇、酒精、咖啡对猫狗都有毒。
                </p>

                <h3 class="sub-title">
                  <span class="emoji">💊</span> 药品
                </h3>
                <p>
                  人用感冒药含对乙酰氨基酚，对猫狗剧毒，布洛芬也不能喂。
                </p>

                <h3 class="sub-title">
                  <span class="emoji">🌿</span> 植物
                </h3>
                <p>
                  百合对猫是剧毒，绿萝、芦荟、郁金香也需避免。
                </p>

                <h3 class="sub-title">
                  <span class="emoji">⚠️</span> 其他
                </h3>
                <p>
                  细小骨头、塑料袋、电线都要收好。
                </p>
              </div>
            </section>

            <!-- 十、紧急情况处理 -->
            <section id="emergency" class="content-section">
              <div class="inner">
                <h2 class="section-title">
                  <span class="emoji">🚨</span>
                  十、紧急情况处理
                </h2>

                <p class="lead">
                  遇到以下情况，保持冷静，按步骤处理，尽快送医。
                </p>

                <h3 class="sub-title">
                  <span class="emoji">☠️</span> 误食有毒物
                </h3>
                <p>
                  立即就医，不要自行催吐。
                </p>

                <h3 class="sub-title">
                  <span class="emoji">🌡️</span> 中暑
                </h3>
                <p>
                  移至阴凉处，用湿毛巾降温，尽快送医。
                </p>

                <h3 class="sub-title">
                  <span class="emoji">⚡</span> 抽搐
                </h3>
                <p>
                  不要触碰嘴部，移开周围危险物，记录时长，送医。
                </p>

                <h3 class="sub-title">
                  <span class="emoji">🩸</span> 大量出血
                </h3>
                <p>
                  用干净纱布按压止血，立即送医。
                </p>

                <h3 class="sub-title">
                  <span class="emoji">😮‍💨</span> 呼吸困难
                </h3>
                <p>
                  保持安静，立即送医。
                </p>
              </div>
            </section>

            <!-- 十一、常见问题解答 -->
            <section id="faq" class="content-section">
              <div class="inner">
                <h2 class="section-title">
                  <span class="emoji">❓</span>
                  十一、常见问题解答
                </h2>

                <h3 class="sub-title">Q：刚捡到的流浪猫狗能马上洗澡吗？</h3>
                <p>
                  不能。先驱虫，适应环境一周后，且疫苗前不要洗澡。
                </p>

                <h3 class="sub-title">Q：疫苗打了一针就够了吗？</h3>
                <p>
                  不够。幼年需完成两到三针联苗加一针狂犬，成年后每年加强。
                </p>

                <h3 class="sub-title">Q：不出门的猫狗需要驱虫吗？</h3>
                <p>
                  需要。人鞋底和衣物可能带回虫卵，蚊虫也可能传播心丝虫。
                </p>

                <h3 class="sub-title">Q：什么时候可以绝育？</h3>
                <p>
                  六到八月龄，体重达标、疫苗完成、身体健康即可。
                </p>

                <h3 class="sub-title">Q：流浪动物到家后多久可以打疫苗？</h3>
                <p>
                  观察七到十天，确认无异常后开始接种。
                </p>
              </div>
            </section>

            <!-- 十二、关于责任 -->
            <section id="responsibility" class="content-section">
              <div class="inner">
                <h2 class="section-title">
                  <span class="emoji">❤️</span>
                  十二、关于责任
                </h2>

                <p class="lead">
                  养宠不是一时兴起，而是一份十几年的承诺。
                </p>

                <p>
                  它会生病，会变老，会不听话，会需要你花钱花时间。如果它生病了、变老了、不如你预期了，请不要再次抛弃它。流浪过的它，二次流浪的生存几率极低。
                </p>

                <div class="final-quote">
                  <p>领养，是给它最后一次相信人类的机会。</p>
                  <p>科学养宠，不离不弃，是每一个养宠人应有的责任。</p>
                  <p class="footer-note">
                    每一个生命都值得被认真对待。
                  </p>
                </div>
              </div>
            </section>
          </div>
        </el-main>
      </el-container>
    </el-container>

    <!-- 返回顶部 -->
    <el-backtop :right="100" :bottom="100" :visibility-height="200" target=".el-scrollbar__wrap"/>
  </div>
</template>

<script setup lang="ts">
</script>

<style scoped>
/* ========== 全局 ========== */
.common-layout {
  font-family: 'PingFang SC', 'Microsoft YaHei', 'Segoe UI', system-ui, sans-serif;
  color: #2e2e2e;
  line-height: 1.8;
  -webkit-font-smoothing: antialiased;
}

/* ========== 头部 ========== */
.el-header {
  width: 100%;
  height: 300px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f9f6f2 0%, #f1ece5 100%);

  .header_info {
    text-align: center;
  }

  h1 {
    font-size: 2.4rem;
    font-weight: 700;
    color: #3a2e28;
    letter-spacing: 2px;
    margin-bottom: 0.8rem;
  }

  h5 {
    font-size: 1rem;
    font-weight: 400;
    color: #8b7a6c;
    letter-spacing: 1px;
  }
}

.el-main {
  padding: 0;
}

.encyclopedia_container {
  width: 100%;
  background-color: #ffffff;
}

/* ========== 目录区 ========== */
.toc-section {
  width: 100%;
  height: 280px;
  background-color: #ffffff;
  display: flex;
  align-items: center;
  justify-content: center;
}

.toc-box {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.uls {
  display: flex;
  flex-direction: row;
  align-items: flex-start;
  justify-content: center;
  gap: 100px;
}

.uls ul {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.uls li a {
  display: block;
  padding: 8px 12px;
  text-decoration: none;
  font-size: 16px;
  color: #5c4a3a;
  border-radius: 8px;
  transition: all 0.2s;
}

.uls li a:hover {
  background-color: #f9f6f2;
  color: #d4a373;
}

/* ========== 内容区 ========== */
.content-section {
  width: 100%;
  padding: 4rem 2rem;
  scroll-margin-top: 60px;
}

.content-section .inner {
  max-width: 820px;
  margin: 0 auto;
}

.content-section:nth-child(even) {
  background-color: #faf8f5;
}

.content-section:nth-child(odd) {
  background-color: #ffffff;
}

/* 章节标题 */
.section-title {
  font-size: 1.6rem;
  font-weight: 700;
  color: #3a2e28;
  padding-bottom: 1rem;
  margin-bottom: 1.5rem;
  border-bottom: 2px solid #f0e8de;
  display: flex;
  align-items: center;
  gap: 0.6rem;
  letter-spacing: 1px;
}

.section-title .emoji {
  font-size: 1.5rem;
  line-height: 1;
}

/* 导语 */
.lead {
  font-size: 1.05rem;
  color: #6b5b4e;
  line-height: 1.9;
  margin-bottom: 2rem;
  padding-left: 1rem;
  border-left: 3px solid #d4a373;
}

/* 小标题 */
.sub-title {
  font-size: 1.15rem;
  font-weight: 600;
  color: #5c4a3a;
  margin: 2rem 0 0.8rem;
  display: flex;
  align-items: center;
  gap: 0.4rem;
  letter-spacing: 0.5px;
}

.sub-title .emoji {
  font-size: 1.1rem;
}

/* 正文 */
.content-section p {
  font-size: 0.98rem;
  color: #4a4a4a;
  line-height: 2;
  margin-bottom: 1rem;
  text-align: justify;
  word-break: break-all;
}

/* ========== 提示框 ========== */
.notice {
  display: flex;
  gap: 0.8rem;
  background: #fdf8f0;
  border-left: 4px solid #e6a23c;
  border-radius: 0 8px 8px 0;
  padding: 1.2rem 1.5rem;
  margin: 2rem 0;
}

.notice-icon {
  font-size: 1.2rem;
  line-height: 1.6;
  flex-shrink: 0;
}

.notice-content strong {
  display: block;
  font-size: 0.95rem;
  color: #b88230;
  margin-bottom: 0.4rem;
}

.notice-content p {
  font-size: 0.92rem;
  color: #7a6a55;
  line-height: 1.8;
  margin: 0;
  text-align: left;
}

/* ========== 结尾引用 ========== */
.final-quote {
  background: #f9f6f2;
  border-radius: 12px;
  padding: 1.5rem 2rem;
  margin: 2rem 0;
  text-align: center;
}

.final-quote p {
  font-size: 1.05rem;
  color: #5c4a3a;
  font-weight: 600;
  line-height: 2;
  margin: 0;
  text-align: center;
}

.footer-note {
  text-align: center;
  font-size: 0.9rem;
  color: #a89888;
  margin-top: 2rem;
  letter-spacing: 1px;
}

/* ========== 返回顶部 ========== */
:deep(.el-backtop) {
  z-index: 9999;
  background-color: #f9f6f2;
  color: #5c4a3a;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
  border: 1px solid #f0e8de;
  transition: all 0.2s;
}

:deep(.el-backtop:hover) {
  background-color: #d4a373;
  color: #ffffff;
}

/* ========== 响应式 ========== */
@media (max-width: 768px) {
  .el-header {
    height: 200px;

    .header_info h1 {
      font-size: 1.8rem;
    }
  }

  .uls {
    flex-direction: column;
    gap: 20px;
    align-items: center;
  }

  .toc-section {
    height: auto;
    padding: 2rem 0;
  }

  .content-section {
    padding: 3rem 1.2rem 2rem;
  }

  .section-title {
    font-size: 1.3rem;
  }

  .content-section p {
    font-size: 0.95rem;
    line-height: 1.9;
  }

  .final-quote {
    padding: 1.2rem 1rem;
  }

  :deep(.el-backtop) {
    right: 20px !important;
    bottom: 20px !important;
  }
}
</style>