import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import Loader from "../components/common/Loader";
import Notice from "../components/common/Notice";
import api, { getApiErrorMessage } from "../services/api";

function Dashboard() {
    const [students, setStudents] = useState([]);
    const [loading, setLoading] = useState(true);
    const [errorMessage, setErrorMessage] = useState("");

    useEffect(() => {
        let cancelled = false;

        api.get("/students")
            .then((response) => {
                if (!cancelled) {
                    setStudents(response.data?.data || []);
                }
            })
            .catch((error) => {
                if (!cancelled) {
                    setErrorMessage(
                        getApiErrorMessage(error, "Could not load dashboard statistics.")
                    );
                }
            })
            .finally(() => {
                if (!cancelled) {
                    setLoading(false);
                }
            });

        return () => {
            cancelled = true;
        };
    }, []);

    const departments = new Set(students.map((student) => student.department).filter(Boolean));
    const semesters = new Set(students.map((student) => student.semester).filter(Boolean));
    const recentStudents = [...students]
        .sort((left, right) => (right.id || 0) - (left.id || 0))
        .slice(0, 5);

    return (
        <section>
            <div className="page-heading">
                <div>
                    <span className="page-eyebrow">OVERVIEW</span>
                    <h2>Good to see you</h2>
                    <p>Here is a snapshot of your student records.</p>
                </div>
                <Link className="button button--primary" to="/students/add">
                    Add student
                </Link>
            </div>

            {errorMessage && <Notice>{errorMessage}</Notice>}

            <div className="stats-grid">
                <article className="stat-card">
                    <span className="stat-icon stat-icon--blue" aria-hidden="true">♧</span>
                    <div>
                        <p className="stat-label">Total students</p>
                        <strong className="stat-value">{loading ? "—" : students.length}</strong>
                        <span className="stat-caption">Student records</span>
                    </div>
                </article>
                <article className="stat-card">
                    <span className="stat-icon stat-icon--violet" aria-hidden="true">▦</span>
                    <div>
                        <p className="stat-label">Departments</p>
                        <strong className="stat-value">{loading ? "—" : departments.size}</strong>
                        <span className="stat-caption">Represented in records</span>
                    </div>
                </article>
                <article className="stat-card">
                    <span className="stat-icon stat-icon--green" aria-hidden="true">◷</span>
                    <div>
                        <p className="stat-label">Semesters</p>
                        <strong className="stat-value">{loading ? "—" : semesters.size}</strong>
                        <span className="stat-caption">With active students</span>
                    </div>
                </article>
            </div>

            <section className="panel recent-panel">
                <div className="panel-heading">
                    <div>
                        <h3>Student records</h3>
                        <p>Recently added by record ID</p>
                    </div>
                    <Link className="text-link" to="/students">View all students</Link>
                </div>

                {loading ? (
                    <Loader label="Loading student records..." />
                ) : recentStudents.length === 0 ? (
                    <div className="empty-state">
                        <span className="empty-icon" aria-hidden="true">＋</span>
                        <h4>No student records yet</h4>
                        <p>Add your first student to see activity here.</p>
                        <Link className="button button--primary" to="/students/add">
                            Add first student
                        </Link>
                    </div>
                ) : (
                    <div className="table-scroll">
                        <table className="data-table">
                            <thead>
                                <tr>
                                    <th>Student</th>
                                    <th>Email</th>
                                    <th>Department</th>
                                    <th>Semester</th>
                                </tr>
                            </thead>
                            <tbody>
                                {recentStudents.map((student) => (
                                    <tr key={student.id}>
                                        <td>
                                            <strong>{student.firstName} {student.lastName}</strong>
                                            <small>Student #{student.id}</small>
                                        </td>
                                        <td>{student.email}</td>
                                        <td><span className="tag">{student.department}</span></td>
                                        <td>Semester {student.semester}</td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>
                )}
            </section>
        </section>
    );
}

export default Dashboard;