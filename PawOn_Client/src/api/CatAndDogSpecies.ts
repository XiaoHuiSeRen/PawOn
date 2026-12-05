import request from "@/Utils/request.ts"
import type {AnimalBreeds} from "@/types/AnimalBreeds.ts";

const BASE_URL = "/species"

// 获取猫和狗的品种
export function getCatAndDogSpecies(pageNum: number): Promise<AnimalBreeds[]> {
    return request.get(`${BASE_URL}/getSpecies?pageNum=${pageNum}&pageSize=12`)
}

// 根据名称获取猫和狗的品种
export function getCatAndDogSpeciesByName(name: string): Promise<AnimalBreeds[]> {
    return request.get(`${BASE_URL}/getSpeciesByName?name=${name}`)
}