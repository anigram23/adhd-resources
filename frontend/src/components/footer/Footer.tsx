import {Box, Flex, HStack, Link} from "@chakra-ui/react";
import {Link as RouterLink} from "react-router";
import {FaGithub} from "react-icons/fa";

const footerLinks = [
    {name: "About", path: "/blog/about"},
    {name: "Contact Us", path: "/my-tickets"},
    {name: "Privacy Policy", path: "/privacy-policy"},
];

const linkStyle = {
    fontSize: "sm",
    fontWeight: "medium",
    color: "gray.600",
    _hover: {color: "blue.600"},
    transition: "color 0.15s",
} as const;

export default function Footer() {
    return (
        <Box as="footer" bg="blue.50" borderTop="1px solid" borderColor="blue.100" py={8} px={{base: 4, lg: 10}}>
            <Flex direction={{base: "column", md: "row"}} align={{base: "start", md: "center"}} justify="space-between" gap={4}>
                <Flex wrap="wrap" gap={6}>
                    {footerLinks.map((link) => (
                        <Box key={link.path} asChild {...linkStyle}>
                            <RouterLink to={link.path}>{link.name}</RouterLink>
                        </Box>
                    ))}
                </Flex>
                <Link href="https://github.com/anigram23/adhd-resources" target="_blank" rel="noopener noreferrer" {...linkStyle}>
                    <HStack gap={2}>
                        <FaGithub size={18}/>
                        GitHub
                    </HStack>
                </Link>
            </Flex>
        </Box>
    );
}
