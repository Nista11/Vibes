import React, {useContext, useState} from "react";
import { View, Text, TextInput, TouchableOpacity, Alert, ScrollView } from "react-native";
import {Ionicons} from "@expo/vector-icons";
import {RouteProp, useNavigation, useRoute} from "@react-navigation/native";
import {User} from "../models/Auth";
import {AuthContext} from "../contexts/AuthContext";

type ProfileRouteParams = {
    Profile: {
        user: User;
    };
};

const Profile = () => {
    const route = useRoute<RouteProp<ProfileRouteParams, 'Profile'>>();
    const { user } = route.params;
    const { logOut } = useContext(AuthContext);

    const handleLogOut = () => {
        logOut()
        navigation.replace("Login");
    }
    const navigation = useNavigation();


    return (
        <View className="flex-1 bg-white">
            <ScrollView className="flex-1 bg-white px-6 pt-12">
                <Text className="text-2xl font-bold mb-6">Profilul tău</Text>

                <Text className="text-sm text-gray-600 mb-1">Nume complet</Text>
                <TextInput
                    className="border border-gray-300 rounded-lg px-4 py-2 mb-4"
                    value={user.email || ''}
                    readOnly
                    placeholder="Numele tău"
                />

                <TouchableOpacity onPress={handleLogOut} className="bg-purple-600 py-3 rounded-lg items-center">
                    <Text className="text-white font-semibold">Log Out</Text>
                </TouchableOpacity>
            </ScrollView>
            <View className="absolute bottom-0 left-0 right-0 bg-white flex-row justify-between px-6 py-3 border-t border-gray-200">
                <Ionicons name="home-outline" size={24} color="#444" onPress={() => navigation.navigate("Map")} />
                <Ionicons name="sparkles-outline" size={24} color="#444" />
                <View className="bg-purple-500 p-3 rounded-full -mt-5">
                    <Ionicons name="add" size={24} color="#fff" />
                </View>
                <Ionicons name="calendar-outline" size={24} color="#444" onPress={() => navigation.navigate("EventList")} />
                <Ionicons name="person-outline" size={24} color="#800080" />
            </View>
        </View>
    );
};

export default Profile;
