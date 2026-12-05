export interface BreedsSelect {
    value: string;
    label: string;
}

export interface AdoptableAnimal {
    /** 主键 */
    id: number
    /** 名字 */
    name: string
    /** 封面图 URL */
    cover: string
    /** 性别：male / female / unknown */
    gender: 'male' | 'female' | 'unknown'
    /** 类型：cat / dog / other */
    animalType: 'cat' | 'dog' | 'other'
    /** 年龄（岁），0 表示不足一岁 */
    age: number
    /** 月龄，age 为 0 时使用 */
    ageMonth: number | null
    /** 所在城市 */
    city: string
    /** 所在区域 */
    district: string
    /** 所在省份 */
    province: string
    /** 标签 */
    tags: string[]
}

export interface AnimalListQueryDto {
    page: number
    pageSize: number
    breed?: string
    gender?: string
    age?: string
    region?: string[]
}

/** 待领养动物实体 */
export interface AdoptAnimalDetail {
    /** 主键 */
    id: number
    /** 所属救助站 ID */
    stationId: number
    /** 救助站名称 */
    stationName: string
    /** 名字 */
    name: string
    /** 封面图 */
    cover: string
    /** 性别：male / female / unknown */
    gender: string
    /** 类型：cat / dog */
    animalType: string
    /** 品种 */
    breed: string
    /** 年龄（岁） */
    age: number
    /** 不足一岁时的月龄 */
    ageMonth: number
    /** 体重（kg） */
    weight: number
    /** 毛色 */
    color: string
    /** 是否绝育：0否 1是 */
    isSterilized: boolean
    /** 是否已接种疫苗：0否 1是 */
    isVaccinated: boolean
    /** 是否已驱虫：0否 1是 */
    isDewormed: boolean
    /** 健康状况：健康/亚健康/患病中 */
    healthStatus: string
    /** 残疾/特殊情况说明 */
    disability: string
    /** 性格描述 */
    characterDesc: string
    /** 救助故事 */
    rescueStory: string
    /** 领养要求 */
    adoptRequire: string
    /** 省 */
    province: string
    /** 市 */
    city: string
    /** 区 */
    district: string
    /** 发布时间 */
    publishTime: string
}

/** 领养申请表 */
export interface AdoptionApplicationFromDto {
    /** 动物 ID */
    animalId: number
    /** 救助站 ID */
    stationId: number
    /** 申请人称呼 */
    applicantName: string
    /** 手机号 */
    phone: string
    /** 微信号 */
    wechat: string
    /** 年龄 */
    age: number
    /** 职业 */
    occupation: string
    /** 居住城市 */
    city: string | undefined
    /** 住房情况：自有/租房/合租 */
    housing: string
    /** 是否有养宠经验：0否 1是 */
    hasPetExp: boolean
    /** 家人是否同意：0否 1是 */
    familyAgree: boolean
    /** 房东是否同意（租房时） */
    landlordAgree: boolean
    /** 领养理由 */
    reason: string
    /** 审核备注 */
    reviewRemark: string
}

