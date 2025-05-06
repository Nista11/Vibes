import { Ionicons } from "@expo/vector-icons";
import {ScrollView, Text, View} from "react-native";
import React from "react";
import { EventType } from "./Map";
import EventCard from "../components/EventList/EventCard";
import {useNavigation} from "@react-navigation/native";

const EventList = () => {
    const navigation = useNavigation();

    const activeEvents: EventType[] = [
        {
            id: "1",
            title: "Concert Bucovina",
            description: "@ Insomnia Cafe",
            time: "11:30 PM",
            coordinate: { latitude: 46.771, longitude: 23.590 },
            image: "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTc3DC_yw26M1oisIJgkMY1Z_BD7DeCp2RYVQ&s",
        },
        {
            id: "2",
            title: "Concert Sucovina",
            description: "@ Dicsomnia Cafe",
            time: "15:30 PM",
            coordinate: { latitude: 46.771, longitude: 23.590 },
            image: "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTc3DC_yw26M1oisIJgkMY1Z_BD7DeCp2RYVQ&s",
        }
    ];

    return (
        <View className="flex-1 bg-white">
            <View className="absolute z-10 top-0 left-0 right-0 px-6 pt-12 pb-4 bg-white shadow-md border-b border-gray-100">
                <Text className="text-xl font-bold text-gray-900">📅 Evenimentele tale</Text>
            </View>

            <ScrollView className="bg-white h-full pt-[108px]">
                {activeEvents.map((event) => (
                    <EventCard
                        key={event.id}
                        id={event.id}
                        title={event.title}
                        image={event.image}
                        description={event.description}
                        time={event.time}
                        coordinate={event.coordinate}
                    />
                ))}
            </ScrollView>

            {/* Bottom Navigation Bar */}
            <View className="absolute bottom-0 left-0 right-0 bg-white flex-row justify-between px-6 py-3 border-t border-gray-200">
                <Ionicons name="home-outline" size={24} color="#444" onPress={() => navigation.replace("Map")} />
                <Ionicons name="sparkles-outline" size={24} color="#444" />
                <View className="bg-purple-500 p-3 rounded-full -mt-5">
                    <Ionicons name="add" size={24} color="#fff" />
                </View>
                <Ionicons name="calendar-outline" size={24} color="#800080" />
                <Ionicons name="person-outline" size={24} color="#444" />
            </View>
        </View>
    );
};

export default EventList;
