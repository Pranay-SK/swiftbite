import { useEffect, useState } from 'react';
import { RefreshCw } from 'lucide-react';
import api, { formatCurrency, formatDateTime, unwrap } from '../api';
import { Alert, Empty, Field, Loading, Status, Title } from '../components/UI';

export default function AdminDashboardPage() {
  const [tab, setTab] = useState('restaurants');

  const [pendingRestaurants, setPendingRestaurants] = useState([]);
  const [pendingPartners, setPendingPartners] = useState([]);
  const [allPartners, setAllPartners] = useState([]);
  const [readyOrders, setReadyOrders] = useState([]);
  const [assignments, setAssignments] = useState([]);

  const [assignForm, setAssignForm] = useState({ orderId: '', deliveryPartnerId: '' });
  const [verifyPartnerId, setVerifyPartnerId] = useState('');
  const [commissionRate, setCommissionRate] = useState('');
  const [commissionUpdatedAt, setCommissionUpdatedAt] = useState('');

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [msg, setMsg] = useState('');

  const loadAll = async () => {
    setLoading(true);
    setError('');
    try {
      const [restRes, pendingPartnerRes, allPartnerRes, readyOrderRes, assignRes, commRes] =
        await Promise.all([
          api.get('/api/restaurants/admin/pending').catch(() => ({ data: [] })),
          api.get('/api/admin/delivery-partners/pending').catch(() => ({ data: [] })),
          api.get('/api/admin/delivery-partners').catch(() => ({ data: [] })),
          api.get('/api/orders/admin/ready').catch(() => ({ data: [] })),
          api.get('/api/admin/delivery-assignments').catch(() => ({ data: [] })),
          api.get('/api/admin/commission').catch(() => ({ data: null })),
        ]);

      setPendingRestaurants(unwrap(restRes.data) || []);
      setPendingPartners(unwrap(pendingPartnerRes.data) || []);
      setAllPartners(unwrap(allPartnerRes.data) || []);
      setReadyOrders(unwrap(readyOrderRes.data) || []);
      setAssignments(unwrap(assignRes.data) || []);

      if (commRes.data && commRes.data.commissionRate !== undefined) {
        setCommissionRate(String(commRes.data.commissionRate));
        setCommissionUpdatedAt(commRes.data.updatedAt || '');
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadAll();
  }, []);

  const handleRestaurantAction = async (id, action) => {
    setError('');
    setMsg('');
    try {
      await api.put(`/api/restaurants/admin/${id}/${action}`);
      setMsg(`Restaurant #${id} ${action}d.`);
      setPendingRestaurants((prev) => prev.filter((r) => r.id !== id));
    } catch (err) {
      setError(err.message);
    }
  };

  const handleVerifyPartner = async (partnerId) => {
    if (!partnerId) return;
    setError('');
    setMsg('');
    try {
      await api.patch(`/api/admin/delivery-partners/${partnerId}/verify`);
      setMsg(`Delivery partner #${partnerId} verified.`);
      setVerifyPartnerId('');
      loadAll();
    } catch (err) {
      setError(err.message);
    }
  };

  const handleAssignOrder = async (e) => {
    e.preventDefault();
    setError('');
    setMsg('');
    try {
      await api.post('/api/admin/delivery-assignments', {
        orderId: Number(assignForm.orderId),
        deliveryPartnerId: Number(assignForm.deliveryPartnerId),
      });
      setMsg(
        `Order #${assignForm.orderId} assigned to delivery partner #${assignForm.deliveryPartnerId}.`
      );
      setAssignForm({ orderId: '', deliveryPartnerId: '' });
      loadAll();
    } catch (err) {
      setError(err.message);
    }
  };

  const handleUpdateCommission = async (e) => {
    e.preventDefault();
    setError('');
    setMsg('');
    try {
      const res = await api.put('/api/admin/commission', {
        commissionRate: Number(commissionRate),
      });
      setCommissionUpdatedAt(res.data?.updatedAt || '');
      setMsg(`Commission updated to ${Number(commissionRate).toFixed(2)}%.`);
    } catch (err) {
      setError(err.message);
    }
  };

  const availableVerifiedPartners = allPartners.filter(
    (p) => p.isVerified && p.availabilityStatus === 'AVAILABLE'
  );

  if (loading) {
    return (
      <section className="container content">
        <Loading label="Loading admin dashboard…" />
      </section>
    );
  }

  return (
    <section className="container content">
      <Title
        tag="CONTROL CENTRE"
        title="Admin dashboard"
        sub="Approve restaurants, verify delivery partners, assign ready orders, and manage commission."
        action={
          <button type="button" className="btn ghost small" onClick={loadAll}>
            <RefreshCw size={15} /> Refresh
          </button>
        }
      />

      <Alert error={error} success={msg} onDismiss={() => { setError(''); setMsg(''); }} />

      <div className="tabs">
        {[
          ['restaurants', `Pending restaurants (${pendingRestaurants.length})`],
          ['partners', `Delivery partners (${allPartners.length})`],
          ['assignments', `Assignments (${readyOrders.length} ready)`],
          ['commission', 'Commission settings'],
        ].map(([id, label]) => (
          <button
            type="button"
            key={id}
            className={tab === id ? 'tab active' : 'tab'}
            onClick={() => setTab(id)}
          >
            {label}
          </button>
        ))}
      </div>

      {tab === 'restaurants' && (
        <div className="card">
          <h2>Pending restaurant applications</h2>
          {pendingRestaurants.length > 0 ? (
            pendingRestaurants.map((r) => (
              <div className="row stacked-mobile" key={r.id}>
                <div>
                  <strong>{r.restaurantName || r.name}</strong>
                  <div className="muted-sm">
                    #{r.id} · {r.cuisineType} · {[r.city, r.state].filter(Boolean).join(', ')} ·{' '}
                    {r.email}
                  </div>
                  {r.description && <div className="muted-sm">{r.description}</div>}
                </div>
                <div className="row-actions">
                  <button
                    type="button"
                    className="btn primary small"
                    onClick={() => handleRestaurantAction(r.id, 'approve')}
                  >
                    Approve
                  </button>
                  <button
                    type="button"
                    className="btn danger small"
                    onClick={() => handleRestaurantAction(r.id, 'reject')}
                  >
                    Reject
                  </button>
                </div>
              </div>
            ))
          ) : (
            <Empty>No pending restaurant applications.</Empty>
          )}
        </div>
      )}

      {tab === 'partners' && (
        <div className="stack">
          <div className="card">
            <h2>Pending verification ({pendingPartners.length})</h2>
            {pendingPartners.length > 0 ? (
              pendingPartners.map((p) => (
                <div className="row stacked-mobile" key={p.id}>
                  <div>
                    <strong>{p.fullName}</strong>
                    <div className="muted-sm">
                      Partner #{p.id} · {p.email} · {p.phoneNumber} · {p.vehicleType} (
                      {p.vehicleNumber})
                    </div>
                  </div>
                  <button
                    type="button"
                    className="btn primary small"
                    onClick={() => handleVerifyPartner(p.id)}
                  >
                    Verify partner
                  </button>
                </div>
              ))
            ) : (
              <Empty>No pending delivery partner verifications.</Empty>
            )}
          </div>

          <div className="card">
            <h2>All delivery partners</h2>
            {allPartners.length > 0 ? (
              allPartners.map((p) => (
                <div className="row stacked-mobile" key={p.id}>
                  <div>
                    <strong>{p.fullName}</strong>
                    <div className="muted-sm">
                      Partner #{p.id} · {p.vehicleType} ({p.vehicleNumber}) · {p.phoneNumber}
                    </div>
                  </div>
                  <div className="status-group">
                    <Status value={p.isVerified ? 'VERIFIED' : 'PENDING'} />
                    <Status value={p.availabilityStatus} />
                    {!p.isVerified && (
                      <button
                        type="button"
                        className="btn primary small"
                        onClick={() => handleVerifyPartner(p.id)}
                      >
                        Verify
                      </button>
                    )}
                  </div>
                </div>
              ))
            ) : (
              <div className="form">
                <Empty>No delivery partners registered yet.</Empty>
                <div className="inline-form">
                  <input
                    type="number"
                    min="1"
                    placeholder="Manual partner ID"
                    value={verifyPartnerId}
                    onChange={(e) => setVerifyPartnerId(e.target.value)}
                  />
                  <button
                    type="button"
                    className="btn primary small"
                    disabled={!verifyPartnerId}
                    onClick={() => handleVerifyPartner(verifyPartnerId)}
                  >
                    Verify by ID
                  </button>
                </div>
              </div>
            )}
          </div>
        </div>
      )}

      {tab === 'assignments' && (
        <div className="stack">
          <div className="columns">
            <form className="card form" onSubmit={handleAssignOrder}>
              <h2>Assign ready order</h2>
              <Field label="Order ID (READY_FOR_PICKUP)">
                {readyOrders.length > 0 ? (
                  <select
                    required
                    value={assignForm.orderId}
                    onChange={(e) => setAssignForm({ ...assignForm, orderId: e.target.value })}
                  >
                    <option value="">Select ready order…</option>
                    {readyOrders.map((o) => (
                      <option key={o.id} value={o.id}>
                        Order #{o.id} — Restaurant #{o.restaurantId} ({formatCurrency(o.totalAmount)})
                      </option>
                    ))}
                  </select>
                ) : (
                  <input
                    type="number"
                    min="1"
                    required
                    placeholder="Enter Order ID"
                    value={assignForm.orderId}
                    onChange={(e) => setAssignForm({ ...assignForm, orderId: e.target.value })}
                  />
                )}
              </Field>
              <Field label="Delivery partner (verified & available)">
                {availableVerifiedPartners.length > 0 ? (
                  <select
                    required
                    value={assignForm.deliveryPartnerId}
                    onChange={(e) =>
                      setAssignForm({ ...assignForm, deliveryPartnerId: e.target.value })
                    }
                  >
                    <option value="">Select partner…</option>
                    {availableVerifiedPartners.map((p) => (
                      <option key={p.id} value={p.id}>
                        #{p.id} — {p.fullName} ({p.vehicleType})
                      </option>
                    ))}
                  </select>
                ) : (
                  <input
                    type="number"
                    min="1"
                    required
                    placeholder="Enter Partner ID"
                    value={assignForm.deliveryPartnerId}
                    onChange={(e) =>
                      setAssignForm({ ...assignForm, deliveryPartnerId: e.target.value })
                    }
                  />
                )}
              </Field>
              <button type="submit" className="btn primary">
                Assign delivery
              </button>
            </form>

            <div className="card">
              <h2>Orders ready for pickup ({readyOrders.length})</h2>
              {readyOrders.length > 0 ? (
                readyOrders.map((o) => (
                  <div className="row" key={o.id}>
                    <div>
                      <strong>Order #{o.id}</strong>
                      <div className="muted-sm">
                        Restaurant #{o.restaurantId} · {formatCurrency(o.totalAmount)}
                      </div>
                      <div className="muted-sm">{o.deliveryAddress}</div>
                    </div>
                    <button
                      type="button"
                      className="btn ghost small"
                      onClick={() =>
                        setAssignForm((prev) => ({ ...prev, orderId: String(o.id) }))
                      }
                    >
                      Select
                    </button>
                  </div>
                ))
              ) : (
                <Empty>No orders currently waiting for pickup.</Empty>
              )}
            </div>
          </div>

          <div className="card">
            <h2>Recent delivery assignments</h2>
            {assignments.length > 0 ? (
              assignments.map((a) => (
                <div className="row stacked-mobile" key={a.id}>
                  <div>
                    <strong>
                      Assignment #{a.id} · Order #{a.orderId}
                    </strong>
                    <div className="muted-sm">
                      Partner: {a.partnerName || `#${a.deliveryPartnerId}`} · Fee:{' '}
                      {formatCurrency(a.deliveryFee)} · {formatDateTime(a.assignedAt)}
                    </div>
                  </div>
                  <Status value={a.deliveryStatus} />
                </div>
              ))
            ) : (
              <Empty>No delivery assignments yet.</Empty>
            )}
          </div>
        </div>
      )}

      {tab === 'commission' && (
        <form className="card form narrow" onSubmit={handleUpdateCommission}>
          <h2>Platform commission rate</h2>
          <p className="muted-sm">
            Applied to food subtotals when new orders are placed. Existing order snapshots are
            not modified.
          </p>
          <Field label="Commission percentage (%)" hint="Between 0.00 and 100.00">
            <input
              type="number"
              step="0.01"
              min="0"
              max="100"
              required
              value={commissionRate}
              onChange={(e) => setCommissionRate(e.target.value)}
            />
          </Field>
          {commissionUpdatedAt && (
            <p className="tiny">Last updated: {formatDateTime(commissionUpdatedAt)}</p>
          )}
          <button type="submit" className="btn primary">
            Update commission
          </button>
        </form>
      )}
    </section>
  );
}
