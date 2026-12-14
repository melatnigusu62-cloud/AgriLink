import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { authApi } from '../../api/authApi';
import { AsyncButton } from '../../components/AsyncButton';
import { FormField } from '../../components/FormField';
import { useAuth } from '../../context/AuthContext';
import { homeRouteForRole } from '../../routes/ProtectedRoute';
import { validateEmail } from '../../utils/formatters';

export function RegisterPage() {
  const { saveSession } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({
    fullName: '',
    email: '',
    phone: '',
    password: '',
    role: 'BUYER',
    businessName: '',
    sellerLocation: '',
    sellerDescription: '',
  });
  const [errors, setErrors] = useState({});
  const [serverError, setServerError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const setField = (k, v) => setForm((p) => ({ ...p, [k]: v }));

  const handleSubmit = async (e) => {
    e.preventDefault();
    const errs = {};
    if (form.fullName.trim().length < 2) errs.fullName = 'Full name is required (min 2 characters).';
    if (!validateEmail(form.email)) errs.email = 'Valid email address is required.';
    if (form.phone.trim().length < 7) errs.phone = 'Valid phone number is required.';
    if (form.password.length < 8) errs.password = 'Password must be at least 8 characters.';
    if (form.role === 'SELLER') {
      if (!form.businessName.trim()) errs.businessName = 'Business name is required for sellers.';
      if (!form.sellerLocation.trim()) errs.sellerLocation = 'Location is required for sellers.';
    }
    setErrors(errs);
    setServerError('');
    if (Object.keys(errs).length > 0) return;

    setSubmitting(true);
    try {
      const auth = await authApi.register(form);
      saveSession(auth);
      navigate(homeRouteForRole(auth.user.role));
    } catch (err) {
      const mapped = {};
      (err.fieldErrors || []).forEach((f) => { mapped[f.field] = f.message; });
      if (Object.keys(mapped).length > 0) setErrors(mapped);
      setServerError(err.message || 'Registration failed.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="auth-wrap card">
      <h1 style={{ marginTop: 0, color: 'var(--navy)' }}>Register Account</h1>
      {serverError ? <div className="alert alert-error" role="alert">{serverError}</div> : null}
      <form onSubmit={handleSubmit} noValidate>
        <FormField id="reg-role" label="Account Role">
          <select id="reg-role" value={form.role} onChange={(e) => setField('role', e.target.value)} disabled={submitting}>
            <option value="BUYER">Buyer</option>
            <option value="SELLER">Seller</option>
          </select>
        </FormField>
        <FormField id="reg-name" label="Full Name" error={errors.fullName}>
          <input id="reg-name" value={form.fullName} onChange={(e) => setField('fullName', e.target.value)} disabled={submitting} />
        </FormField>
        <FormField id="reg-email" label="Email" error={errors.email}>
          <input id="reg-email" type="email" value={form.email} onChange={(e) => setField('email', e.target.value)} disabled={submitting} />
        </FormField>
        <FormField id="reg-phone" label="Phone" error={errors.phone}>
          <input id="reg-phone" value={form.phone} onChange={(e) => setField('phone', e.target.value)} disabled={submitting} />
        </FormField>
        <FormField id="reg-pass" label="Password" error={errors.password}>
          <input id="reg-pass" type="password" value={form.password} onChange={(e) => setField('password', e.target.value)} disabled={submitting} />
        </FormField>
        {form.role === 'SELLER' ? (
          <>
            <FormField id="reg-biz" label="Business / Farm Name" error={errors.businessName}>
              <input id="reg-biz" value={form.businessName} onChange={(e) => setField('businessName', e.target.value)} disabled={submitting} />
            </FormField>
            <FormField id="reg-loc" label="Primary Location" error={errors.sellerLocation}>
              <input id="reg-loc" value={form.sellerLocation} onChange={(e) => setField('sellerLocation', e.target.value)} disabled={submitting} />
            </FormField>
            <FormField id="reg-desc" label="Description (optional)">
              <textarea id="reg-desc" rows={2} value={form.sellerDescription} onChange={(e) => setField('sellerDescription', e.target.value)} disabled={submitting} />
            </FormField>
          </>
        ) : null}
        <AsyncButton type="submit" loading={submitting} loadingText="Creating account...">
          Register
        </AsyncButton>
      </form>
      <p style={{ marginTop: 14, fontSize: '0.9rem' }}>
        Already registered? <Link to="/login">Sign in</Link>
      </p>
    </div>
  );
}
