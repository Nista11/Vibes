import { Pressable, Text, TextInput, View } from 'react-native';
import React from 'react';
import FilterModal from './FilterModal';

interface SearchProps {
    handleFilter: (filter: Filter) => void;
    handleSearch: (text: string) => void;
    filterDefaults: Filter;
    results: number;
}

interface Filter {
    duration: number;
    isToday: boolean;
}

export default function Search({
                                   handleFilter,
                                   handleSearch,
                                   filterDefaults,
                                   results,
                               }: SearchProps) {
    return (
        <View className="absolute left-0 right-0 top-0 z-10 gap-y-2 bg-white p-4 pt-10 shadow-lg">
            <TextInput
                placeholder="Azi • 0-30 lei • Muzica, Arta, Petreceri..."
                className="rounded-xl bg-gray-100 p-4 text-sm"
                onChangeText={(text) => handleSearch(text)}
            />
            <View className="mt-2 flex-row justify-between">
                <View className="flex-row gap-x-2">
                    <FilterModal handleFilter={handleFilter} defaults={filterDefaults} />
                    {filterDefaults.duration < 999 && (
                        <View className="rounded-lg bg-gray-200 px-4 py-1 text-black">
                            <Text className="text-xs">&lt;{filterDefaults.duration}min</Text>
                        </View>
                    )}
                    {filterDefaults.isToday  && (
                        <View className="rounded-lg bg-gray-200 px-4 py-1 text-black">
                            <Text className="text-xs">Astazi</Text>
                        </View>
                    )}
                </View>
                <Text className="self-center text-xs text-gray-500">
                    {results} {results === 1 ? 'rezultat' : 'rezultate'}
                </Text>
            </View>
        </View>
    );
}