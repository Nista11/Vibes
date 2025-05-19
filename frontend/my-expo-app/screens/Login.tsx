import React from 'react'
import {Text, TextInput, TouchableOpacity, View} from "react-native";
import {
    createStaticNavigation,
    useNavigation,
} from '@react-navigation/native';
import regeneratorRuntime from "regenerator-runtime";
import axios from "axios";
import storage from "../storage.config";

interface LoginForm {
    email: string;
    password: string;
}

export const Login = ({...className}) => {
    const navigation = useNavigation();
    const [form, setForm] = React.useState<LoginForm>({email: "", password: ""});
    const API_URL = 'http://192.168.1.102:8080/api';

    const handleSubmit =  () => {
        axios.post(`${API_URL}/user/login`, {
            "email": form.email,
            "password": form.password,
        })
            .then(res => {
                const { accessToken, refreshToken, roles } = res.data;
                storage.save({
                    key: 'accessToken',
                    data: accessToken
                });
                storage.save({
                    key: 'refreshToken',
                    data: refreshToken
                });
                navigation.navigate("Map")
            })
            .catch(err => {
                console.error(err.message);
            })
    }

    return (
        <View className="flex flex-1 flex-col bg-violet-100 items-center justify-center">
            <View className="flex flex-col items-center top-0">
                <Text className={`font-bold text-xl`}>
                    Nu stii ce sa faci diseara?
                </Text>
                <Text className={`p-6 text-xl`}>
                    Ia-te dupa
                </Text>
            </View>
            <Text className={`p-16 text-3xl font-extrabold`}>
                Vibes ✨
            </Text>
            <View className="flex flex-col items-center justify-center">
                <View className="flex flex-col gap-y-3 items-center justify-center">
                    <TextInput autoCapitalize='none' className='p-4 bg-white w-[300px] rounded-xl' value={form.email}
                               onChangeText={email => setForm({...form, email})} placeholder='mail@domeniu.com'/>
                    <TextInput autoCapitalize='none' secureTextEntry className='p-4 bg-white w-[300px] rounded-xl'
                               value={form.password}
                               onChangeText={password => setForm({...form, password})} placeholder='********'/>
                </View>
                <TouchableOpacity className='pt-8' onPress={handleSubmit}>
                    <View
                        className="flex flex-col gap-y-3 items-center w-[300px] p-3 rounded-xl bg-black justify-center">
                        <Text className='font-medium text-xl text-white'>
                            Log In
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
                        Nu ai cont?{' '}
                        <Text className="font-extrabold text-purple-500" onPress={() => navigation.navigate('Register')}>
                            Creeaza unul aici!
                        </Text>
                    </Text>
                </View>

            </View>
        </View>
    )
}