import {Box, HStack, Input} from "@chakra-ui/react";
import {FiSearch} from "react-icons/fi";
import {useNavigate} from "react-router";
import * as React from "react";

export default function SearchBar() {
    const navigate = useNavigate();

    const [searchQuery, setSearchQuery] = React.useState("");

    const handleSubmit = (e: React.SyntheticEvent) => {
        e.preventDefault();
        navigate({
            pathname: "/search",
            search: `q=${searchQuery}`
        })
        setSearchQuery("");
    }
    return (
        <form style={{width: "100%"}} onSubmit={handleSubmit}>
            <HStack
                w="full"
                bg="blue.50"
                border="1px solid"
                borderColor="blue.200"
                borderRadius="md"
                px={3}
                h={10}
                gap={2}
                transition="all 0.15s"
                _focusWithin={{borderColor: "blue.400", bg: "white"}}
            >
                <Box color="blue.400" flexShrink={0}>
                    <FiSearch size={15}/>
                </Box>
                <Input
                    value={searchQuery}
                    onChange={(e: React.ChangeEvent<HTMLInputElement>) => setSearchQuery(e.target.value)}
                    border="none"
                    bg="transparent"
                    _focus={{boxShadow: "none", outline: "none"}}
                    placeholder="Search professionals by name..."
                    fontSize="sm"
                    color="gray.700"
                    _placeholder={{color: "gray.400"}}
                    px={0}
                    h="full"
                />
            </HStack>
        </form>
    );
}
