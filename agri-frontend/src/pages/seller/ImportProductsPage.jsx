import { useState } from 'react';
import { productApi } from '../../api/productApi';
import { AsyncButton } from '../../components/AsyncButton';
import { useAuth } from '../../context/AuthContext';

export function ImportProductsPage() {
  const { token } = useAuth();
  const [file, setFile] = useState(null);
  const [submitting, setSubmitting] = useState(false);
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');
  const [rowErrors, setRowErrors] = useState([]);

  const handleImport = async (e) => {
    e.preventDefault();
    if (!file) {
      setError('Please choose a CSV file first.');
      return;
    }
    setSubmitting(true);
    setError('');
    setResult(null);
    setRowErrors([]);
    try {
      const res = await productApi.importCsv(token, file);
      setResult(res);
    } catch (err) {
      setError(err.message || 'CSV import failed.');
      setRowErrors(err.fieldErrors || []);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div>
      <h1 style={{ marginTop: 0 }}>Import Products from CSV</h1>
      <div className="card">
        <p>
          Upload a UTF-8 CSV file with header:
          <code> name,category,description,price,quantity,unit,location</code>
        </p>
        <p style={{ color: 'var(--muted)', fontSize: '0.9rem' }}>
          Imports are all-or-nothing: if any row fails validation, zero products are inserted.
        </p>
        {error ? <div className="alert alert-error" role="alert">{error}</div> : null}
        {result ? <div className="alert alert-success">Successfully imported {result.importedCount} products.</div> : null}
        <form onSubmit={handleImport} className="row-flex">
          <input type="file" accept=".csv,text/csv" onChange={(e) => setFile(e.target.files?.[0] || null)} />
          <AsyncButton type="submit" loading={submitting} loadingText="Importing...">
            Upload & Validate CSV
          </AsyncButton>
        </form>
        {rowErrors.length > 0 ? (
          <table style={{ marginTop: 14 }}>
            <thead><tr><th>Line</th><th>Validation Error</th></tr></thead>
            <tbody>
              {rowErrors.map((re, idx) => (
                <tr key={idx}><td>{re.field}</td><td>{re.message}</td></tr>
              ))}
            </tbody>
          </table>
        ) : null}
      </div>
    </div>
  );
}
