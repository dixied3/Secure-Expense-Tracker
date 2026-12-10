import { createContext, useContext, useState } from "react";

const AuthContext = createContext();


export function AuthProvider({ children }) {
    const[token , setToken] = useState(
        localStorage.getItem("token")
    ) ; 

    // comin from Login -> login(data.accessToken) ; 
    function login(newToken) {
        localStorage.setItem("token" , newToken) ; 
        setToken(newToken) ; 
    }

    function logout() {
        localStorage.removeItem("token") ; 
        setToken(null) ;
    }

    // const isLoggedIn = token !== null ; 
    const isLoggedIn = !!token && token !== "undefined";

    return(
        <AuthContext.Provider value = {
            {
                token , 
                isLoggedIn , 
                login , 
                logout
            }
        }>
            {children}

        </AuthContext.Provider>
    )

}

export function useAuth() {
    return useContext(AuthContext);
}