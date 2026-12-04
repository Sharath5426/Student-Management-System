function Button({
    children,
    variant = "primary",
    loading = false,
    disabled = false,
    className = "",
    ...props
}) {
    return (
        <button
            {...props}
            className={`button button--${variant} ${className}`.trim()}
            disabled={disabled || loading}
        >
            {loading && <span className="button-spinner" aria-hidden="true" />}
            <span>{children}</span>
        </button>
    );
}

export default Button;