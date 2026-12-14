export function AsyncButton({ loading, loadingText = 'Working...', children, className = 'btn btn-primary', disabled, ...rest }) {
  return (
    <button className={className} disabled={Boolean(disabled || loading)} {...rest}>
      {loading ? loadingText : children}
    </button>
  );
}
