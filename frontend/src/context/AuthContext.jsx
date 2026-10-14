import { createContext, useContext, useState } from "react";
import axiosClient from "../api/axiosClient";

const AuthContext = createContext(null);

export function AuthProvider(props) {
  // Step 1: check if the user was already logged in (before page refresh)
  const savedToken = localStorage.getItem("token");
  let savedAuth = null;
  if (savedToken !== null) {
    savedAuth = {
      token: savedToken,
      username: localStorage.getItem("username"),
      role: localStorage.getItem("role"),
    };
  }

  // Step 2: keep the login details in a state variable
  const [auth, setAuth] = useState(savedAuth);

  // Step 3: login function
  const login = async (username, password) => {
    const res = await axiosClient.post("/auth/login", {
      username: username,
      password: password,
    });
    const data = res.data;

    localStorage.setItem("token", data.token);
    localStorage.setItem("username", data.username);
    localStorage.setItem("role", data.role);

    setAuth({
      token: data.token,
      username: data.username,
      role: data.role,
    });

    return data.role;
  };

  // Step 4: logout function
  const logout = () => {
    localStorage.removeItem("token");
    localStorage.removeItem("username");
    localStorage.removeItem("role");
    setAuth(null);
  };

  // Step 5: share auth, login and logout with all pages
  const value = {
    auth: auth,
    login: login,
    logout: logout,
  };

  return (
    <AuthContext.Provider value={value}>
      {props.children}
    </AuthContext.Provider>
  );
}

// eslint-disable-next-line react-refresh/only-export-components
export function useAuth() {
  return useContext(AuthContext);
}