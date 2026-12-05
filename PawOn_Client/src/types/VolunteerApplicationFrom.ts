/** 志愿者报名表单 */
export interface VolunteerApplicationDto {
    /** 称呼 */
    name: string
    /** 手机号 */
    phone: string
    /** 微信号 */
    wechat: string
    /** 年龄 */
    age: number
    /** 所在城市 */
    city: string
    /** 职业 */
    occupation: string
    /** 服务方向 */
    roles: string[]
    /** 可服务时间 */
    availableTime: string[]
    /** 个人介绍 */
    intro: string
}