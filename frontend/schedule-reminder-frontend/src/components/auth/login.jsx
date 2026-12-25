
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

export default function Login({ onRegisterClick, onLoginSuccess }) {
    const [form, setForm] = useState({
        email: "",
        password: ""
    });

    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);
    const [showDemo, setShowDemo] = useState(false);
    const [copiedCredential, setCopiedCredential] = useState("");

    async function copyDemoCredential(value, label) {
        try {
            await navigator.clipboard.writeText(value);
            setCopiedCredential(label);
            window.setTimeout(() => setCopiedCredential(""), 1800);
        } catch {
            setError("Clipboard access is unavailable. Please select and copy the credential.");
        }
    }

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
        setLoading(true);

        try {
            const response = await fetch(`${API_URL}/auth/login`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(form)
            });

            const result = await response.json().catch(() => ({}));

            if (!response.ok) {
                throw new Error(
                    getErrorMessage(
                        result,
                        "Unable to log in. Please try again."
                    )
                );
            }

            // Backend wraps the actual login data inside "data".
            const authData = result.data;

            if (!authData?.token) {
                throw new Error(
                    "Login succeeded, but the server did not return an access token."
                );
            }

            // App handles storing the token and updating authentication state.
            onLoginSuccess(authData);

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
                    <p className="auth-eyebrow">WELCOME BACK</p>
                    <h1>Good to see you again.</h1>
                    <p>Log in and get back to organizing your day.</p>
                </div>

                <form onSubmit={handleSubmit} className="auth-form">

                    <label htmlFor="login-email">
                        Email address
                    </label>

                    <input
                        id="login-email"
                        name="email"
                        type="email"
                        placeholder="you@example.com"
                        value={form.email}
                        onChange={handleChange}
                        autoComplete="email"
                        required
                    />

                    <label htmlFor="login-password">
                        Password
                    </label>

                    <input
                        id="login-password"
                        name="password"
                        type="password"
                        placeholder="Enter your password"
                        value={form.password}
                        onChange={handleChange}
                        autoComplete="current-password"
                        required
                    />

                    {error && (
                        <p className="auth-error" role="alert">
                            {error}
                        </p>
                    )}

                    <button
                        className="auth-button"
                        type="submit"
                        disabled={loading}
                    >
                        {loading ? "Logging in..." : "Log in"}
                    </button>

                </form>

                <section className="recruiter-demo" aria-label="Recruiter admin demo access">
                    <div className="recruiter-demo-top">
                        <span className="recruiter-demo-icon">✦</span>
                        <span className="recruiter-demo-tag">RECRUITER ACCESS</span>
                    </div>

                    <h2>Explore the Admin Dashboard</h2>
                    <p>
                        Want to see the account management features? Sign in with the demo admin account.
                    </p>

                    <button
                        type="button"
                        className="recruiter-demo-toggle"
                        onClick={() => setShowDemo(value => !value)}
                        aria-expanded={showDemo}
                    >
                        {showDemo ? "Hide demo credentials" : "Reveal demo credentials"}
                        <span>{showDemo ? "↑" : "↓"}</span>
                    </button>

                    {showDemo && (
                        <div className="recruiter-demo-credentials">
                            <div className="recruiter-credential">
                                <div>
                                    <small>EMAIL</small>
                                    <strong>admin.demo.scheduler@gmail.com</strong>
                                </div>
                                <button
                                    type="button"
                                    onClick={() => copyDemoCredential("admin.demo.scheduler@gmail.com", "email")}
                                >
                                    {copiedCredential === "email" ? "Copied!" : "Copy"}
                                </button>
                            </div>

                            <div className="recruiter-credential">
                                <div>
                                    <small>PASSWORD</small>
                                    <strong>RecruiterDemo@2026</strong>
                                </div>
                                <button
                                    type="button"
                                    onClick={() => copyDemoCredential("RecruiterDemo@2026", "password")}
                                >
                                    {copiedCredential === "password" ? "Copied!" : "Copy"}
                                </button>
                            </div>

                            <small className="recruiter-demo-note">
                                Demo account · Admin dashboard · User management
                            </small>
                        </div>
                    )}
                </section>

                <p className="auth-switch">
                    Don't have an account?{" "}
                    <button
                        type="button"
                        onClick={onRegisterClick}
                        disabled={loading}
                    >
                        Create an account
                    </button>
                </p>

            </div>
        </div>
    );
}
