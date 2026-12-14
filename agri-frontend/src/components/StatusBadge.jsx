export function StatusBadge({ status }) {
  const normalized = String(status || '').toLowerCase();
  return <span className={`badge badge-${normalized}`}>{status}</span>;
}
