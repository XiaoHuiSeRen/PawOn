import request from "@/Utils/request.ts";
import type {
    AdoptableAnimal,
    AdoptAnimalDetail,
    AdoptionApplicationFromDto,
    AnimalListQueryDto
} from "@/types/Adoption.ts";

const BASE_URL = "/adoption/"

// 获取所有品种
export function getAllBreeds(): Promise<string[]> {
    return request.get(BASE_URL + "getBreeds")
}

// 获取待领养的动物
export function getAdoptableAnimals(query: AnimalListQueryDto): Promise<AdoptableAnimal[]> {
    return request.get(
        BASE_URL + "getAnimals"
        , {
            params: query
        }
    )
}

// 获取待领养的动物详情
export function getAdoptableAnimalDetail(id: number): Promise<AdoptAnimalDetail> {
    return request.get(BASE_URL + `detail/${id}`)
}

// 提交领养申请
export function submitAdoptionApplication(data: AdoptionApplicationFromDto): Promise<void> {
    return request.post("/adoptionApplication/submit", data)
}



