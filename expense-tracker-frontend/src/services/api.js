// So later:

// fetch(`${API_URL}/api/expenses`)

// instead of repeatedly writing:

// fetch("http://localhost:8080/api/expenses")



// const API_URL = "http://localhost:8080";

const API_URL = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080";


export async function apiFetch(url, options = {}) {

    const token = localStorage.getItem("token");

    const response = await fetch(
        `${API_URL}${url}`,
        {
            ...options,
            headers: {
                ...options.headers,
                "Content-Type": "application/json",
                ...(token && {
                    Authorization: `Bearer ${token}`
                })
            }
        }
    );

    // 🔴 AUTO-LOGOUT: If server says token is expired / unauthorized
    if (response.status === 401 || response.status === 403) {
        // 1. Remove the dead token
        localStorage.removeItem("token");
        // 2. Redirect to login page immediately
        window.location.href = "/login";
        return response;
    }
    return response;
}

export default API_URL;


// You cannot directly call useAuth() or logout() inside api.js because of one of React's fundamental rules: The Rules of Hooks.

// 1. The Rule: Hooks Only Work Inside React Components

// React
//   ↓
// apiFetch("/api/expenses")
//   ↓
// get token from localStorage
//   ↓
// Authorization: Bearer <token>
//   ↓
// Spring Security
//   ↓
// JwtAuthenticationFilter
//   ↓
// User authenticated
//   ↓
// ExpenseController