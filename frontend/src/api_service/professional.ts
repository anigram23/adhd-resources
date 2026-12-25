import http from "@/api_service/httpClient.ts";

export default async function getAllProfessionals(type: string | null, state: string | null, city: string | null, online: boolean) {
    const response = await http.get(`/professional/`, {
        params: {
            type: type,
            state: state,
            city: city,
            online: online
        }
    });

    return response.data;
}

export async function getProfessionalsByName(name: string) {
    const response = await http.get("/professional/search-by-name", {
        params: {name: name}
    });

    return response.data;
}

export async function getReviewsForProfessional(id: string) {
    const response = await http.get(`/professional/${id}/reviews`);
    return response.data;
}