import {
    Box,
    Container,
    Grid,
    GridItem,
    Heading,
    VStack,
    Button,
} from "@chakra-ui/react";
import FindProfessionals from "@/components/professionals/FindProfessionals.tsx";
import {useQuery} from "@tanstack/react-query";
import {getPublishedStaticPages} from "@/api_service/staticPages.ts";
import StaticPageCard from "@/components/static_pages/StaticPageCard.tsx";
import FullPageLoader from "@/components/utils/FullPageLoader.tsx";
import type {StaticPage} from "@/utils/types.ts";
import {Link} from "react-router";
import ErrorDisplay from "@/components/utils/ErrorDisplay.tsx";
import PageHeader from "@/components/utils/PageHeader.tsx";

const LEARN_PAGES_SHOWN = 4;

export default function ReviewerHome() {

    const staticPagesQuery = useQuery({
        // Same key as the first page of the blog, so both share one cached result.
        queryKey: ["staticPages", "published", 1],
        queryFn: () => getPublishedStaticPages(1),
    });

    if (staticPagesQuery.isPending) {
        return <FullPageLoader />;
    }

    const learnPages = staticPagesQuery.data?.content.slice(0, LEARN_PAGES_SHOWN) ?? [];
    const hasMorePages = (staticPagesQuery.data?.page.totalElements ?? 0) > LEARN_PAGES_SHOWN;

    return (
        <Box>
            <PageHeader title="ADHD Resources for Indians" subtitle="Crowdsourced reviews of psychologists and psychiatrists."/>

            <Container maxW="5xl" py={{base: 8, md: 12}} px={{base: 4, md: 8}}>
                <VStack gap={12} align="stretch">
                    <Box>
                        <Heading as="h2" fontSize="2xl" fontWeight="semibold" color="gray.800" mb={6}>
                            Find a Professional
                        </Heading>
                        <FindProfessionals />
                    </Box>

                    {(staticPagesQuery.isError || learnPages.length > 0) && <Box>
                        <Heading as="h2" fontSize="2xl" fontWeight="semibold" color="gray.800" mb={6}>
                            Learn about ADHD and how to get diagnosed
                        </Heading>

                        {staticPagesQuery.isError ? (
                            <ErrorDisplay message={"Failed to load pages"} />
                        ) : (
                            <Grid
                                templateColumns={{base: "1fr", sm: "repeat(2, 1fr)"}}
                                gap={4}
                            >
                                {learnPages.map((page: StaticPage) => (
                                    <GridItem key={page.id}>
                                        <StaticPageCard page={page}/>
                                    </GridItem>
                                ))}
                            </Grid>
                        )}

                        {hasMorePages && (
                            <Button mt={6} size="sm" colorPalette="blue" variant="outline" asChild>
                                <Link to="/blog">View all</Link>
                            </Button>
                        )}
                    </Box>}
                </VStack>
            </Container>
        </Box>
    );
}
