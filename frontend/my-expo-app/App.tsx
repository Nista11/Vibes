import {ScreenContent} from 'components/ScreenContent';
import {StatusBar} from 'expo-status-bar';
import React, {useContext, useEffect, useState} from 'react';
import {NavigationContainer} from '@react-navigation/native';
import {createNativeStackNavigator} from '@react-navigation/native-stack';

import './global.css';
import {Login} from "./screens/Login";
import {Register} from "./screens/Register";
import Map from "./screens/Map";
import {LogBox} from "react-native";
import {EventDetails} from "./screens/EventDetails";
import EventList from "./screens/EventList";
import Profile from "./screens/Profile";
import {VerifyAccount} from "./screens/VerifyAccount";
import {AuthContext, AuthProvider} from "./contexts/AuthContext";
import {CreateEvent} from "./screens/CreateEvent";

const Stack = createNativeStackNavigator({
    screens: {
        Login: Login,
        Register: Register,
        // Map: Map,
        EventList: EventList,
        EventDetails: EventDetails,
        Profile: Profile,
        VerifyAccount: VerifyAccount,
    }
});

function Routes() {
    const {auth} = useContext(AuthContext);

    return (
        <NavigationContainer>
            <Stack.Navigator
                initialRouteName={auth ? "Map" : "Login"}
                screenOptions={{
                    headerShown: false
                }}>
                <Stack.Screen
                    name="Login"
                    component={Login}
                />
                <Stack.Screen
                    name="Register"
                    component={Register}
                />
                <Stack.Screen
                    name="VerifyAccount"
                    component={VerifyAccount}
                />
                <Stack.Screen
                    name="EventList"
                    component={EventList}
                />
                <Stack.Screen
                    name="Map"
                    component={Map}
                />
                <Stack.Screen
                    name="EventDetails"
                    component={EventDetails}
                />
                <Stack.Screen
                    name="Profile"
                    component={Profile}
                />
                <Stack.Screen
                    name="CreateEvent"
                    component={CreateEvent}
                />
            </Stack.Navigator>
        </NavigationContainer>
    )
}

export default function App() {

    useEffect(() => {
        // urla formatarea de intellij si nu inteleg de ce, asta e un fals pozitiv
        LogBox.ignoreLogs([
            /text strings/i, // Regular expression to match the text strings error message (case-insensitive)
        ]);
    }, []);

    return (
        <AuthProvider>
            <Routes/>
        </AuthProvider>
    );
}
