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

    <Marker
        coordinate={{latitude: parseFloat(event.location.address.split(",")[0]), longitude: parseFloat(event.location.address.split(",")[1])}}
        tappable={true}
        onPress={() => onPress()}
        anchor={{ x: 0.5, y: 1 }}
    >
        <View className={`border-2 justify-center items-center rounded-full ${isSelected ? 'border-violet-300' : 'border-white'}`}>
            <Image
                source={{ uri: event.imageLink }}
                className={` w-[30px] h-[30px] bg-white rounded-full `}
                resizeMode="cover"
            />
        </View>
    </Marker>


));
