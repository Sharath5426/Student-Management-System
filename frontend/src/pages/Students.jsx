import { useEffect, useState } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import Button from "../components/common/Button";
import Loader from "../components/common/Loader";
import Notice from "../components/common/Notice";
import api, { getApiErrorMessage } from "../services/api";

const emptyFilters = { keyword: "", department: "", semester: "" };

function Students() {
    const navigate = useNavigate();
    const location = useLocation();
    const [students, setStudents] = useState([]);
    const [filters, setFilters] = useState(emptyFilters);
    const [searchText, setSearchText] = useState("");
    const [page, setPage] = useState(0);
    const [pageSize, setPageSize] = useState(10);
    const [sortBy, setSortBy] = useState("id");
    const [sortDir, setSortDir] = useState("desc");
    const [hasNextPage, setHasNextPage] = useState(false);
    const [loading, setLoading] = useState(true);
    const [errorMessage, setErrorMessage] = useState("");
    const [notice, setNotice] = useState(() => location.state?.notice || null);
    const [refreshKey, setRefreshKey] = useState(0);

    useEffect(() => {
        if (location.state?.notice) {
            navigate(location.pathname, { replace: true, state: null });
        }
    }, [location.pathname, location.state, navigate]);

    useEffect(() => {
        let cancelled = false;
        const params = {
            page,
            size: pageSize,
            sortBy,
            sortDir,
            ...(filters.keyword ? { keyword: filters.keyword } : {}),
            ...(filters.department ? { department: filters.department } : {}),
            ...(filters.semester ? { semester: filters.semester } : {})
        };

        Promise.all([
            api.get("/students/page", { params }),
            api.get("/students/page", { params: { ...params, page: page + 1 } })
        ])
            .then(([response, nextResponse]) => {
                if (cancelled) {
                    return;
                }
                const nextStudents = response.data?.data || [];
                if (page > 0 && nextStudents.length === 0) {
                    setPage((current) => Math.max(0, current - 1));
                    return;
                }
                setStudents(nextStudents);
                setHasNextPage((nextResponse.data?.data || []).length > 0);
            })
            .catch((error) => {
                if (!cancelled) {
                    setStudents([]);
                    setErrorMessage(
                        getApiErrorMessage(error, "Unable to load student records.")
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
    }, [filters, page, pageSize, refreshKey, sortBy, sortDir]);

    const submitSearch = (event) => {
        event.preventDefault();
        const keyword = searchText.trim();
        if (keyword !== filters.keyword) {
            setLoading(true);
            setErrorMessage("");
        }
        setPage(0);
        setFilters((current) => ({ ...current, keyword }));
    };

    const updateFilter = (name, value) => {
        if (filters[name] !== value) {
            setLoading(true);
            setErrorMessage("");
        }
        setPage(0);
        setFilters((current) => ({ ...current, [name]: value }));
    };

    const clearFilters = () => {
        if (!hasFilters && !searchText) {
            return;
        }
        setLoading(true);
        setErrorMessage("");
        setSearchText("");
        setFilters(emptyFilters);
        setPage(0);
    };

    const handleDelete = async (student) => {
        if (!window.confirm(`Delete ${student.firstName} ${student.lastName}? This cannot be undone.`)) {
            return;
        }

        setErrorMessage("");
        try {
            await api.delete(`/students/${student.id}`);
            setNotice({ variant: "success", message: "Student deleted successfully." });
            setLoading(true);
            setRefreshKey((current) => current + 1);
        } catch (error) {
            setErrorMessage(
                getApiErrorMessage(error, "Unable to delete this student.")
            );
        }
    };

    const hasFilters = Object.values(filters).some(Boolean);

    return (
        <section>
            <div className="page-heading">
                <div>
                    <span className="page-eyebrow">DIRECTORY</span>
                    <h2>Students</h2>
                    <p>Search, review, and manage student records.</p>
                </div>
                <Link className="button button--primary" to="/students/add">
                    <span aria-hidden="true">＋</span> Add student
                </Link>
            </div>

            {notice && (
                <Notice variant={notice.variant} onDismiss={() => setNotice(null)}>
                    {notice.message}
                </Notice>
            )}
            {errorMessage && <Notice>{errorMessage}</Notice>}

            <section className="panel filter-panel" aria-label="Student search and filters">
                <div className="filter-grid">
                    <form onSubmit={submitSearch}>
                        <label className="field">
                            <span className="field-label">Search by first name</span>
                            <span className="search-control">
                                <input
                                    className="field-input"
                                    type="search"
                                    value={searchText}
                                    onChange={(event) => setSearchText(event.target.value)}
                                    placeholder="Type a student name..."
                                    aria-label="Search by first name"
                                />
                                <Button type="submit">Search</Button>
                            </span>
                        </label>
                    </form>

                    <label className="field">
                        <span className="field-label">Department</span>
                        <input
                            className="field-input"
                            type="search"
                            value={filters.department}
                            onChange={(event) => updateFilter("department", event.target.value)}
                            placeholder="Any department"
                            aria-label="Filter by department"
                        />
                    </label>

                    <label className="field">
                        <span className="field-label">Semester</span>
                        <select
                            className="field-select"
                            value={filters.semester}
                            onChange={(event) => updateFilter("semester", event.target.value)}
                            aria-label="Filter by semester"
                        >
                            <option value="">All semesters</option>
                            {[1, 2, 3, 4, 5, 6, 7, 8].map((semester) => (
                                <option key={semester} value={semester}>
                                    Semester {semester}
                                </option>
                            ))}
                        </select>
                    </label>

                    <div className="filter-actions">
                        <Button type="button" variant="secondary" onClick={clearFilters}>
                            Clear
                        </Button>
                    </div>
                </div>

                <div className="filter-secondary">
                    <label className="field">
                        <span className="field-label">Sort by</span>
                        <select
                            className="field-select"
                            value={sortBy}
                            onChange={(event) => {
                                if (event.target.value !== sortBy) {
                                    setLoading(true);
                                    setErrorMessage("");
                                    setSortBy(event.target.value);
                                }
                                setPage(0);
                            }}
                        >
                            <option value="id">Student ID</option>
                            <option value="firstName">First name</option>
                            <option value="lastName">Last name</option>
                            <option value="email">Email</option>
                            <option value="department">Department</option>
                            <option value="semester">Semester</option>
                        </select>
                    </label>
                    <label className="field">
                        <span className="field-label">Direction</span>
                        <select
                            className="field-select"
                            value={sortDir}
                            onChange={(event) => {
                                if (event.target.value !== sortDir) {
                                    setLoading(true);
                                    setErrorMessage("");
                                    setSortDir(event.target.value);
                                }
                                setPage(0);
                            }}
                        >
                            <option value="asc">Ascending</option>
                            <option value="desc">Descending</option>
                        </select>
                    </label>
                    <label className="field">
                        <span className="field-label">Rows per page</span>
                        <select
                            className="field-select"
                            value={pageSize}
                            onChange={(event) => {
                                const nextPageSize = Number(event.target.value);
                                if (nextPageSize !== pageSize) {
                                    setLoading(true);
                                    setErrorMessage("");
                                    setPageSize(nextPageSize);
                                }
                                setPage(0);
                            }}
                        >
                            {[5, 10, 20, 50].map((size) => (
                                <option key={size} value={size}>{size} rows</option>
                            ))}
                        </select>
                    </label>
                </div>
            </section>

            <section className="panel students-panel" aria-label="Student results">
                <div className="panel-heading">
                    <div>
                        <h3>Student directory</h3>
                        <p>
                            {loading
                                ? "Loading records..."
                                : `${students.length} record${students.length === 1 ? "" : "s"} on this page`}
                        </p>
                    </div>
                    {hasFilters && <span className="tag">Filters applied</span>}
                </div>

                {loading ? (
                    <Loader label="Loading student records..." />
                ) : students.length === 0 ? (
                    <div className="empty-state">
                        <span className="empty-icon" aria-hidden="true">⌕</span>
                        <h4>
                            {errorMessage
                                ? "Student records unavailable"
                                : hasFilters
                                    ? "No matching students"
                                    : "No student records yet"}
                        </h4>
                        <p>
                            {errorMessage
                                ? "Please check your connection and try again."
                                : hasFilters
                                ? "Try adjusting or clearing your search and filters."
                                : "Create a student record to get started."}
                        </p>
                        {errorMessage ? (
                            <Button
                                type="button"
                                onClick={() => {
                                    setLoading(true);
                                    setErrorMessage("");
                                    setRefreshKey((current) => current + 1);
                                }}
                            >
                                Try again
                            </Button>
                        ) : hasFilters ? (
                            <Button type="button" variant="secondary" onClick={clearFilters}>
                                Clear filters
                            </Button>
                        ) : (
                            <Link className="button button--primary" to="/students/add">
                                Add first student
                            </Link>
                        )}
                    </div>
                ) : (
                    <div className="table-scroll">
                        <table className="data-table">
                            <thead>
                                <tr>
                                    <th>ID</th>
                                    <th>Student</th>
                                    <th>Contact</th>
                                    <th>Department</th>
                                    <th>Semester</th>
                                    <th className="actions-heading">Actions</th>
                                </tr>
                            </thead>
                            <tbody>
                                {students.map((student) => (
                                    <tr key={student.id}>
                                        <td><span className="student-id">#{student.id}</span></td>
                                        <td>
                                            <strong>{student.firstName} {student.lastName}</strong>
                                        </td>
                                        <td>
                                            <span>{student.email}</span>
                                            <small>{student.phoneNumber}</small>
                                        </td>
                                        <td><span className="tag">{student.department}</span></td>
                                        <td>Semester {student.semester}</td>
                                        <td>
                                            <div className="table-actions">
                                                <Button
                                                    type="button"
                                                    variant="secondary"
                                                    className="table-action"
                                                    onClick={() => navigate(`/students/edit/${student.id}`)}
                                                >
                                                    Edit
                                                </Button>
                                                <Button
                                                    type="button"
                                                    variant="danger"
                                                    className="table-action"
                                                    onClick={() => handleDelete(student)}
                                                >
                                                    Delete
                                                </Button>
                                            </div>
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>
                )}

                {!loading && students.length > 0 && (
                    <div className="pagination-bar">
                        <span>Page {page + 1}</span>
                        <div className="pagination-actions">
                            <Button
                                type="button"
                                variant="secondary"
                                disabled={page === 0}
                                onClick={() => {
                                    setLoading(true);
                                    setPage((current) => Math.max(0, current - 1));
                                }}
                            >
                                Previous
                            </Button>
                            <Button
                                type="button"
                                disabled={!hasNextPage}
                                onClick={() => {
                                    setLoading(true);
                                    setPage((current) => current + 1);
                                }}
                            >
                                Next
                            </Button>
                        </div>
                    </div>
                )}
            </section>
        </section>
    );
}

export default Students;
