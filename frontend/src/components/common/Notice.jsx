function Notice({ variant = "error", children, onDismiss }) {
    return (
        <div
            className={`notice notice--${variant}`}
            role={variant === "error" ? "alert" : "status"}
        >
            <span>{children}</span>
            {onDismiss && (
                <button
                    className="notice-dismiss"
                    type="button"
                    onClick={onDismiss}
                    aria-label="Dismiss notification"
                >
                    ×
                </button>
            )}
        </div>
    );
}

export default Notice;
