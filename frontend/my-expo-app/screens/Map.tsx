import React, {useEffect, useRef, useState} from "react";
import {
    View,
    Text,
    Pressable,
} from "react-native";
import MapView from "react-native-maps";
import {useNavigation} from "@react-navigation/native";
import {Ionicons} from "@expo/vector-icons";
import {MapPin} from "../components/Map/MapPin";
import Search from "../components/Map/Search";
import { useDebouncedCallback } from 'use-debounce';

export interface EventType {
    id: string;
    title: string;
    description: string;
    time: string;
    coordinate: { latitude: number, longitude: number };
    image: string;
}

const sampleEvents: EventType[] = [
    {
        id: "1",
        title: "Concert Bucovina",
        description: "@ Insomnia Cafe",
        time: "11:30 PM",
        coordinate: {latitude: 46.771, longitude: 23.590},
        image: "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTc3DC_yw26M1oisIJgkMY1Z_BD7DeCp2RYVQ&s",
    },
    {
        id: "2",
        title: "Street Art Fest",
        description: "@ Central Park",
        time: "8:00 PM",
        coordinate: {latitude: 46.772, longitude: 23.592},
        image: "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTc3DC_yw26M1oisIJgkMY1Z_BD7DeCp2RYVQ&s",
    },
];

const MapScreen = () => {
    const [events, setEvents] = useState<EventType[]>([]);
    const [shownEvents, setShownEvents] = useState<EventType[]>([]);
    const [selectedPinId, setSelectedPinId] = useState<string | null>(null);
    const [showDetailsTab, setShowDetailsTab] = useState(false); // Track visibility of details tab
    const mapRef = useRef<MapView>(null);
    const navigation = useNavigation();

    useEffect(() => {
        setEvents(sampleEvents);
        setShownEvents(sampleEvents);
    }, []);

    const handleSearch = useDebouncedCallback((text: string) => {
        // Filter events based on title including given text
        if (text.length > 0) {
            setShownEvents(
                events.filter(event =>
                    event.title.toLowerCase().includes(text.toLowerCase()) ||
                    event.description.toLowerCase().includes(text.toLowerCase())
                )
            );
        } else {
            setShownEvents(events)
        }
    }, 300);

    const handleFilter = () => {
        // filter placeholder
        alert("Filter clicked");
    };

    const handlePinPress = (event: EventType) => {
        const isSame = selectedPinId === event.id;

        if (isSame) {
            // Show details tab if it's the same pin selected again
            setShowDetailsTab(!showDetailsTab);
        } else {
            setSelectedPinId(event.id);
            setShowDetailsTab(true);

            // Center map on pin
            mapRef.current?.animateToRegion(
                {
                    latitude: event.coordinate.latitude,
                    longitude: event.coordinate.longitude,
                    latitudeDelta: 0.005,
                    longitudeDelta: 0.005,
                },
                350 // animation duration
            );
        }
    };

    const handleTabClick = () => {
        // Navigate or trigger any action when the tab is clicked
        // @ts-ignore
        navigation.navigate('EventDetails')
    };

    return (
        <View className="flex-1 bg-white">
            {/* Top Search Bar */}
            <Search
                handleFilter={handleFilter}
                handleSearch={handleSearch}
            />

            {/* Map */}
            <MapView
                ref={mapRef}
                style={{flex: 1}}
                initialRegion={{
                    latitude: 46.770439,
                    longitude: 23.591423,
                    latitudeDelta: 0.01,
                    longitudeDelta: 0.01,
                }}
                onPress={() => {
                    setSelectedPinId(null);
                    setShowDetailsTab(false); // Hide details tab when the map is pressed
                }}
            >
                {shownEvents.map((event) => {
                    const isSelected = selectedPinId === event.id;

                    return (
                        <MapPin
                            key={event.id}
                            event={event}
                            isSelected={isSelected}
                            onPress={() => handlePinPress(event)}
                        />
                    );
                })}
            </MapView>

            {/* Details Tab (only visible when a pin is selected) */}
            {showDetailsTab && selectedPinId && (
                <View
                    className="flex flex-row justify-between absolute bottom-12 left-0 right-0 bg-white p-4 shadow-lg"
                >
                    <View className="flex flex-col">
                        <Text
                            className="font-bold"
                        >
                            {events.find(event => event.id === selectedPinId)?.title}
                        </Text>
                        <Text>{events.find(event => event.id === selectedPinId)?.description}</Text>
                        <Text>{events.find(event => event.id === selectedPinId)?.time}</Text></View>
                    <Pressable
                        onPress={handleTabClick}
                        className="bg-purple-500 mt-2 p-3 h-12 rounded-lg"
                    >
                        <Text className="text-white text-center">Detalii</Text>
                    </Pressable>
                </View>
            )}

            {/* Bottom Tab Bar */}
            <View
                className="absolute bottom-0 left-0 right-0 bg-white flex-row justify-between px-6 py-3 border-t border-gray-200">
                <Ionicons name="home-outline" size={24} color="#800080"/>
                <Ionicons name="sparkles-outline" size={24} color="#444"/>
                <View className="bg-purple-500 p-3 rounded-full -mt-5">
                    <Ionicons name="add" size={24} color="#fff"/>
                </View>
                <Ionicons name="calendar-outline" size={24} color="#444" onPress={()=>{navigation.replace("EventList")}} />
                <Ionicons name="person-outline" size={24} color="#444"/>
            </View>
        </View>
    );
};

export default MapScreen;
