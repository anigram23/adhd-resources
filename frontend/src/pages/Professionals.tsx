import {Link as RouterLink, useSearchParams} from "react-router";
import {Box, Button, Card, Container, Flex, Grid, GridItem, Heading, HStack, Link as ChakraLink, Text, VStack} from "@chakra-ui/react";
import FindProfessionals from "@/components/professionals/FindProfessionals.tsx";
import {usePagedQuery} from "@/utils/usePagedQuery.ts";
import Pagination from "@/components/utils/Pagination.tsx";
import getAllProfessionals from "@/api_service/professional.ts";
import FullPageLoader from "@/components/utils/FullPageLoader.tsx";
import type {Professional} from "@/utils/types.ts";
import ErrorDisplay from "@/components/utils/ErrorDisplay.tsx";
import GenericDialog from "@/components/utils/GenericDialog.tsx";
import {useAuth} from "@/auth/useAuth.ts";
import {FiPlus} from "react-icons/fi";
import {LiaCitySolid} from "react-icons/lia";
import {RiMentalHealthLine} from "react-icons/ri";
import CreateReviewForm from "@/components/reviews/CreateReviewForm.tsx";
import LoginOrRegister from "@/components/auth/LoginOrRegister.tsx";
import PageHeader from "@/components/utils/PageHeader.tsx";

export default function Professionals() {
    const [searchParams] = useSearchParams();
    const { user } = useAuth();

    const name = searchParams.get("name")?.trim() || null;
    const type = searchParams.get("type") || null;
    const state = searchParams.get("state") || null;
    const city = searchParams.get("city") || null;
    const online = searchParams.get("online") === "true";
    const hasFilter = !!name || !!type || !!state || !!city || online;

    const professionalLabel = type ?? "professional";
    const location = city ?? state;
    const inLocation = location ? ` in ${location}` : "";
    const matchingName = name ? ` matching "${name}"` : "";

    const {isPending, isError, data, error} = usePagedQuery({
        queryFn: (page) => getAllProfessionals(name, type, state, city, online, page),
        queryKey: ["professionals", name, type, state, city, online],
        enabled: hasFilter
    });

    if (!hasFilter) {
        return (
            <Box>
                <PageHeader title="Find Professionals"/>
                <Container maxW="5xl" py={{base: 8, md: 12}} px={{base: 4, md: 8}}>
                    <FindProfessionals />
                </Container>
            </Box>
        );
    }

    if (isPending) {
        return <FullPageLoader />;
    }

    if (isError) {
        return <ErrorDisplay message={error.message} />;
    }

    const hasResults = data.page.totalElements > 0;
    // Remounts when a filter changes, so the fields always match the URL.
    const searchForm = <FindProfessionals key={JSON.stringify([name, type, state, city, online])} />;

    return (
        <Box>
            <PageHeader title={`${type ?? "Professional"}s${inLocation}${online ? " Offering Online Consultations" : ""}${matchingName}`}/>

            <Container maxW="5xl" py={{base: 8, md: 12}} px={{base: 4, md: 8}}>
                {!hasResults && <Box mb={10}>{searchForm}</Box>}

                {online && hasResults && (
                    <Box mb={6} p={4} bg="blue.50" borderRadius="lg" borderLeft="4px solid" borderColor="blue.200">
                        <Text color="gray.700" fontSize="sm" lineHeight="1.8">
                            Online availability is based on reviews, and reviewers may disagree. Please confirm with
                            the professional before booking.
                        </Text>
                    </Box>
                )}

                {!hasResults ? (
                    <Text color="gray.700" fontSize="md" lineHeight="1.8">
                        Currently, there are no {professionalLabel}s{inLocation}{online ? " offering online consultations" : ""}{matchingName} in our database. If you have visited
                        one, please leave a review. You may also search for professionals of a different
                        type or from a different location.
                    </Text>
                ) : (
                    <Grid
                        templateColumns={{base: "1fr", sm: "repeat(2, 1fr)", lg: "repeat(3, 1fr)"}}
                        gap={4}
                    >
                        {data.content.map((professional: Professional) => (
                            <GridItem key={professional.id}>
                                <Card.Root shadow="sm" h="full" display="flex" flexDirection="column">
                                    <Card.Header flex={1}>
                                        <Card.Title fontWeight="semibold">
                                            <ChakraLink asChild color="gray.800" _hover={{color: "blue.600", textDecoration: "underline"}}>
                                                <RouterLink to={`/reviews/${professional.id}/${professional.slug}`}>
                                                    {professional.name}
                                                </RouterLink>
                                            </ChakraLink>
                                        </Card.Title>
                                        <Card.Description>
                                            <Flex gap={1} align="center">
                                                <Box color="blue.400"><RiMentalHealthLine /></Box>
                                                {professional.professionalType.title}
                                            </Flex>
                                            <Flex gap={1} align="center">
                                                <Box color="blue.400"><LiaCitySolid /></Box>
                                                {professional.city.name}
                                            </Flex>
                                        </Card.Description>
                                    </Card.Header>
                                    <Card.Footer pt={2}>
                                        <Button size="sm" colorPalette="blue" variant="subtle" asChild>
                                            <RouterLink to={`/reviews/${professional.id}/${professional.slug}`}>Reviews</RouterLink>
                                        </Button>
                                    </Card.Footer>
                                </Card.Root>
                            </GridItem>
                        ))}
                    </Grid>
                )}

                <Pagination pageInfo={data.page}/>

                <Box mt={10} p={5} bg="blue.50" borderRadius="lg" borderLeft="4px solid" borderColor="blue.200">
                    <VStack align="start" gap={3}>
                        <HStack gap={2}>
                            <Box color="blue.400"><FiPlus size={16} /></Box>
                            <Heading as="h2" fontSize="lg" fontWeight="semibold" color="blue.900">
                                Can't find the {professionalLabel} you're looking for?
                            </Heading>
                        </HStack>
                        <Text color="gray.700" fontSize="sm" lineHeight="1.8">
                            If you've visited a {professionalLabel}{inLocation} who isn't listed here, you can add them by leaving a review.
                        </Text>
                        {user ? (
                            <GenericDialog
                                component={({onClose}) => <CreateReviewForm
                                    id={null}
                                    city={city}
                                    professionalType={type}
                                    onClose={onClose}
                                />}
                                title="Share Your Thoughts"
                                buttonText="Add a Review"
                                size={"xl" as never}
                                icon={<FiPlus />}
                            />
                        ) : (
                            <GenericDialog
                                key="login"
                                component={() => <LoginOrRegister />}
                                title="Please Login or Register to Continue"
                                buttonText="Add a Review"
                                size={"lg" as never}
                                icon={<FiPlus />}
                            />
                        )}
                    </VStack>
                </Box>

                {hasResults && (
                    <Box mt={10}>
                        <Heading as="h2" fontSize="2xl" fontWeight="semibold" color="gray.800" mb={6}>
                            Search Again
                        </Heading>
                        {searchForm}
                    </Box>
                )}
            </Container>
        </Box>
    );
}
