import Button from "../common/Button";
import Input from "../common/Input";

const fields = [
    { name: "firstName", label: "First name", type: "text", autoComplete: "given-name" },
    { name: "lastName", label: "Last name", type: "text", autoComplete: "family-name" },
    { name: "email", label: "Email address", type: "email", autoComplete: "email" },
    {
        name: "phoneNumber",
        label: "Phone number",
        type: "tel",
        autoComplete: "tel",
        pattern: "^(?=(?:\\D*\\d){7,15}\\D*$)\\+?[0-9\\s().-]{7,20}$",
        title: "Use 7 to 15 digits and common phone symbols",
        maxLength: 20
    },
    { name: "department", label: "Department", type: "text", maxLength: 80 },
    { name: "semester", label: "Semester", type: "number", min: 1, max: 8, step: 1 }
];

function StudentForm({
    student,
    onChange,
    onSubmit,
    onCancel,
    submitting,
    submitLabel
}) {
    return (
        <form onSubmit={onSubmit}>
            <div className="form-grid">
                {fields.map((field) => (
                    <Input
                        key={field.name}
                        {...field}
                        required
                        value={student[field.name] ?? ""}
                        onChange={onChange}
                    />
                ))}
            </div>
            <div className="form-actions">
                <Button type="submit" loading={submitting}>
                    {submitLabel}
                </Button>
                <Button type="button" variant="secondary" onClick={onCancel}>
                    Cancel
                </Button>
            </div>
        </form>
    );
}

export default StudentForm;
