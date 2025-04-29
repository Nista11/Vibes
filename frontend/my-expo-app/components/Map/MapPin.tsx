import React from "react";
import {Marker} from "react-native-maps";
import {View, Image} from "react-native";
import {EventType} from "../../screens/Map";

interface MapPinProps {
    event: EventType
    isSelected: boolean;
    onPress: () => void;
}

export const MapPin = React.memo(({ event, isSelected, onPress }:MapPinProps) => (
    <Marker coordinate={event.coordinate} onPress={() => onPress()}>
        <View className="items-center">
            <Image
                source={{uri: event.image}}
                className={isSelected ? `w-12 h-12 rounded-full border-2 border-white bg-gray-300` : `w-10 h-10 rounded-full border-2 border-white bg-gray-300`}
                resizeMode="contain"
            />
            <View className="w-2 h-2 border-x-[6px] border-t-[10px] border-x-transparent border-t-gray-300" />
        </View>
    </Marker>
));
