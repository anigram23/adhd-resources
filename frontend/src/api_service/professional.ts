import http from "@/api_service/httpClient.ts";
import type {Paged, Professional} from "@/utils/types.ts";

export default async function getAllProfessionals(type: string | null, state: string | null, city: string | null, online: boolean, page: number): Promise<Paged<Professional>> {
    const response = await http.get(`/professional/`, {
        params: {
            type: type,
            state: state,
            city: city,
            online: online,
            page: page - 1
        }
    });

    return response.data;
}

export async function getProfessionalsByName(name: string, page: number): Promise<Paged<Professional>> {
    const response = await http.get("/professional/search-by-name", {
        params: {name: name, page: page - 1}
    });

    return response.data;
}

export async function getReviewsForProfessional(id: string) {
    const response = await http.get(`/professional/${id}/reviews`);
    return response.data;
}