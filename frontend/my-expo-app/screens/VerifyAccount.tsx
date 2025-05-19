import React from 'react'
import {Text, TextInput, TouchableOpacity, View} from "react-native";
import {
    createStaticNavigation,
} from '@react-navigation/native';
import axios from 'axios';
import regeneratorRuntime from "regenerator-runtime";

import { RouteProp, useNavigation, useRoute } from '@react-navigation/native';


interface RegisterForm {
    email: string;
    password: string;
    username: string;
    confirmedPassword: string;
}
type VerifyAccountRouteParams = {
    VerifyAccount: {
        email: string;
        password: string;
    };
};

export const VerifyAccount = () => {
    const navigation = useNavigation();
    const API_URL = 'http://192.168.1.102:8080/api';
    const route = useRoute<RouteProp<VerifyAccountRouteParams, 'VerifyAccount'>>();
    const { email, password } = route.params;

    const [form, setForm] = React.useState({
        email: email || '',
        password: password || '',
        verificationCode: '',
    });

    const handleSubmit =  (): Promise<void> => {
            axios.post(`${API_URL}/user/verify`, {
                "email": form.email,
                "password": form.password,
                "verificationCode": form.verificationCode,
            })
                .then(() => {
                    navigation.navigate("Login")
                })
                .catch(err => {
                    console.error(err.message);
                }).then();
    }

    return (
        <View className="flex flex-1 flex-col bg-violet-100 items-center justify-center">
            <View className="flex flex-col items-center top-0">
                <Text className={`font-bold text-xl`}>
                    Ai primit un cod de verificare pe mail.
                </Text>
                <Text className={`p-6 text-xl`}>
                    Introdu-l ca sa iti validezi contul!
                </Text>
            </View>
            <View className="flex flex-col items-center justify-center">
                <View className="flex flex-col gap-y-3 items-center justify-center">
                    <TextInput autoCapitalize='none' className='p-4 bg-white w-[300px] rounded-xl'
                               value={form.verificationCode}
                               onChangeText={verificationCode => setForm({...form, verificationCode})} placeholder='Cod de verificare'/>
                </View>
                <TouchableOpacity className='pt-8' onPress={handleSubmit}>
                    <View
                        className="flex flex-col gap-y-3 items-center w-[300px] p-3 rounded-xl bg-black justify-center">
                        <Text className='font-medium text-xl text-white'>
                            Trimite
                        </Text>
                    </View>
                </TouchableOpacity>
                <View className="py-10 flex flex-row gap-x-2 items-center justify-center">
                    <Text className='w-[120px] h-[1px] bg-gray-400'/>
                    <Text className='text-gray-400'>sau</Text>
                    <Text className='w-[120px] h-[1px] bg-gray-400'/>
                </View>
                <View className="flex flex-row items-center justify-center">
                    <Text className="text-center">
                        Ai deja cont?{' '}
                        <Text className="font-extrabold text-purple-500" onPress={() => navigation.navigate("Login")}>
                            Logheaza-te aici!
                        </Text>
                    </Text>
                </View>

            </View>
        </View>
    )
}