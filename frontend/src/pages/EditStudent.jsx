import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import Button from "../components/common/Button";
import Loader from "../components/common/Loader";
import Notice from "../components/common/Notice";
import StudentForm from "../components/students/StudentForm";
import api, { getApiErrorMessage } from "../services/api";

function EditStudent() {
    const { id } = useParams();
    const navigate = useNavigate();
    const [student, setStudent] = useState(null);
    const [loading, setLoading] = useState(true);
    const [submitting, setSubmitting] = useState(false);
    const [errorMessage, setErrorMessage] = useState("");

    useEffect(() => {
        let cancelled = false;

        api.get(`/students/${id}`)
            .then((response) => {
                if (!cancelled) {
                    setStudent(response.data?.data || null);
                }
            })
            .catch((error) => {
                if (!cancelled) {
                    setErrorMessage(
                        getApiErrorMessage(error, "Unable to load this student.")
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
    }, [id]);

    const handleChange = (event) => {
        const { name, value } = event.target;
        setStudent((current) => ({ ...current, [name]: value }));
    };

    const handleSubmit = async (event) => {
        event.preventDefault();
        setSubmitting(true);
        setErrorMessage("");

        try {
            await api.put(`/students/${id}`, {
                ...student,
                semester: Number(student.semester)
            });
            navigate("/students", {
                state: { notice: { variant: "success", message: "Student updated successfully." } }
            });
        } catch (error) {
            setErrorMessage(
                getApiErrorMessage(error, "Unable to update this student. Please try again.")
            );
        } finally {
            setSubmitting(false);
        }
    };

    if (loading) {
        return <Loader label="Loading student details..." />;
    }

    return (
        <section>
            <div className="page-heading">
                <div>
                    <span className="page-eyebrow">STUDENT RECORDS</span>
                    <h2>Edit student</h2>
                    <p>Update the information for student #{id}.</p>
                </div>
            </div>

            <div className="panel form-panel">
                {errorMessage && <Notice>{errorMessage}</Notice>}
                {student ? (
                    <StudentForm
                        student={student}
                        onChange={handleChange}
                        onSubmit={handleSubmit}
                        onCancel={() => navigate("/students")}
                        submitting={submitting}
                        submitLabel="Save changes"
                    />
                ) : (
                    <div className="empty-state">
                        <h4>Student record unavailable</h4>
                        <p>{errorMessage || "This student could not be found."}</p>
                        <Button type="button" onClick={() => navigate("/students")}>
                            Back to students
                        </Button>
                    </div>
                )}
            </div>
        </section>
    );
}

export default EditStudent;
