import {Modal, Pressable, Text, TouchableOpacity, View} from "react-native";
import React, {useState} from "react";

interface FilterModalProps {
    handleFilter: () => void;
}

interface Filter {
    
}

export default function FilterModal({ handleFilter }: FilterModalProps) {
    const [isVisible, setIsVisible] = useState(false);

    const handleFilterSave = () => {
        handleFilter();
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