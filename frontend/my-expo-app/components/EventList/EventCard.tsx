import {EventType} from "../../screens/Map";
import React from "react";
import {View, Text, Image, TouchableOpacity} from "react-native";
import {useNavigation} from "@react-navigation/native";

const EventCard = ({id, imageLink, name, description, location, duration, date, seats}: EventType) => {
    const navigation = useNavigation();

    const handlePress = () => {
        navigation.navigate("EventDetails", {event:{id, imageLink, name, description, location, duration, date, seats,}, participates: true});
    }

    return (
        <TouchableOpacity onPress={handlePress}>
            <View className="bg-white mx-4 my-2 p-4 rounded-2xl shadow-sm border border-gray-100">
                <Image
                    source={{uri: imageLink}}
                    className="w-full h-40 rounded-xl mb-3"
                    resizeMode="cover"
                />
                <Text className="text-lg font-semibold text-gray-900">{name}</Text>
                <Text className="text-sm text-gray-600">{description}</Text>
                <Text
                    className="text-sm text-purple-600 mt-1">{new Date(date.split('.')[0].replace(' ', 'T')).toLocaleString('en-US', {
                    month: 'short',
                    day: 'numeric',
                    hour: 'numeric',
                    minute: '2-digit',
                    hour12: true
                })}</Text>
            </View>
        </TouchableOpacity>
    );
};

export default EventCard;
