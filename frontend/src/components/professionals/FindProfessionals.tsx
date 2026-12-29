import {useState} from "react";
import type {SyntheticEvent} from "react";
import {useQuery} from "@tanstack/react-query";
import {getAllProfessionalTypes} from "@/api_service/professionalType.ts";
import {getAllStates} from "@/api_service/state.ts";
import {getCitiesByState} from "@/api_service/city.ts";
import {Button, Checkbox, Field, Grid, Input, NativeSelect, Text} from "@chakra-ui/react";
import type {City, ProfessionalType, State} from "@/utils/types.ts";
import {useNavigate, useSearchParams} from "react-router";


export default function FindProfessionals() {
    const [searchParams] = useSearchParams();
    const [name, setName] = useState(searchParams.get("name") ?? "");
    const [selectedType, setSelectedType] = useState(searchParams.get("type") ?? "");
    const [selectedState, setSelectedState] = useState(searchParams.get("state") ?? "");
    const [selectedCity, setSelectedCity] = useState(searchParams.get("city") ?? "");
    const [onlineOnly, setOnlineOnly] = useState(searchParams.get("online") === "true");
    const navigate = useNavigate();

    const professionalTypesQuery = useQuery({
        queryKey: ["professionalTypes"],
        queryFn: getAllProfessionalTypes,
    });

    const statesQuery = useQuery({
        queryKey: ["states"],
        queryFn: getAllStates,
    });

    const selectedStateID = statesQuery.data?.find((state: State) => state.name === selectedState)?.id;

    const citiesQuery = useQuery({
        queryKey: ["cities", selectedStateID],
        queryFn: () => getCitiesByState(selectedStateID),
        enabled: !!selectedStateID,
    });

    const optionsError = professionalTypesQuery.error ?? statesQuery.error ?? citiesQuery.error;

    const handleSubmit = (e: SyntheticEvent) => {
        e.preventDefault();

        const params = new URLSearchParams();
        if (name.trim()) {
            params.set("name", name.trim());
        }

        if (selectedType) {
            params.set("type", selectedType);
        }

        if (selectedState) {
            params.set("state", selectedState);
        }

        if (selectedCity) {
            params.set("city", selectedCity);
        }

        if (onlineOnly) {
            params.set("online", "true");
        }

        navigate({
            pathname: "/professionals",
            search: params.toString(),
        });
        window.scrollTo({top: 0});
    }

    return (
        <form onSubmit={handleSubmit}>
            <Grid templateColumns={{base: "1fr", md: "1fr 1fr 1fr"}} gap={4}>
                <Field.Root disabled={!professionalTypesQuery.data}>
                    <Field.Label color="gray.700">
                        Professional Type
                    </Field.Label>

                    <NativeSelect.Root>
                        <NativeSelect.Field
                            placeholder="Any"
                            value={selectedType}
                            onChange={(e) => setSelectedType(e.currentTarget.value)}
                        >
                            {(professionalTypesQuery.data ?? []).map((type: ProfessionalType) => (
                                <option value={type.title} key={type.id}>{type.title}</option>
                            ))}
                        </NativeSelect.Field>
                        <NativeSelect.Indicator />
                    </NativeSelect.Root>
                </Field.Root>

                <Field.Root disabled={!statesQuery.data}>
                    <Field.Label color="gray.700">
                        State
                    </Field.Label>

                    <NativeSelect.Root>
                        <NativeSelect.Field
                            placeholder="Any"
                            value={selectedState}
                            onChange={(e) => {
                                setSelectedState(e.currentTarget.value);
                                setSelectedCity("");
                            }}
                        >
                            {(statesQuery.data ?? []).map((state: State) => (
                                <option value={state.name} key={state.id}>{state.name}</option>
                            ))}
                        </NativeSelect.Field>
                        <NativeSelect.Indicator />
                    </NativeSelect.Root>
                </Field.Root>

                <Field.Root disabled={!citiesQuery.data}>
                    <Field.Label color="gray.700">
                        City
                    </Field.Label>

                    <NativeSelect.Root>
                        <NativeSelect.Field
                            placeholder="Any"
                            value={selectedCity}
                            onChange={(e) => setSelectedCity(e.currentTarget.value)}
                        >
                            {(citiesQuery.data ?? []).map((city: City) => (
                                <option value={city.name} key={city.id}>{city.name}</option>
                            ))}
                        </NativeSelect.Field>
                        <NativeSelect.Indicator />
                    </NativeSelect.Root>
                </Field.Root>
            </Grid>

            {optionsError && (
                <Text color="red.500" fontSize="sm" mt={2}>{optionsError.message}</Text>
            )}

            <Checkbox.Root
                colorPalette="blue"
                mt={4}
                checked={onlineOnly}
                onCheckedChange={(e) => setOnlineOnly(!!e.checked)}
            >
                <Checkbox.HiddenInput />
                <Checkbox.Control />
                <Checkbox.Label color="gray.700" fontSize="sm">
                    Must offer online consultations
                </Checkbox.Label>
            </Checkbox.Root>

            <Grid templateColumns={{base: "1fr", md: "1fr auto"}} gap={4} alignItems="end" mt={4}>
                <Field.Root>
                    <Field.Label color="gray.700">
                        Name
                    </Field.Label>

                    <Input
                        value={name}
                        onChange={(e) => setName(e.currentTarget.value)}
                        placeholder="Any"
                    />
                </Field.Root>

                <Button
                    type="submit"
                    colorPalette="blue"
                    disabled={!name.trim() && !selectedType && !selectedState && !selectedCity && !onlineOnly}
                    w={{base: "full", md: "auto"}}
                >
                    Find
                </Button>
            </Grid>
        </form>
    )
}
