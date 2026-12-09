
import React, { useState } from "react";
import "./auth.css";

const API_URL = "http://localhost:8081";

export default function Login({ onRegisterClick, onLoginSuccess }) {
    const [form, setForm] = useState({
        email: "",
        password: ""
    });

    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);

    function handleChange(e) {
        setForm({ ...form, [e.target.name]: e.target.value });
    }

    async function handleSubmit(e) {
        e.preventDefault();
        setError("");
        setLoading(true);

        try {
            const response = await fetch(`${API_URL}/auth/login`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(form)
            });

            const data = await response.json().catch(() => ({}));

            if (!response.ok) {
                throw new Error(
                    data.message || data.error || "Invalid email or password."
                );
            }

            if (!data.token) {
                throw new Error("Login response did not contain an access token.");
            }

            sessionStorage.setItem("accessToken", data.token);
            sessionStorage.setItem("tokenType", data.tokenType || "Bearer");
            sessionStorage.setItem("user", JSON.stringify({
                userId: data.userId,
                name: data.name,
                role: data.role
            }));

            onLoginSuccess(data);
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    }

    return (
        <div className="auth-page">
            <div className="auth-card">
                <div className="auth-brand">
                    <span className="auth-brand-icon">✦</span>
                    <span>Schedule Reminder</span>
                </div>

                <div className="auth-heading">
                    <p className="auth-eyebrow">WELCOME BACK</p>
                    <h1>Good to see you again.</h1>
                    <p>Log in and get back to organizing your day.</p>
                </div>

                <form onSubmit={handleSubmit} className="auth-form">
                    <label htmlFor="login-email">Email address</label>
                    <input
                        id="login-email"
                        name="email"
                        type="email"
                        placeholder="you@example.com"
                        value={form.email}
                        onChange={handleChange}
                        required
                    />

                    <label htmlFor="login-password">Password</label>
                    <input
                        id="login-password"
                        name="password"
                        type="password"
                        placeholder="Enter your password"
                        value={form.password}
                        onChange={handleChange}
                        required
                    />

                    {error && <p className="auth-error">{error}</p>}

                    <button className="auth-button" type="submit" disabled={loading}>
                        {loading ? "Logging in..." : "Log in"}
                    </button>
                </form>

                <p className="auth-switch">
                    Don't have an account?{" "}
                    <button type="button" onClick={onRegisterClick}>
                        Create an account
                    </button>
                </p>
            </div>
        </div>
    );
}
