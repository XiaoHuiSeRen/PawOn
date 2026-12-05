import request from "@/Utils/request.ts"
import type {
    AdoptionApplicationCardVo,
    AdoptionApplicationDto,
    AdoptionApplicationVo,
    AdoptionFilterVo, AidReportCardDto, AidReportFilterVo,
    AnimalOverviewCardDto, AnimalReport, AnimalReportDetail,
    DonationDataCardDto, DonationFilterVo,
    DonationOrder,
    DonationOrderDetail,
    RegisteredAnimalsDto,
    RescueStationListDto,
    ReviewResultDto,
    SpeciesDistributionDto,
    StationAnimalCountDto,
    StationApplicationDetailDto,
    StationApplicationDto,
    StationApplicationOverviewCardDto,
    StationDetailDto,
    StationFilterDto,
    StationFilterVo,
    StationOverviewCardDto, TaskCardVo, TaskFilterDto, TaskVo,
    TrendDto,
    UserBriefParam,
    UserListQueryParam,
    UserListVo,
    UserManagementCardDto, Volunteer, VolunteerApplication, VolunteerApplicationCardDto, VolunteerFilterVo,
    VolunteerManagementCardDto, VolunteerTask
} from "@/types/PlatFormAdmin.ts";
import type {StationOption} from "@/types/RescueStation.ts";
import type {AdoptableAnimal, AdoptAnimalDetail} from "@/types/Adoption.ts";

/** 仪表盘数据 */
// 在册动物
export function getRegisteredAnimals(): Promise<number> {
    return request.get('/adoption/getTotalAnimals')
}

// 获取所有用户数
export function getAllUsers(): Promise<number> {
    return request.get('/auth/getAllUserCount')
}

// 获取救助站数量
export function getShelterCount(): Promise<number> {
    return request.get('/station/getStationCount')
}

// 获取本月领养数量
export function getMonthlyAdoptions(): Promise<number> {
    return request.get('/adoption/getMonthlyAdoptionCount')
}

// 获取趋势
export function getTrendData(period: string, stationId?: number): Promise<TrendDto> {
    return request.get(`/adoption/getTrend/${period}`, {params: {stationId}})
}

// 获取种类统计信息
export function getSpeciesDistribution(): Promise<SpeciesDistributionDto[]> {
    return request.get('/adoption/getAnimalStatistics')
}

// 救助站动物数量统计
export function getStationAnimalCount(): Promise<StationAnimalCountDto[]> {
    return request.get('/station/getStationAnimalCount')
}

// 领养申请列表
export function getAdoptionApplications(): Promise<AdoptionApplicationDto[]> {
    return request.get('/adoptionApplication/getAdoptionApplicationList')
}

// 救助站申请管理顶部数据卡片
export function getStationApplicationCardData(): Promise<StationApplicationOverviewCardDto> {
    return request.get('/rescue/getShelterApplicationCardData')
}

// 获取救助站申请列表
export function getStationApplications(data?: StationFilterDto): Promise<StationApplicationDto[]> {
    return request.get('/rescue/getShelterApplicationListForChart', {params: data})
}

// 根据救助站申请id获取详细申请数据
export function getStationApplicationDetail(id: number): Promise<StationApplicationDetailDto> {
    return request.get(`/rescue/getShelterApplicationDetail/${id}`)
}

// 救助站申请审批
export function approveStationApplication(data: ReviewResultDto): Promise<string> {
    return request.post(`/rescue/approve`, data)
}


/** 动物总览数据 */
// 顶部卡片数据
export function getTopCardData(): Promise<AnimalOverviewCardDto> {
    return request.get('/adoption/getAnimalOverviewDataCard')
}

// 获取所有品种
export function getAllBreeds(): Promise<string[]> {
    return request.get("/adoption/getBreeds")
}

