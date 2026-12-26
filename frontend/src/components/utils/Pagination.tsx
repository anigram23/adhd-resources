import {useEffect} from "react";
import {useSearchParams} from "react-router";
import {Box, ButtonGroup, IconButton, Pagination as ChakraPagination} from "@chakra-ui/react";
import {FiChevronLeft, FiChevronRight} from "react-icons/fi";
import type {PageInfo} from "@/utils/types.ts";
import {getPageNumber} from "@/utils/usePagedQuery.ts";

export default function Pagination({pageInfo}: { pageInfo: PageInfo }) {
    const [searchParams, setSearchParams] = useSearchParams();
    const {number, size, totalElements, totalPages} = pageInfo;
    const isPastLastPage = totalPages > 0 && number >= totalPages;

    // Deleting the only item on the last page, or an old link, can point past the end.
    useEffect(() => {
        if (isPastLastPage) {
            setSearchParams((params) => {
                params.set("page", String(totalPages));
                return params;
            }, {replace: true});
        }
    }, [isPastLastPage, totalPages, setSearchParams]);

    if (totalPages <= 1) {
        return null;
    }

    function goToPage(page: number) {
        const params = new URLSearchParams(searchParams);
        params.set("page", String(page));
        setSearchParams(params);
        window.scrollTo({top: 0});
    }

    return (
        <ChakraPagination.Root
            count={totalElements}
            pageSize={size}
            page={Math.min(getPageNumber(searchParams), totalPages)}
            onPageChange={(details) => goToPage(details.page)}
            my={8}
            display="flex"
            justifyContent="center"
        >
            <ButtonGroup variant="ghost" colorPalette="blue" size="sm">
                <ChakraPagination.PrevTrigger asChild>
                    <IconButton aria-label="Previous page"><FiChevronLeft/></IconButton>
                </ChakraPagination.PrevTrigger>

                <Box hideFrom="sm">
                    <ChakraPagination.PageText/>
                </Box>
                <Box hideBelow="sm">
                    <ChakraPagination.Items
                        render={(page) => (
                            <IconButton variant={{base: "ghost", _selected: "solid"}}>{page.value}</IconButton>
                        )}
                    />
                </Box>

                <ChakraPagination.NextTrigger asChild>
                    <IconButton aria-label="Next page"><FiChevronRight/></IconButton>
                </ChakraPagination.NextTrigger>
            </ButtonGroup>
        </ChakraPagination.Root>
    );
}
