import React from "react";
import {View, Text, Image, ScrollView, TouchableOpacity, Share, Alert, Linking} from "react-native";
import {RouteProp, useNavigation, useRoute} from "@react-navigation/native";
import {User} from "../models/Auth";
import {EventType} from "./Map";
import {post} from "../lib/network";

type EventDetailsRouteParams = {
    EventDetails: {
        event: EventType;
        participates?: boolean;
    };
};


export const EventDetails = () => {
    const route = useRoute<RouteProp<EventDetailsRouteParams, 'EventDetails'>>();
    const {event, participates} = route.params;
    console.log(event, participates);

    const navigation = useNavigation();

    const handleShare = async () => {
        const result = await Share.share({
            message: `Hai la eveniment: ${event.name} <insert URL aici>`
        });
    }

    const handleParticipate = async () => {
        post(`event/participate/${event.id}`)
            .then(res => {
                console.log(res)
                Alert.alert(
                    "Loc rezervat!",
                    "Poti vedea evenimentele la care participi in lista de rezervari.",
                    [
                        {
                            text: "OK",
                            onPress: () => navigation.goBack(), // Go back only when OK is pressed
                        },
                    ],
                    {cancelable: false}
                );
            })
            .catch(err => {
                console.log(err.response);
                err.status === 400 ?
                    Alert.alert(
                        "Eroare!",
                        "Participi deja la acest eveniment.",
                        [
                            {
                                text: "OK",
                                onPress: () => navigation.goBack(), // Go back only when OK is pressed
                            },
                        ],
                        {cancelable: false}
                    ) : Alert.alert(
                        "Eroare!",
                        "Incearca din nou mai tarziu.",
                        [
                            {
                                text: "OK",
                                onPress: () => navigation.goBack(), // Go back only when OK is pressed
                            },
                        ],
                        {cancelable: false}
                    );
            })

    }

    const openInMaps = () => {
        const [lat, lng] = event.location.address.split(',').map(Number);
        const url = `https://www.google.com/maps/search/?api=1&query=${lat},${lng}`;
        Linking.openURL(url).then();
    };

    return (
        <View>
            <ScrollView className="bg-white h-full">
                {/* Back Arrow */}
                <TouchableOpacity
                    onPress={() => navigation.goBack()}
                    className="absolute top-5 left-0 z-10 p-4 rounded-full"
                >
                    <Text className='text-white font-extrabold text-4xl'>{`←`}</Text>

                </TouchableOpacity>
                {/* Header Image */}
                <Image
                    source={{uri: event.imageLink}}
                    className="w-full h-64"
                    resizeMode="cover"
                />

                {/* Title and Info */}
                <View className="px-4 py-3 mb-8">
                    <Text className="text-3xl font-bold">{event.name}</Text>
                    <View className="flex flex-row justify-between w-full">
                        <Text className="text-sm text-gray-600 mt-1">
                            <TouchableOpacity onPress={openInMaps}>
                                <Text className="text-purple-500 font-semibold">@ {event.location.name}</Text>
                            </TouchableOpacity>
                        </Text>
                        {/* Seats */}
                        <View className="flex-row items-center">
                            <Text>🪑</Text>
                            <Text className="ml-1 text-yellow-500 font-bold">Locuri: {event.seats}</Text>
                        </View>
                    </View>

                    {/* Details */}
                    <View className="flex-row items-center justify-between mt-2">
                        <Text className="text-gray-500">~{event.duration}m durata </Text>
                    </View>

                    {/* Icons row */}
                    <View className="flex-row items-center gap-4 mt-3 font-bold text-xl">
                        <View className="flex-row items-center">
                            <Text>🎫</Text>
                            <Text className="ml-1">Bilete disponibile</Text>
                        </View>
                        <View className="flex-row items-center">
                            <Text>✔</Text>
                            <Text className="ml-1">Necesită rezervare</Text>
                        </View>
                    </View>
                </View>

                {/* Event description */}
                <View className="px-4 mb-8">
                    <View className="flex-row items-center justify-between mb-4">
                        <Text className="text-2xl font-semibold">Despre eveniment</Text>
                        {/*<Text className="text-red-500 text-sm">peste 3h 47min</Text>*/}
                    </View>
                    <Text className="text-sm text-gray-600 mt-1">
                        {event.description}
                    </Text>
                </View>

                {/* Location description */}
                {/*<View className="px-4 mb-4 pb-28">*/}
                {/*    <Text className="text-2xl font-semibold mb-4">Despre locatie</Text>*/}
                {/*    <Text className="text-sm text-gray-600 mt-1">*/}
                {/*        Lorem Ipsum is simply dummy text of the printing and typesetting industry...*/}
                {/*    </Text>*/}
                {/*</View>*/}


            </ScrollView>
            {/* Bottom Buttons */}
            <View className="absolute bottom-0 left-0 right-0 flex-row bg-white border-t border-gray-200 p-3">
                {participates ? <TouchableOpacity disabled className="bg-gray-600 flex-1 rounded-xl py-3 items-center">
                        <Text className="text-white font-semibold">Participi deja!</Text>
                    </TouchableOpacity> :
                    <TouchableOpacity className="bg-orange-600 flex-1 rounded-xl py-3 items-center" onPress={
                        handleParticipate
                    }>
                        <Text className="text-white font-semibold">Rezerva loc</Text>
                    </TouchableOpacity>}

                {/*<TouchableOpacity className="bg-orange-100 rounded-xl p-3 ml-3">*/}
                {/*    <Text>ℹ</Text>*/}
                {/*</TouchableOpacity>*/}

                <TouchableOpacity className="bg-orange-100 rounded-xl p-3 ml-2" onPress={handleShare}>
                    <Image source={require('../assets/icons8-share-60.png')} className="h-[24px] w-[24px]"/>
                </TouchableOpacity>
            </View>
        </View>
    );
}
