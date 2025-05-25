import {createContext, PropsWithChildren, useContext, useEffect, useState} from "react";
import {Credentials, User} from "../models/Auth";
import storage from "../lib/storage";
import axios from "axios";
import {API_URL} from "../lib/globals";
import {jwtDecode} from "jwt-decode";

interface AuthContextDefaults {
    auth: boolean;
    user: User | null;
    logIn: (credentials: Credentials) => void;
    logOut: () => void;
}

const AuthContext = createContext<AuthContextDefaults>({
    auth: false,
    user: null,
} as unknown as AuthContextDefaults);

function AuthProvider({ children }: PropsWithChildren) {
    const [auth, setAuth] = useState(false);
    const [user, setUser] = useState<User | null>(null)

    const logIn = (credentials: Credentials) => {
        setAuth(true);
        setUser({
            // ...credentials,
            // roles
            email: credentials.email
        })
    }

    const logOut = () => {
        console.log('Logged out!')
        storage.remove({
            key: 'accessToken',
        });
        storage.remove({
            key: 'refreshToken',
        });
        setAuth(false);
        setUser(null)

    }

    useEffect(() => {
        storage.load({
            key: 'accessToken',
            autoSync: true,
            syncInBackground: true,
        })
            // potential bug aici unde da load de pe device dar nu exista? idk
            .then(ret => {
                console.log('Found Access Token: ', ret);
                const decoded = jwtDecode(ret);
                const user = { email: decoded.sub as string };
                setUser(user);
                setAuth(true);
            })
            .catch(err => {
                console.warn('Access Token not found in storage!', err.message);
            })
    }, []);

    return (
        <AuthContext.Provider value = {{ auth, user, logIn, logOut }}>
            {children}
        </AuthContext.Provider>
    )
}

export { AuthProvider, AuthContext }