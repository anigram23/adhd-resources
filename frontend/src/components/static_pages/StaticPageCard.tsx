import {Button, Card} from "@chakra-ui/react";
import {Link} from "react-router";
import type {StaticPage} from "@/utils/types.ts";

export default function StaticPageCard({page}: { page: StaticPage }) {
    return (
        <Card.Root shadow="sm" h="full" display="flex" flexDirection="column">
            <Card.Header flex={1}>
                <Card.Title color="gray.800" fontWeight="semibold">
                    {page.title}
                </Card.Title>
            </Card.Header>
            <Card.Footer pt={2}>
                <Button size="sm" colorPalette="blue" variant="subtle" asChild>
                    <Link to={`/blog/${page.slug}`}>Read</Link>
                </Button>
            </Card.Footer>
        </Card.Root>
    );
}
