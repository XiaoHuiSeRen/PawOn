/**
 * 动物品种
 */
export interface AnimalBreeds {
    /** 品种ID */
    id: number
    /** 中文名称 */
    name: string
    /** 英文名称 */
    englishName: string
    /** 类型：cat-猫，dog-犬 */
    type: 'cat' | 'dog'
    /** 品种图片 */
    pic: string
    /** 简短描述 */
    shortDesc: string
    /** 详细介绍 */
    description: string
    /** 品种特点 */
    characteristics: string
    /** 适合人群 */
    suitableFor: string
    /** 体型：小型/中型/大型 */
    size: '小型' | '中型' | '大型'
    /** 平均寿命 */
    lifespan: string
    /** 体重范围 */
    weight: string
    /** 饲养难度：简单/中等/困难 */
    careLevel: '简单' | '中等' | '困难'
    /** 状态：1-启用，0-禁用 */
    status: 0 | 1
    /** 创建时间 */
    createdAt: string
    /** 更新时间 */
    updatedAt: string
    /** 标签内容 */
    tagName: Array<string>
    /** 饲养建议 */
    tipContent: Array<string>
}