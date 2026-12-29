import {Box, Container, Text} from "@chakra-ui/react";
import PageHeader from "@/components/utils/PageHeader.tsx";

export default function Blog() {
    return (
        <Box>
            <PageHeader title="Blog"/>

            <Container maxW="5xl" py={{base: 8, md: 12}} px={{base: 4, md: 8}}>
                <Text color="gray.700" fontSize="md" lineHeight="1.8">Coming soon.</Text>
            </Container>
        </Box>
    );
}
