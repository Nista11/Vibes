import {Pressable, Text, TextInput, View} from "react-native";
import React from "react";
import FilterModal from "./FilterModal";

interface SearchProps {
    handleFilter: () => void;
    handleSearch: (text: string) => void;
    no: number;
}

export default function Search({handleFilter, handleSearch, no}: SearchProps) {
    return (
        <View className="absolute z-10 top-0 left-0 right-0 p-4 gap-y-2 pt-10 bg-white shadow-lg">
            <TextInput
                placeholder="Cauta eveniment dupa nume..."
                className="bg-gray-100 rounded-xl p-4 text-sm"
                onChangeText={text => handleSearch(text)}
            />
            <View className="flex-row justify-between mt-2">
                <View className="flex-row gap-x-2">
                    <FilterModal handleFilter={handleFilter}/>
                </View>
                <Text className="text-xs text-gray-500 self-center">{no} {no === 1 ? "rezultat" : "rezultate"}</Text>
            </View>
        </View>
    )
}