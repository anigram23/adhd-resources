import {Link as RouterLink, useSearchParams} from "react-router";
import {usePagedQuery} from "@/utils/usePagedQuery.ts";
import Pagination from "@/components/utils/Pagination.tsx";
import {getProfessionalsByName} from "@/api_service/professional.ts";
import {Box, Button, Card, Container, Flex, Grid, GridItem, Heading, HStack, Link as ChakraLink, Text, VStack} from "@chakra-ui/react";
import FindProfessionals from "@/components/professionals/FindProfessionals.tsx";
import FullPageLoader from "@/components/utils/FullPageLoader.tsx";
import ErrorDisplay from "@/components/utils/ErrorDisplay.tsx";
import type {Professional} from "@/utils/types.ts";
import {RiMentalHealthLine} from "react-icons/ri";
import {LiaCitySolid} from "react-icons/lia";
import {FiPlus, FiSearch} from "react-icons/fi";
import Professionals from "@/pages/Professionals.tsx";
import PageHeader from "@/components/utils/PageHeader.tsx";
import GenericDialog from "@/components/utils/GenericDialog.tsx";
import CreateReviewForm from "@/components/reviews/CreateReviewForm.tsx";
import LoginOrRegister from "@/components/auth/LoginOrRegister.tsx";
import {useAuth} from "@/auth/useAuth.ts";

export default function SearchResults() {
    const [searchParams] = useSearchParams();
    const { user } = useAuth();
    const query = searchParams.get("q");

    const {isPending, isError, data, error} = usePagedQuery({
        queryFn: (page) => getProfessionalsByName(query!, page),
        queryKey: ["professionals", query],
        enabled: !!query
    });

    if (!query) {
        return <Professionals />;
    }

    if (isPending) {
        return <FullPageLoader />;
    }

    if (isError) {
        return <ErrorDisplay message={error.message} />;
    }

    return (
        <Box>
            <PageHeader
                title={`Results for "${query}"`}
                subtitle={`${data.page.totalElements} professional${data.page.totalElements !== 1 ? "s" : ""} found`}
            />

            <Container maxW="5xl" py={{base: 8, md: 12}} px={{base: 4, md: 8}}>
                {data.page.totalElements > 0 && (
                    <Grid
                        templateColumns={{base: "1fr", sm: "repeat(2, 1fr)", lg: "repeat(3, 1fr)"}}
                        gap={4}
                        mb={10}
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

                <Box p={5} bg="blue.50" borderRadius="lg" borderLeft="4px solid" borderColor="blue.200">
                    <VStack align="start" gap={4}>
                        <HStack gap={2}>
                            <Box color="blue.400"><FiSearch size={16} /></Box>
                            <Heading as="h2" fontSize="lg" fontWeight="semibold" color="blue.900">
                                Didn't find who you're looking for?
                            </Heading>
                        </HStack>
                        <Text color="gray.700" fontSize="sm" lineHeight="1.8">
                            If they aren't listed yet, add them by leaving a review.
                        </Text>
                        {user ? (
                            <GenericDialog
                                component={({onClose}) => <CreateReviewForm
                                    id={null}
                                    city={null}
                                    professionalType={null}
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
                        <Text color="gray.700" fontSize="sm" lineHeight="1.8">
                            {data.page.totalElements > 0
                                ? "Or narrow your results by selecting a professional type or location."
                                : "Or browse professionals in your area by selecting a type or location."}
                        </Text>
                        <FindProfessionals />
                    </VStack>
                </Box>
            </Container>
        </Box>
    );
}
