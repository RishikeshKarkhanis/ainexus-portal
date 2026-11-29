import { apiRequest } from "../lib/api";

// Register a new user
export async function registerUser(userData) {
  return apiRequest("/api/auth/register", {
    method: "POST",
    body: JSON.stringify(userData),
  });
}

// Login an existing user
// Step 1: Validate credentials and request login OTP
export async function loginUser(credentials) {
  return apiRequest("/api/auth/login", {
    method: "POST",
    body: JSON.stringify(credentials),
  });
}

// Step 2: Verify login OTP and save authentication details
export async function verifyLoginOtp(email, otp) {
  const data = await apiRequest("/api/auth/verify-login-otp", {
    method: "POST",
    body: JSON.stringify({ email, otp }),
  });

  // Save token ONLY after successful OTP verification
  localStorage.setItem("authToken", data.token);

  const userData = {
    userId: data.userId,
    name: data.name,
    email: data.email,
    isAdmin: data.isAdmin === true,
  };

  localStorage.setItem("authUser", JSON.stringify(userData));

  return data;
}

// Logout the current user
export function logoutUser() {
  localStorage.removeItem("authToken");
  localStorage.removeItem("authUser");
}

// Get currently logged-in user
export function getCurrentUser() {
  try {
    const user = localStorage.getItem("authUser");
    return user ? JSON.parse(user) : null;
  } catch {
    localStorage.removeItem("authUser");
    return null;
  }
}

// Check whether a user is logged in
export function isAuthenticated() {
  return Boolean(localStorage.getItem("authToken"));
}
