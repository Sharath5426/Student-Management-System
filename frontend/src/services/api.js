import axios from "axios";

const apiBaseUrl = import.meta.env.VITE_API_BASE_URL
    || (import.meta.env.DEV ? "http://localhost:8080" : "");

if (!apiBaseUrl) {
    throw new Error("VITE_API_BASE_URL must be set for production builds.");
}

const api = axios.create({
    baseURL: apiBaseUrl,
    headers: {
        "Content-Type": "application/json",
    },
});

api.interceptors.request.use(
    (config) => {

        const token = localStorage.getItem("token");

        if (token) {
            config.headers.Authorization = `Bearer ${token}`;
        }

        return config;
    },

    (error) => {
        return Promise.reject(error);
    }
);

api.interceptors.response.use(
    (response) => response,
    (error) => {
        if (error.response?.status === 401 &&
            !error.config?.url?.startsWith("/auth/login")) {
            localStorage.removeItem("token");
            window.location.assign("/");
        }

        return Promise.reject(error);
    }
);

export function getApiErrorMessage(error, fallback) {
    const data = error.response?.data;

    if (typeof data?.message === "string") {
        return data.message;
    }

    if (data && typeof data === "object") {
        const validationMessage = Object.values(data).find(
            (value) => typeof value === "string"
        );

        if (validationMessage) {
            return validationMessage;
        }
    }

    return fallback;
}

export default api;