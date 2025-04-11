import React, {useRef, useState} from "react";
import {
    View,
    Text,
    TextInput,
    Pressable,
    Image,
} from "react-native";
import MapView from "react-native-maps";
import {useNavigation} from "@react-navigation/native";
import {Ionicons} from "@expo/vector-icons";
import {MapPin} from "../components/Map/MapPin";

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
    const [selectedPinId, setSelectedPinId] = useState<string | null>(null);
    const [showDetailsTab, setShowDetailsTab] = useState(false); // Track visibility of details tab
    const mapRef = useRef<MapView>(null);
    const navigation = useNavigation();

    const handleSort = () => {
        // sort placeholder
        alert("Sort clicked");
    };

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
        alert("Navigate to Event Detail Page");
    };

    return (
        <View className="flex-1 bg-white">
            {/* Top Search Bar */}
            <View className="absolute z-10 top-0 left-0 right-0 p-4 gap-y-2 pt-10 bg-white shadow-lg">
                <TextInput
                    placeholder="Azi • 0-30 lei • Muzica, Arta, Petreceri..."
                    className="bg-gray-100 rounded-xl p-4 text-sm"
                />
                <View className="flex-row justify-between mt-2">
                    <View className="flex-row gap-x-2">
                        <Pressable
                            onPress={handleFilter}
                            className="bg-gray-200 text-black px-4 py-1 rounded-lg"
                        >
                            <Text className="text-xs">Filtre</Text>
                        </Pressable>
                        <Pressable
                            onPress={handleSort}
                            className="bg-gray-200 px-4 py-1 rounded-lg"
                        >
                            <Text className="text-xs">Sortare ▼</Text>
                        </Pressable>
                    </View>
                    <Text className="text-xs text-gray-500 self-center">34 rezultate</Text>
                </View>
            </View>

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
                {sampleEvents.map((event) => {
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
                    className="flex flex-row justify-between absolute bottom-12 left-0 right-0 bg-white p-4 shadow-lg">\
                    <View className="flex flex-col"><Text
                        className="font-bold">{sampleEvents.find(event => event.id === selectedPinId)?.title}</Text>
                        <Text>{sampleEvents.find(event => event.id === selectedPinId)?.description}</Text>
                        <Text>{sampleEvents.find(event => event.id === selectedPinId)?.time}</Text></View>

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
                <Ionicons name="home-outline" size={24} color="#444"/>
                <Ionicons name="sparkles-outline" size={24} color="#444"/>
                <View className="bg-purple-500 p-3 rounded-full -mt-5">
                    <Ionicons name="add" size={24} color="#fff"/>
                </View>
                <Ionicons name="calendar-outline" size={24} color="#444"/>
                <Ionicons name="person-outline" size={24} color="#444"/>
            </View>
        </View>
    );
};

export default MapScreen;
