import React, { useState } from "react";
import { View, Text, TextInput, TouchableOpacity, Alert, ScrollView } from "react-native";
import {Ionicons} from "@expo/vector-icons";
import {useNavigation} from "@react-navigation/native";

const Profile = () => {
    const [name, setName] = useState("John Doe");
    const [username, setUsername] = useState("johndoe123");
    const [phone, setPhone] = useState("0712345678");

    const handleSave = () => {
        Alert.alert("Profil salvat", `Nume: ${name}\nUsername: ${username}\nTelefon: ${phone}`);
        // TODO: Save to backend or context
    };

    const navigation = useNavigation();


    return (
        <View className="flex-1 bg-white">
        <ScrollView className="flex-1 bg-white px-6 pt-12">
            <Text className="text-2xl font-bold mb-6">Profilul tău</Text>

            <Text className="text-sm text-gray-600 mb-1">Nume complet</Text>
            <TextInput
                className="border border-gray-300 rounded-lg px-4 py-2 mb-4"
                value={name}
                onChangeText={setName}
                placeholder="Numele tău"
            />

            <Text className="text-sm text-gray-600 mb-1">Username</Text>
            <TextInput
                className="border border-gray-300 rounded-lg px-4 py-2 mb-4"
                value={username}
                onChangeText={setUsername}
                placeholder="ex: johndoe123"
            />

            <Text className="text-sm text-gray-600 mb-1">Telefon</Text>
            <TextInput
                className="border border-gray-300 rounded-lg px-4 py-2 mb-8"
                value={phone}
                onChangeText={setPhone}
                keyboardType="phone-pad"
                placeholder="07XXXXXXXX"
            />

            <TouchableOpacity onPress={handleSave} className="bg-purple-600 py-3 rounded-lg items-center">
                <Text className="text-white font-semibold">Salvează modificările</Text>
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
