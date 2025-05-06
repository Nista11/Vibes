import { EventType } from "../../screens/Map";
import React from "react";
import { View, Text, Image } from "react-native";

const EventCard = ({ title, description, time, image }: EventType) => {
    return (
        <View className="bg-white mx-4 my-2 p-4 rounded-2xl shadow-sm border border-gray-100">
            <Image
                source={{ uri: image }}
                className="w-full h-40 rounded-xl mb-3"
                resizeMode="cover"
            />
            <Text className="text-lg font-semibold text-gray-900">{title}</Text>
            <Text className="text-sm text-gray-600">{description}</Text>
            <Text className="text-sm text-purple-600 mt-1">{time}</Text>
        </View>
    );
};

export default EventCard;
