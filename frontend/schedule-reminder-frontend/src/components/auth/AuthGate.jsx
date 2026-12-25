
import { useState } from "react";
import Login from "./Login";
import Register from "./Register";

export default function AuthGate({ children }) {
    const [page, setPage] = useState("login");
    const [authenticated, setAuthenticated] = useState(
        Boolean(sessionStorage.getItem("accessToken"))
    );

    function handleLoginSuccess() {
        setAuthenticated(true);
    }

    function handleLogout() {
        sessionStorage.removeItem("accessToken");
        sessionStorage.removeItem("tokenType");
        sessionStorage.removeItem("user");
        setAuthenticated(false);
        setPage("login");
    }

    if (authenticated) {
        return children({
            onLogout: handleLogout
        });
    }

    if (page === "register") {
        return (
            <Register
                onLoginClick={() => setPage("login")}
            />
        );
    }

    return (
        <Login
            onRegisterClick={() => setPage("register")}
            onLoginSuccess={handleLoginSuccess}
        />
    );
}
