import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import Button from "../components/common/Button";
import Notice from "../components/common/Notice";
import api, { getApiErrorMessage } from "../services/api";

function Login() {
    const navigate = useNavigate();
    const [username, setUsername] = useState("");
    const [password, setPassword] = useState("");
    const [loading, setLoading] = useState(false);
    const [errorMessage, setErrorMessage] = useState("");

    useEffect(() => {
        if (localStorage.getItem("token")) {
            navigate("/dashboard", { replace: true });
        }
    }, [navigate]);

    const handleLogin = async (e) => {
        e.preventDefault();
        setLoading(true);
        setErrorMessage("");

        try {
            const response = await api.post("/auth/login", {
                username: username.trim(),
                password
            });

            const token = response.data?.token;
            if (typeof token !== "string" || token.length === 0) {
                throw new Error("The server did not return an authentication token.");
            }
            localStorage.setItem("token", token);
            navigate("/dashboard", { replace: true });
        } catch (error) {
            setErrorMessage(
                getApiErrorMessage(error, "Unable to sign in. Check the server connection.")
            );
        } finally {
            setLoading(false);
        }
    };

    return (
        <main className="login-page">
            <section className="login-panel">
                <div className="login-brand">
                    <span className="brand-mark" aria-hidden="true">S</span>
                    <span>CampusFlow</span>
                </div>
                <div className="login-copy">
                    <span className="login-kicker">STUDENT MANAGEMENT</span>
                    <h1>Better oversight.<br />Stronger outcomes.</h1>
                    <p>
                        A clear, secure workspace for managing student records
                        and keeping your campus operations moving.
                    </p>
                    <div className="login-decoration" aria-hidden="true">
                        <span /><span /><span />
                    </div>
                </div>
                <p className="login-panel-footer">Secure administrator access</p>
            </section>

            <section className="login-form-panel">
                <div className="login-form-wrap">
                    <div className="login-mobile-brand">
                        <span className="brand-mark" aria-hidden="true">S</span>
                        <strong>CampusFlow</strong>
                    </div>
                    <span className="form-eyebrow">ADMIN PORTAL</span>
                    <h2>Welcome back</h2>
                    <p className="form-intro">Sign in to manage your student records.</p>

                    <form onSubmit={handleLogin} className="login-form">
                        <div className="field">
                            <label className="field-label" htmlFor="username">Username</label>
                            <input
                                id="username"
                                className="field-input"
                                type="text"
                                autoComplete="username"
                                required
                                value={username}
                                onChange={(e) => setUsername(e.target.value)}
                                placeholder="Enter your username"
                            />
                        </div>
                        <div className="field">
                            <label className="field-label" htmlFor="password">Password</label>
                            <input
                                id="password"
                                className="field-input"
                                type="password"
                                autoComplete="current-password"
                                required
                                value={password}
                                onChange={(e) => setPassword(e.target.value)}
                                placeholder="Enter your password"
                            />
                        </div>
                        {errorMessage && <Notice>{errorMessage}</Notice>}
                        <Button type="submit" loading={loading} className="login-submit">
                            Sign in
                        </Button>
                    </form>
                    <p className="login-security-note">
                        <span aria-hidden="true">●</span>
                        Your session is protected with secure authentication.
                    </p>
                </div>
            </section>
        </main>
    );
}

export default Login;