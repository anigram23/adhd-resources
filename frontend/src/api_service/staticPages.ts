import http from "@/api_service/httpClient.ts";
import type {Paged, StaticPage} from "@/utils/types.ts";

export async function getAllStaticPages() {
    const response = await http.get("/static-page/");
    return response.data;
}

export async function getPublishedStaticPages(page: number): Promise<Paged<StaticPage>> {
    const response = await http.get("/static-page/published", {params: {page: page - 1}});
    return response.data;
}

export async function createStaticPage(credentials: {title: string, slug: string}) {
    const response = await http.post("/static-page/", credentials);
    return response.data;
}

export async function getStaticPageBySlug(slug: string) {
    const response = await http.get(`/static-page/${slug}`);
    return response.data;
}

export async function updateStaticPage(id: string, credentials: {title: string, slug: string, active: boolean}) {
    const response = await http.patch(`/static-page/${id}`, credentials);
    return response.data;
}

export async function deleteStaticPage(id: string) {
    const response = await http.delete(`/static-page/${id}`);
    return response.data;
}