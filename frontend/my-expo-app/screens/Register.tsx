import React from 'react'
import {Text, TextInput, TouchableOpacity, View} from "react-native";
import {
    createStaticNavigation,
    useNavigation,
} from '@react-navigation/native';
interface RegisterForm {
    email: string;
    password: string;
    username: string;
    confirmedPassword: string;
}

export const Register = ({...className}) => {
    const navigation = useNavigation();

    const [hidePassword, setHidePassword] = React.useState(false);
    const [hideConfirmedPassword, setHideConfirmedPassword] = React.useState(false);
    const [form, setForm] = React.useState<RegisterForm>({email: "", username: "", password: "", confirmedPassword: ""});
    return (
        <View className="flex flex-1 flex-col bg-violet-100 items-center justify-center">
            <View className="flex flex-col items-center top-0">
                <Text className={`font-bold text-xl`}>
                    Nu stii ce sa faci diseara?
                </Text>
                <Text className={`p-6 text-xl`}>
                    Incepe sa te iei dupa
                </Text>
            </View>
            <Text className={`p-10 text-3xl font-extrabold`}>
                Vibes ✨
            </Text>
            <View className="flex flex-col items-center justify-center">
                <View className="flex flex-col gap-y-3 items-center justify-center">
                    <TextInput autoCapitalize='none' className='p-4 bg-white w-[300px] rounded-xl' value={form.email}
                               onChangeText={email => setForm({...form, email})} placeholder='Adresa de mail'/>
                    <TextInput autoCapitalize='none' className='p-4 bg-white w-[300px] rounded-xl' value={form.username}
                               onChangeText={username => setForm({...form, username})} placeholder='Nume de utilizator'/>
                    <TextInput autoCapitalize='none' secureTextEntry className='p-4 bg-white w-[300px] rounded-xl'
                               value={form.password}
                               onChangeText={password => setForm({...form, password})} placeholder='Parola'/>
                    <TextInput autoCapitalize='none' secureTextEntry={hideConfirmedPassword}
                               className='p-4 bg-white w-[300px] rounded-xl'
                               value={form.confirmedPassword}
                               onChangeText={confirmedPassword => setForm({...form, confirmedPassword})} placeholder='Confirma parola'/>
                </View>
                <TouchableOpacity className='pt-8'>
                    <View
                        className="flex flex-col gap-y-3 items-center w-[300px] p-3 rounded-xl bg-black justify-center">
                        <Text className='font-medium text-xl text-white'>
                            Creeaza Cont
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