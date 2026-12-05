import request from "@/Utils/request.ts"
import type {
    AdoptableAnimal, AdoptAnimalDetail, AdoptionApplicationCardVo,
    AdoptionApplicationDto, AdoptionApplicationVo, AdoptionFilterVo, AnimalOverviewCardDto, DonationDataCardDto,
    DonationOrderDetail, RegisteredAnimalsDto, ReviewResultDto,
    SpeciesDistributionDto,
    StationInfo, TaskVo,
    TrendDto
} from "@/types/StationAdmin.ts";
import type {TaskCardVo, TaskFilterDto, VolunteerTask} from "@/types/StationAdmin.ts";
import type {DonationFilterVo} from "@/types/StationAdmin.ts";
import type {DonationOrder} from "@/types/StationAdmin.ts";

// 获取救助站名称和id
export function getStationNameAndId(): Promise<StationInfo> {
    return request.get('/station/getTarget')
}

/** 仪表盘数据 */
// 在册动物
export function getRegisteredAnimals(source?: string, id?: number): Promise<number> {
    return request.get(`/adoption/getTotalAnimals`, {params: {source, id}})
}

// 获取本月领养数量
export function getMonthlyAdoptions(source?: string, id?: number): Promise<number> {
    return request.get('/adoption/getMonthlyAdoptionCount', {params: {source, id}})
}

// 获取受捐赠总额
export function getTotalDonations(id: number): Promise<number> {
    return request.get('/donation/total', {params: {id}})
}

// 获取趋势
export function getTrendData(period: string, stationId?: number): Promise<TrendDto> {
    return request.get(`/adoption/getTrend/${period}`, {params: {stationId}})
}

// 获取种类统计信息
export function getSpeciesDistribution(id: number): Promise<SpeciesDistributionDto[]> {
    return request.get('/adoption/getAnimalStatistics', {params: {id}})
}

// 领养申请列表
export function getAdoptionApplications(id: number): Promise<AdoptionApplicationDto[]> {
    return request.get('/adoptionApplication/getAdoptionApplicationList', {params: {id}})
}

// 顶部卡片数据
export function getTopCardData(id: number): Promise<AnimalOverviewCardDto> {
    return request.get('/adoption/getAnimalOverviewDataCard', {params: {id}})
}

// 获取所有品种
export function getAllBreeds(id: number): Promise<string[]> {
    return request.get("/adoption/getBreeds", {params: {id}})
}

// 获取在册动物列表
export function getRegisteredAnimalsList(query: RegisteredAnimalsDto): Promise<AdoptableAnimal[]> {
    return request.get(
        '/adoption/getRegisteredAnimals'
        , {
            params: query
        }
    )
}

// 获取动物详情
export function getAdoptableAnimalDetail(id: number): Promise<AdoptAnimalDetail> {
    return request.get(`/adoption/detail/${id}`)
}

// 获取领养申请数据卡片
export function getAdoptionApplicationCardData(id: number): Promise<AdoptionApplicationCardVo> {
    return request.get('/adoptionApplication/getAdoptionApplicationCard', {params: {id}})
}

// 获取领养申请列表
export function getAdoptionApplicationList(data: AdoptionFilterVo): Promise<AdoptionApplicationVo[]> {
    return request.get('/adoptionApplication/getAdoptionApplicationListForManager', {params: data})
}

// 获取领养申请详情
export function getAdoptionApplicationDetail(id: number): Promise<AdoptionApplicationVo> {
    return request.get(`/adoptionApplication/getAdoptionApplicationDetail/${id}`)
}

// 领养申请审批
export function approveAdoptionApplication(data: ReviewResultDto): Promise<string> {
    return request.post(`/adoptionApplication/approve`, data)
}

// 获取捐赠数据顶部卡片
export function getDonationCardData(id: number): Promise<DonationDataCardDto> {
    return request.get('/donation/card', {params: {id}})
}

// 获取捐赠数据列表
export function getDonationList(data: DonationFilterVo): Promise<DonationOrder[]> {
    return request.get('/donation/list', {params: data})
}

// 获取捐赠记录详细信息
export function getDonationDetail(id: number): Promise<DonationOrderDetail> {
    return request.get(`/donation/detail/${id}`)
}

// 委托发布页面顶部数据卡片
export function getCommissionCardData(id: number): Promise<TaskCardVo> {
    return request.get('/volunteerTask/statCard', {params: {stationId: id}})
}

// 新增委托
export function addCommission(data: VolunteerTask): Promise<string> {
    return request.post('/volunteerTask/add', data)
}

// 获取委托发布列表
export function getCommissionList(data: TaskFilterDto): Promise<TaskVo[]> {
    return request.get('/volunteerTask/list', {params: data})
}

// 获取委托发布详情
export function getCommissionDetail(id: number): Promise<TaskVo> {
    return request.get(`/volunteerTask/detail/${id}`)
}

// 编辑委托发布信息
export function updateCommission(data: TaskVo): Promise<string> {
    return request.post('/volunteerTask/edit', data)
}

// 获取签退码
export function getCheckOutCode(id: number): Promise<string> {
    return request.get(`/volunteerTask/task/signOut/${id}`)
}

