import http from "@/api_service/httpClient.ts";
import type {Paged, Ticket} from "@/utils/types.ts";

export async function getTickets(reviewerId: string | null, status: string | null, page: number): Promise<Paged<Ticket>> {
    const response = await http.get(`/ticket/`, {
        params: {
            reviewerId: reviewerId,
            status: status,
            page: page - 1,
        }
    });

    return response.data;
}

export async function createTicket(data: { ticketTypeId: number; content: string, reviewId: string | null }) {
    const response = await http.post("/ticket/", data);
    return response.data;
}

export async function updateTicket(id: string, data: { status: string }) {
    const response = await http.patch(`/ticket/${id}`, data);
    return response.data;
}

export async function deleteTicket(id: string) {
    const response = await http.delete(`/ticket/${id}`);
    return response.data;
}