import {Ionicons} from "@expo/vector-icons";
import {ScrollView, Text, TouchableOpacity, View} from "react-native";
import React, {useContext, useEffect} from "react";
import {EventType} from "./Map";
import EventCard from "../components/EventList/EventCard";
import {useNavigation} from "@react-navigation/native";
import {get} from "../lib/network";
import {AuthContext} from "../contexts/AuthContext";


const EventList = () => {
    const navigation = useNavigation();
    const {user} = useContext(AuthContext);

    const [activeEvents, setActiveEvents] = React.useState<EventType[]>([]);
    const [loading, setLoading] = React.useState(true);
    useEffect(() => {
        setLoading(true);
        console.log("oaijsdio")
        get('event/get-all-by-user-participates').then(res => setActiveEvents(res.data));
        setLoading(false);
    }, [])

    return (
        <View className="flex-1 bg-white">
            <View
                className="absolute z-10 top-0 left-0 right-0 px-6 pt-12 pb-4 bg-white shadow-md border-b border-gray-100">
                <Text className="text-xl font-bold text-gray-900">📅 Evenimentele tale</Text>
            </View>

            <ScrollView className="bg-white h-full" contentContainerStyle={{
                paddingTop: 108,   // Header height
                paddingBottom: 100 // Space for bottom nav
            }}>
                {activeEvents.map((event) => (
                    <EventCard
                        key={event.id}
                        id={event.id}
                        name={event.name}
                        imageLink={event.imageLink}
                        description={event.description}
                        location={event.location}
                        duration={event.duration}
                        date={event.date}
                        seats={event.seats}
                    />
                ))}
            </ScrollView>

            {/* Bottom Navigation Bar */}
            <View
                className="absolute bottom-0 left-0 right-0 bg-white flex-row justify-between px-6 py-3 border-t border-gray-200">
                <Ionicons name="home-outline" size={24} color="#444" onPress={() => navigation.replace("Map")}/>
                {user?.roles.some(r => r === "EVENT_CREATOR") &&
                    <TouchableOpacity onPress={() => navigation.replace("CreateEvent")}><View
                        className="bg-purple-500 p-3 rounded-full -mt-5">
                        <Ionicons name="add" size={24} color="#fff"/>
                    </View></TouchableOpacity>}
                <Ionicons name="calendar-outline" size={24} color="#800080"
                          onPress={() => navigation.replace("EventList")}/>
                <Ionicons name="person-outline" size={24} color="#444" onPress={() => {
                    navigation.replace("Profile")
                }}/>
            </View>
        </View>
    );
};

export default EventList;
