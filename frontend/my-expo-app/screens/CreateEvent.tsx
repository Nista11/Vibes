import {EventForm} from "../components/EventForm";
import {EventType} from "./Map";
import {Alert, View} from "react-native";
import {Ionicons} from "@expo/vector-icons";
import React, {useContext} from "react";
import {AuthContext} from "../contexts/AuthContext";
import {useNavigation} from "@react-navigation/native";
import {post} from "../lib/network";


export const CreateEvent = () => {
    const navigation = useNavigation();
    const {user} = useContext(AuthContext);

    const onSubmit = (event: EventType) => {
        post('event/add', event).then(res=>console.log(res.data)).catch(err=>{console.log(err, err.response, err.response.data)});
        // Alert.alert(
        //     "Eveniment creat!",
        //     "Poti vedea evenimentele create pe harta.",
        //     [
        //         {
        //             text: "OK",
        //             onPress: () => navigation.replace("Map"), // Go back only when OK is pressed
        //         },
        //     ],
        //     {cancelable: false}
        // );
    }

    return (<View className="flex-1 bg-white">

            <EventForm onSubmit={onSubmit}/>
            {/* Bottom Tab Bar */}
            <View
                className="absolute bottom-0 left-0 right-0 bg-white flex-row justify-between px-6 py-3 border-t border-gray-200">
                <Ionicons name="home-outline" size={24} color="#800080"/>
                {user?.roles.some(r => r === "EVENT_CREATOR") && <View className="bg-purple-500 p-3 rounded-full -mt-5">
                    <Ionicons name="add" size={24} color="#fff"/>
                </View>}
                <Ionicons name="calendar-outline" size={24} color="#444" onPress={() => {
                    navigation.replace("EventList")
                }}/>
                <Ionicons name="person-outline" size={24} color="#444" onPress={() => {
                    navigation.replace("Profile")
                }}/>
            </View>
        </View>
    )
}