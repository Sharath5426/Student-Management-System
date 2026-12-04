import { renderToStaticMarkup } from "react-dom/server";
import { describe, expect, it } from "vitest";
import StudentForm from "./StudentForm";

describe("StudentForm", () => {
    it("renders required fields with browser validation constraints", () => {
        const markup = renderToStaticMarkup(
            <StudentForm
                student={{
                    firstName: "",
                    lastName: "",
                    email: "",
                    phoneNumber: "",
                    department: "",
                    semester: ""
                }}
                onChange={() => {}}
                onSubmit={() => {}}
                onCancel={() => {}}
                submitting={false}
                submitLabel="Create student"
            />
        );

        const inputFor = (name) =>
            markup.match(new RegExp(`<input[^>]*name="${name}"[^>]*>`))?.[0] || "";
        expect(inputFor("email")).toContain('type="email"');
        expect(inputFor("phoneNumber")).toContain('type="tel"');
        expect(inputFor("phoneNumber")).toContain("pattern=");
        expect(inputFor("semester")).toContain('type="number"');
        expect(inputFor("semester")).toContain('min="1"');
        expect(inputFor("semester")).toContain('max="8"');
        expect((markup.match(/ required=""/g) || [])).toHaveLength(6);
    });
});
