import {useQuery} from "@tanstack/react-query";
import {useSearchParams} from "react-router";
import type {Paged} from "@/utils/types.ts";

// Reads the 1-based page number from ?page=, falling back to the first page.
export function getPageNumber(searchParams: URLSearchParams): number {
    return Math.max(1, parseInt(searchParams.get("page") ?? "", 10) || 1);
}

// Fetches the page named in the URL. Changing the page keeps the old items visible while loading; changing a filter doesn't.
export function usePagedQuery<T>({queryKey, queryFn, enabled}: {
    queryKey: unknown[],
    queryFn: (page: number) => Promise<Paged<T>>,
    enabled?: boolean,
}) {
    const [searchParams] = useSearchParams();
    const page = getPageNumber(searchParams);

    return useQuery({
        queryKey: [...queryKey, page],
        queryFn: () => queryFn(page),
        enabled,
        placeholderData: (previousData, previousQuery) => {
            const previousFilters = previousQuery?.queryKey.slice(0, -1);
            const onlyPageChanged = JSON.stringify(previousFilters) === JSON.stringify(queryKey);
            return onlyPageChanged ? previousData : undefined;
        },
    });
}
