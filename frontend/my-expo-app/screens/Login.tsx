import React from 'react'
import {Text, View} from "react-native";

export const Login = ({... className}) => {
    const textColor = 'text-[#FF00DD]'
    return (
        <View className="flex flex-1 flex-col items-center justify-center">
            <Text className={`p-6 font-extrabold ${textColor} text-xl`}>
                cant la mandolina cand sunt suparata
            </Text>
        </View>
    )
}