import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { Alert, Field, Title } from '../components/UI';

function homeRouteForRole(role) {
  if (role === 'ADMIN') return '/admin';
  if (role === 'RESTAURANT_OWNER') return '/owner';
  if (role === 'DELIVERY_PARTNER') return '/delivery';
  return '/restaurants';
}

const ACCOUNT_TYPES = [
  { id: 'CUSTOMER', label: 'Customer' },
  { id: 'RESTAURANT_OWNER', label: 'Restaurant owner' },
  { id: 'DELIVERY_PARTNER', label: 'Delivery partner' },
];

const REGISTERED_MESSAGES = {
  CUSTOMER: 'Account created! Sign in to start ordering.',
  RESTAURANT_OWNER: 'Restaurant owner account created! Sign in to submit your restaurant.',
  DELIVERY_PARTNER:
    'Delivery partner account created! Sign in to submit your vehicle profile for admin verification.',
};

export default function AuthPage({ mode }) {
  const { login, register } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const isLogin = mode === 'login';

  const [accountType, setAccountType] = useState('CUSTOMER');
  const [form, setForm] = useState({
    fullName: '',
    email: location.state?.email || '',
    password: '',
  });
  const [error, setError] = useState('');
  const [success, setSuccess] = useState(location.state?.registeredMessage || '');
  const [busy, setBusy] = useState(false);

  const handleChange = (e) => {
    setForm((prev) => ({ ...prev, [e.target.name]: e.target.value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setBusy(true);
    setError('');
    setSuccess('');

    try {
      if (isLogin) {
        const user = await login(form.email, form.password);
        navigate(homeRouteForRole(user.role), { replace: true });
      } else {
        await register(form, accountType);
        navigate('/login', {
          replace: true,
          state: {
            email: form.email.trim().toLowerCase(),
            registeredMessage: REGISTERED_MESSAGES[accountType] || REGISTERED_MESSAGES.CUSTOMER,
          },
        });
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  };

  return (
    <section className="auth">
      <div className="authbox">
        <Link className="brand" to="/">
          <b>✦</b> Swift<span>Bite</span>
        </Link>

        <Title
          title={isLogin ? 'Welcome back' : 'Create your account'}
          sub={
            isLogin
              ? 'Sign in to continue.'
              : 'A little something delicious is just ahead.'
          }
        />

        <Alert error={error} success={success} />

        {!isLogin && (
          <div className="toggle" role="tablist" aria-label="Account type">
            {ACCOUNT_TYPES.map((type) => (
              <button
                key={type.id}
                type="button"
                role="tab"
                aria-selected={accountType === type.id}
                className={accountType === type.id ? 'chosen' : ''}
                onClick={() => setAccountType(type.id)}
              >
                {type.label}
              </button>
            ))}
          </div>
        )}

        <form onSubmit={handleSubmit} className="form">
          {!isLogin && (
            <Field label="Full name">
              <input
                name="fullName"
                required
                minLength={2}
                placeholder="e.g. Aarav Sharma"
                value={form.fullName}
                onChange={handleChange}
              />
            </Field>
          )}

          <Field label="Email">
            <input
              name="email"
              type="email"
              required
              autoComplete="email"
              placeholder="you@example.com"
              value={form.email}
              onChange={handleChange}
            />
          </Field>

          <Field
            label="Password"
            hint={!isLogin ? 'Must be at least 8 characters.' : undefined}
          >
            <input
              name="password"
              type="password"
              required
              minLength={isLogin ? 1 : 8}
              autoComplete={isLogin ? 'current-password' : 'new-password'}
              placeholder={isLogin ? 'Enter your password' : 'Minimum 8 characters'}
              value={form.password}
              onChange={handleChange}
            />
          </Field>

          <button type="submit" className="btn primary block" disabled={busy}>
            {busy ? 'Please wait…' : isLogin ? 'Sign in' : 'Create account'}
          </button>
        </form>

        <p className="hint">
          {isLogin ? (
            <>
              New to SwiftBite? <Link to="/register">Create an account</Link>
            </>
          ) : (
            <>
              Already registered? <Link to="/login">Sign in</Link>
            </>
          )}
        </p>

        {!isLogin && (
          <p className="tiny">
            {accountType === 'DELIVERY_PARTNER'
              ? 'After signing in, submit your phone number and vehicle details on the delivery dashboard for admin verification.'
              : accountType === 'RESTAURANT_OWNER'
                ? 'After signing in, submit your restaurant details from the owner panel for admin approval.'
                : 'You can add your phone number and delivery addresses from your profile after signing in.'}
          </p>
        )}
      </div>
    </section>
  );
}
