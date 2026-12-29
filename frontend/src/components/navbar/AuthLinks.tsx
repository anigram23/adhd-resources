import {Avatar, Button, HStack} from "@chakra-ui/react";
import {useAuth} from "@/auth/useAuth.ts";
import {useMutation, useQueryClient} from "@tanstack/react-query";
import {adminLogout} from "@/api_service/admin.ts";
import {Link as RouterLink, useNavigate} from "react-router";
import {reviewerLogout} from "@/api_service/reviewer.ts";

export default function AuthLinks() {
    const {isAuthenticated, user} = useAuth();
    const navigate = useNavigate();
    const queryClient = useQueryClient();

    const handleLogout = () => {
        const role = user?.role;
        if (role === "ADMIN") adminLogoutMutation.mutate();
        else if (role === "REVIEWER") reviewerLogoutMutation.mutate();
    };

    const adminLogoutMutation = useMutation({
        mutationFn: adminLogout,
        onSuccess: () => {
            queryClient.setQueryData(["currentUser"], null);
            navigate("/admin/login");
        },
    });

    const reviewerLogoutMutation = useMutation({
        mutationFn: reviewerLogout,
        onSuccess: () => {
            queryClient.setQueryData(["currentUser"], null);
            navigate("/");
        },
    });

    if (!isAuthenticated) {
        return (
            <HStack gap={2}>
                <Button size="sm" variant="outline" colorPalette="blue" asChild>
                    <RouterLink to="/login">Login</RouterLink>
                </Button>
                <Button size="sm" colorPalette="blue" asChild>
                    <RouterLink to="/register">Register</RouterLink>
                </Button>
            </HStack>
        );
    }

    return (
        <HStack gap={2}>
            {user!.role === "REVIEWER" && (
                <RouterLink to="/profile" aria-label="Profile">
                    <Avatar.Root variant="outline">
                        <Avatar.Fallback />
                    </Avatar.Root>
                </RouterLink>
            )}

            <Button size="sm" variant="outline" colorPalette="blue" onClick={handleLogout}>
                Logout
            </Button>
        </HStack>
    );
}
