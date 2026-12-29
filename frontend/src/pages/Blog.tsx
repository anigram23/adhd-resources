import {Box, Container, Grid, GridItem, Text} from "@chakra-ui/react";
import {getPublishedStaticPages} from "@/api_service/staticPages.ts";
import StaticPageCard from "@/components/static_pages/StaticPageCard.tsx";
import ErrorDisplay from "@/components/utils/ErrorDisplay.tsx";
import FullPageLoader from "@/components/utils/FullPageLoader.tsx";
import PageHeader from "@/components/utils/PageHeader.tsx";
import Pagination from "@/components/utils/Pagination.tsx";
import type {StaticPage} from "@/utils/types.ts";
import {usePagedQuery} from "@/utils/usePagedQuery.ts";

export default function Blog() {
    const {isPending, isError, data, error} = usePagedQuery({
        queryKey: ["staticPages", "published"],
        queryFn: getPublishedStaticPages,
    });

    if (isPending) {
        return <FullPageLoader />;
    }

    if (isError) {
        return <ErrorDisplay message={error.message} />;
    }

    return (
        <Box>
            <PageHeader title="Learn about ADHD and how to get diagnosed"/>

            <Container maxW="5xl" py={{base: 8, md: 12}} px={{base: 4, md: 8}}>
                {data.page.totalElements === 0 ? (
                    <Text color="gray.700" fontSize="md" lineHeight="1.8">No posts yet.</Text>
                ) : (
                    <Grid
                        templateColumns={{base: "1fr", sm: "repeat(2, 1fr)", lg: "repeat(3, 1fr)"}}
                        gap={4}
                    >
                        {data.content.map((page: StaticPage) => (
                            <GridItem key={page.id}>
                                <StaticPageCard page={page}/>
                            </GridItem>
                        ))}
                    </Grid>
                )}

                <Pagination pageInfo={data.page}/>
            </Container>
        </Box>
    );
}
