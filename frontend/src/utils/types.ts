import type {Key} from "react";

export type State = {id: number, name: string};
export type ProfessionalType = {id: number, title: string};
export type TicketType = {id: number, title: string};
export type City = {id: number, name: string};
export type Professional = {id: string, name: string, slug: string, professionalType: ProfessionalType, city: City};
export type Reviewer = {id: string, email: string, name: string, role: string};
export type StaticPage = { id: Key; title: string; slug: string; active: boolean };
export type Ticket = {
    id: string,
    ticketType: TicketType,
    reviewer: Reviewer,
    status: "OPEN" | "ONGOING" | "CLOSED",
    content: string,
    review: Review
};

export type Review = {
    id: string,
    content: string,
    rating: number,
    contactNumber: string,
    address: string,
    consultationFee: number,
    diagnosisFee: number,
    wasDiagnosed: boolean,
    doesOnlineConsultations: boolean,
    createdAt: Date,
    updatedAt: Date,
    professional: Professional,
    owner: boolean,
};

export type PrivateReview = Review & { reviewer: Reviewer | null };

// number is 0-based, unlike the ?page= URL parameter.
export type PageInfo = { size: number, number: number, totalElements: number, totalPages: number };
export type Paged<T> = { content: T[], page: PageInfo };

// Shape of every rejected API call (see httpClient.ts). fieldErrors maps a request field name to its message.
export type ApiError = { status: number, message: string, fieldErrors?: Record<string, string> };

declare module "@tanstack/react-query" {
    interface Register {
        defaultError: ApiError;
    }
}
