import {createContext, PropsWithChildren, useContext, useEffect, useState} from "react";
import {Credentials, User} from "../models/Auth";
//import storage from "../lib/storage";
import storage from "../storage.config";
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

function AuthProvider({children}: PropsWithChildren) {
    const [auth, setAuth] = useState(false);
    const [user, setUser] = useState<User | null>(null);
    const [loading, setLoading] = useState(true);

    const logIn = (credentials: Credentials) => {
        Promise.all([
            //storage.load({ key: 'accessToken', autoSync: true, syncInBackground: true }),
            //storage.load({ key: 'roles', autoSync: true, syncInBackground: true })
            storage.load({key: 'accessToken'}),
            storage.load({key: 'roles'})
        ])
            .then(([token, roles]) => {
                console.log('Found Access Token:', token);
                console.log('Found Roles:', roles);

                const decoded = jwtDecode(token);
                const email = decoded.sub as string;

                setUser({ email, roles });
                setAuth(true);

                console.log("the user set:", user);
            })
            .catch(err => {
                console.warn('Access Token not found in storage!', err.message);
            })
            .finally(() => {
                setLoading(false);
            });
    };

    const logOut = () => {
        console.log('Logged out!');
        storage.remove({key: 'accessToken'});
        storage.remove({key: 'refreshToken'});
        setAuth(false);
        setUser(null);
    };

    useEffect(() => {
        Promise.all([
            storage.load({ key: 'accessToken', autoSync: true, syncInBackground: true }),
            storage.load({ key: 'roles', autoSync: true, syncInBackground: true })
        ])
            .then(([token, roles]) => {
                console.log('Found Access Token:', token);
                console.log('Found Roles:', roles);

                const decoded = jwtDecode(token);
                const email = decoded.sub as string;

                setUser({ email, roles });
                setAuth(true);

                console.log("the user set:", user);
            })
            .catch(err => {
                console.warn('Access Token not found in storage!', err.message);
            })
            .finally(() => {
                setLoading(false);
            });
    }, []);

    return (
        <AuthContext.Provider value={{auth, user, logIn, logOut}}>
            {!loading ? children : null}
        </AuthContext.Provider>
    );
}


export {AuthProvider, AuthContext}