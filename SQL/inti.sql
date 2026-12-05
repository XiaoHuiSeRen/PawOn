-- 创建数据库
CREATE DATABASE IF NOT EXISTS design DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE design;

-- 1. 动物品种主表
CREATE TABLE `animal_breeds`
(
    `id`              INT UNSIGNED        NOT NULL AUTO_INCREMENT COMMENT '品种ID',
    `name`            VARCHAR(50)         NOT NULL COMMENT '中文名称',
    `english_name`    VARCHAR(100)        NOT NULL COMMENT '英文名称',
    `type`            ENUM ('cat', 'dog') NOT NULL COMMENT '类型：cat-猫，dog-犬',
    `pic`             VARCHAR(150) DEFAULT NULL COMMENT '品种图片',
    `short_desc`      VARCHAR(200) DEFAULT NULL COMMENT '简短描述',
    `description`     TEXT COMMENT '详细介绍',
    `characteristics` TEXT COMMENT '品种特点',
    `suitable_for`    VARCHAR(255) DEFAULT NULL COMMENT '适合人群',
    `size`            VARCHAR(20)  DEFAULT NULL COMMENT '体型：小型/中型/大型',
    `lifespan`        VARCHAR(20)  DEFAULT NULL COMMENT '平均寿命',
    `weight`          VARCHAR(20)  DEFAULT NULL COMMENT '体重范围',
    `care_level`      VARCHAR(20)  DEFAULT NULL COMMENT '饲养难度：简单/中等/困难',
    `status`          TINYINT      DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    `created_at`      TIMESTAMP    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`      TIMESTAMP    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_type` (`type`),
    KEY `idx_name` (`name`),
    KEY `idx_status` (`status`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='动物品种表';

-- 2. 品种标签表
CREATE TABLE `breed_tags`
(
    `id`         INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '标签ID',
    `breed_id`   INT UNSIGNED NOT NULL COMMENT '品种ID',
    `tag_name`   VARCHAR(30)  NOT NULL COMMENT '标签名称',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_breed_id` (`breed_id`),
    CONSTRAINT `fk_breed_tags_breed` FOREIGN KEY (`breed_id`) REFERENCES `animal_breeds` (`id`) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='品种标签表';

-- 3. 饲养建议表
CREATE TABLE `care_tips`
(
    `id`          INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '建议ID',
    `breed_id`    INT UNSIGNED NOT NULL COMMENT '品种ID',
    `tip_content` VARCHAR(255) NOT NULL COMMENT '建议内容',
    `tip_order`   INT       DEFAULT 0 COMMENT '排序',
    `created_at`  TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_breed_id` (`breed_id`),
    CONSTRAINT `fk_care_tips_breed` FOREIGN KEY (`breed_id`) REFERENCES `animal_breeds` (`id`) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='饲养建议表';

-- 插入动物品种数据
INSERT INTO `animal_breeds` (`name`, `english_name`, `type`, `pic`, `short_desc`, `description`, `characteristics`,
                             `suitable_for`, `size`, `lifespan`, `weight`, `care_level`, `status`)
VALUES
-- 猫咪品种
('中华田园猫', 'Chinese Domestic Cat', 'cat', 'https://example.com/images/chinese-domestic-cat.jpg',
 '中国本土猫咪，体质强健，性格独立',
 '中华田园猫是中国本土猫咪的统称，分布广泛，适应能力强。它们毛色多样，体型适中，是中国最常见的家猫品种。',
 '中华田园猫体质强健，适应能力强，性格独立但亲近主人。它们聪明机警，善于捕鼠，是很好的伴侣动物。',
 '适合初次养猫的家庭，也适合喜欢独立性格猫咪的人群', '中型', '12-15年', '3-5kg', '简单', 1),
('英国短毛猫', 'British Shorthair', 'cat', 'https://example.com/images/british-shorthair.jpg', '圆脸大眼，性格温顺安静',
 '英国短毛猫是最古老的猫种之一，以其圆润的脸型、浓密的短毛和温顺的性格而闻名。',
 '英国短毛猫性格温顺安静，不喜欢吵闹，对环境适应能力强。它们圆脸大眼，表情可爱，是理想的室内伴侣。',
 '适合上班族和喜欢安静的人群', '中型', '12-17年', '4-8kg', '简单', 1),
('布偶猫', 'Ragdoll', 'cat', 'https://example.com/images/ragdoll.jpg', '性格温柔粘人，被称为"小狗猫"',
 '布偶猫是一种大型长毛猫，以其温柔的性格和美丽的蓝眼睛而闻名。它们的名字来源于被抱起时会像布偶一样放松。',
 '布偶猫性格极其温柔，喜欢跟随主人，被称为"小狗猫"。它们体型较大，毛发柔软丰厚，需要定期梳理。', '适合有充足时间陪伴的家庭',
 '大型', '12-17年', '4-9kg', '中等', 1),
('美国短毛猫', 'American Shorthair', 'cat', 'https://example.com/images/american-shorthair.jpg', '活泼健康，适应力强',
 '美国短毛猫是一种体格健壮、性格活泼的猫种，以其健康和长寿而著称。',
 '美国短毛猫体型中等，肌肉发达，性格活泼好动，适应能力强。它们容易照顾，是很好的家庭宠物。',
 '适合有孩子的家庭和喜欢活泼猫咪的人群', '中型', '15-20年', '3-5kg', '简单', 1),
('暹罗猫', 'Siamese', 'cat', 'https://example.com/images/siamese.jpg', '聪明话多，性格粘人',
 '暹罗猫原产于泰国，是最古老的猫种之一，以其独特的毛色和蓝色的眼睛而闻名。',
 '暹罗猫性格聪明活泼，喜欢与人交流，叫声独特。它们非常粘人，需要主人的关注和陪伴。', '适合有充足时间陪伴的人群', '中型',
 '12-15年', '3-5kg', '中等', 1),
('缅因猫', 'Maine Coon', 'cat', 'https://example.com/images/maine-coon.jpg', '温柔巨人，性格友善',
 '缅因猫是最大的家猫品种之一，原产于美国缅因州，以其巨大的体型和友善的性格而闻名。',
 '缅因猫虽然体型巨大，但性格温和友善，被称为"温柔的巨人"。它们聪明活泼，对人和动物都很友好。', '适合有充足空间的家庭',
 '大型', '12-15年', '5-11kg', '中等', 1),

-- 狗狗品种
('中华田园犬', 'Chinese Rural Dog', 'dog', 'https://example.com/images/chinese-rural-dog.jpg', '中国本土犬种，忠诚聪明',
 '中华田园犬是中国本土犬种，分布广泛，适应能力强。它们是中国最常见的犬种之一。',
 '中华田园犬性格忠诚护主，聪明机警，体质强健，很少生病。它们适应能力强，是很好的伴侣犬。',
 '适合有院子的家庭，也适合喜欢忠诚伙伴的人群', '中型', '12-15年', '15-25kg', '简单', 1),
('金毛寻回犬', 'Golden Retriever', 'dog', 'https://example.com/images/golden-retriever.jpg',
 '性格温顺友善，理想的家庭伴侣', '金毛寻回犬是最受欢迎的家庭犬之一，以其温顺的性格和金色的毛发而闻名。',
 '金毛寻回犬性格温顺友善，对人和动物都很友好。它们智商高，容易训练，是理想的家庭伴侣犬。', '适合有充足时间和空间的家庭',
 '大型', '10-12年', '25-35kg', '中等', 1),
('柯基犬', 'Corgi', 'dog', 'https://example.com/images/corgi.jpg', '短腿小可爱，性格活泼开朗',
 '柯基犬原产于威尔士，以其短腿和圆润的臀部而闻名，是英国皇室的宠儿。',
 '柯基犬性格活泼开朗，聪明机灵，对主人忠诚。虽然腿短，但它们精力充沛，需要适量运动。',
 '适合公寓饲养，适合喜欢活泼小型犬的人群', '小型', '12-15年', '10-14kg', '简单', 1),
('拉布拉多', 'Labrador Retriever', 'dog', 'https://example.com/images/labrador.jpg', '友善聪明，优秀的导盲犬',
 '拉布拉多是最受欢迎的犬种之一，以其友善的性格和高智商而闻名。',
 '拉布拉多性格友善温和，智商极高，服从性好。它们是优秀的导盲犬和工作犬，也是很好的家庭伴侣。',
 '适合有经验的养犬家庭和喜欢户外运动的人群', '大型', '10-12年', '25-36kg', '中等', 1),
('柴犬', 'Shiba Inu', 'dog', 'https://example.com/images/shiba-inu.jpg', '独立自信，表情丰富',
 '柴犬是日本本土犬种，以其独立自信的性格和丰富的表情而闻名。',
 '柴犬性格独立自信，有时固执，但对主人非常忠诚。它们表情丰富，是社交媒体上的明星犬种。',
 '适合有经验的养犬人士和喜欢独立性格犬种的人群', '中型', '12-15年', '8-11kg', '中等', 1),
('边境牧羊犬', 'Border Collie', 'dog', 'https://example.com/images/border-collie.jpg', '最聪明的犬种，工作能力极强',
 '边境牧羊犬被公认为最聪明的犬种，以其出色的工作能力和学习能力而闻名。',
 '边境牧羊犬智商极高，学习能力强，精力充沛。它们需要大量的运动和智力刺激，不适合懒惰的主人。',
 '适合有丰富养犬经验和充足时间的家庭', '中型', '12-15年', '14-20kg', '困难', 1);

-- 插入品种标签
INSERT INTO `breed_tags` (`breed_id`, `tag_name`)
VALUES
-- 中华田园猫
(1, '本土'),
(1, '好养'),
(1, '活泼'),
(1, '独立'),
-- 英国短毛猫
(2, '温顺'),
(2, '圆脸'),
(2, '安静'),
(2, '短毛'),
-- 布偶猫
(3, '温柔'),
(3, '粘人'),
(3, '长毛'),
(3, '大型'),
-- 美国短毛猫
(4, '活泼'),
(4, '健康'),
(4, '短毛'),
(4, '家庭友好'),
-- 暹罗猫
(5, '聪明'),
(5, '话多'),
(5, '粘人'),
(5, '优雅'),
-- 缅因猫
(6, '大型'),
(6, '友善'),
(6, '长毛'),
(6, '温柔'),
-- 中华田园犬
(7, '忠诚'),
(7, '聪明'),
(7, '好养'),
(7, '本土'),
-- 金毛寻回犬
(8, '温顺'),
(8, '友善'),
(8, '大型犬'),
(8, '家庭伴侣'),
-- 柯基犬
(9, '短腿'),
(9, '活泼'),
(9, '小型犬'),
(9, '可爱'),
-- 拉布拉多
(10, '友善'),
(10, '聪明'),
(10, '导盲犬'),
(10, '工作犬'),
-- 柴犬
(11, '独立'),
(11, '自信'),
(11, '表情包'),
(11, '忠诚'),
-- 边境牧羊犬
(12, '最聪明'),
(12, '工作犬'),
(12, '精力旺盛'),
(12, '需要训练');

-- 插入饲养建议
INSERT INTO `care_tips` (`breed_id`, `tip_content`, `tip_order`)
VALUES
-- 中华田园猫
(1, '定期驱虫和接种疫苗', 1),
(1, '提供充足的活动空间', 2),
(1, '注意毛发梳理', 3),
(1, '保持饮食均衡', 4),

-- 英国短毛猫
(2, '控制饮食避免肥胖', 1),
(2, '定期清洁眼睛', 2),
(2, '提供安静的休息环境', 3),
(2, '定期梳理短毛', 4),

-- 布偶猫
(3, '需要定期梳理毛发', 1),
(3, '注意饮食营养', 2),
(3, '提供足够的陪伴时间', 3),
(3, '定期清洁耳朵', 4),

-- 美国短毛猫
(4, '提供玩具和活动空间', 1),
(4, '定期体检', 2),
(4, '注意口腔健康', 3),

-- 暹罗猫
(5, '需要大量陪伴', 1),
(5, '注意保暖', 2),
(5, '定期清洁耳朵', 3),
(5, '提供互动玩具', 4),

-- 缅因猫
(6, '定期梳理长毛', 1),
(6, '提供足够的活动空间', 2),
(6, '注意关节健康', 3),
(6, '定期体检', 4),

-- 中华田园犬
(7, '提供充足的运动空间', 1),
(7, '定期接种疫苗', 2),
(7, '进行基础训练', 3),
(7, '保持饮食均衡', 4),

-- 金毛寻回犬
(8, '需要大量运动', 1),
(8, '定期梳理毛发', 2),
(8, '注意髋关节健康', 3),
(8, '定期游泳锻炼', 4),

-- 柯基犬
(9, '注意控制体重', 1),
(9, '避免剧烈跳跃', 2),
(9, '提供足够的运动', 3),
(9, '定期清洁耳朵', 4),

-- 拉布拉多
(10, '需要大量运动', 1),
(10, '注意饮食控制', 2),
(10, '定期训练', 3),
(10, '定期游泳锻炼', 4),

-- 柴犬
(11, '定期梳理毛发', 1),
(11, '提供足够的运动', 2),
(11, '进行社会化训练', 3),
(11, '注意皮肤健康', 4),

-- 边境牧羊犬
(12, '需要大量运动和智力刺激', 1),
(12, '定期训练', 2),
(12, '提供工作或游戏', 3),
(12, '注意关节健康', 4);

CREATE TABLE `animal_report`
(
    `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `location`       VARCHAR(255)    NOT NULL COMMENT '发现地点',
    `found_time`     DATETIME                 DEFAULT NULL COMMENT '发现时间',
    `still_there`    VARCHAR(20)              DEFAULT NULL COMMENT '是否仍在原地：yes/no/unsure',
    `animal_type`    VARCHAR(20)              DEFAULT NULL COMMENT '动物类型：cat/dog/other',
    `injured`        VARCHAR(20)              DEFAULT NULL COMMENT '是否受伤：yes/no/unsure',
    `condition_desc` VARCHAR(500)             DEFAULT NULL COMMENT '伤情/身体状况描述',
    `reporter_name`  VARCHAR(50)              DEFAULT NULL COMMENT '报告人称呼',
    `phone`          VARCHAR(20)              DEFAULT NULL COMMENT '手机号',
    `wechat`         VARCHAR(50)              DEFAULT NULL COMMENT '微信号（选填）',
    `can_help`       VARCHAR(20)              DEFAULT NULL COMMENT '是否愿意现场协助：yes/no/maybe',
    `remark`         VARCHAR(300)             DEFAULT NULL COMMENT '补充说明',
    `agree`          TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '是否同意条款：0否 1是',
    `status`         TINYINT         NOT NULL DEFAULT 0 COMMENT '状态：0待处理 1已对接 2救助中 3已完成 4已关闭',
    `created_at`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
    `updated_at`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_status` (`status`),
    KEY `idx_created_at` (`created_at`),
    KEY `idx_animal_type` (`animal_type`),
    KEY `idx_location` (`location`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT ='流浪动物求助报告表';

CREATE TABLE `animal_report_photo`
(
    `id`         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `report_id`  BIGINT UNSIGNED NOT NULL COMMENT '关联 animal_report.id',
    `url`        VARCHAR(500)    NOT NULL COMMENT '图片访问地址',
    `file_name`  VARCHAR(255)             DEFAULT NULL COMMENT '原始文件名',
    `file_size`  INT UNSIGNED             DEFAULT NULL COMMENT '文件大小（字节）',
    `mime_type`  VARCHAR(50)              DEFAULT NULL COMMENT 'MIME 类型，如 image/jpeg',
    `sort`       TINYINT         NOT NULL DEFAULT 0 COMMENT '排序，0 为第一张',
    `created_at` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
    PRIMARY KEY (`id`),
    KEY `idx_report_id` (`report_id`),
    CONSTRAINT `fk_photo_report`
        FOREIGN KEY (`report_id`) REFERENCES `animal_report` (`id`)
            ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT ='求助报告图片表';

CREATE TABLE `adopt_animal`
(
    `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `station_id`     BIGINT UNSIGNED NOT NULL COMMENT '所属救助站 ID',
    `name`           VARCHAR(50)     NOT NULL COMMENT '名字',
    `cover`          VARCHAR(500)             DEFAULT NULL COMMENT '封面图',
    `gender`         VARCHAR(10)              DEFAULT NULL COMMENT '性别：male/female/unknown',
    `animal_type`    VARCHAR(20)     NOT NULL COMMENT '类型：cat/dog',
    `breed`          VARCHAR(50)              DEFAULT NULL COMMENT '品种',
    `age`            TINYINT                  DEFAULT NULL COMMENT '年龄（岁）',
    `age_month`      TINYINT                  DEFAULT NULL COMMENT '不足一岁时的月龄',
    `weight`         DECIMAL(5, 2)            DEFAULT NULL COMMENT '体重（kg）',
    `color`          VARCHAR(50)              DEFAULT NULL COMMENT '毛色',
    `is_sterilized`  TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '是否绝育：0否 1是',
    `is_vaccinated`  TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '是否已接种疫苗：0否 1是',
    `is_dewormed`    TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '是否已驱虫：0否 1是',
    `health_status`  VARCHAR(50)              DEFAULT NULL COMMENT '健康状况：健康/亚健康/患病中',
    `disability`     VARCHAR(255)             DEFAULT NULL COMMENT '残疾/特殊情况说明',
    `character_desc` VARCHAR(500)             DEFAULT NULL COMMENT '性格描述',
    `rescue_story`   TEXT                     DEFAULT NULL COMMENT '救助故事',
    `adopt_require`  VARCHAR(500)             DEFAULT NULL COMMENT '领养要求',
    `province`       VARCHAR(50)              DEFAULT NULL COMMENT '省',
    `city`           VARCHAR(50)              DEFAULT NULL COMMENT '市',
    `district`       VARCHAR(50)              DEFAULT NULL COMMENT '区',
    `status`         VARCHAR(20)     NOT NULL DEFAULT 'available' COMMENT '状态：available待领养/reviewing审核中/adopted已领养/offline下架',
    `view_count`     INT UNSIGNED    NOT NULL DEFAULT 0 COMMENT '浏览量',
    `publish_time`   DATETIME                 DEFAULT NULL COMMENT '发布时间',
    `created_at`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_station_id` (`station_id`),
    KEY `idx_animal_type` (`animal_type`),
    KEY `idx_gender` (`gender`),
    KEY `idx_city` (`city`),
    KEY `idx_status` (`status`),
    KEY `idx_publish_time` (`publish_time`),
    CONSTRAINT `fk_animal_station`
        FOREIGN KEY (`station_id`) REFERENCES `rescue_station` (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT ='待领养动物表';

alter table rescue_station
    add constraint rescue_station_unique_user_id
        unique (user_id);

CREATE TABLE `adopt_animal_photo`
(
    `id`         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `animal_id`  BIGINT UNSIGNED NOT NULL COMMENT '动物 ID',
    `url`        VARCHAR(500)    NOT NULL COMMENT '图片地址',
    `file_name`  VARCHAR(255)             DEFAULT NULL COMMENT '原始文件名',
    `file_size`  INT UNSIGNED             DEFAULT NULL COMMENT '文件大小（字节）',
    `mime_type`  VARCHAR(50)              DEFAULT NULL COMMENT 'MIME 类型',
    `sort`       TINYINT         NOT NULL DEFAULT 0 COMMENT '排序',
    `is_cover`   TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '是否封面：0否 1是',
    `created_at` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
    PRIMARY KEY (`id`),
    KEY `idx_animal_id` (`animal_id`),
    CONSTRAINT `fk_photo_animal`
        FOREIGN KEY (`animal_id`) REFERENCES `adopt_animal` (`id`)
            ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT ='待领养动物图片表';

-- 标签字典
CREATE TABLE `animal_tag`
(
    `id`   BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name` VARCHAR(30)     NOT NULL COMMENT '标签名，如亲人、怕生',
    `sort` TINYINT         NOT NULL DEFAULT 0 COMMENT '排序',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_name` (`name`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT ='动物标签字典';

-- 动物与标签关联
CREATE TABLE `adopt_animal_tag_rel`
(
    `id`        BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `animal_id` BIGINT UNSIGNED NOT NULL COMMENT '动物 ID',
    `tag_id`    BIGINT UNSIGNED NOT NULL COMMENT '标签 ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_animal_tag` (`animal_id`, `tag_id`),
    KEY `idx_tag_id` (`tag_id`),
    CONSTRAINT `fk_rel_animal` FOREIGN KEY (`animal_id`) REFERENCES `adopt_animal` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_rel_tag` FOREIGN KEY (`tag_id`) REFERENCES `animal_tag` (`id`) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT ='动物标签关联表';

CREATE TABLE `adoption_application`
(
    `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `animal_id`      BIGINT UNSIGNED NOT NULL COMMENT '动物 ID',
    `station_id`     BIGINT UNSIGNED NOT NULL COMMENT '救助站 ID',
    `applicant_name` VARCHAR(50)     NOT NULL COMMENT '申请人称呼',
    `phone`          VARCHAR(20)     NOT NULL COMMENT '手机号',
    `wechat`         VARCHAR(50)              DEFAULT NULL COMMENT '微信号',
    `age`            TINYINT                  DEFAULT NULL COMMENT '年龄',
    `occupation`     VARCHAR(50)              DEFAULT NULL COMMENT '职业',
    `city`           VARCHAR(50)              DEFAULT NULL COMMENT '居住城市',
    `housing`        VARCHAR(20)              DEFAULT NULL COMMENT '住房情况：自有/租房/合租',
    `has_pet_exp`    TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '是否有养宠经验：0否 1是',
    `family_agree`   TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '家人是否同意：0否 1是',
    `landlord_agree` TINYINT(1)               DEFAULT NULL COMMENT '房东是否同意（租房时）',
    `reason`         VARCHAR(500)             DEFAULT NULL COMMENT '领养理由',
    `status`         VARCHAR(20)     NOT NULL DEFAULT 'pending' COMMENT '状态：pending待审核/passed通过/rejected拒绝/canceled取消',
    `review_remark`  VARCHAR(500)             DEFAULT NULL COMMENT '审核备注',
    `created_at`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
    `updated_at`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_animal_id` (`animal_id`),
    KEY `idx_station_id` (`station_id`),
    KEY `idx_phone` (`phone`),
    KEY `idx_status` (`status`),
    CONSTRAINT `fk_app_animal` FOREIGN KEY (`animal_id`) REFERENCES `adopt_animal` (`id`),
    CONSTRAINT `fk_app_station` FOREIGN KEY (`station_id`) REFERENCES `rescue_station` (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT ='领养申请表';

INSERT INTO `animal_tag` (`id`, `name`, `sort`)
VALUES (1, '亲人', 1),
       (2, '怕生', 2),
       (3, '活泼', 3),
       (4, '安静', 4),
       (5, '粘人', 5),
       (6, '独立', 6),
       (7, '适合新手', 7),
       (8, '需要耐心', 8),
       (9, '已绝育', 9),
       (10, '已疫苗', 10);

INSERT INTO `adopt_animal`
(`id`, `station_id`, `name`, `cover`, `gender`, `animal_type`, `breed`, `age`, `age_month`, `weight`, `color`,
 `is_sterilized`, `is_vaccinated`, `is_dewormed`, `health_status`, `character_desc`, `rescue_story`, `adopt_require`,
 `province`, `city`, `district`, `status`, `view_count`, `publish_time`)
VALUES
-- ========== 广州暖阳救助站（station_id = 1）==========
(1, 1, '小白', 'https://placehold.co/600x450?text=小白', 'female', 'cat', '中华田园猫', 1, NULL, 3.20, '白色', 1, 1, 1,
 '健康', '亲人粘人，喜欢蹭腿，会主动跳上膝盖。',
 '2025 年冬天在小区车库被发现，当时瘦得只剩皮包骨，经过半年调养已经圆润健康。', '希望领养人有稳定住所，接受定期回访。',
 '广东省', '广州市', '白云区', 'available', 328, '2026-08-01 10:00:00'),
(2, 1, '豆豆', 'https://placehold.co/600x450?text=豆豆', 'male', 'dog', '中华田园犬', 2, NULL, 12.50, '黄白相间', 1, 1,
 1, '健康', '活泼好动，喜欢玩球，对小孩友好。', '在城中村被遗弃，跟着环卫阿姨生活了一段时间，后被救助站接回。',
 '需要有遛狗时间，出门牵绳。', '广东省', '广州市', '白云区', 'available', 512, '2026-08-03 09:30:00'),
(3, 1, '花卷', 'https://placehold.co/600x450?text=花卷', 'female', 'cat', '三花猫', 3, NULL, 4.10, '三花', 1, 1, 1,
 '健康', '性格安静，喜欢晒太阳，不吵不闹。', '在菜市场附近流浪，被摊主驱赶，救助人把它带了回来。',
 '希望领养人家里有安静角落。', '广东省', '广州市', '白云区', 'reviewing', 187, '2026-08-05 14:20:00'),
(4, 1, '阿黄', 'https://placehold.co/600x450?text=阿黄', 'male', 'dog', '金毛串串', 1, NULL, 15.00, '金黄色', 0, 1, 1,
 '健康', '亲人热情，见谁都摇尾巴。', '在公园门口被遗弃，一直守在原地等主人，等了三天。', '希望领养人接受绝育要求。', '广东省',
 '广州市', '白云区', 'available', 634, '2026-08-06 11:00:00'),
(5, 1, '小黑', 'https://placehold.co/600x450?text=小黑', 'male', 'cat', '中华田园猫', 0, 4, 1.80, '黑色', 0, 1, 1,
 '健康', '怕生但熟悉后很粘人。', '在工地被发现，当时眼睛还没睁开，是救助人用奶瓶喂大的。', '希望领养人有耐心，给它适应时间。',
 '广东省', '广州市', '白云区', 'available', 421, '2026-08-07 16:40:00'),
(6, 1, '球球', 'https://placehold.co/600x450?text=球球', 'female', 'dog', '泰迪串串', 4, NULL, 6.80, '棕色', 1, 1, 1,
 '健康', '粘人，喜欢被抱，适合陪伴。', '原主人搬家无法带走，托付给救助站。', '希望领养人能长期陪伴。', '广东省', '广州市',
 '白云区', 'available', 289, '2026-08-08 10:15:00'),
(7, 1, '雪球', 'https://placehold.co/600x450?text=雪球', 'female', 'cat', '白猫', 2, NULL, 3.50, '白色', 1, 1, 1,
 '健康', '安静独立，适合上班族。', '从高架桥上救下，当时躲在桥墩下不敢动。', '接受定期回访即可。', '广东省', '广州市',
 '白云区', 'adopted', 756, '2026-07-20 09:00:00'),
(8, 1, '旺财', 'https://placehold.co/600x450?text=旺财', 'male', 'dog', '中华田园犬', 3, NULL, 14.20, '黑白', 1, 1, 1,
 '健康', '稳重听话，会简单指令。', '原主人去世，邻居把它送到救助站。', '希望领养人有一定养狗经验。', '广东省', '广州市',
 '白云区', 'available', 392, '2026-08-10 13:30:00'),
(9, 1, '咪咪', 'https://placehold.co/600x450?text=咪咪', 'female', 'cat', '狸花猫', 1, NULL, 3.00, '狸花', 1, 1, 1,
 '健康', '活泼好动，喜欢爬高。', '在居民楼楼道里被发现，当时带着三只小猫。', '希望领养人封窗。', '广东省', '广州市',
 '白云区', 'available', 245, '2026-08-11 15:00:00'),
(10, 1, '大壮', 'https://placehold.co/600x450?text=大壮', 'male', 'dog', '拉布拉多串', 5, NULL, 22.00, '米白', 1, 1, 1,
 '健康', '温顺亲人，对小孩友好。', '被原主人遗弃在宠物医院门口，医院联系救助站接走。', '希望领养人有足够活动空间。',
 '广东省', '广州市', '白云区', 'available', 478, '2026-08-12 09:45:00'),

-- ========== 深圳伴它救助站（station_id = 2）==========
(11, 2, '汤圆', 'https://placehold.co/600x450?text=汤圆', 'female', 'cat', '英短串', 2, NULL, 4.00, '蓝白', 1, 1, 1,
 '健康', '圆脸粘人，喜欢被摸头。', '在小区被遗弃，原主人留下猫和猫砂盆就走了。', '希望领养人室内喂养。', '广东省', '深圳市',
 '龙岗区', 'available', 663, '2026-08-02 10:30:00'),
(12, 2, '可乐', 'https://placehold.co/600x450?text=可乐', 'male', 'dog', '柯基串', 1, NULL, 9.50, '黄白', 0, 1, 1,
 '健康', '活泼爱叫，精力旺盛。', '在宠物店门口被遗弃，救助人发现时笼子都破了。', '希望领养人有时间遛狗。', '广东省',
 '深圳市', '龙岗区', 'available', 534, '2026-08-04 14:00:00'),
(13, 2, '布丁', 'https://placehold.co/600x450?text=布丁', 'female', 'cat', '橘猫', 3, NULL, 5.20, '橘色', 1, 1, 1,
 '健康', '贪吃，性格温和。', '在食堂后门流浪，被厨师喂胖后送到救助站。', '希望领养人控制饮食。', '广东省', '深圳市',
 '龙岗区', 'available', 412, '2026-08-05 11:20:00'),
(14, 2, '闪电', 'https://placehold.co/600x450?text=闪电', 'male', 'dog', '边牧串', 2, NULL, 16.00, '黑白', 1, 1, 1,
 '健康', '聪明好动，需要大量运动。', '在公园走失，找不到原主人，被救助站收留。', '希望领养人有养边牧经验。', '广东省',
 '深圳市', '龙岗区', 'reviewing', 598, '2026-08-06 16:00:00'),
(15, 2, '奶茶', 'https://placehold.co/600x450?text=奶茶', 'female', 'cat', '布偶串', 1, NULL, 3.80, '奶白', 1, 1, 1,
 '健康', '温柔安静，喜欢被抱。', '被原主人从阳台扔下，所幸被楼下住户接住。', '希望领养人封窗。', '广东省', '深圳市',
 '龙岗区', 'available', 821, '2026-08-07 10:00:00'),
(16, 2, '将军', 'https://placehold.co/600x450?text=将军', 'male', 'dog', '中华田园犬', 4, NULL, 18.50, '黑黄', 1, 1, 1,
 '健康', '稳重忠诚，护主。', '在工厂门口守了半年，工人们轮流喂它。', '希望领养人有独立院落。', '广东省', '深圳市', '龙岗区',
 'available', 367, '2026-08-08 13:00:00'),
(17, 2, '糖糖', 'https://placehold.co/600x450?text=糖糖', 'female', 'cat', '玳瑁猫', 5, NULL, 4.50, '玳瑁', 1, 1, 1,
 '健康', '安静独立，不粘人。', '在停车场生活多年，被保安驱赶后救助。', '希望领养人接受它的独立性格。', '广东省', '深圳市',
 '龙岗区', 'available', 198, '2026-08-09 09:30:00'),
(18, 2, '小七', 'https://placehold.co/600x450?text=小七', 'male', 'dog', '比熊串', 1, NULL, 5.60, '白色', 0, 1, 1,
 '健康', '粘人爱撒娇。', '在商场门口被遗弃，一直跟着路人走。', '希望领养人接受绝育要求。', '广东省', '深圳市', '龙岗区',
 'available', 445, '2026-08-10 15:30:00'),
(19, 2, '毛毛', 'https://placehold.co/600x450?text=毛毛', 'female', 'cat', '长毛田园猫', 2, NULL, 3.90, '灰白', 1, 1, 1,
 '健康', '怕生，需要时间适应。', '在小区地下室被发现，救助时全身打结。', '希望领养人有耐心。', '广东省', '深圳市', '龙岗区',
 'available', 276, '2026-08-11 11:00:00'),
(20, 2, '阿宝', 'https://placehold.co/600x450?text=阿宝', 'male', 'dog', '哈士奇串', 3, NULL, 20.00, '灰白', 1, 1, 1,
 '健康', '精力旺盛，需要大运动量。', '原主人嫌拆家把它遗弃在郊外。', '希望领养人有养哈士奇经验。', '广东省', '深圳市',
 '龙岗区', 'available', 689, '2026-08-12 14:00:00'),

-- ========== 佛山小脚印救助站（station_id = 3）==========
(21, 3, '阿福', 'https://placehold.co/600x450?text=阿福', 'male', 'dog', '中华田园犬', 6, NULL, 16.80, '黄色', 1, 1, 1,
 '健康', '温顺听话，适合陪伴老人。', '原主人搬去养老院，无法继续饲养。', '希望领养人有耐心陪伴。', '广东省', '佛山市',
 '南海区', 'available', 312, '2026-08-01 09:00:00'),
(22, 3, '点点', 'https://placehold.co/600x450?text=点点', 'female', 'cat', '白猫带黑点', 1, NULL, 3.10, '白底黑点', 1,
 1, 1, '健康', '活泼好动，喜欢玩逗猫棒。', '在小区花园被发现，当时只有巴掌大。', '希望领养人封窗。', '广东省', '佛山市',
 '南海区', 'available', 289, '2026-08-02 10:30:00'),
(23, 3, '大黄', 'https://placehold.co/600x450?text=大黄', 'male', 'dog', '中华田园犬', 2, NULL, 13.60, '黄色', 1, 1, 1,
 '健康', '亲人热情，喜欢跟人走。', '在菜市场流浪，被摊主们轮流喂大。', '希望领养人出门牵绳。', '广东省', '佛山市', '南海区',
 'available', 356, '2026-08-03 14:20:00'),
(24, 3, '糯米', 'https://placehold.co/600x450?text=糯米', 'female', 'cat', '橘白猫', 2, NULL, 4.30, '橘白', 1, 1, 1,
 '健康', '粘人，喜欢被抱。', '被原主人遗弃在宠物医院，医院联系救助站。', '接受定期回访即可。', '广东省', '佛山市', '南海区',
 'reviewing', 234, '2026-08-04 11:00:00'),
(25, 3, '虎子', 'https://placehold.co/600x450?text=虎子', 'male', 'dog', '中华田园犬', 3, NULL, 15.20, '虎斑', 1, 1, 1,
 '健康', '稳重，看家护院。', '在工厂门口被遗弃，一直守在那里。', '希望领养人有独立空间。', '广东省', '佛山市', '南海区',
 'available', 278, '2026-08-05 09:40:00'),
(26, 3, '圆圆', 'https://placehold.co/600x450?text=圆圆', 'female', 'cat', '英短蓝猫', 3, NULL, 4.80, '蓝色', 1, 1, 1,
 '健康', '安静，喜欢晒太阳。', '原主人出国无法带走，托付给救助站。', '希望领养人室内喂养。', '广东省', '佛山市', '南海区',
 'available', 512, '2026-08-06 13:10:00'),
(27, 3, '来福', 'https://placehold.co/600x450?text=来福', 'male', 'dog', '金毛串', 4, NULL, 19.50, '金色', 1, 1, 1,
 '健康', '温顺，喜欢小孩。', '被原主人遗弃在公园，救助时瘦了 5 斤。', '希望领养人有足够陪伴时间。', '广东省', '佛山市',
 '南海区', 'available', 423, '2026-08-07 15:50:00'),
(28, 3, '咪酱', 'https://placehold.co/600x450?text=咪酱', 'female', 'cat', '三花猫', 4, NULL, 4.00, '三花', 1, 1, 1,
 '健康', '独立，不粘人但也不怕人。', '在社区流浪多年，被居民举报后救助。', '希望领养人接受它的性格。', '广东省', '佛山市',
 '南海区', 'available', 189, '2026-08-08 10:20:00'),
(29, 3, '黑豆', 'https://placehold.co/600x450?text=黑豆', 'male', 'dog', '中华田园犬', 1, NULL, 11.00, '黑色', 0, 1, 1,
 '健康', '活泼好动，喜欢玩。', '在工地被发现，当时还是幼犬。', '希望领养人接受绝育要求。', '广东省', '佛山市', '南海区',
 'available', 301, '2026-08-09 14:40:00'),
(30, 3, '奶黄', 'https://placehold.co/600x450?text=奶黄', 'female', 'cat', '奶黄猫', 1, NULL, 2.90, '奶黄', 1, 1, 1,
 '健康', '粘人，喜欢被摸。', '在小区楼道被发现，救助时还带着奶味。', '希望领养人封窗。', '广东省', '佛山市', '南海区',
 'available', 267, '2026-08-10 11:30:00'),

-- ========== 补充 20 条，分布到三个站 ==========
(31, 1, '小满', 'https://placehold.co/600x450?text=小满', 'female', 'cat', '狸花猫', 2, NULL, 3.60, '狸花', 1, 1, 1,
 '健康', '活泼，喜欢追光点。', '在小区车库被发现，救助时还带着项圈。', '希望领养人室内喂养。', '广东省', '广州市', '白云区',
 'available', 215, '2026-08-13 10:00:00'),
(32, 1, '阿力', 'https://placehold.co/600x450?text=阿力', 'male', 'dog', '中华田园犬', 2, NULL, 13.80, '黄色', 1, 1, 1,
 '健康', '听话，会坐下握手。', '在路边被车撞伤，救助后康复。', '希望领养人出门牵绳。', '广东省', '广州市', '白云区',
 'available', 334, '2026-08-14 09:20:00'),
(33, 1, '糖豆', 'https://placehold.co/600x450?text=糖豆', 'female', 'cat', '白猫', 3, NULL, 3.40, '白色', 1, 1, 1,
 '健康', '安静，喜欢高处。', '在阳台被遗弃，救助时已经饿了两天。', '希望领养人封窗。', '广东省', '广州市', '白云区',
 'available', 178, '2026-08-15 14:10:00'),
(34, 1, '老黄', 'https://placehold.co/600x450?text=老黄', 'male', 'dog', '中华田园犬', 8, NULL, 17.20, '黄色', 1, 1, 1,
 '亚健康', '温顺，适合安静家庭。', '原主人去世，被邻居送到救助站。', '希望领养人接受老年犬。', '广东省', '广州市', '白云区',
 'available', 245, '2026-08-16 11:00:00'),
(35, 1, '小鹿', 'https://placehold.co/600x450?text=小鹿', 'female', 'cat', '鹿纹猫', 1, NULL, 3.00, '鹿纹', 1, 1, 1,
 '健康', '胆小，需要时间。', '在公园灌木丛被发现，救助时一直发抖。', '希望领养人有耐心。', '广东省', '广州市', '白云区',
 'available', 156, '2026-08-17 09:30:00'),
(36, 2, '小北', 'https://placehold.co/600x450?text=小北', 'male', 'cat', '黑白猫', 2, NULL, 4.20, '黑白', 1, 1, 1,
 '健康', '活泼，喜欢玩。', '在北方来的货车底下被发现，因此得名。', '希望领养人封窗。', '广东省', '深圳市', '龙岗区',
 'available', 289, '2026-08-13 13:00:00'),
(37, 2, '阿花', 'https://placehold.co/600x450?text=阿花', 'female', 'dog', '中华田园犬', 3, NULL, 14.60, '花色', 1, 1,
 1, '健康', '亲人，喜欢被摸头。', '在小区流浪，被居民轮流投喂。', '希望领养人出门牵绳。', '广东省', '深圳市', '龙岗区',
 'available', 312, '2026-08-14 10:40:00'),
(38, 2, '小灰', 'https://placehold.co/600x450?text=小灰', 'male', 'cat', '灰猫', 4, NULL, 4.50, '灰色', 1, 1, 1, '健康',
 '安静，喜欢独处。', '在停车场被发现，救助时很瘦。', '希望领养人接受它的独立。', '广东省', '深圳市', '龙岗区', 'available',
 198, '2026-08-15 15:20:00'),
(39, 2, '多多', 'https://placehold.co/600x450?text=多多', 'female', 'dog', '泰迪', 2, NULL, 5.80, '棕色', 1, 1, 1,
 '健康', '粘人，喜欢撒娇。', '原主人出国，托付给救助站。', '希望领养人长期陪伴。', '广东省', '深圳市', '龙岗区', 'adopted',
 567, '2026-07-25 09:00:00'),
(40, 2, '小虎', 'https://placehold.co/600x450?text=小虎', 'male', 'cat', '虎斑猫', 1, NULL, 3.30, '虎斑', 0, 1, 1,
 '健康', '活泼好动，喜欢爬高。', '在小区花园被发现，救助时还很小。', '希望领养人接受绝育要求。', '广东省', '深圳市',
 '龙岗区', 'available', 234, '2026-08-16 11:50:00'),
(41, 3, '小南', 'https://placehold.co/600x450?text=小南', 'female', 'cat', '橘猫', 2, NULL, 4.10, '橘色', 1, 1, 1,
 '健康', '贪吃，性格好。', '在食堂后门流浪，被厨师送到救助站。', '希望领养人控制饮食。', '广东省', '佛山市', '南海区',
 'available', 278, '2026-08-13 10:10:00'),
(42, 3, '阿强', 'https://placehold.co/600x450?text=阿强', 'male', 'dog', '中华田园犬', 5, NULL, 18.00, '黑黄', 1, 1, 1,
 '健康', '稳重，护主。', '在工厂门口守了半年，被工人送到救助站。', '希望领养人有独立空间。', '广东省', '佛山市', '南海区',
 'available', 245, '2026-08-14 14:30:00'),
(43, 3, '小月', 'https://placehold.co/600x450?text=小月', 'female', 'cat', '白猫', 1, NULL, 2.80, '白色', 1, 1, 1,
 '健康', '粘人，喜欢被抱。', '在中秋夜被发现，因此得名。', '希望领养人封窗。', '广东省', '佛山市', '南海区', 'available',
 189, '2026-08-15 09:50:00'),
(44, 3, '阿旺', 'https://placehold.co/600x450?text=阿旺', 'male', 'dog', '中华田园犬', 3, NULL, 14.80, '黄色', 1, 1, 1,
 '健康', '亲人，喜欢跟人走。', '在菜市场流浪，被摊主们轮流喂大。', '希望领养人出门牵绳。', '广东省', '佛山市', '南海区',
 'available', 267, '2026-08-16 13:20:00'),
(45, 3, '小星', 'https://placehold.co/600x450?text=小星', 'female', 'cat', '狸花猫', 2, NULL, 3.70, '狸花', 1, 1, 1,
 '健康', '活泼，喜欢玩逗猫棒。', '在小区车库被发现，救助时还带着奶味。', '希望领养人封窗。', '广东省', '佛山市', '南海区',
 'available', 156, '2026-08-17 10:30:00'),
(46, 1, '小云', 'https://placehold.co/600x450?text=小云', 'male', 'cat', '白猫', 3, NULL, 3.90, '白色', 1, 1, 1, '健康',
 '安静，喜欢晒太阳。', '在小区阳台被遗弃，救助时已经饿了两天。', '希望领养人封窗。', '广东省', '广州市', '白云区',
 'available', 201, '2026-08-18 09:00:00'),
(47, 1, '阿福', 'https://placehold.co/600x450?text=阿福', 'female', 'dog', '中华田园犬', 4, NULL, 15.60, '黄色', 1, 1,
 1, '健康', '温顺，喜欢小孩。', '在公园被遗弃，救助时瘦了 4 斤。', '希望领养人有陪伴时间。', '广东省', '广州市', '白云区',
 'available', 234, '2026-08-18 14:00:00'),
(48, 2, '小乐', 'https://placehold.co/600x450?text=小乐', 'male', 'cat', '橘白猫', 1, NULL, 3.20, '橘白', 0, 1, 1,
 '健康', '活泼，喜欢玩。', '在小区花园被发现，救助时还很小。', '希望领养人接受绝育要求。', '广东省', '深圳市', '龙岗区',
 'available', 178, '2026-08-18 11:20:00'),
(49, 2, '阿贵', 'https://placehold.co/600x450?text=阿贵', 'female', 'dog', '中华田园犬', 6, NULL, 16.40, '黑色', 1, 1,
 1, '亚健康', '温顺，适合安静家庭。', '原主人搬去养老院，无法继续饲养。', '希望领养人接受老年犬。', '广东省', '深圳市',
 '龙岗区', 'available', 212, '2026-08-19 09:40:00'),
(50, 3, '小福', 'https://placehold.co/600x450?text=小福', 'male', 'cat', '狸花猫', 2, NULL, 3.80, '狸花', 1, 1, 1,
 '健康', '亲人，喜欢被摸头。', '在小区楼道被发现，救助时还带着项圈。', '希望领养人封窗。', '广东省', '佛山市', '南海区',
 'available', 195, '2026-08-19 15:10:00');


-- 第一张：封面图
INSERT INTO `adopt_animal_photo` (`animal_id`, `url`, `file_name`, `file_size`, `mime_type`, `sort`, `is_cover`)
SELECT id, cover, CONCAT(name, '_cover.jpg'), 102400, 'image/jpeg', 0, 1
FROM `adopt_animal`;

-- 第二张：补充图
INSERT INTO `adopt_animal_photo` (`animal_id`, `url`, `file_name`, `file_size`, `mime_type`, `sort`, `is_cover`)
SELECT id,
       CONCAT('https://placehold.co/600x450?text=', name, '_2'),
       CONCAT(name, '_2.jpg'),
       102400,
       'image/jpeg',
       1,
       0
FROM `adopt_animal`;

INSERT INTO `adopt_animal_tag_rel` (`animal_id`, `tag_id`)
VALUES
-- 1 小白：亲人、粘人、已绝育、已疫苗
(1, 1),
(1, 5),
(1, 9),
(1, 10),
-- 2 豆豆：活泼、适合新手、已绝育、已疫苗
(2, 3),
(2, 7),
(2, 9),
(2, 10),
-- 3 花卷：安静、独立、已绝育、已疫苗
(3, 4),
(3, 6),
(3, 9),
(3, 10),
-- 4 阿黄：亲人、活泼、已疫苗
(4, 1),
(4, 3),
(4, 10),
-- 5 小黑：怕生、需要耐心、已疫苗
(5, 2),
(5, 8),
(5, 10),
-- 6 球球：粘人、亲人、已绝育、已疫苗
(6, 5),
(6, 1),
(6, 9),
(6, 10),
-- 7 雪球：安静、独立、已绝育、已疫苗
(7, 4),
(7, 6),
(7, 9),
(7, 10),
-- 8 旺财：亲人、适合新手、已绝育、已疫苗
(8, 1),
(8, 7),
(8, 9),
(8, 10),
-- 9 咪咪：活泼、粘人、已绝育、已疫苗
(9, 3),
(9, 5),
(9, 9),
(9, 10),
-- 10 大壮：亲人、安静、已绝育、已疫苗
(10, 1),
(10, 4),
(10, 9),
(10, 10),

-- 11 汤圆：粘人、亲人、已绝育、已疫苗
(11, 5),
(11, 1),
(11, 9),
(11, 10),
-- 12 可乐：活泼、需要耐心、已疫苗
(12, 3),
(12, 8),
(12, 10),
-- 13 布丁：亲人、安静、已绝育、已疫苗
(13, 1),
(13, 4),
(13, 9),
(13, 10),
-- 14 闪电：活泼、需要耐心、已绝育、已疫苗
(14, 3),
(14, 8),
(14, 9),
(14, 10),
-- 15 奶茶：粘人、安静、已绝育、已疫苗
(15, 5),
(15, 4),
(15, 9),
(15, 10),
-- 16 将军：独立、安静、已绝育、已疫苗
(16, 6),
(16, 4),
(16, 9),
(16, 10),
-- 17 糖糖：独立、安静、已绝育、已疫苗
(17, 6),
(17, 4),
(17, 9),
(17, 10),
-- 18 小七：粘人、亲人、已疫苗
(18, 5),
(18, 1),
(18, 10),
-- 19 毛毛：怕生、需要耐心、已绝育、已疫苗
(19, 2),
(19, 8),
(19, 9),
(19, 10),
-- 20 阿宝：活泼、需要耐心、已绝育、已疫苗
(20, 3),
(20, 8),
(20, 9),
(20, 10),

-- 21 阿福：亲人、安静、已绝育、已疫苗
(21, 1),
(21, 4),
(21, 9),
(21, 10),
-- 22 点点：活泼、适合新手、已绝育、已疫苗
(22, 3),
(22, 7),
(22, 9),
(22, 10),
-- 23 大黄：亲人、活泼、已绝育、已疫苗
(23, 1),
(23, 3),
(23, 9),
(23, 10),
-- 24 糯米：粘人、亲人、已绝育、已疫苗
(24, 5),
(24, 1),
(24, 9),
(24, 10),
-- 25 虎子：独立、安静、已绝育、已疫苗
(25, 6),
(25, 4),
(25, 9),
(25, 10),
-- 26 圆圆：安静、独立、已绝育、已疫苗
(26, 4),
(26, 6),
(26, 9),
(26, 10),
-- 27 来福：亲人、适合新手、已绝育、已疫苗
(27, 1),
(27, 7),
(27, 9),
(27, 10),
-- 28 咪酱：独立、安静、已绝育、已疫苗
(28, 6),
(28, 4),
(28, 9),
(28, 10),
-- 29 黑豆：活泼、适合新手、已疫苗
(29, 3),
(29, 7),
(29, 10),
-- 30 奶黄：粘人、亲人、已绝育、已疫苗
(30, 5),
(30, 1),
(30, 9),
(30, 10),

-- 31 小满：活泼、已绝育、已疫苗
(31, 3),
(31, 9),
(31, 10),
-- 32 阿力：亲人、适合新手、已绝育、已疫苗
(32, 1),
(32, 7),
(32, 9),
(32, 10),
-- 33 糖豆：安静、独立、已绝育、已疫苗
(33, 4),
(33, 6),
(33, 9),
(33, 10),
-- 34 老黄：安静、需要耐心、已绝育、已疫苗
(34, 4),
(34, 8),
(34, 9),
(34, 10),
-- 35 小鹿：怕生、需要耐心、已绝育、已疫苗
(35, 2),
(35, 8),
(35, 9),
(35, 10),
-- 36 小北：活泼、粘人、已绝育、已疫苗
(36, 3),
(36, 5),
(36, 9),
(36, 10),
-- 37 阿花：亲人、活泼、已绝育、已疫苗
(37, 1),
(37, 3),
(37, 9),
(37, 10),
-- 38 小灰：安静、独立、已绝育、已疫苗
(38, 4),
(38, 6),
(38, 9),
(38, 10),
-- 39 多多：粘人、亲人、已绝育、已疫苗
(39, 5),
(39, 1),
(39, 9),
(39, 10),
-- 40 小虎：活泼、需要耐心、已疫苗
(40, 3),
(40, 8),
(40, 10),

-- 41 小南：亲人、安静、已绝育、已疫苗
(41, 1),
(41, 4),
(41, 9),
(41, 10),
-- 42 阿强：独立、安静、已绝育、已疫苗
(42, 6),
(42, 4),
(42, 9),
(42, 10),
-- 43 小月：粘人、亲人、已绝育、已疫苗
(43, 5),
(43, 1),
(43, 9),
(43, 10),
-- 44 阿旺：亲人、适合新手、已绝育、已疫苗
(44, 1),
(44, 7),
(44, 9),
(44, 10),
-- 45 小星：活泼、粘人、已绝育、已疫苗
(45, 3),
(45, 5),
(45, 9),
(45, 10),
-- 46 小云：安静、独立、已绝育、已疫苗
(46, 4),
(46, 6),
(46, 9),
(46, 10),
-- 47 阿福：亲人、适合新手、已绝育、已疫苗
(47, 1),
(47, 7),
(47, 9),
(47, 10),
-- 48 小乐：活泼、需要耐心、已疫苗
(48, 3),
(48, 8),
(48, 10),
-- 49 阿贵：安静、需要耐心、已绝育、已疫苗
(49, 4),
(49, 8),
(49, 9),
(49, 10),
-- 50 小福：亲人、粘人、已绝育、已疫苗
(50, 1),
(50, 5),
(50, 9),
(50, 10);

-- ----------------------------
-- 1. 用户表
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`
(
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username`    VARCHAR(50)  NOT NULL COMMENT '用户名',
    `password`    VARCHAR(100) NOT NULL COMMENT '密码',
    `nickname`    VARCHAR(50)           DEFAULT NULL COMMENT '昵称',
    `email`       VARCHAR(100)          DEFAULT NULL COMMENT '邮箱',
    `phone`       VARCHAR(20)           DEFAULT NULL COMMENT '手机号',
    `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 1启用 0禁用',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='用户表';

ALTER TABLE `sys_user`
    ADD UNIQUE KEY `uk_phone` (`phone`);

-- ----------------------------
-- 领养申请-用户关联表
-- ----------------------------
CREATE TABLE `adoption_application_user`
(
    `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `application_id` BIGINT UNSIGNED NOT NULL COMMENT '领养申请 ID',
    `user_id`        BIGINT          NOT NULL COMMENT '用户 ID',
    `created_at`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '关联时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_app_user` (`application_id`, `user_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_application_id` (`application_id`),
    CONSTRAINT `fk_au_application` FOREIGN KEY (`application_id`) REFERENCES `adoption_application` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_au_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT ='领养申请用户关联表';

CREATE TABLE `animal_report_user`
(
    `id`         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `report_id`  BIGINT UNSIGNED NOT NULL COMMENT '援助请求 ID',
    `user_id`    BIGINT          NOT NULL COMMENT '用户 ID',
    `created_at` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '关联时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_app_user` (`report_id`, `user_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_application_id` (`report_id`),
    CONSTRAINT `fk_ar_report` FOREIGN KEY (`report_id`) REFERENCES `animal_report` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_ar_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT ='援助请求用户关联表';

-- ----------------------------
-- 2. 角色表
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role`
(
    `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    `role_name`   VARCHAR(50) NOT NULL COMMENT '角色名称',
    `role_code`   VARCHAR(50) NOT NULL COMMENT '角色编码',
    `description` VARCHAR(200)         DEFAULT NULL COMMENT '角色描述',
    `status`      TINYINT     NOT NULL DEFAULT 1 COMMENT '状态: 1启用 0禁用',
    `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='角色表';

-- ----------------------------
-- 3. 权限表
-- ----------------------------
DROP TABLE IF EXISTS `sys_permission`;
CREATE TABLE `sys_permission`
(
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '权限ID',
    `parent_id`   BIGINT       NOT NULL DEFAULT 0 COMMENT '父权限ID, 0为顶级',
    `perm_name`   VARCHAR(50)  NOT NULL COMMENT '权限名称',
    `perm_code`   VARCHAR(100) NOT NULL COMMENT '权限编码, 如 user:add',
    `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 1启用 0禁用',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_perm_code` (`perm_code`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='权限表';

-- ----------------------------
-- 4. 用户-角色关联表
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role`
(
    `id`      BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
    KEY `idx_role_id` (`role_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='用户角色关联表';

-- ----------------------------
-- 5. 角色-权限关联表
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_permission`;
CREATE TABLE `sys_role_permission`
(
    `id`            BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `role_id`       BIGINT NOT NULL COMMENT '角色ID',
    `permission_id` BIGINT NOT NULL COMMENT '权限ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_perm` (`role_id`, `permission_id`),
    KEY `idx_perm_id` (`permission_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='角色权限关联表';

INSERT INTO `sys_user` (`id`, `username`, `password`, `nickname`, `email`, `phone`, `status`)
VALUES (1, 'admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '超级管理员', 'admin@example.com',
        '13800000001', 1);

INSERT INTO `sys_role` (`id`, `role_name`, `role_code`, `description`, `status`)
VALUES (1, '平台管理员', 'ROLE_ADMIN', '拥有系统全部权限', 1),
       (2, '救助站管理员', 'ROLE_MANAGER', '拥有救助站相关全权限', 1),
       (3, '普通用户', 'ROLE_USER', '仅拥有基础查询权限', 1),
       (5, '志愿者', 'VOLUNTEER', '处理志愿委托', 1);

INSERT INTO `sys_permission` (`id`, `parent_id`, `perm_name`, `perm_code`, `status`)
VALUES (1, 0, '系统管理', 'system', 1),
       (2, 0, '动物管理', 'animal', 1),
       (3, 0, '领养管理', 'adoption', 1),
       (4, 0, '救助站管理', 'station', 1),
       (5, 0, '用户管理', 'user', 1);

INSERT INTO `sys_permission` (`id`, `parent_id`, `perm_name`, `perm_code`, `status`)
VALUES (100, 2, '动物查询', 'animal:query', 1),
       (101, 2, '动物新增', 'animal:add', 1),
       (102, 2, '动物修改', 'animal:update', 1),
       (103, 2, '动物删除', 'animal:delete', 1),
       (104, 2, '动物上架', 'animal:on', 1),
       (105, 2, '动物下架', 'animal:off', 1);

INSERT INTO `sys_permission` (`id`, `parent_id`, `perm_name`, `perm_code`, `status`)
VALUES (110, 3, '领养申请查询', 'adoption:query', 1),
       (111, 3, '提交领养申请', 'adoption:apply', 1),
       (112, 3, '领养申请审核', 'adoption:audit', 1),
       (113, 3, '领养申请撤销', 'adoption:cancel', 1),
       (114, 3, '领养记录查询', 'adoption:record', 1);

INSERT INTO `sys_permission` (`id`, `parent_id`, `perm_name`, `perm_code`, `status`)
VALUES (120, 4, '救助站查询', 'station:query', 1),
       (121, 4, '救助站新增', 'station:add', 1),
       (122, 4, '救助站修改', 'station:update', 1),
       (123, 4, '救助站删除', 'station:delete', 1),
       (124, 4, '救助站审核', 'station:audit', 1);

INSERT INTO `sys_permission` (`id`, `parent_id`, `perm_name`, `perm_code`, `status`)
VALUES (130, 5, '用户查询', 'user:query', 1),
       (131, 5, '用户新增', 'user:add', 1),
       (132, 5, '用户修改', 'user:update', 1),
       (133, 5, '用户删除', 'user:delete', 1),
       (134, 5, '用户禁用', 'user:disable', 1);

INSERT INTO `sys_permission` (`id`, `parent_id`, `perm_name`, `perm_code`, `status`)
VALUES (150, 1, '角色查询', 'role:query', 1),
       (151, 1, '角色新增', 'role:add', 1),
       (152, 1, '角色修改', 'role:update', 1),
       (153, 1, '角色删除', 'role:delete', 1),
       (154, 1, '权限查询', 'permission:query', 1),
       (155, 1, '权限新增', 'permission:add', 1),
       (156, 1, '权限修改', 'permission:update', 1),
       (157, 1, '权限删除', 'permission:delete', 1);

INSERT INTO `sys_user_role` (`user_id`, `role_id`)
VALUES (1, 1), -- admin     -> 平台管理员
       (2, 2), -- station01 -> 救助站管理员
       (3, 2), -- station02 -> 救助站管理员
       (4, 3), -- zhangsan  -> 普通用户
       (5, 3), -- lisi      -> 普通用户
       (6, 3); -- wangwu    -> 普通用户（已禁用）

INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
VALUES
-- 顶级菜单
(1, 1),
(1, 2),
(1, 3),
(1, 4),
(1, 5),
(1, 6),
-- 动物管理
(1, 100),
(1, 101),
(1, 102),
(1, 103),
(1, 104),
(1, 105),
-- 领养管理
(1, 110),
(1, 111),
(1, 112),
(1, 113),
(1, 114),
-- 救助站管理
(1, 120),
(1, 121),
(1, 122),
(1, 123),
(1, 124),
-- 用户管理
(1, 130),
(1, 131),
(1, 132),
(1, 133),
(1, 134),
-- 公告管理
(1, 140),
(1, 141),
(1, 142),
(1, 143),
-- 角色/权限管理
(1, 150),
(1, 151),
(1, 152),
(1, 153),
(1, 154),
(1, 155),
(1, 156),
(1, 157);

INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
VALUES
-- 顶级菜单（动物、领养、救助站、用户）
(2, 2),
(2, 3),
(2, 4),
(2, 5),
-- 动物管理：查询/新增/修改/上架/下架（不含删除）
(2, 100),
(2, 101),
(2, 102),
(2, 104),
(2, 105),
-- 领养管理：查询/审核/记录（不含提交、撤销）
(2, 110),
(2, 112),
(2, 114),
-- 救助站：仅查询和修改（本站信息）
(2, 120),
(2, 122),
-- 用户：仅查询（查看申请人信息）
(2, 130);

INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
VALUES
-- 顶级菜单（动物、领养）
(3, 2),
(3, 3),
-- 动物：仅查询
(3, 100),
-- 领养：查询/提交/撤销（查看和管理自己的申请）
(3, 110),
(3, 111),
(3, 113);

CREATE TABLE `volunteer_application`
(
    `id`             BIGINT UNSIGNED  NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`        BIGINT UNSIGNED COMMENT '关联用户 ID',
    `name`           VARCHAR(50)      NOT NULL COMMENT '称呼',
    `phone`          VARCHAR(20)      NOT NULL COMMENT '手机号',
    `wechat`         VARCHAR(50)      NOT NULL COMMENT '微信号',
    `age`            TINYINT UNSIGNED NOT NULL COMMENT '年龄',
    `city`           VARCHAR(50)      NOT NULL COMMENT '所在城市',
    `occupation`     VARCHAR(50)      NOT NULL COMMENT '职业',
    `roles`          VARCHAR(255)     NOT NULL COMMENT '服务方向，逗号分隔',
    `available_time` VARCHAR(255)     NOT NULL COMMENT '可服务时间，逗号分隔',
    `intro`          VARCHAR(500)              DEFAULT NULL COMMENT '个人介绍',
    `status`         VARCHAR(20)      NOT NULL DEFAULT 'pending' COMMENT '状态：pending待审核/passed通过/rejected拒绝/canceled取消',
    `review_remark`  VARCHAR(500)              DEFAULT NULL COMMENT '审核备注',
    `created_at`     DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
    `updated_at`     DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_phone` (`phone`),
    KEY `idx_status` (`status`),
    KEY `idx_created_at` (`created_at`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT ='志愿者申请表';

CREATE TABLE `volunteer_user_rel`
(
    `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`       BIGINT          NOT NULL COMMENT '平台用户 ID',
    `volunteer_id`  BIGINT UNSIGNED NOT NULL COMMENT '志愿者 ID（volunteer_application.id）',
    `status`        VARCHAR(20)     NOT NULL DEFAULT 'active' COMMENT '状态：active正常/disabled停用',
    `service_hours` INT UNSIGNED    NOT NULL DEFAULT 0 COMMENT '累计服务时长（小时）',
    `joined_at`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
    `updated_at`    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`),
    KEY `idx_volunteer_id` (`volunteer_id`),
    KEY `idx_status` (`status`),
    CONSTRAINT `fk_rel_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_rel_volunteer` FOREIGN KEY (`volunteer_id`) REFERENCES `volunteer_application` (`id`) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT ='志愿者与用户关联表';

CREATE TABLE `rescue_application`
(
    `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`       BIGINT                   DEFAULT NULL COMMENT '申请人用户 ID',
    `mode`          VARCHAR(20)     NOT NULL COMMENT '模式：create成立/join入驻',
    `name`          VARCHAR(100)    NOT NULL COMMENT '救助站名称',
    `contact_name`  VARCHAR(50)     NOT NULL COMMENT '联系人',
    `phone`         VARCHAR(20)     NOT NULL COMMENT '手机号',
    `wechat`        VARCHAR(50)     NOT NULL COMMENT '微信号',
    `city`          VARCHAR(50)     NOT NULL COMMENT '所在城市',
    `address`       VARCHAR(255)    NOT NULL COMMENT '详细地址',
    `found_year`    SMALLINT                 DEFAULT NULL COMMENT '成立年份',
    `animal_count`  INT UNSIGNED             DEFAULT NULL COMMENT '现有动物数',
    `venue_type`    VARCHAR(20)              DEFAULT NULL COMMENT '收容场所：自有场所/租赁场所/合作寄养点',
    `intro`         VARCHAR(500)    NOT NULL COMMENT '救助站简介',
    `status`        VARCHAR(20)     NOT NULL DEFAULT 'pending' COMMENT '状态：pending待审核/passed通过/rejected拒绝/canceled取消',
    `review_remark` VARCHAR(500)             DEFAULT NULL COMMENT '审核备注',
    `created_at`    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
    `updated_at`    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_phone` (`phone`),
    KEY `idx_status` (`status`),
    KEY `idx_city` (`city`),
    KEY `idx_created_at` (`created_at`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT ='救助站申请表';

CREATE TABLE `rescue_application_photo`
(
    `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `application_id` BIGINT UNSIGNED NOT NULL COMMENT '关联 rescue_application.id',
    `url`            VARCHAR(500)    NOT NULL COMMENT '图片地址',
    `file_name`      VARCHAR(255)             DEFAULT NULL COMMENT '原始文件名',
    `mime_type`      VARCHAR(50)              DEFAULT NULL COMMENT 'MIME 类型',
    `sort`           TINYINT         NOT NULL DEFAULT 0 COMMENT '排序',
    `created_at`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
    PRIMARY KEY (`id`),
    KEY `idx_application_id` (`application_id`),
    CONSTRAINT `fk_photo_application`
        FOREIGN KEY (`application_id`) REFERENCES `rescue_application` (`id`)
            ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT ='救助站申请资质图片表';

CREATE TABLE `rescue_station`
(
    `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`        BIGINT                   DEFAULT NULL COMMENT '负责人用户 ID',
    `application_id` BIGINT UNSIGNED          DEFAULT NULL COMMENT '来源申请 ID',
    `name`           VARCHAR(100)    NOT NULL COMMENT '救助站名称',
    `contact_name`   VARCHAR(50)              DEFAULT NULL COMMENT '联系人',
    `phone`          VARCHAR(20)              DEFAULT NULL COMMENT '联系电话',
    `wechat`         VARCHAR(50)              DEFAULT NULL COMMENT '微信号',
    `city`           VARCHAR(50)              DEFAULT NULL COMMENT '所在城市',
    `address`        VARCHAR(255)             DEFAULT NULL COMMENT '详细地址',
    `found_year`     SMALLINT                 DEFAULT NULL COMMENT '成立年份',
    `animal_count`   INT UNSIGNED    NOT NULL DEFAULT 0 COMMENT '现有动物数',
    `venue_type`     VARCHAR(20)              DEFAULT NULL COMMENT '收容场所',
    `intro`          VARCHAR(500)             DEFAULT NULL COMMENT '救助站简介',
    `logo`           VARCHAR(500)             DEFAULT NULL COMMENT 'Logo 图片地址',
    `status`         VARCHAR(20)     NOT NULL DEFAULT 'active' COMMENT '状态：active正常/disabled停用',
    `joined_at`      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '入驻时间',
    `created_at`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_application_id` (`application_id`),
    KEY `idx_city` (`city`),
    KEY `idx_status` (`status`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT ='已合作救助站表';

alter table rescue_station
    add type varchar(10) null comment '入驻方式 （自建 create/入驻 join）';


INSERT INTO `rescue_station`
(`user_id`, `application_id`, `name`, `contact_name`, `phone`, `wechat`, `city`, `address`, `found_year`,
 `animal_count`, `venue_type`, `intro`, `logo`, `status`, `joined_at`)
VALUES (1, 1, '广州暖阳流浪动物救助站', '李姐', '13800000001', 'nuanyang2020', '广州市', '白云区太和镇某路 88 号', 2018,
        120, '自有场所', '成立于 2018 年，专注流浪猫狗救助与领养，目前收容 120 余只。',
        'https://placehold.co/200x200?text=暖阳', 'active', '2026-01-10 10:00:00'),
       (2, 2, '深圳伴它流浪动物之家', '陈先生', '13800000002', 'banta_sz', '深圳市', '龙岗区布吉街道某路 66 号', 2019,
        86, '租赁场所', '以“领养代替购买”为理念，提供绝育、疫苗、领养一站式服务。',
        'https://placehold.co/200x200?text=伴它', 'active', '2026-02-15 09:30:00'),
       (3, 3, '佛山小脚印救助站', '王阿姨', '13800000003', 'xiaojiaoyin_fs', '佛山市', '南海区桂城街道某路 12 号', 2020,
        45, '合作寄养点', '社区型救助站，主要救助被遗弃的猫狗，坚持科学喂养与回访。',
        'https://placehold.co/200x200?text=小脚印', 'active', '2026-03-08 14:20:00'),
       (4, 4, '东莞暖心流浪动物救助中心', '张先生', '13800000004', 'nuanxin_dg', '东莞市', '南城街道某路 28 号', 2020,
        63, '租赁场所', '成立于 2020 年，专注救助受伤流浪动物，与多家宠物医院合作。',
        'https://placehold.co/200x200?text=暖心', 'active', '2026-03-22 11:00:00'),
       (5, 5, '珠海海风动物救助站', '林女士', '13800000005', 'haifeng_zh', '珠海市', '香洲区某路 15 号', 2021, 38,
        '自有场所', '海边小站，主要救助流浪猫，提供绝育、疫苗、领养服务。', 'https://placehold.co/200x200?text=海风',
        'active', '2026-04-05 16:40:00'),
       (6, 6, '北京希望流浪动物救助站', '赵先生', '13800000006', 'xiwang_bj', '北京市', '朝阳区某路 100 号', 2015, 210,
        '自有场所', '成立于 2015 年，北京地区较早的民间救助组织之一。', 'https://placehold.co/200x200?text=希望',
        'active', '2026-04-18 10:15:00'),
       (7, 7, '上海领养之家', '周女士', '13800000007', 'lingyang_sh', '上海市', '浦东新区某路 66 号', 2017, 95,
        '租赁场所', '专注领养对接，坚持回访制度，帮助上千只流浪动物找到家。', 'https://placehold.co/200x200?text=领养之家',
        'active', '2026-05-02 13:30:00'),
       (8, 8, '杭州西湖流浪动物救助站', '吴先生', '13800000008', 'xihu_hz', '杭州市', '西湖区某路 8 号', 2022, 42,
        '合作寄养点', '依托社区志愿者，主要救助西湖周边流浪猫狗。', 'https://placehold.co/200x200?text=西湖', 'active',
        '2026-05-20 09:00:00'),
       (9, 9, '南京金陵动物救助中心', '孙女士', '13800000009', 'jinling_nj', '南京市', '玄武区某路 22 号', 2019, 78,
        '自有场所', '成立于 2019 年，与多家高校志愿者团队合作。', 'https://placehold.co/200x200?text=金陵', 'active',
        '2026-06-06 15:00:00'),
       (10, 10, '成都蓉城流浪动物之家', '刘先生', '13800000010', 'rongcheng_cd', '成都市', '武侯区某路 33 号', 2021, 56,
        '租赁场所', '西南地区民间救助组织，专注流浪猫狗救助与领养。', 'https://placehold.co/200x200?text=蓉城',
        'disabled', '2026-06-22 11:45:00');

CREATE TABLE `rescue_application_user_rel`
(
    `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`        BIGINT          NOT NULL COMMENT '用户 ID',
    `application_id` BIGINT UNSIGNED NOT NULL COMMENT '申请 ID',
    `relation`       VARCHAR(20)     NOT NULL DEFAULT 'applicant' COMMENT '关系：applicant申请人/reviewer审核人',
    `created_at`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_application` (`user_id`, `application_id`),
    KEY `idx_application_id` (`application_id`),
    CONSTRAINT `fk_rau_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_rau_application` FOREIGN KEY (`application_id`) REFERENCES `rescue_application` (`id`) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT ='救助站申请与用户关联表';

CREATE TABLE `rescue_station_user_rel`
(
    `id`         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`    BIGINT          NOT NULL COMMENT '用户 ID',
    `station_id` BIGINT UNSIGNED NOT NULL COMMENT '救助站 ID',
    `role`       VARCHAR(20)     NOT NULL DEFAULT 'owner' COMMENT '角色：owner负责人/admin管理员/staff员工',
    `status`     VARCHAR(20)     NOT NULL DEFAULT 'active' COMMENT '状态：active正常/disabled停用',
    `joined_at`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
    `updated_at` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_station` (`user_id`, `station_id`),
    KEY `idx_station_id` (`station_id`),
    KEY `idx_status` (`status`),
    CONSTRAINT `fk_rsu_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_rsu_station` FOREIGN KEY (`station_id`) REFERENCES `rescue_station` (`id`) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT ='救助站与用户关联表';

CREATE TABLE `sponsor_plan`
(
    `id`         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `value`      VARCHAR(20)     NOT NULL COMMENT '方案标识：basic/standard/premium',
    `icon`       VARCHAR(20)              DEFAULT NULL COMMENT '图标 emoji',
    `label`      VARCHAR(50)     NOT NULL COMMENT '方案名称',
    `amount`     DECIMAL(10, 2)  NOT NULL COMMENT '金额（元）',
    `unit`       VARCHAR(10)     NOT NULL DEFAULT '月' COMMENT '单位：月/季/年',
    `desc`       VARCHAR(255)             DEFAULT NULL COMMENT '方案简述',
    `items`      JSON                     DEFAULT NULL COMMENT '包含项目，JSON 数组',
    `sort`       TINYINT         NOT NULL DEFAULT 0 COMMENT '排序',
    `status`     TINYINT         NOT NULL DEFAULT 1 COMMENT '状态：0停用 1正常',
    `created_at` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_value` (`value`),
    KEY `idx_status` (`status`),
    KEY `idx_sort` (`sort`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT ='助养方案表';

INSERT INTO `sponsor_plan`
(`value`, `icon`, `label`, `amount`, `unit`, `desc`, `items`, `sort`, `status`)
VALUES ('basic', '🍚', '基础助养', 30.00, '月', '覆盖日常口粮与基础用品',
        JSON_ARRAY('每月口粮', '基础清洁用品'), 1, 1),

       ('standard', '🏠', '标准助养', 60.00, '月', '口粮 + 定期体检 + 驱虫',
        JSON_ARRAY('每月口粮', '定期驱虫', '基础体检'), 2, 1),

       ('premium', '❤️', '深度助养', 120.00, '月', '全面照顾，含医疗支持',
        JSON_ARRAY('每月口粮', '定期驱虫', '疫苗体检', '医疗支持'), 3, 1);

CREATE TABLE `sponsor_application`
(
    `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`        BIGINT                   DEFAULT NULL COMMENT '申请人用户 ID（未登录时为空）',
    `plan`           VARCHAR(20)     NOT NULL COMMENT '助养方案：basic/standard/premium',
    `animal_ids`     VARCHAR(500)    NOT NULL COMMENT '助养动物 ID 列表，逗号分隔',
    `applicant_name` VARCHAR(50)     NOT NULL COMMENT '申请人称呼',
    `phone`          VARCHAR(20)     NOT NULL COMMENT '手机号',
    `wechat`         VARCHAR(50)     NOT NULL COMMENT '微信号',
    `message`        VARCHAR(200)             DEFAULT NULL COMMENT '留言',
    `total_amount`   DECIMAL(10, 2)  NOT NULL COMMENT '合计金额（元）',
    `status`         VARCHAR(20)     NOT NULL DEFAULT 'pending' COMMENT '状态：pending待审核/passed通过/rejected拒绝/canceled取消',
    `review_remark`  VARCHAR(500)             DEFAULT NULL COMMENT '审核备注',
    `created_at`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
    `updated_at`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_phone` (`phone`),
    KEY `idx_status` (`status`),
    KEY `idx_plan` (`plan`),
    KEY `idx_created_at` (`created_at`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT ='助养申请表';

CREATE TABLE `sponsor_relation`
(
    `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`        BIGINT          NOT NULL COMMENT '助养人用户 ID',
    `animal_id`      BIGINT UNSIGNED NOT NULL COMMENT '被助养动物 ID',
    `station_id`     BIGINT UNSIGNED NOT NULL COMMENT '所属救助站 ID',
    `application_id` BIGINT UNSIGNED          DEFAULT NULL COMMENT '来源申请 ID',
    `plan`           VARCHAR(20)     NOT NULL COMMENT '助养方案：basic/standard/premium',
    `amount`         DECIMAL(10, 2)  NOT NULL COMMENT '每月助养金额（元）',
    `status`         VARCHAR(20)     NOT NULL DEFAULT 'active' COMMENT '状态：active助养中/paused暂停/ended已结束',
    `started_at`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '开始助养时间',
    `ended_at`       DATETIME                 DEFAULT NULL COMMENT '结束助养时间',
    `created_at`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_animal` (`user_id`, `animal_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_animal_id` (`animal_id`),
    KEY `idx_station_id` (`station_id`),
    KEY `idx_status` (`status`),
    CONSTRAINT `fk_sr_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_sr_animal` FOREIGN KEY (`animal_id`) REFERENCES `adopt_animal` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_sr_station` FOREIGN KEY (`station_id`) REFERENCES `rescue_station` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_sr_application` FOREIGN KEY (`application_id`) REFERENCES `sponsor_application` (`id`) ON DELETE SET NULL
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT ='助养关系表';

CREATE TABLE `pay_order`
(
    `id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `out_trade_no` VARCHAR(64)     NOT NULL COMMENT '商户订单号',
    `amount`       DECIMAL(10, 2)  NOT NULL COMMENT '金额（元）',
    `subject`      VARCHAR(255)    NOT NULL COMMENT '商品标题',
    `channel`      VARCHAR(20)     NOT NULL DEFAULT 'alipay' COMMENT '支付渠道：alipay/wechat',
    `trade_no`     VARCHAR(64)              DEFAULT NULL COMMENT '支付平台流水号',
    `status`       VARCHAR(20)     NOT NULL DEFAULT 'unpaid' COMMENT '状态：unpaid/paid/failed/refunded',
    `qr_code`      TEXT                     DEFAULT NULL COMMENT '二维码链接',
    `paid_at`      DATETIME                 DEFAULT NULL COMMENT '支付时间',
    `created_at`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_out_trade_no` (`out_trade_no`),
    KEY `idx_status` (`status`),
    KEY `idx_created_at` (`created_at`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT ='支付订单表';

CREATE TABLE `donation_order`
(
    `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `order_no`       VARCHAR(64)     NOT NULL COMMENT '订单号',
    `user_id`        BIGINT                   DEFAULT NULL COMMENT '用户 ID',
    `purpose`        VARCHAR(20)     NOT NULL COMMENT '捐赠用途',
    `amount`         DECIMAL(10, 2)  NOT NULL COMMENT '金额',
    `station_id`     BIGINT UNSIGNED          DEFAULT NULL COMMENT '指定救助站',
    `donor_name`     VARCHAR(50)              DEFAULT NULL COMMENT '捐赠人称呼',
    `phone`          VARCHAR(20)     NOT NULL COMMENT '手机号',
    `email`          VARCHAR(100)             DEFAULT NULL COMMENT '邮箱',
    `anonymous`      TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '是否匿名',
    `payment_status` VARCHAR(20)     NOT NULL DEFAULT 'unpaid' COMMENT '支付状态',
    `paid_at`        DATETIME                 DEFAULT NULL COMMENT '支付时间',
    `created_at`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_payment_status` (`payment_status`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT ='捐赠订单表';

CREATE TABLE `sponsor_order`
(
    `id`              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `order_no`        VARCHAR(64)     NOT NULL COMMENT '订单号',
    `user_id`         BIGINT          NOT NULL COMMENT '用户 ID',
    `application_id`  BIGINT UNSIGNED          DEFAULT NULL COMMENT '来源助养申请 ID',
    `plan`            VARCHAR(20)     NOT NULL COMMENT '助养方案：basic/standard/premium',
    `animal_ids`      VARCHAR(500)    NOT NULL COMMENT '助养动物 ID 列表，逗号分隔',
    `amount`          DECIMAL(10, 2)  NOT NULL COMMENT '金额（元）',
    `payment_channel` VARCHAR(20)              DEFAULT 'alipay' COMMENT '支付渠道',
    `payment_status`  VARCHAR(20)     NOT NULL DEFAULT 'unpaid' COMMENT '支付状态：unpaid/paid/failed/refunded',
    `paid_at`         DATETIME                 DEFAULT NULL COMMENT '支付时间',
    `created_at`      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_application_id` (`application_id`),
    KEY `idx_payment_status` (`payment_status`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT ='助养订单表';

alter table animal_report
    add station_id bigint unsigned null comment '受理救助站的id' after status;

alter table animal_report
    add constraint fk_station_id
        foreign key (station_id) references rescue_station (id)
            on update cascade on delete cascade;

alter table animal_report
    modify review_notes varchar(500) null comment '审核备注';

create table volunteer_task
(
    id              bigint unsigned auto_increment comment '主键'
        primary key,
    publisher_type  varchar(20)                            not null comment '发布方类型：platform平台 / station救助站',
    publisher_id    bigint unsigned                        null comment '发布方 ID（如果是救助站发布，存救助站 ID；平台发布可为空）',
    title           varchar(100)                           not null comment '委托标题',
    type            varchar(20)                            not null comment '任务类型：日常照料/宣传推广/拍摄记录/活动策划/运输接送/技术支持/领养回访/物资募集',
    description     text                                   not null comment '任务详细描述',
    reward          int unsigned default 0                 not null comment '奖励积分',
    need_count      int unsigned default 1                 not null comment '需求人数',
    applicant_count int unsigned default 0                 not null comment '当前已接单/报名人数',
    deadline        datetime                               not null comment '截止时间/任务执行时间',
    status          varchar(20)  default 'recruiting'      not null comment '状态：recruiting招募中/ongoing进行中/done已完成/canceled已取消',
    created_at      datetime     default CURRENT_TIMESTAMP not null comment '发布时间',
    updated_at      datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间'
)
    comment '志愿者委托任务表' collate = utf8mb4_general_ci;

alter table volunteer_task
    add location varchar(500) null comment '委托地点' after deadline;

create table volunteer_task_apply
(
    id           bigint unsigned auto_increment comment '主键'
        primary key,
    task_id      bigint unsigned                       not null comment '委托任务 ID',
    volunteer_id bigint unsigned                       not null comment '接单志愿者 ID',
    status       varchar(20) default 'waiting'         not null comment '状态：waiting等待开始/ongoing进行中/completed已完成/canceled已取消/penalized违规',
    apply_time   datetime    default CURRENT_TIMESTAMP not null comment '接单时间',
    finish_time  datetime                              null comment '完成时间',
    proof_images varchar(1000)                         null comment '完成凭证图片（逗号分隔的 URL）',
    remark       varchar(500)                          null comment '打卡备注/取消理由',

)
    comment '志愿者接单记录表' collate = utf8mb4_general_ci;

create table volunteer_stat
(
    id              bigint unsigned auto_increment comment '主键'
        primary key,
    volunteer_id    bigint unsigned                        not null comment '志愿者 ID',
    points          int          default 0                 not null comment '当前可用积分',
    credit_score    int          default 100               not null comment '信用分，默认100，低于60分冻结接单',
    completed_tasks int unsigned default 0                 not null comment '累计完成委托次数',
    service_hours   int unsigned default 0                 not null comment '累计服务时长（分钟）',
    created_at      datetime     default CURRENT_TIMESTAMP not null comment '创建时间',
    updated_at      datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',

    -- 一个志愿者只有一条统计记录
    constraint uk_stat_user_id unique (volunteer_id),

    -- 外键约束：关联 volunteer_user_rel 表中的志愿者id，并且级联删除
    constraint fk_stat_rel
        foreign key (volunteer_id) references volunteer_user_rel (volunteer_id)
            on delete cascade
)
    comment '志愿者数据统计表' collate = utf8mb4_general_ci;