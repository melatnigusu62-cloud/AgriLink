import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { authApi } from '../../api/authApi';
import { AsyncButton } from '../../components/AsyncButton';
import { FormField } from '../../components/FormField';
import { useAuth } from '../../context/AuthContext';
import { homeRouteForRole } from '../../routes/ProtectedRoute';
import { validateEmail } from '../../utils/formatters';

export function LoginPage() {
  const { saveSession } = useAuth();
  const navigate = useNavigate();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [errors, setErrors] = useState({});
  const [serverError, setServerError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    const nextErrors = {};
    if (!validateEmail(email)) nextErrors.email = 'Please enter a valid email address.';
    if (!password) nextErrors.password = 'Password is required.';
    setErrors(nextErrors);
    setServerError('');
    if (Object.keys(nextErrors).length > 0) return;

    setSubmitting(true);
    try {
      const auth = await authApi.login({ email, password });
      saveSession(auth);
      navigate(homeRouteForRole(auth.user.role));
    } catch (err) {
      setServerError(err.message || 'Sign in failed.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="auth-wrap card">
      <h1 style={{ marginTop: 0, color: 'var(--navy)' }}>AgriLink Sign In</h1>
      <p style={{ color: 'var(--muted)' }}>Agricultural Product Information and Ordering System</p>
      {serverError ? <div className="alert alert-error" role="alert">{serverError}</div> : null}
      <form onSubmit={handleSubmit} noValidate>
        <FormField id="login-email" label="Email" error={errors.email}>
          <input
            id="login-email"
            type="email"
            value={email}
            disabled={submitting}
            onChange={(e) => setEmail(e.target.value)}
          />
        </FormField>
        <FormField id="login-password" label="Password" error={errors.password}>
          <input
            id="login-password"
            type="password"
            value={password}
            disabled={submitting}
            onChange={(e) => setPassword(e.target.value)}
          />
        </FormField>
        <AsyncButton type="submit" loading={submitting} loadingText="Signing in...">
          Sign In
        </AsyncButton>
      </form>
      <p style={{ marginTop: 14, fontSize: '0.9rem' }}>
        New to AgriLink? <Link to="/register">Create a buyer or seller account</Link>
      </p>
    </div>
  );
}
