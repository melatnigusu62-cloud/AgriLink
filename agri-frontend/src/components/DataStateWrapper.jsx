export function DataStateWrapper({ loading, error, empty, emptyMessage = 'No records found.', onRetry, emptyAction, children }) {
  if (loading) {
    return (
      <div className="card" role="status" aria-live="polite">
        Loading data...
      </div>
    );
  }
  if (error) {
    return (
      <div className="alert alert-error" role="alert">
        <div>{error}</div>
        {onRetry ? (
          <button type="button" className="btn btn-secondary btn-sm" style={{ marginTop: 8 }} onClick={onRetry}>
            Retry
          </button>
        ) : null}
      </div>
    );
  }
  if (empty) {
    return (
      <div className="card">
        <p style={{ margin: 0, color: 'var(--muted)' }}>{emptyMessage}</p>
        {emptyAction ? <div style={{ marginTop: 10 }}>{emptyAction}</div> : null}
      </div>
    );
  }
  return children;
}
