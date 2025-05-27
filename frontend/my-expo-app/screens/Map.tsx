import React, {useContext, useEffect, useRef, useState} from "react";
import {
    View,
    Text,
    Pressable, TouchableOpacity,
} from "react-native";
import MapView from "react-native-maps";
import {useNavigation} from "@react-navigation/native";
import {Ionicons} from "@expo/vector-icons";
import {MapPin} from "../components/Map/MapPin";
import Search from "../components/Map/Search";
import {useDebouncedCallback} from 'use-debounce';
import {get} from "../lib/network";
import {AuthContext} from "../contexts/AuthContext";

export type EventType = {
    id: number;
    imageLink: string;
    name: string;
    description?: string;
    location: {
        name: string;
        address: string;
    },
    duration: number;
    date: string;
    seats: number;
}

interface Filter {
    duration: number;
    isToday: boolean;
}

const MapScreen = () => {
    const [events, setEvents] = useState<EventType[]>([]);
    const [shownEvents, setShownEvents] = useState<EventType[]>([]);
    const [selectedPinId, setSelectedPinId] = useState<number | null>(null);
    const [showDetailsTab, setShowDetailsTab] = useState(false);
    const [filterDefaults, setFilterDefaults] = useState({
        duration: 999,
        isToday: false,
    });
    const mapRef = useRef<MapView>(null);
    const navigation = useNavigation();
    const {user} = useContext(AuthContext);

    useEffect(() => {
        const getEvents = async () => {
            get('event/get-all')
                .then(res => {
                    setEvents(res.data);
                    setShownEvents(res.data);
                })
                .catch(err => console.log(err));
        }
        getEvents().then();
    }, []);

    const handleSearch = useDebouncedCallback((text: string) => {
        // Filter events based on name including given text
        if (text.length > 0) {
            setShownEvents(
                events.filter(event =>
                    event.name.toLowerCase().includes(text.toLowerCase()) ||
                    event.description?.toLowerCase().includes(text.toLowerCase())
                )
            );
        } else {
            setShownEvents(events)
        }
    }, 300);

    const handleFilter = (filter: Filter) => {
        console.log("Filter button pressed");
        console.log(filter)
        setFilterDefaults(filter);

        const { duration, isToday } = filter;

        let filteredEvents = events;

        if (duration < 999) {
            filteredEvents = filteredEvents.filter(event => event.duration <= duration);
        }
        if (filter.isToday) {
            const today = new Date();
            filteredEvents = filteredEvents.filter(event => {
                const eventDate = new Date(event.date);
                console.log(eventDate)
                return (
                    eventDate.getDate() === today.getDate() &&
                    eventDate.getMonth() === today.getMonth() &&
                    eventDate.getFullYear() === today.getFullYear()
                );
            });
        }

        setShownEvents(filteredEvents);
    };

    const handlePinPress = (event: EventType) => {
        const isSame = selectedPinId === event.id;
        const [lat, lng] = event.location.address.split(",")
        console.log(lat, lng);
        if (isSame) {
            // Show details tab if it's the same pin selected again
            setShowDetailsTab(!showDetailsTab);
        } else {
            setSelectedPinId(event.id);
            setShowDetailsTab(true);

            // Center map on pin
            mapRef.current?.animateToRegion(
                {
                    latitude: parseFloat(lat),
                    longitude: parseFloat(lng),
                    latitudeDelta: 0.005,
                    longitudeDelta: 0.005,
                },
                350 // animation duration
            );
        }
    };

    const handleTabClick = () => {
        // @ts-ignore
        const selectedEvent = events.find(event => event.id === selectedPinId);
        if (selectedEvent) {
            navigation.navigate('EventDetails', {event: selectedEvent});
        }
    };

    return (
        <View className="flex-1 bg-white">
            {/* Top Search Bar */}
            <Search
                handleFilter={handleFilter}
                handleSearch={handleSearch}
                filterDefaults={filterDefaults}
                results={shownEvents.length}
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
                            {events.find(event => event.id === selectedPinId)?.name}
                        </Text>
                        <Text>{events.find(event => event.id === selectedPinId)?.location.name}</Text>
                        <Text>{new Date(events.find(event => event.id === selectedPinId)?.date.split('.')[0].replace(' ', 'T')) .toLocaleString('en-US', {
                            month: 'short',
                            day: 'numeric',
                            hour: 'numeric',
                            minute: '2-digit',
                            hour12: true
                        })} // {events.find(event => event.id === selectedPinId)?.duration} minute</Text></View>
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
                {user?.roles.some(r => r === "EVENT_CREATOR") && <TouchableOpacity onPress={() => navigation.replace("CreateEvent")}><View className="bg-purple-500 p-3 rounded-full -mt-5">
                    <Ionicons name="add" size={24} color="#fff"/>
                </View></TouchableOpacity>}
                <Ionicons name="calendar-outline" size={24} color="#444" onPress={() => {
                    navigation.replace("EventList")
                }}/>
                <Ionicons name="person-outline" size={24} color="#444" onPress={() => {
                    navigation.replace("Profile")
                }}/>
            </View>
        </View>
    );
};

export default MapScreen;