function Input({
    id,
    name,
    label,
    type = "text",
    value,
    onChange,
    error,
    className = "",
    wrapperClassName = "",
    ...inputProps
}) {
    const inputId = id || name;

    return (
        <div className={`field ${wrapperClassName}`.trim()}>
            <label className="field-label" htmlFor={inputId}>
                {label}
            </label>
            <input
                {...inputProps}
                id={inputId}
                name={name}
                type={type}
                value={value}
                onChange={onChange}
                className={`field-input ${error ? "field-input--error" : ""} ${className}`.trim()}
                aria-invalid={Boolean(error)}
                aria-describedby={error ? `${inputId}-error` : undefined}
            />
            {error && (
                <span className="field-error" id={`${inputId}-error`}>
                    {error}
                </span>
            )}
        </div>
    );
}

export default Input;