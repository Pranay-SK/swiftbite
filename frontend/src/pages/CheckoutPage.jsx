import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Minus, Plus, Trash2 } from 'lucide-react';
import api, { formatCurrency, unwrap } from '../api';
import { useCart } from '../context/CartContext';
import { Alert, Empty, Field, Title } from '../components/UI';

function formatAddressLine(addr) {
  return [addr.addressLine, addr.city, addr.state, addr.pincode].filter(Boolean).join(', ');
}

export default function CheckoutPage() {
  const { cart, setItemQuantity, clearCart } = useCart();

  const [savedAddresses, setSavedAddresses] = useState([]);
  const [selectedAddressId, setSelectedAddressId] = useState('');
  const [address, setAddress] = useState('');
  const [instructions, setInstructions] = useState('');
  const [paymentMethod, setPaymentMethod] = useState('CASH_ON_DELIVERY');
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const [placedOrder, setPlacedOrder] = useState(null);

  useEffect(() => {
    api
      .get('/api/users/me/addresses')
      .then((res) => {
        const list = unwrap(res.data) || [];
        setSavedAddresses(list);
        const preferred = list.find((a) => a.isDefault) || list[0];
        if (preferred) {
          setSelectedAddressId(String(preferred.id));
          setAddress(formatAddressLine(preferred));
        }
      })
      .catch(() => {
        // User profile/addresses may not exist yet; manual address input stays available.
      });
  }, []);

  const handleSelectSavedAddress = (addr) => {
    setSelectedAddressId(String(addr.id));
    setAddress(formatAddressLine(addr));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!cart?.items?.length) return;
    if (paymentMethod === 'RAZORPAY') {
      setError('Razorpay browser checkout SDK is not wired yet. Please choose Cash on Delivery.');
      return;
    }

    setBusy(true);
    setError('');
    try {
      const payload = {
        restaurantId: cart.restaurantId,
        deliveryAddress: address.trim(),
        specialInstructions: instructions.trim() || undefined,
        paymentMethod,
        items: cart.items.map((item) => ({
          menuItemId: item.menuItemId,
          quantity: item.quantity,
        })),
      };
      const res = await api.post('/api/orders', payload);
      setPlacedOrder(res.data);
      clearCart();
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  };

  if (placedOrder) {
    return (
      <section className="container content narrow">
        <div className="card success-card">
          <div className="empty-icon">🎉</div>
          <h1>Order placed successfully!</h1>
          <p>
            Order <strong>#{placedOrder.id || placedOrder.orderId}</strong> has been sent to
            the restaurant. Total: <strong>{formatCurrency(placedOrder.totalAmount)}</strong>.
          </p>
          <div className="action-row center">
            <Link className="btn primary" to="/orders">
              Track my orders
            </Link>
            <Link className="btn ghost" to="/restaurants">
              Browse more restaurants
            </Link>
          </div>
        </div>
      </section>
    );
  }

  return (
    <section className="container content narrow">
      <Title tag="CHECKOUT" title="Review & place order" sub="Confirm your basket and delivery address." />
      <Alert error={error} />

      {!cart?.items?.length ? (
        <Empty
          action={
            <Link className="btn primary" to="/restaurants">
              Browse restaurants
            </Link>
          }
        >
          Your basket is empty.
        </Empty>
      ) : (
        <div className="stack">
          <div className="card">
            <div className="card-header">
              <h2>{cart.restaurantName || `Restaurant #${cart.restaurantId}`}</h2>
              <button type="button" className="btn ghost small" onClick={clearCart}>
                <Trash2 size={14} /> Clear basket
              </button>
            </div>

            {cart.items.map((item) => (
              <div className="row" key={item.menuItemId}>
                <div>
                  <b>{item.foodName}</b>
                  <div className="muted-sm">{formatCurrency(item.unitPrice)} each</div>
                </div>
                <div className="row-actions">
                  <div className="qty">
                    <button
                      type="button"
                      onClick={() => setItemQuantity(item.menuItemId, item.quantity - 1)}
                    >
                      <Minus size={14} />
                    </button>
                    <span className="qty-count">{item.quantity}</span>
                    <button
                      type="button"
                      onClick={() => setItemQuantity(item.menuItemId, item.quantity + 1)}
                    >
                      <Plus size={14} />
                    </button>
                  </div>
                  <strong className="line-total">
                    {formatCurrency(item.unitPrice * item.quantity)}
                  </strong>
                </div>
              </div>
            ))}

            <div className="summary-total">
              <span>Food subtotal</span>
              <strong>{formatCurrency(cart.total)}</strong>
            </div>
            <p className="tiny">
              Final pricing is verified server-side by Order Service using current menu prices.
            </p>
          </div>

          <form className="card form" onSubmit={handleSubmit}>
            <h2>Delivery & payment</h2>

            {savedAddresses.length > 0 && (
              <div className="saved-addresses">
                <span className="field-label">Saved addresses</span>
                <div className="address-grid">
                  {savedAddresses.map((addr) => {
                    const selected = selectedAddressId === String(addr.id);
                    return (
                      <button
                        type="button"
                        key={addr.id}
                        className={selected ? 'address-card selected' : 'address-card'}
                        onClick={() => handleSelectSavedAddress(addr)}
                      >
                        <strong>
                          {addr.addressType} {addr.isDefault ? '· Default' : ''}
                        </strong>
                        <span>{addr.receiverName}</span>
                        <small>{formatAddressLine(addr)}</small>
                      </button>
                    );
                  })}
                </div>
              </div>
            )}

            <Field
              label="Delivery address"
              hint={
                savedAddresses.length === 0 ? (
                  <>
                    Save addresses anytime on your <Link className="inline-link" to="/profile">Profile page</Link>.
                  </>
                ) : undefined
              }
            >
              <textarea
                required
                rows={3}
                placeholder="House/Flat no., Street, Landmark, City, State, Pincode"
                value={address}
                onChange={(e) => {
                  setSelectedAddressId('');
                  setAddress(e.target.value);
                }}
              />
            </Field>

            <Field label="Special instructions (optional)">
              <input
                placeholder="e.g. Ring the doorbell, less spicy"
                maxLength={500}
                value={instructions}
                onChange={(e) => setInstructions(e.target.value)}
              />
            </Field>

            <Field label="Payment method">
              <select
                value={paymentMethod}
                onChange={(e) => setPaymentMethod(e.target.value)}
              >
                <option value="CASH_ON_DELIVERY">Cash on delivery</option>
                <option value="RAZORPAY" disabled>
                  Razorpay (SDK checkout coming soon)
                </option>
              </select>
            </Field>

            <button type="submit" className="btn primary block" disabled={busy}>
              {busy ? 'Placing order…' : `Place order · ${formatCurrency(cart.total)}`}
            </button>
          </form>
        </div>
      )}
    </section>
  );
}
