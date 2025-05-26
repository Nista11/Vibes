import axios from "axios";
import {API_URL} from "./globals";
import storage from "./storage";

export const get = async (endpoint: string) => {
    const accessToken = await storage.load({
        key: 'accessToken',
        autoSync: true,
        syncInBackground: true,
    })

    const refreshToken = await storage.load({
        key: 'refreshToken',
        autoSync: true,
        syncInBackground: true,
    })

    const config = {
        headers: {
            Authorization: `Bearer ${accessToken}`,
            "X-Refresh-Token": `Token ${refreshToken}`
        }
    }

    return axios.get(`${API_URL}/${endpoint}`, config);
}

export const post = async (endpoint: string, data: any = {}) => {
    const accessToken = await storage.load({
        key: 'accessToken',
        autoSync: true,
        syncInBackground: true,
    })

    const refreshToken = await storage.load({
        key: 'refreshToken',
        autoSync: true,
        syncInBackground: true,
    })

    const config = {
        headers: {
            Authorization: `Bearer ${accessToken}`,
            "X-Refresh-Token": `Token ${refreshToken}`
        },
        timeout: 5000
    };

    return axios.post(`${API_URL}/${endpoint}`, data, config);
}