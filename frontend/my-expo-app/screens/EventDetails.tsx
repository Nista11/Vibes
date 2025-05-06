import React from "react";
import {View, Text, Image, ScrollView, TouchableOpacity, Share, Alert} from "react-native";
import {useNavigation} from "@react-navigation/native";

export const EventDetails = () => {
    const navigation = useNavigation();

    const handleShare = async () => {
        const result = await Share.share({
            message: "Hai la eveniment: Concert Bucovina @ Insomnia Cafe <insert URL aici>"
        });
    }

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
                    source={{ uri: "https://static.iabilet.ro/img/auto_resized/db/event/01/80/1e/00000277796-2611-720x405-wtm-9b77da06.jpg" }} // Replace with your image
                    className="w-full h-64"
                    resizeMode="cover"
                />

                {/* Title and Info */}
                <View className="px-4 py-3 mb-8">
                    <Text className="text-3xl font-bold">Concert Bucovina</Text>
                    <View className="flex flex-row justify-between w-full">
                        <Text className="text-sm text-gray-600 mt-1">
                            {/* TODO: maybe add a clickable google maps location? */}
                            <Text className="text-orange-700 font-semibold">@ Insomnia Cafe</Text> – Str. Universității 2
                        </Text>
                        {/* Rating */}
                        <View className="flex-row items-center">
                            <Text>⭐</Text>
                            <Text className="ml-1 text-yellow-500 font-bold">9.2/10</Text>
                        </View>
                    </View>

                    {/* Details */}
                    <View className="flex-row items-center justify-between mt-2">
                        <Text className="text-gray-500">~2h durata • Muzică • 1km</Text>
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
                        <Text className="text-red-500 text-sm">peste 3h 47min</Text>
                    </View>
                    <Text className="text-sm text-gray-600 mt-1">
                        Lorem Ipsum is simply dummy text of the printing and typesetting industry...
                    </Text>
                </View>

                {/* Location description */}
                <View className="px-4 mb-4 pb-28">
                    <Text className="text-2xl font-semibold mb-4">Despre locatie</Text>
                    <Text className="text-sm text-gray-600 mt-1">
                        Lorem Ipsum is simply dummy text of the printing and typesetting industry...
                    </Text>
                </View>


            </ScrollView>
            {/* Bottom Buttons */}
            <View className="absolute bottom-0 left-0 right-0 flex-row bg-white border-t border-gray-200 p-3">
                <TouchableOpacity className="bg-orange-600 flex-1 rounded-xl py-3 items-center" onPress={()=>{ Alert.alert(
                    "Loc rezervat!",
                    "Poti vedea evenimentele la care participi in lista de rezervari.",
                    [
                        {
                            text: "OK",
                            onPress: () => navigation.goBack(), // Go back only when OK is pressed
                        },
                    ],
                    { cancelable: false }
                );}}>
                    <Text className="text-white font-semibold">Rezerva loc</Text>
                </TouchableOpacity>

                {/*<TouchableOpacity className="bg-orange-100 rounded-xl p-3 ml-3">*/}
                {/*    <Text>ℹ</Text>*/}
                {/*</TouchableOpacity>*/}

                <TouchableOpacity className="bg-orange-100 rounded-xl p-3 ml-2" onPress={handleShare}>
                    <Image source={require('../assets/icons8-share-60.png')} className="h-[24px] w-[24px]" />
                </TouchableOpacity>
            </View>
        </View>
    );
}
