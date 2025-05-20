export interface Credentials {
    email: string,
    password: string,
}

export interface User {
    email: string,
    // password: string,
    // roles: Role[],
}

export interface Role extends String {}

export interface LoginResponse {
    accessToken: string,
    refreshToken: string,
    roles: Role[],
}