// 获取所有救助站数据
export function getAllStations(): Promise<StationOption[]> {
    return request.get('/station/all')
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

// 编辑在册动物信息
export function updateRegisteredAnimal(data: AdoptAnimalDetail): Promise<string> {
    return request.post(`/adoption/editRegisteredAnimal`, data)
}

// 救助站管理数据卡片
export function getStationCardData(): Promise<StationOverviewCardDto> {
    return request.get('/station/getStationCardData')
}

// 获取救助站列表
export function getStationList(data: StationFilterVo): Promise<RescueStationListDto[]> {
    return request.get('/station/getStationData'
        , {
            params: data
        }
    )
}

// 获取救助站详情
export function getStationDetail(id: number): Promise<StationDetailDto> {
    return request.get(`/station/getStationDetail/${id}`)
}

// 编辑救助站信息
export function updateStationInfo(data: StationDetailDto): Promise<string> {
    return request.post('/station/updateStation', data)
}

// 获取可选用户
export function getOptionalUsers(): Promise<UserBriefParam[]> {
    return request.get('/auth/getAllUsers')
}

// 用户管理数据卡片
export function getUserCardData(): Promise<UserManagementCardDto> {
    return request.get('/auth/getUserCardsData')
}

// 获取用户列表
export function getUserList(data: UserListQueryParam): Promise<UserListVo[]> {
    return request.get('/auth/getUserList'
        , {
            params: data
        }
    )
}

// 获取用户详细信息
export function getUserDetail(id: number): Promise<UserListVo> {
    return request.get(`/auth/getUserDetail/${id}`)
}

// 启用/禁用用户
export function updateUserStatus(id: number): Promise<string> {
    return request.post(`/auth/changeStatus/${id}`)
}

// 删除用户
export function deleteUser(id: number): Promise<string> {
    return request.post(`/auth/deleteUser/${id}`)
}

// 获取领养申请数据卡片
export function getAdoptionApplicationCardData(): Promise<AdoptionApplicationCardVo> {
    return request.get('/adoptionApplication/getAdoptionApplicationCard')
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
export function getDonationCardData(): Promise<DonationDataCardDto> {
    return request.get('/donation/card')
}

// 获取捐赠数据列表
export function getDonationList(data: DonationFilterVo): Promise<DonationOrder[]> {
    return request.get('/donation/list', {params: data})
}

// 获取捐赠记录详细信息
export function getDonationDetail(id: number): Promise<DonationOrderDetail> {
    return request.get(`/donation/detail/${id}`)
}

// 获取志愿者审核页面顶部数据卡片
export function getVolunteerCardData(): Promise<VolunteerApplicationCardDto> {
    return request.get('/volunteer/getApplyCardInfo')
}

// 获取志愿者审核列表
export function getVolunteerApplicationList(data: VolunteerFilterVo): Promise<VolunteerApplication[]> {
    return request.get('/volunteer/getApplyInfo', {params: data})
}

// 获取志愿者审核详情
export function getVolunteerApplicationDetail(id: number): Promise<VolunteerApplication> {
    return request.get(`/volunteer/getApplyInfo/${id}`)
}

// 志愿者审核审批
export function approveVolunteerApplication(data: ReviewResultDto): Promise<string> {
    return request.post(`/volunteer/approve`, data)
}

// 获取志愿者管理页面顶部数据卡片
export function getVolunteerManagementCardData(): Promise<VolunteerManagementCardDto> {
    return request.get('/volunteerUserRel/getVolunteerManagementData')
}

// 获取志愿者列表
export function getVolunteerList(data: VolunteerFilterVo): Promise<Volunteer[]> {
    return request.get('/volunteerUserRel/getVolunteerList', {params: data})
}

// 获取志愿者详情
export function getVolunteerDetail(id: number): Promise<Volunteer> {
    return request.get(`/volunteerUserRel/getVolunteerDetail/${id}`)
}

// 调整志愿者状态
export function updateVolunteerStatus(data: ReviewResultDto): Promise<string> {
    return request.post(`/volunteerUserRel/updateVolunteerStatus`, data)
}

// 获取援助报告顶部数据卡片
export function getAssistanceReportCardData(): Promise<AidReportCardDto> {
    return request.get('/report/getStatistics')
}

// 获取援助报告列表
export function getAssistanceReportList(data: AidReportFilterVo): Promise<AnimalReport[]> {
    return request.get('/report/getList', {params: data})
}

// 获取援助报告详情
export function getAssistanceReportDetail(id: number): Promise<AnimalReportDetail> {
    return request.get(`/report/getDetail/${id}`)
}

// 分配援助报告
export function assignAssistanceReport(data: any): Promise<string> {
    return request.post('/report/assign', data)
}

// 委托发布页面顶部数据卡片
export function getCommissionCardData(): Promise<TaskCardVo> {
    return request.get('/volunteerTask/statCard')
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























