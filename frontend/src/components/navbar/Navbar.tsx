import {Box, Grid} from "@chakra-ui/react";
import Logo from "./Logo";
import Links from "./Links";
import AuthLinks from "./AuthLinks";
import MobileDrawer from "./MobileDrawer";

export default function Navbar() {
    return (
        <Grid
            as="nav"
            templateColumns={{base: "1fr auto", xl: "1fr auto 1fr"}}
            alignItems="center"
            gap={6}
            py={3}
            px={{base: 4, lg: 10}}
            bg="white"
            borderBottom="1px solid"
            borderColor="blue.100"
            position="sticky"
            top={0}
            zIndex={100}
        >
            <Logo/>

            <Box display={{base: "none", xl: "block"}}>
                <Links isMobile={false}/>
            </Box>

            <Box display={{base: "none", xl: "block"}} justifySelf="end">
                <AuthLinks/>
            </Box>

            <Box display={{base: "block", xl: "none"}}>
                <MobileDrawer/>
            </Box>
        </Grid>
    );
}
