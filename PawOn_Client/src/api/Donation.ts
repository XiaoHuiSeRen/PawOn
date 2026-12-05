import request from "@/Utils/request.ts"
import type {StationOption} from "@/types/RescueStation.ts";

/** 获取所有救助站 */
export function getAllStations(): Promise<StationOption[]> {
    return request.get('/station/all')
}