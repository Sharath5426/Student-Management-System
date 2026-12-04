import { useState } from "react";
import { useNavigate } from "react-router-dom";
import Notice from "../components/common/Notice";
import StudentForm from "../components/students/StudentForm";
import api, { getApiErrorMessage } from "../services/api";

const emptyStudent = {
    firstName: "",
    lastName: "",
    email: "",
    phoneNumber: "",
    department: "",
    semester: ""
};

function AddStudent() {
    const navigate = useNavigate();
    const [student, setStudent] = useState(emptyStudent);
    const [submitting, setSubmitting] = useState(false);
    const [errorMessage, setErrorMessage] = useState("");

    const handleChange = (event) => {
        const { name, value } = event.target;
        setStudent((current) => ({ ...current, [name]: value }));
    };

    const handleSubmit = async (event) => {
        event.preventDefault();
        setSubmitting(true);
        setErrorMessage("");

        try {
            await api.post("/students", {
                ...student,
                semester: Number(student.semester)
            });
            navigate("/students", {
                state: { notice: { variant: "success", message: "Student added successfully." } }
            });
        } catch (error) {
            setErrorMessage(
                getApiErrorMessage(error, "Unable to save this student. Please try again.")
            );
        } finally {
            setSubmitting(false);
        }
    };

    return (
        <section>
            <div className="page-heading">
                <div>
                    <span className="page-eyebrow">STUDENT RECORDS</span>
                    <h2>Add student</h2>
                    <p>Enter the student's details to create a record.</p>
                </div>
            </div>

            <div className="panel form-panel">
                {errorMessage && <Notice>{errorMessage}</Notice>}
                <StudentForm
                    student={student}
                    onChange={handleChange}
                    onSubmit={handleSubmit}
                    onCancel={() => navigate("/students")}
                    submitting={submitting}
                    submitLabel="Create student"
                />
            </div>
        </section>
    );
}

export default AddStudent;
