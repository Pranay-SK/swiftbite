import { useEffect, useState } from 'react';
import { RefreshCw } from 'lucide-react';
import api, { formatCurrency, formatDateTime, unwrap } from '../api';
import { useAuth } from '../context/AuthContext';
import { Alert, Empty, Field, Loading, Status, Title } from '../components/UI';

const NEXT_ACTIONS = {
  ASSIGNED: [
    { endpoint: 'accept', label: 'Accept', style: 'primary' },
    { endpoint: 'reject', label: 'Reject', style: 'danger' },
  ],
  ACCEPTED: [{ endpoint: 'pickup', label: 'Mark picked up', style: 'primary' }],
  PICKED_UP: [{ endpoint: 'out-for-delivery', label: 'Out for delivery', style: 'primary' }],
  OUT_FOR_DELIVERY: [{ endpoint: 'delivered', label: 'Mark delivered', style: 'primary' }],
};

export default function DeliveryDashboardPage() {
  const { user } = useAuth();

  const [profile, setProfile] = useState(null);
  const [hasProfile, setHasProfile] = useState(false);
  const [assignments, setAssignments] = useState([]);
  const [registerForm, setRegisterForm] = useState({
    fullName: user?.fullName || '',
    phoneNumber: '',
    vehicleType: 'TWO_WHEELER',
    vehicleNumber: '',
  });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [msg, setMsg] = useState('');

  const refresh = async () => {
    setLoading(true);
    setError('');
    try {
      const profileRes = await api.get('/api/delivery/partners/me');
      setProfile(profileRes.data);
      setHasProfile(true);
      const assignRes = await api
        .get('/api/delivery/assignments/my')
        .catch(() => ({ data: [] }));
      setAssignments(unwrap(assignRes.data) || []);
    } catch {
      setProfile(null);
      setHasProfile(false);
      setAssignments([]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    refresh();
  }, []);

  const handleRegisterPartner = async (e) => {
    e.preventDefault();
    setError('');
    setMsg('');
    try {
      const res = await api.post('/api/delivery/partners/register', {
        fullName: registerForm.fullName.trim(),
        phoneNumber: registerForm.phoneNumber.trim(),
        vehicleType: registerForm.vehicleType,
        vehicleNumber: registerForm.vehicleNumber.trim().toUpperCase(),
      });
      setProfile(res.data);
      setHasProfile(true);
      setMsg('Delivery partner profile created. Wait for admin verification to go online.');
    } catch (err) {
      setError(err.message);
    }
  };

  const handleAvailability = async (status) => {
    setError('');
    setMsg('');
    try {
      const res = await api.patch(`/api/delivery/partners/me/availability?status=${status}`);
      setProfile(res.data);
      setMsg(`Availability updated to ${status}.`);
    } catch (err) {
      setError(err.message);
    }
  };

  const handleAction = async (assignmentId, endpoint, label) => {
    setError('');
    setMsg('');
    try {
      await api.patch(`/api/delivery/assignments/${assignmentId}/${endpoint}`);
      setMsg(`Assignment #${assignmentId}: ${label} completed.`);
      await refresh();
    } catch (err) {
      setError(err.message);
    }
  };

  if (loading) {
    return (
      <section className="container content">
        <Loading label="Loading delivery dashboard…" />
      </section>
    );
  }

  return (
    <section className="container content">
      <Title
        tag="DELIVERY PARTNER"
        title="Delivery dashboard"
        sub="Manage your profile, availability, and assigned deliveries."
        action={
          <button type="button" className="btn ghost small" onClick={refresh}>
            <RefreshCw size={15} /> Refresh
          </button>
        }
      />

      <Alert error={error} success={msg} onDismiss={() => { setError(''); setMsg(''); }} />

      {!hasProfile ? (
        <form className="card form narrow" onSubmit={handleRegisterPartner}>
          <h2>Register your delivery partner profile</h2>
          <p className="muted-sm">
            Submit your vehicle details so an administrator can verify your account.
          </p>
          <div className="form-grid">
            <Field label="Full name">
              <input
                required
                maxLength={100}
                value={registerForm.fullName}
                onChange={(e) =>
                  setRegisterForm({ ...registerForm, fullName: e.target.value })
                }
              />
            </Field>
            <Field label="Phone number" hint="Exactly 10 digits">
              <input
                required
                pattern="[0-9]{10}"
                maxLength={10}
                value={registerForm.phoneNumber}
                onChange={(e) =>
                  setRegisterForm({ ...registerForm, phoneNumber: e.target.value })
                }
              />
            </Field>
            <Field label="Vehicle type">
              <select
                value={registerForm.vehicleType}
                onChange={(e) =>
                  setRegisterForm({ ...registerForm, vehicleType: e.target.value })
                }
              >
                <option value="TWO_WHEELER">Two Wheeler</option>
                <option value="THREE_WHEELER">Three Wheeler</option>
                <option value="FOUR_WHEELER">Four Wheeler</option>
              </select>
            </Field>
            <Field label="Vehicle number">
              <input
                required
                maxLength={30}
                placeholder="MH15AB1234"
                value={registerForm.vehicleNumber}
                onChange={(e) =>
                  setRegisterForm({ ...registerForm, vehicleNumber: e.target.value })
                }
              />
            </Field>
          </div>
          <button type="submit" className="btn primary">
            Submit partner profile
          </button>
        </form>
      ) : (
        <div className="stack">
          <div className="card">
            <div className="card-header">
              <div>
                <h2>{profile.fullName}</h2>
                <div className="muted-sm">
                  Partner #{profile.id} · {profile.phoneNumber} ·{' '}
                  {String(profile.vehicleType || '').replaceAll('_', ' ')} ({profile.vehicleNumber})
                </div>
              </div>
              <div className="status-group">
                <Status value={profile.isVerified ? 'VERIFIED' : 'PENDING'} />
                <Status value={profile.availabilityStatus} />
              </div>
            </div>

            {!profile.isVerified && (
              <Alert info="Your profile is awaiting admin verification. You can go AVAILABLE once verified." />
            )}

            <div className="action-row spaced-top">
              <button
                type="button"
                className="btn primary small"
                disabled={!profile.isVerified || profile.availabilityStatus === 'AVAILABLE'}
                onClick={() => handleAvailability('AVAILABLE')}
              >
                Go available
              </button>
              <button
                type="button"
                className="btn ghost small"
                disabled={
                  profile.availabilityStatus === 'OFFLINE' ||
                  profile.availabilityStatus === 'BUSY'
                }
                onClick={() => handleAvailability('OFFLINE')}
              >
                Go offline
              </button>
            </div>
          </div>

          <div className="card">
            <h2>My assignments ({assignments.length})</h2>
            {assignments.length > 0 ? (
              assignments.map((a) => {
                const actions = NEXT_ACTIONS[a.deliveryStatus] || [];
                return (
                  <div className="subcard" key={a.id}>
                    <div className="card-header">
                      <div>
                        <strong>
                          Assignment #{a.id} · Order #{a.orderId}
                        </strong>
                        <div className="muted-sm">
                          Restaurant #{a.restaurantId} · Customer #{a.customerId} · Fee:{' '}
                          {formatCurrency(a.deliveryFee)}
                        </div>
                      </div>
                      <Status value={a.deliveryStatus} />
                    </div>
                    <div className="muted-sm spaced-top">
                      Assigned: {formatDateTime(a.assignedAt)}
                      {a.acceptedAt && ` · Accepted: ${formatDateTime(a.acceptedAt)}`}
                      {a.pickedUpAt && ` · Picked up: ${formatDateTime(a.pickedUpAt)}`}
                      {a.deliveredAt && ` · Delivered: ${formatDateTime(a.deliveredAt)}`}
                    </div>
                    {actions.length > 0 && (
                      <div className="action-row spaced-top">
                        {actions.map((act) => (
                          <button
                            type="button"
                            key={act.endpoint}
                            className={`btn ${act.style} small`}
                            onClick={() => handleAction(a.id, act.endpoint, act.label)}
                          >
                            {act.label}
                          </button>
                        ))}
                      </div>
                    )}
                  </div>
                );
              })
            ) : (
              <Empty>No assigned deliveries yet.</Empty>
            )}
          </div>
        </div>
      )}
    </section>
  );
}
