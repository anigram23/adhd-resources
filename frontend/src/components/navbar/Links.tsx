import {Box, HStack, VStack} from "@chakra-ui/react";
import {useAuth} from "@/auth/useAuth.ts";
import {Link as RouterLink} from "react-router";
import {links} from "./navLinks";


const adminLinks = [
    {name: "Pages", path: "/admin/static-pages"},
    {name: "Tickets", path: "/admin/tickets"},
    {name: "Ticket Types", path: "/admin/ticket-types"},
    {name: "Professional Types", path: "/admin/professional-types"},
    {name: "Reviews", path: "/admin/reviews"},
    {name: "Reviewers", path: "/admin/reviewers"},
]

type LinksProps = { isMobile?: boolean };

export default function Links({isMobile = true}: LinksProps) {
    const {user} = useAuth();
    const StackType = isMobile ? VStack : HStack;

    return (
        <StackType gap={isMobile ? 5 : 6} align={isMobile ? "start" : "center"}>
            {(user?.role === "ADMIN" ? adminLinks : links).map((link) => (
                <Box
                    key={link.path}
                    asChild
                    fontSize="sm"
                    fontWeight="medium"
                    color="gray.600"
                    _hover={{color: "blue.600"}}
                    transition="color 0.15s"
                >
                    <RouterLink to={link.path}>{link.name}</RouterLink>
                </Box>
            ))}
        </StackType>
    );
}
