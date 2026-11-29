import { createContext, useContext, useEffect, useState } from "react";
import { loginUser, verifyLoginOtp, registerUser, logoutUser, getCurrentUser } from "../services/auth";

const AuthContext = createContext(null);

function isJwtExpired(token) {
  try {
    const payload = JSON.parse(atob(token.split(".")[1].replace(/-/g, "+").replace(/_/g, "/")));

    return !payload.exp || Date.now() >= payload.exp * 1000;
  } catch {
    return true;
  }
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  // Restore only a valid, unexpired session
  useEffect(() => {
    const token = localStorage.getItem("authToken");
    const currentUser = getCurrentUser();

    if (token && currentUser && !isJwtExpired(token)) {
      setUser({
        userId: currentUser.userId,
        name: currentUser.name,
        email: currentUser.email,
        isAdmin: currentUser.isAdmin === true,
      });
    } else {
      logoutUser();
    }

    setLoading(false);
  }, []);

  // Automatically log out when JWT expires
  useEffect(() => {
    if (!user) return;

    const token = localStorage.getItem("authToken");

    if (!token || isJwtExpired(token)) {
      logoutUser();
      setUser(null);
      return;
    }

    const payload = JSON.parse(atob(token.split(".")[1].replace(/-/g, "+").replace(/_/g, "/")));

    const remainingTime = payload.exp * 1000 - Date.now();

    const timeout = setTimeout(() => {
      logoutUser();
      setUser(null);
    }, remainingTime);

    // Listen for expiry detected by API requests
    const handleSessionExpired = () => {
      logoutUser();
      setUser(null);
    };

    window.addEventListener("auth:expired", handleSessionExpired);

    return () => {
      clearTimeout(timeout);
      window.removeEventListener("auth:expired", handleSessionExpired);
    };
  }, [user]);

  // Login - first step: credentials and OTP request
  const login = async (credentials) => {
    return await loginUser(credentials);
  };

  // Verify login OTP - second step
  const verifyLogin = async (email, otp) => {
    const data = await verifyLoginOtp(email, otp);

    const userData = {
      userId: data.userId,
      name: data.name,
      email: data.email,
      isAdmin: data.isAdmin === true,
    };

    setUser(userData);

    return data;
  };

  // Register
  const register = async (userData) => {
    return registerUser(userData);
  };

  // Logout
  const logout = () => {
    logoutUser();
    setUser(null);
  };

  const value = {
    user,
    loading,
    isAuthenticated: Boolean(user),
    login,
    verifyLogin,
    register,
    logout,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);

  if (!context) {
    throw new Error("useAuth must be used inside AuthProvider");
  }

  return context;
}
