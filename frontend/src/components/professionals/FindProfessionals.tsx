import {useState} from "react";
import {useQuery} from "@tanstack/react-query";
import {getAllProfessionalTypes} from "@/api_service/professionalType.ts";
import {getAllStates} from "@/api_service/state.ts";
import {getCitiesByState} from "@/api_service/city.ts";
import FullPageLoader from "@/components/utils/FullPageLoader.tsx";
import {Button, Checkbox, Field, Grid, NativeSelect, Text} from "@chakra-ui/react";
import type {City, ProfessionalType, State} from "@/utils/types.ts";
import {useNavigate} from "react-router";
import ErrorDisplay from "@/components/utils/ErrorDisplay.tsx";


export default function FindProfessionals() {
    const [selectedStateID, setSelectedStateID] = useState<number>();
    const [selectedType, setSelectedType] = useState("");
    const [selectedCity, setSelectedCity] = useState("");
    const [onlineOnly, setOnlineOnly] = useState(false);
    const navigate = useNavigate();

    const professionalTypesQuery = useQuery({
        queryKey: ["professionalTypes"],
        queryFn: getAllProfessionalTypes,
    });

    const statesQuery = useQuery({
        queryKey: ["states"],
        queryFn: getAllStates,
    });

    const citiesQuery = useQuery({
        queryKey: ["cities", selectedStateID],
        queryFn: () => getCitiesByState(selectedStateID),
        enabled: !!selectedStateID,
    });

    if (professionalTypesQuery.isPending || statesQuery.isPending) {
        return <FullPageLoader inline />;
    }

    if (professionalTypesQuery.isError) {
        return <ErrorDisplay message={professionalTypesQuery.error.message} />;
    }

    if (statesQuery.isError) {
        return <ErrorDisplay message={statesQuery.error.message} />;
    }

    if (citiesQuery.isError) {
        return <ErrorDisplay message={citiesQuery.error.message} />;
    }



    const handleSubmit = () => {
        const params = new URLSearchParams();
        if (selectedType) {
            params.set("type", selectedType);
        }

        const selectedState = statesQuery.data.find((state: State) => String(state.id) === String(selectedStateID));
        if (selectedCity) {
            params.set("city", selectedCity);
        } else if (selectedState) {
            params.set("state", selectedState.name);
        }

        if (onlineOnly) {
            params.set("online", "true");
        }

        navigate({
            pathname: "/professionals",
            search: params.toString(),
        })
    }

    return (
        <>
            <Text color="gray.600" fontSize="sm" mb={4}>
                Choose a professional type, a location, online consultations, or any combination.
            </Text>

            <Grid templateColumns={{base: "1fr", md: "1fr 1fr 1fr auto"}} gap={4} alignItems="end">
                <Field.Root>
                    <Field.Label color="gray.700">
                        Professional Type
                    </Field.Label>

                    <NativeSelect.Root>
                        <NativeSelect.Field
                            placeholder="Any"
                            value={selectedType}
                            onChange={(e) => setSelectedType(e.currentTarget.value)}
                        >
                            {professionalTypesQuery.data.map((type: ProfessionalType) => (
                                <option value={type.title} key={type.id}>{type.title}</option>
                            ))}
                        </NativeSelect.Field>
                        <NativeSelect.Indicator />
                    </NativeSelect.Root>
                </Field.Root>

                <Field.Root>
                    <Field.Label color="gray.700">
                        State
                    </Field.Label>

                    <NativeSelect.Root>
                        <NativeSelect.Field
                            placeholder="Any"
                            value={selectedStateID}
                            onChange={(e) => {
                                setSelectedStateID(e.currentTarget.value as unknown as number);
                                setSelectedCity("");
                            }}
                        >
                            {statesQuery.data.map((state: State) => (
                                <option value={state.id} key={state.id}>{state.name}</option>
                            ))}
                        </NativeSelect.Field>
                        <NativeSelect.Indicator />
                    </NativeSelect.Root>
                </Field.Root>

                <Field.Root disabled={!selectedStateID}>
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

                <Button
                    colorPalette="blue"
                    onClick={handleSubmit}
                    disabled={!selectedType && !selectedStateID && !onlineOnly}
                    w={{base: "full", md: "auto"}}
                >
                    Find
                </Button>
            </Grid>

            <Checkbox.Root
                colorPalette="blue"
                mt={4}
                checked={onlineOnly}
                onCheckedChange={(e) => setOnlineOnly(!!e.checked)}
            >
                <Checkbox.HiddenInput />
                <Checkbox.Control />
                <Checkbox.Label color="gray.700" fontSize="sm">
                    Offers online consultations
                </Checkbox.Label>
            </Checkbox.Root>
        </>
    )
}
