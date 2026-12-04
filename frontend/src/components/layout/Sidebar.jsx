import { NavLink } from "react-router-dom";

function Sidebar() {
    return (
        <aside className="sidebar">
            <NavLink className="sidebar-brand" to="/dashboard">
                <span className="brand-mark" aria-hidden="true">S</span>
                <span>
                    <strong>CampusFlow</strong>
                    <small>STUDENT ADMIN</small>
                </span>
            </NavLink>

            <p className="sidebar-label">WORKSPACE</p>
            <nav className="sidebar-nav" aria-label="Main navigation">
                <NavLink
                    className={({ isActive }) =>
                        `sidebar-link ${isActive ? "sidebar-link--active" : ""}`
                    }
                    to="/dashboard"
                >
                    <span className="sidebar-icon" aria-hidden="true">▦</span>
                    Overview
                </NavLink>
                <NavLink
                    className={({ isActive }) =>
                        `sidebar-link ${isActive ? "sidebar-link--active" : ""}`
                    }
                    to="/students"
                >
                    <span className="sidebar-icon" aria-hidden="true">♧</span>
                    Students
                </NavLink>
            </nav>

            <div className="sidebar-footer">
                <span className="sidebar-status-dot" />
                <span>Administration portal</span>
            </div>
        </aside>
    );
}

export default Sidebar;