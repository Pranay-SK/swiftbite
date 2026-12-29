import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { RefreshCw } from 'lucide-react';
import api, { formatCurrency, formatDateTime, unwrap } from '../api';
import { Alert, Empty, Loading, Status, Title } from '../components/UI';

const PROGRESS_STEPS = [
  'PLACED',
  'CONFIRMED',
  'PREPARING',
  'READY_FOR_PICKUP',
  'OUT_FOR_DELIVERY',
  'DELIVERED',
];

function OrderProgress({ status }) {
  if (status === 'CANCELLED') {
    return null;
  }
  const currentIdx = PROGRESS_STEPS.indexOf(status);
  return (
    <div className="progress-track" aria-label={`Order status: ${status}`}>
      {PROGRESS_STEPS.map((step, idx) => {
        const done = idx <= currentIdx;
        return (
          <div className={done ? 'progress-step done' : 'progress-step'} key={step}>
            <div className="progress-dot" />
            <span>{step.replaceAll('_', ' ')}</span>
          </div>
        );
      })}
    </div>
  );
}

export default function OrdersPage() {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [msg, setMsg] = useState('');

  const loadOrders = async () => {
    setLoading(true);
    setError('');
    try {
      const res = await api.get('/api/orders/my');
      setOrders(unwrap(res.data) || []);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadOrders();
  }, []);

  const handleCancel = async (orderId) => {
    const reason = window.prompt('Reason for cancelling this order:', 'Changed my mind');
    if (!reason || !reason.trim()) return;
    setError('');
    setMsg('');
    try {
      await api.patch(`/api/orders/${orderId}/cancel`, { reason: reason.trim() });
      setMsg(`Order #${orderId} cancelled.`);
      loadOrders();
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <section className="container content">
      <Title
        tag="ORDER HISTORY"
        title="My orders"
        sub="Track your latest orders and review past deliveries."
        action={
          <button type="button" className="btn ghost small" onClick={loadOrders}>
            <RefreshCw size={15} /> Refresh
          </button>
        }
      />

      <Alert error={error} success={msg} onDismiss={() => { setError(''); setMsg(''); }} />

      {loading ? (
        <Loading label="Loading orders…" />
      ) : orders.length > 0 ? (
        <div className="stack">
          {orders.map((order) => {
            const canCancel =
              order.orderStatus === 'PLACED' || order.orderStatus === 'CONFIRMED';

            return (
              <article className="card order-card" key={order.id}>
                <div className="card-header">
                  <div>
                    <h2>Order #{order.id}</h2>
                    <div className="muted-sm">
                      Restaurant #{order.restaurantId} · {formatDateTime(order.createdAt)}
                    </div>
                  </div>
                  <div className="status-group">
                    <Status value={order.orderStatus} />
                    <Status value={order.paymentStatus} label={`Payment: ${order.paymentStatus}`} />
                  </div>
                </div>

                <OrderProgress status={order.orderStatus} />

                {order.items?.length > 0 && (
                  <div className="order-items">
                    {order.items.map((item) => (
                      <div className="order-item-row" key={item.id || item.menuItemId}>
                        <span>
                          {item.quantity} × {item.foodName}
                        </span>
                        <span>{formatCurrency(item.subtotal ?? item.unitPrice * item.quantity)}</span>
                      </div>
                    ))}
                  </div>
                )}

                <div className="order-meta">
                  <div>
                    <strong>Delivery address:</strong> {order.deliveryAddress}
                  </div>
                  <div>
                    <strong>Payment:</strong>{' '}
                    {String(order.paymentMethod || '').replaceAll('_', ' ')}
                  </div>
                  {order.specialInstructions && (
                    <div>
                      <strong>Instructions:</strong> {order.specialInstructions}
                    </div>
                  )}
                  {order.cancellationReason && (
                    <div className="cancel-note">
                      <strong>Cancelled:</strong> {order.cancellationReason}
                    </div>
                  )}
                </div>

                <div className="order-footer">
                  <strong>Total: {formatCurrency(order.totalAmount)}</strong>
                  {canCancel && (
                    <button
                      type="button"
                      className="btn danger small"
                      onClick={() => handleCancel(order.id)}
                    >
                      Cancel order
                    </button>
                  )}
                </div>
              </article>
            );
          })}
        </div>
      ) : (
        <Empty
          action={
            <Link className="btn primary" to="/restaurants">
              Order now
            </Link>
          }
        >
          No orders yet. Your next favourite meal is waiting.
        </Empty>
      )}
    </section>
  );
}
