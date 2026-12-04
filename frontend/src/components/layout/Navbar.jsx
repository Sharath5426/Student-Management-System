import { useLocation, useNavigate } from "react-router-dom";

function Navbar() {
    const navigate = useNavigate();
    const location = useLocation();
    const pageTitle = location.pathname.startsWith("/students")
        ? "Student management"
        : "Dashboard";

    const handleLogout = () => {
        localStorage.removeItem("token");
        navigate("/", { replace: true });
    };

    return (
        <header className="topbar">
            <div>
                <span className="topbar-eyebrow">ADMINISTRATION</span>
                <h1 className="topbar-title">{pageTitle}</h1>
            </div>
            <div className="topbar-actions">
                <div className="user-chip">
                    <span className="user-avatar" aria-hidden="true">A</span>
                    <span className="user-name">Administrator</span>
                </div>
                <button className="button button--quiet" onClick={handleLogout}>
                    Sign out
                </button>
            </div>
        </header>
    );
}

export default Navbar;