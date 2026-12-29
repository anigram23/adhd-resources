import http from "@/api_service/httpClient.ts";
import type {Paged, Professional} from "@/utils/types.ts";

export default async function getAllProfessionals(name: string | null, type: string | null, state: string | null, city: string | null, online: boolean, page: number): Promise<Paged<Professional>> {
    const response = await http.get(`/professional/`, {
        params: {
            name: name,
            type: type,
            state: state,
            city: city,
            online: online,
            page: page - 1
        }
    });

    return response.data;
}

export async function getReviewsForProfessional(id: string) {
    const response = await http.get(`/professional/${id}/reviews`);
    return response.data;
}