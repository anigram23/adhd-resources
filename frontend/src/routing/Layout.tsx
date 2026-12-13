import Navbar from "@/components/navbar/Navbar";
import Footer from "@/components/footer/Footer";
import {Box, Flex} from "@chakra-ui/react";
import { Outlet } from "react-router";

export default function Layout() {
    return (
        <Flex direction="column" minH="100vh">
            <Navbar />
            <Box as="main" flex={1}>
                <Outlet />
            </Box>
            <Footer />
        </Flex>
    )
}
