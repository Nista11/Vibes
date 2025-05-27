import {Modal, Pressable, Text, TouchableOpacity, View} from "react-native";
import React, {useState} from "react";
import Slider from "@react-native-community/slider";
import BouncyCheckbox from "react-native-bouncy-checkbox";

interface FilterModalProps {
    handleFilter: (filter: Filter) => void;
    defaults: Filter;
}

interface Filter {
    duration: number;
    isToday: boolean;
}

export default function FilterModal({ handleFilter, defaults }: FilterModalProps) {
    const [isVisible, setIsVisible] = useState(false);
    const steps = [10, 30, 45, 60, 90, 120, 150, 180, 999];
    const initialIndex = steps.indexOf(defaults.duration) !== -1 ? steps.indexOf(defaults.duration) : 2;
    const [index, setIndex] = useState(initialIndex);
    const [isToday, setIsToday] = useState(defaults.isToday || false);

    const handleFilterSave = () => {
        const filter: Filter = {
            duration: steps[index],
            isToday,
        };

        handleFilter(filter);
        setIsVisible(false)
    }

    return (
        <View>
            <Modal
                animationType="fade"
                transparent={true}
                visible={isVisible}
            >
                <View className="flex justify-center items-center w-full h-full">
                    <View className="h-[50%] w-[90%] p-4 bg-white shadow-lg rounded-lg">
                        {/* Header */}
                        <View className="flex flex-row justify-between w-full px-4">
                            <Text className="text-3xl font-bold">Filtre</Text>
                            <TouchableOpacity
                                onPress={() => setIsVisible(false)}
                                className="bg-gray-50 rounded-full"
                            >
                                <Text className="text-xl font-bold">×</Text>
                            </TouchableOpacity>
                        </View>

                        {/* Filters */}
                        <View className="flex gap-4 w-full h-[78%] p-4">
                            <Text className="text-lg text-left">Durata Maxima</Text>
                            <Slider
                                step={1}
                                value={initialIndex}
                                minimumValue={0}
                                maximumValue={steps.length - 1}
                                onValueChange={setIndex}
                            />
                            <Text>{index < steps.length - 1 ? steps[index] : `Peste 180`} minute</Text>
                            <BouncyCheckbox
                                size={25}
                                fillColor="#f97316"
                                unFillColor="#FFFFFF"
                                text="Evenimente de azi"
                                textStyle={{ textDecorationLine: "none", color: "#000000" }}
                                iconStyle={{ borderColor: "#f97316" }}
                                isChecked={isToday}
                                onPress={() => setIsToday(!isToday)}
                            />
                        </View>
                        {/* Footer */}
                        <TouchableOpacity
                            onPress={handleFilterSave}
                            className="absolute bg-orange-500 rounded-xl flex items-center justify-center bottom-3 right-5 w-full py-3"
                        >
                            <Text className="text-white font-semibold">Salveaza</Text>
                        </TouchableOpacity>
                    </View>
                </View>
            </Modal>
            <Pressable
                onPress={() => setIsVisible(true)}
                className="bg-gray-200 text-black px-4 py-1 rounded-lg"
            >
                <Text className="text-xs">Filtre</Text>
            </Pressable>
        </View>

    );
}