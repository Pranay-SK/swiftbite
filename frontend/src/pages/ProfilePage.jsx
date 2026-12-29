import { useEffect, useState } from 'react';
import { MapPin, Pencil, Plus, Trash2 } from 'lucide-react';
import api, { unwrap } from '../api';
import { useAuth } from '../context/AuthContext';
import { Alert, Empty, Field, Loading, Status, Title } from '../components/UI';

const EMPTY_ADDRESS = {
  addressType: 'HOME',
  receiverName: '',
  receiverPhone: '',
  addressLine: '',
  city: '',
  state: '',
  pincode: '',
  isDefault: false,
};

export default function ProfilePage() {
  const { user, updateUser } = useAuth();

  const [profile, setProfile] = useState(null);
  const [hasProfile, setHasProfile] = useState(false);
  const [profileForm, setProfileForm] = useState({
    fullName: user?.fullName || '',
    phoneNumber: '',
    profileImageUrl: '',
  });
  const [addresses, setAddresses] = useState([]);
  const [editingAddressId, setEditingAddressId] = useState(null);
  const [addressForm, setAddressForm] = useState(EMPTY_ADDRESS);
  const [showAddressForm, setShowAddressForm] = useState(false);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [msg, setMsg] = useState('');

  const loadData = async () => {
    setLoading(true);
    setError('');
    try {
      const profileRes = await api.get('/api/users/me');
      const data = profileRes.data;
      setProfile(data);
      setHasProfile(true);
      setProfileForm({
        fullName: data.fullName || '',
        phoneNumber: data.phoneNumber || '',
        profileImageUrl: data.profileImageUrl || '',
      });
      if (data.fullName) updateUser({ fullName: data.fullName });

      const addrRes = await api.get('/api/users/me/addresses').catch(() => ({ data: [] }));
      setAddresses(unwrap(addrRes.data) || []);
    } catch {
      // Profile has not been created in User Service yet.
      setHasProfile(false);
      setProfile(null);
      setAddresses([]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const handleSaveProfile = async (e) => {
    e.preventDefault();
    setError('');
    setMsg('');
    try {
      const payload = {
        fullName: profileForm.fullName.trim(),
        phoneNumber: profileForm.phoneNumber.trim() || undefined,
        profileImageUrl: profileForm.profileImageUrl.trim() || undefined,
      };
      const res = hasProfile
        ? await api.put('/api/users/me', payload)
        : await api.post('/api/users', payload);
      setProfile(res.data);
      setHasProfile(true);
      updateUser({ fullName: res.data.fullName });
      setMsg(hasProfile ? 'Profile updated.' : 'Profile created.');
    } catch (err) {
      setError(err.message);
    }
  };

  const handleSaveAddress = async (e) => {
    e.preventDefault();
    setError('');
    setMsg('');
    try {
      const payload = {
        ...addressForm,
        receiverName: addressForm.receiverName.trim(),
        receiverPhone: addressForm.receiverPhone.trim(),
        addressLine: addressForm.addressLine.trim(),
        city: addressForm.city.trim(),
        state: addressForm.state.trim(),
        pincode: addressForm.pincode.trim(),
      };
      if (editingAddressId) {
        await api.put(`/api/users/me/addresses/${editingAddressId}`, payload);
        setMsg('Address updated.');
      } else {
        await api.post('/api/users/me/addresses', payload);
        setMsg('Address added.');
      }
      setShowAddressForm(false);
      setEditingAddressId(null);
      setAddressForm(EMPTY_ADDRESS);
      const addrRes = await api.get('/api/users/me/addresses');
      setAddresses(unwrap(addrRes.data) || []);
    } catch (err) {
      setError(err.message);
    }
  };

  const handleEditAddress = (addr) => {
    setEditingAddressId(addr.id);
    setAddressForm({
      addressType: addr.addressType || 'HOME',
      receiverName: addr.receiverName || '',
      receiverPhone: addr.receiverPhone || '',
      addressLine: addr.addressLine || '',
      city: addr.city || '',
      state: addr.state || '',
      pincode: addr.pincode || '',
      isDefault: Boolean(addr.isDefault),
    });
    setShowAddressForm(true);
  };

  const handleDeleteAddress = async (addressId) => {
    if (!window.confirm('Delete this delivery address?')) return;
    setError('');
    setMsg('');
    try {
      await api.delete(`/api/users/me/addresses/${addressId}`);
      setAddresses((prev) => prev.filter((a) => a.id !== addressId));
      setMsg('Address deleted.');
    } catch (err) {
      setError(err.message);
    }
  };

  if (loading) {
    return (
      <section className="container content narrow">
        <Loading label="Loading profile…" />
      </section>
    );
  }

  return (
    <section className="container content narrow">
      <Title
        tag="ACCOUNT"
        title="My profile"
        sub="Manage your personal details and saved delivery addresses."
      />
      <Alert error={error} success={msg} onDismiss={() => { setError(''); setMsg(''); }} />

      <div className="card">
        <div className="card-header">
          <div>
            <h2>{profile?.fullName || user?.fullName}</h2>
            <p className="muted-sm">{user?.email}</p>
          </div>
          <div className="status-group">
            <Status value="INFO" label={String(user?.role || '').replaceAll('_', ' ')} />
            <span className="tag-pill">User ID: {user?.userId ?? '—'}</span>
          </div>
        </div>
      </div>

      <form className="card form" onSubmit={handleSaveProfile}>
        <h2>{hasProfile ? 'Update profile details' : 'Complete your profile'}</h2>
        {!hasProfile && (
          <p className="muted-sm">
            Create your User Service profile to save delivery addresses for faster checkout.
          </p>
        )}
        <div className="form-grid">
          <Field label="Full name">
            <input
              required
              minLength={2}
              value={profileForm.fullName}
              onChange={(e) => setProfileForm({ ...profileForm, fullName: e.target.value })}
            />
          </Field>
          <Field label="Phone number">
            <input
              placeholder="10-digit mobile number"
              value={profileForm.phoneNumber}
              onChange={(e) => setProfileForm({ ...profileForm, phoneNumber: e.target.value })}
            />
          </Field>
        </div>
        <Field label="Profile image URL (optional)">
          <input
            type="url"
            placeholder="https://..."
            value={profileForm.profileImageUrl}
            onChange={(e) =>
              setProfileForm({ ...profileForm, profileImageUrl: e.target.value })
            }
          />
        </Field>
        <button type="submit" className="btn primary">
          {hasProfile ? 'Save changes' : 'Create profile'}
        </button>
      </form>

      {hasProfile && (
        <div className="card">
          <div className="card-header">
            <h2>Saved delivery addresses</h2>
            <button
              type="button"
              className="btn ghost small"
              onClick={() => {
                setEditingAddressId(null);
                setAddressForm({
                  ...EMPTY_ADDRESS,
                  receiverName: profileForm.fullName,
                  receiverPhone: profileForm.phoneNumber,
                });
                setShowAddressForm((prev) => !prev);
              }}
            >
              <Plus size={15} /> {showAddressForm ? 'Close' : 'Add address'}
            </button>
          </div>

          {showAddressForm && (
            <form className="subform form" onSubmit={handleSaveAddress}>
              <h3>{editingAddressId ? 'Edit address' : 'New delivery address'}</h3>
              <div className="form-grid">
                <Field label="Type">
                  <select
                    value={addressForm.addressType}
                    onChange={(e) =>
                      setAddressForm({ ...addressForm, addressType: e.target.value })
                    }
                  >
                    <option value="HOME">HOME</option>
                    <option value="WORK">WORK</option>
                    <option value="OTHER">OTHER</option>
                  </select>
                </Field>
                <Field label="Receiver name">
                  <input
                    required
                    value={addressForm.receiverName}
                    onChange={(e) =>
                      setAddressForm({ ...addressForm, receiverName: e.target.value })
                    }
                  />
                </Field>
                <Field label="Receiver phone">
                  <input
                    required
                    value={addressForm.receiverPhone}
                    onChange={(e) =>
                      setAddressForm({ ...addressForm, receiverPhone: e.target.value })
                    }
                  />
                </Field>
                <Field label="Pincode">
                  <input
                    required
                    value={addressForm.pincode}
                    onChange={(e) =>
                      setAddressForm({ ...addressForm, pincode: e.target.value })
                    }
                  />
                </Field>
              </div>
              <Field label="Address line">
                <input
                  required
                  value={addressForm.addressLine}
                  onChange={(e) =>
                    setAddressForm({ ...addressForm, addressLine: e.target.value })
                  }
                />
              </Field>
              <div className="form-grid">
                <Field label="City">
                  <input
                    required
                    value={addressForm.city}
                    onChange={(e) =>
                      setAddressForm({ ...addressForm, city: e.target.value })
                    }
                  />
                </Field>
                <Field label="State">
                  <input
                    required
                    value={addressForm.state}
                    onChange={(e) =>
                      setAddressForm({ ...addressForm, state: e.target.value })
                    }
                  />
                </Field>
              </div>
              <label className="checkbox-inline">
                <input
                  type="checkbox"
                  checked={addressForm.isDefault}
                  onChange={(e) =>
                    setAddressForm({ ...addressForm, isDefault: e.target.checked })
                  }
                />
                <span>Set as default address</span>
              </label>
              <div className="action-row">
                <button type="submit" className="btn primary small">
                  {editingAddressId ? 'Update address' : 'Save address'}
                </button>
                <button
                  type="button"
                  className="btn ghost small"
                  onClick={() => {
                    setShowAddressForm(false);
                    setEditingAddressId(null);
                  }}
                >
                  Cancel
                </button>
              </div>
            </form>
          )}

          {addresses.length > 0 ? (
            <div className="address-list">
              {addresses.map((addr) => (
                <div className="row" key={addr.id}>
                  <div>
                    <div className="dish-heading">
                      <MapPin size={15} />
                      <strong>{addr.addressType}</strong>
                      {addr.isDefault && <Status value="ACTIVE" label="Default" />}
                    </div>
                    <div className="muted-sm">
                      {addr.receiverName} · {addr.receiverPhone}
                    </div>
                    <div className="muted-sm">
                      {addr.addressLine}, {addr.city}, {addr.state} - {addr.pincode}
                    </div>
                  </div>
                  <div className="row-actions">
                    <button
                      type="button"
                      className="btn ghost small"
                      onClick={() => handleEditAddress(addr)}
                    >
                      <Pencil size={14} /> Edit
                    </button>
                    <button
                      type="button"
                      className="btn danger small"
                      onClick={() => handleDeleteAddress(addr.id)}
                    >
                      <Trash2 size={14} /> Delete
                    </button>
                  </div>
                </div>
              ))}
            </div>
          ) : (
            <Empty icon="📍">No saved addresses yet.</Empty>
          )}
        </div>
      )}
    </section>
  );
}
