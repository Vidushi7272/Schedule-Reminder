
import React, { useState } from "react";
import "./auth.css";

const API_URL = "https://schedule-reminder-production-91748ffc.up.railway.app";

function getErrorMessage(data, fallback) {
    if (data?.message) return data.message;
    if (data?.error) return data.error;

    if (data?.validationErrors) {
        return Object.values(data.validationErrors).join(" ");
    }

    return fallback;
}

export default function Register({ onLoginClick }) {
    const [form, setForm] = useState({
        name: "",
        email: "",
        password: "",
        confirmPassword: ""
    });

    const [error, setError] = useState("");
    const [success, setSuccess] = useState("");
    const [loading, setLoading] = useState(false);

    function handleChange(e) {
        setForm({
            ...form,
            [e.target.name]: e.target.value
        });

        setError("");
    }

    async function handleSubmit(e) {
        e.preventDefault();

        setError("");
        setSuccess("");

        if (form.password !== form.confirmPassword) {
            setError("Passwords do not match.");
            return;
        }

        if (form.password.length < 8 || form.password.length > 64) {
            setError("Password must contain 8–64 characters.");
            return;
        }

        setLoading(true);

        try {
            const response = await fetch(`${API_URL}/auth/register`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    name: form.name,
                    email: form.email,
                    password: form.password
                })
            });

            const result = await response.json().catch(() => ({}));

            if (!response.ok) {
                throw new Error(
                    getErrorMessage(
                        result,
                        "Registration failed. Please try again."
                    )
                );
            }

            setSuccess(
                result.message || "Account created successfully! Redirecting to login..."
            );

            setForm({
                name: "",
                email: "",
                password: "",
                confirmPassword: ""
            });

            // Return to login after showing the success message.
            setTimeout(() => {
                onLoginClick();
            }, 1500);

        } catch (err) {
            setError(
                err instanceof TypeError
                    ? "Cannot connect to the server. Please check your connection and try again."
                    : err.message
            );
        } finally {
            setLoading(false);
        }
    }

    return (
        <div className="auth-page">
            <div className="auth-card">

                <div className="auth-brand">
                    <span>Schedule Reminder</span>
                </div>

                <div className="auth-heading">
                    <p className="auth-eyebrow">GET STARTED</p>
                    <h1>Create your account</h1>
                    <p>Make space for what matters. Organize your day.</p>
                </div>

                <form onSubmit={handleSubmit} className="auth-form">

                    <label htmlFor="register-name">
                        Full name
                    </label>

                    <input
                        id="register-name"
                        name="name"
                        type="text"
                        placeholder="Your name"
                        value={form.name}
                        onChange={handleChange}
                        minLength={4}
                        maxLength={20}
                        autoComplete="name"
                        required
                    />

                    <label htmlFor="register-email">
                        Email address
                    </label>

                    <input
                        id="register-email"
                        name="email"
                        type="email"
                        placeholder="you@example.com"
                        value={form.email}
                        onChange={handleChange}
                        autoComplete="email"
                        required
                    />

                    <label htmlFor="register-password">
                        Password
                    </label>

                    <input
                        id="register-password"
                        name="password"
                        type="password"
                        placeholder="Create a password"
                        value={form.password}
                        onChange={handleChange}
                        minLength={8}
                        maxLength={64}
                        autoComplete="new-password"
                        required
                    />
                    <small className="auth-password-hint">
                        Use at least 8 characters. No uppercase, number, or special character requirement.
                    </small>

                    <label htmlFor="confirm-password">
                        Confirm password
                    </label>

                    <input
                        id="confirm-password"
                        name="confirmPassword"
                        type="password"
                        placeholder="Enter your password again"
                        value={form.confirmPassword}
                        onChange={handleChange}
                        autoComplete="new-password"
                        required
                    />

                    {error && (
                        <p className="auth-error" role="alert">
                            {error}
                        </p>
                    )}

                    {success && (
                        <p className="auth-success" role="status">
                            {success}
                        </p>
                    )}

                    <button
                        className="auth-button"
                        type="submit"
                        disabled={loading || Boolean(success)}
                    >
                        {loading ? "Creating account..." : "Create account"}
                    </button>

                </form>

                <p className="auth-switch">
                    Already have an account?{" "}
                    <button
                        type="button"
                        onClick={onLoginClick}
                        disabled={loading}
                    >
                        Log in
                    </button>
                </p>

            </div>
        </div>
    );
}
