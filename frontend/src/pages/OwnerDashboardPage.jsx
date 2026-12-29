import { useEffect, useState } from 'react';
import { Pencil, Plus, RefreshCw, Trash2 } from 'lucide-react';
import api, { formatCurrency, formatDateTime, unwrap } from '../api';
import { useAuth } from '../context/AuthContext';
import { Alert, Empty, Field, Loading, Status, Title } from '../components/UI';

const EMPTY_RESTAURANT = {
  restaurantName: '',
  description: '',
  email: '',
  phoneNumber: '',
  cuisineType: 'Multi-cuisine',
  addressLine: '',
  city: '',
  state: '',
  pincode: '',
  imageUrl: '',
};

const EMPTY_CATEGORY = {
  categoryName: '',
  description: '',
  imageUrl: '',
};

const EMPTY_ITEM = {
  categoryId: '',
  foodName: '',
  description: '',
  price: '',
  foodType: 'VEG',
  preparationTime: '20',
  imageUrl: '',
};

const OWNER_NEXT_STATUS = {
  PLACED: ['CONFIRMED'],
  CONFIRMED: ['PREPARING'],
  PREPARING: ['READY_FOR_PICKUP'],
};

export default function OwnerDashboardPage() {
  const { user } = useAuth();

  const [tab, setTab] = useState('restaurants');
  const [restaurants, setRestaurants] = useState([]);
  const [selectedRestaurantId, setSelectedRestaurantId] = useState('');
  const [orders, setOrders] = useState([]);
  const [categories, setCategories] = useState([]);
  const [items, setItems] = useState([]);

  const [restaurantForm, setRestaurantForm] = useState({
    ...EMPTY_RESTAURANT,
    email: user?.email || '',
  });
  const [editingRestaurantId, setEditingRestaurantId] = useState(null);

  const [categoryForm, setCategoryForm] = useState(EMPTY_CATEGORY);
  const [itemForm, setItemForm] = useState(EMPTY_ITEM);
  const [editingItemId, setEditingItemId] = useState(null);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [msg, setMsg] = useState('');

  const selectedRestaurant = restaurants.find(
    (r) => String(r.id) === String(selectedRestaurantId)
  );

  const loadRestaurants = async () => {
    setLoading(true);
    setError('');
    try {
      const res = await api.get('/api/restaurants/my');
      const list = unwrap(res.data) || [];
      setRestaurants(list);
      setSelectedRestaurantId((prev) => {
        if (prev && list.some((r) => String(r.id) === String(prev))) return prev;
        return list[0] ? String(list[0].id) : '';
      });
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const loadRestaurantData = async (restaurantId) => {
    if (!restaurantId) {
      setOrders([]);
      setCategories([]);
      setItems([]);
      return;
    }

    const rest = restaurants.find((r) => String(r.id) === String(restaurantId));

    // Orders belong to the owner regardless of approval status (if any exist).
    try {
      const orderRes = await api.get(`/api/orders/restaurant/${restaurantId}`);
      setOrders(unwrap(orderRes.data) || []);
    } catch {
      setOrders([]);
    }

    if (rest && rest.approvalStatus !== 'APPROVED') {
      setCategories([]);
      setItems([]);
      return;
    }

    // Prefer owner "all" endpoints so inactive categories and unavailable items are visible.
    try {
      const catRes = await api
        .get(`/api/menu/categories/restaurant/${restaurantId}/all`)
        .catch(() => api.get(`/api/menu/categories/restaurant/${restaurantId}`));
      const catList = unwrap(catRes.data) || [];
      setCategories(catList);
      setItemForm((prev) => ({
        ...prev,
        categoryId:
          prev.categoryId && catList.some((c) => c.id === prev.categoryId)
            ? prev.categoryId
            : catList[0]?.id || '',
      }));
    } catch {
      setCategories([]);
    }

    try {
      const itemRes = await api
        .get(`/api/menu/items/restaurant/${restaurantId}/all`)
        .catch(() => api.get(`/api/menu/items/restaurant/${restaurantId}`));
      setItems(unwrap(itemRes.data) || []);
    } catch {
      setItems([]);
    }
  };

  useEffect(() => {
    loadRestaurants();
  }, []);

  useEffect(() => {
    if (selectedRestaurantId) {
      loadRestaurantData(selectedRestaurantId);
    }
  }, [selectedRestaurantId, restaurants.length]);

  const handleSaveRestaurant = async (e) => {
    e.preventDefault();
    setError('');
    setMsg('');
    try {
      const payload = {
        restaurantName: restaurantForm.restaurantName.trim(),
        description: restaurantForm.description.trim() || undefined,
        email: restaurantForm.email.trim(),
        phoneNumber: restaurantForm.phoneNumber.trim(),
        cuisineType: restaurantForm.cuisineType.trim(),
        addressLine: restaurantForm.addressLine.trim(),
        city: restaurantForm.city.trim(),
        state: restaurantForm.state.trim(),
        pincode: restaurantForm.pincode.trim(),
        imageUrl: restaurantForm.imageUrl.trim() || undefined,
      };
      if (editingRestaurantId) {
        await api.put(`/api/restaurants/${editingRestaurantId}`, payload);
        setMsg('Restaurant details updated.');
        setEditingRestaurantId(null);
      } else {
        await api.post('/api/restaurants', payload);
        setMsg('Restaurant submitted for admin approval.');
      }
      setRestaurantForm({ ...EMPTY_RESTAURANT, email: user?.email || '' });
      await loadRestaurants();
    } catch (err) {
      setError(err.message);
    }
  };

  const startEditRestaurant = (rest) => {
    setEditingRestaurantId(rest.id);
    setRestaurantForm({
      restaurantName: rest.restaurantName || '',
      description: rest.description || '',
      email: rest.email || '',
      phoneNumber: rest.phoneNumber || '',
      cuisineType: rest.cuisineType || '',
      addressLine: rest.addressLine || '',
      city: rest.city || '',
      state: rest.state || '',
      pincode: rest.pincode || '',
      imageUrl: rest.imageUrl || '',
    });
    setTab('restaurants');
  };

  const toggleRestaurantOpen = async (rest) => {
    setError('');
    setMsg('');
    try {
      const nextState = !rest.isOpen;
      await api.patch(`/api/restaurants/${rest.id}/availability?isOpen=${nextState}`);
      setMsg(`${rest.restaurantName} is now ${nextState ? 'OPEN' : 'CLOSED'}.`);
      await loadRestaurants();
    } catch (err) {
      setError(err.message);
    }
  };

  const handleUpdateOrderStatus = async (orderId, orderStatus) => {
    setError('');
    setMsg('');
    try {
      await api.patch(`/api/orders/${orderId}/status`, { orderStatus });
      setMsg(`Order #${orderId} moved to ${orderStatus.replaceAll('_', ' ')}.`);
      await loadRestaurantData(selectedRestaurantId);
    } catch (err) {
      setError(err.message);
    }
  };

  const handleCancelOrder = async (orderId) => {
    const reason = window.prompt('Cancellation reason:', 'Item out of stock');
    if (!reason || !reason.trim()) return;
    setError('');
    setMsg('');
    try {
      await api.patch(`/api/orders/${orderId}/cancel`, { reason: reason.trim() });
      setMsg(`Order #${orderId} cancelled.`);
      await loadRestaurantData(selectedRestaurantId);
    } catch (err) {
      setError(err.message);
    }
  };

  const handleCreateCategory = async (e) => {
    e.preventDefault();
    if (!selectedRestaurantId) return;
    setError('');
    setMsg('');
    try {
      await api.post('/api/menu/categories', {
        restaurantId: Number(selectedRestaurantId),
        categoryName: categoryForm.categoryName.trim(),
        description: categoryForm.description.trim() || undefined,
        imageUrl: categoryForm.imageUrl.trim() || undefined,
      });
      setCategoryForm(EMPTY_CATEGORY);
      setMsg('Category created.');
      await loadRestaurantData(selectedRestaurantId);
    } catch (err) {
      setError(err.message);
    }
  };

  const toggleCategoryStatus = async (cat) => {
    setError('');
    setMsg('');
    try {
      await api.patch(
        `/api/menu/categories/${cat.id}/status?restaurantId=${selectedRestaurantId}&isActive=${!cat.isActive}`
      );
      setMsg(`Category "${cat.categoryName}" ${!cat.isActive ? 'activated' : 'deactivated'}.`);
      await loadRestaurantData(selectedRestaurantId);
    } catch (err) {
      setError(err.message);
    }
  };

  const handleSaveItem = async (e) => {
    e.preventDefault();
    if (!selectedRestaurantId) return;
    setError('');
    setMsg('');
    try {
      const payload = {
        restaurantId: Number(selectedRestaurantId),
        categoryId: itemForm.categoryId,
        foodName: itemForm.foodName.trim(),
        description: itemForm.description.trim() || undefined,
        price: Number(itemForm.price),
        foodType: itemForm.foodType,
        preparationTime: itemForm.preparationTime ? Number(itemForm.preparationTime) : undefined,
        imageUrl: itemForm.imageUrl.trim() || undefined,
      };
      if (editingItemId) {
        await api.put(`/api/menu/items/${editingItemId}`, payload);
        setMsg('Menu item updated.');
        setEditingItemId(null);
      } else {
        await api.post('/api/menu/items', payload);
        setMsg('Menu item added.');
      }
      setItemForm((prev) => ({ ...EMPTY_ITEM, categoryId: prev.categoryId }));
      await loadRestaurantData(selectedRestaurantId);
    } catch (err) {
      setError(err.message);
    }
  };

  const startEditItem = (item) => {
    setEditingItemId(item.id);
    setItemForm({
      categoryId: item.categoryId || '',
      foodName: item.foodName || '',
      description: item.description || '',
      price: String(item.price ?? ''),
      foodType: item.foodType || 'VEG',
      preparationTime: String(item.preparationTime ?? '20'),
      imageUrl: item.imageUrl || '',
    });
  };

  const toggleItemAvailability = async (item) => {
    setError('');
    setMsg('');
    try {
      await api.patch(
        `/api/menu/items/${item.id}/availability?restaurantId=${selectedRestaurantId}&isAvailable=${!item.isAvailable}`
      );
      setMsg(`"${item.foodName}" marked ${!item.isAvailable ? 'available' : 'unavailable'}.`);
      await loadRestaurantData(selectedRestaurantId);
    } catch (err) {
      setError(err.message);
    }
  };

  const handleDeleteItem = async (item) => {
    if (!window.confirm(`Delete "${item.foodName}" permanently?`)) return;
    setError('');
    setMsg('');
    try {
      await api.delete(`/api/menu/items/${item.id}?restaurantId=${selectedRestaurantId}`);
      setMsg(`"${item.foodName}" deleted.`);
      await loadRestaurantData(selectedRestaurantId);
    } catch (err) {
      setError(err.message);
    }
  };

  if (loading) {
    return (
      <section className="container content">
        <Loading label="Loading owner dashboard…" />
      </section>
    );
  }

  return (
    <section className="container content">
      <Title
        tag="RESTAURANT PARTNER"
        title="Owner dashboard"
        sub="Manage your restaurants, menus, and incoming orders."
        action={
          <button
            type="button"
            className="btn ghost small"
            onClick={() => {
              loadRestaurants();
              if (selectedRestaurantId) loadRestaurantData(selectedRestaurantId);
            }}
          >
            <RefreshCw size={15} /> Refresh
          </button>
        }
      />

      <Alert error={error} success={msg} onDismiss={() => { setError(''); setMsg(''); }} />

      {restaurants.length > 0 && (
        <div className="selector-bar">
          <label className="selector-label" htmlFor="owner-rest-select">
            Active restaurant:
          </label>
          <select
            id="owner-rest-select"
            value={selectedRestaurantId}
            onChange={(e) => setSelectedRestaurantId(e.target.value)}
          >
            {restaurants.map((r) => (
              <option key={r.id} value={r.id}>
                #{r.id} — {r.restaurantName} ({r.approvalStatus})
              </option>
            ))}
          </select>
          {selectedRestaurant && (
            <div className="status-group">
              <Status value={selectedRestaurant.approvalStatus} />
              <Status value={selectedRestaurant.isOpen ? 'OPEN' : 'CLOSED'} />
            </div>
          )}
        </div>
      )}

      <div className="tabs">
        {[
          ['restaurants', `My restaurants (${restaurants.length})`],
          ['orders', `Incoming orders (${orders.length})`],
          ['menu', `Menu management (${items.length})`],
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
        <div className="columns">
          <div className="card">
            <h2>Your restaurants</h2>
            {restaurants.length > 0 ? (
              restaurants.map((r) => (
                <div className="row stacked-mobile" key={r.id}>
                  <div>
                    <strong>{r.restaurantName}</strong>
                    <div className="muted-sm">
                      #{r.id} · {r.cuisineType} · {r.city}, {r.state}
                    </div>
                    <div className="status-group spaced-top">
                      <Status value={r.approvalStatus} />
                      <Status value={r.isOpen ? 'OPEN' : 'CLOSED'} />
                    </div>
                  </div>
                  <div className="row-actions">
                    <button
                      type="button"
                      className="btn ghost small"
                      onClick={() => startEditRestaurant(r)}
                    >
                      <Pencil size={14} /> Edit
                    </button>
                    <button
                      type="button"
                      className={r.isOpen ? 'btn danger small' : 'btn primary small'}
                      disabled={r.approvalStatus !== 'APPROVED'}
                      onClick={() => toggleRestaurantOpen(r)}
                      title={
                        r.approvalStatus !== 'APPROVED'
                          ? 'Wait for admin approval before opening'
                          : undefined
                      }
                    >
                      {r.isOpen ? 'Close' : 'Open'}
                    </button>
                  </div>
                </div>
              ))
            ) : (
              <Empty>No restaurant registered yet.</Empty>
            )}
          </div>

          <form className="card form" onSubmit={handleSaveRestaurant}>
            <div className="card-header">
              <h2>{editingRestaurantId ? `Edit restaurant #${editingRestaurantId}` : 'Register a restaurant'}</h2>
              {editingRestaurantId && (
                <button
                  type="button"
                  className="btn ghost small"
                  onClick={() => {
                    setEditingRestaurantId(null);
                    setRestaurantForm({ ...EMPTY_RESTAURANT, email: user?.email || '' });
                  }}
                >
                  Cancel edit
                </button>
              )}
            </div>

            <div className="form-grid">
              <Field label="Restaurant name">
                <input
                  required
                  maxLength={150}
                  value={restaurantForm.restaurantName}
                  onChange={(e) =>
                    setRestaurantForm({ ...restaurantForm, restaurantName: e.target.value })
                  }
                />
              </Field>
              <Field label="Cuisine type">
                <input
                  required
                  value={restaurantForm.cuisineType}
                  onChange={(e) =>
                    setRestaurantForm({ ...restaurantForm, cuisineType: e.target.value })
                  }
                />
              </Field>
              <Field label="Business email">
                <input
                  type="email"
                  required
                  value={restaurantForm.email}
                  onChange={(e) =>
                    setRestaurantForm({ ...restaurantForm, email: e.target.value })
                  }
                />
              </Field>
              <Field label="Phone number" hint="Exactly 10 digits">
                <input
                  required
                  pattern="[0-9]{10}"
                  maxLength={10}
                  placeholder="9876543210"
                  value={restaurantForm.phoneNumber}
                  onChange={(e) =>
                    setRestaurantForm({ ...restaurantForm, phoneNumber: e.target.value })
                  }
                />
              </Field>
            </div>

            <Field label="Description">
              <textarea
                rows={2}
                maxLength={1000}
                value={restaurantForm.description}
                onChange={(e) =>
                  setRestaurantForm({ ...restaurantForm, description: e.target.value })
                }
              />
            </Field>

            <Field label="Address line">
              <input
                required
                value={restaurantForm.addressLine}
                onChange={(e) =>
                  setRestaurantForm({ ...restaurantForm, addressLine: e.target.value })
                }
              />
            </Field>

            <div className="form-grid three">
              <Field label="City">
                <input
                  required
                  value={restaurantForm.city}
                  onChange={(e) =>
                    setRestaurantForm({ ...restaurantForm, city: e.target.value })
                  }
                />
              </Field>
              <Field label="State">
                <input
                  required
                  value={restaurantForm.state}
                  onChange={(e) =>
                    setRestaurantForm({ ...restaurantForm, state: e.target.value })
                  }
                />
              </Field>
              <Field label="Pincode" hint="6 digits">
                <input
                  required
                  pattern="[0-9]{6}"
                  maxLength={6}
                  placeholder="422001"
                  value={restaurantForm.pincode}
                  onChange={(e) =>
                    setRestaurantForm({ ...restaurantForm, pincode: e.target.value })
                  }
                />
              </Field>
            </div>

            <Field label="Cover image URL (optional)">
              <input
                type="url"
                placeholder="https://..."
                value={restaurantForm.imageUrl}
                onChange={(e) =>
                  setRestaurantForm({ ...restaurantForm, imageUrl: e.target.value })
                }
              />
            </Field>

            <button type="submit" className="btn primary">
              {editingRestaurantId ? 'Update restaurant' : 'Submit for admin approval'}
            </button>
          </form>
        </div>
      )}

      {tab === 'orders' && (
        <div className="card">
          <h2>
            Incoming orders {selectedRestaurant ? `— ${selectedRestaurant.restaurantName}` : ''}
          </h2>
          {!selectedRestaurantId ? (
            <Empty>Register a restaurant first to view incoming orders.</Empty>
          ) : orders.length > 0 ? (
            <div className="stack">
              {orders.map((order) => {
                const nextStatuses = OWNER_NEXT_STATUS[order.orderStatus] || [];
                const canCancel = ['PLACED', 'CONFIRMED', 'PREPARING'].includes(
                  order.orderStatus
                );
                return (
                  <div className="subcard" key={order.id}>
                    <div className="card-header">
                      <div>
                        <strong>Order #{order.id}</strong>
                        <div className="muted-sm">
                          Customer #{order.customerId} · {formatDateTime(order.createdAt)}
                        </div>
                      </div>
                      <Status value={order.orderStatus} />
                    </div>

                    {order.items?.length > 0 && (
                      <div className="order-items">
                        {order.items.map((item) => (
                          <div className="order-item-row" key={item.id || item.menuItemId}>
                            <span>
                              {item.quantity} × {item.foodName}
                            </span>
                            <span>{formatCurrency(item.subtotal)}</span>
                          </div>
                        ))}
                      </div>
                    )}

                    <div className="order-meta">
                      <div>
                        <strong>Address:</strong> {order.deliveryAddress}
                      </div>
                      {order.specialInstructions && (
                        <div>
                          <strong>Notes:</strong> {order.specialInstructions}
                        </div>
                      )}
                      <div>
                        <strong>Order total:</strong> {formatCurrency(order.totalAmount)} ·{' '}
                        <strong>Commission ({order.commissionRate ?? 0}%):</strong>{' '}
                        {formatCurrency(order.commissionAmount)} ·{' '}
                        <strong>Your earnings:</strong> {formatCurrency(order.restaurantEarnings)}
                      </div>
                    </div>

                    <div className="action-row spaced-top">
                      {nextStatuses.map((status) => (
                        <button
                          type="button"
                          key={status}
                          className="btn primary small"
                          onClick={() => handleUpdateOrderStatus(order.id, status)}
                        >
                          Mark {status.replaceAll('_', ' ')}
                        </button>
                      ))}
                      {canCancel && (
                        <button
                          type="button"
                          className="btn danger small"
                          onClick={() => handleCancelOrder(order.id)}
                        >
                          Cancel
                        </button>
                      )}
                    </div>
                  </div>
                );
              })}
            </div>
          ) : (
            <Empty>No incoming orders for this restaurant yet.</Empty>
          )}
        </div>
      )}

      {tab === 'menu' && (
        <>
          {!selectedRestaurant || selectedRestaurant.approvalStatus !== 'APPROVED' ? (
            <div className="card">
              <Empty>
                Select an approved restaurant to create menu categories and food items.
              </Empty>
            </div>
          ) : (
            <div className="stack">
              <div className="columns">
                <div className="card">
                  <h2>Categories</h2>
                  {categories.length > 0 ? (
                    categories.map((cat) => (
                      <div className="row" key={cat.id}>
                        <div>
                          <strong>{cat.categoryName}</strong>
                          {cat.description && <div className="muted-sm">{cat.description}</div>}
                        </div>
                        <div className="row-actions">
                          <Status value={cat.isActive ? 'ACTIVE' : 'INACTIVE'} />
                          <button
                            type="button"
                            className="btn ghost small"
                            onClick={() => toggleCategoryStatus(cat)}
                          >
                            {cat.isActive ? 'Deactivate' : 'Activate'}
                          </button>
                        </div>
                      </div>
                    ))
                  ) : (
                    <Empty icon="📂">Create a category before adding dishes.</Empty>
                  )}
                </div>

                <form className="card form" onSubmit={handleCreateCategory}>
                  <h2>Add category</h2>
                  <Field label="Category name">
                    <input
                      required
                      maxLength={100}
                      placeholder="e.g. Pizzas, Starters, Beverages"
                      value={categoryForm.categoryName}
                      onChange={(e) =>
                        setCategoryForm({ ...categoryForm, categoryName: e.target.value })
                      }
                    />
                  </Field>
                  <Field label="Description (optional)">
                    <input
                      value={categoryForm.description}
                      onChange={(e) =>
                        setCategoryForm({ ...categoryForm, description: e.target.value })
                      }
                    />
                  </Field>
                  <button type="submit" className="btn primary">
                    <Plus size={15} /> Create category
                  </button>
                </form>
              </div>

              <div className="columns">
                <div className="card">
                  <h2>Menu items</h2>
                  {items.length > 0 ? (
                    items.map((item) => {
                      const isVeg = String(item.foodType || '').toUpperCase() === 'VEG';
                      return (
                        <div className="row stacked-mobile" key={item.id}>
                          <div>
                            <div className="dish-heading">
                              <span className={`food-dot ${isVeg ? 'veg' : 'nonveg'}`} />
                              <strong>{item.foodName}</strong>
                            </div>
                            <div className="muted-sm">
                              {formatCurrency(item.price)}
                              {item.preparationTime ? ` · ${item.preparationTime} min` : ''}
                            </div>
                            <div className="spaced-top">
                              <Status value={item.isAvailable ? 'AVAILABLE' : 'UNAVAILABLE'} />
                            </div>
                          </div>
                          <div className="row-actions">
                            <button
                              type="button"
                              className="btn ghost small"
                              onClick={() => startEditItem(item)}
                            >
                              <Pencil size={13} /> Edit
                            </button>
                            <button
                              type="button"
                              className="btn ghost small"
                              onClick={() => toggleItemAvailability(item)}
                            >
                              {item.isAvailable ? 'Hide' : 'Show'}
                            </button>
                            <button
                              type="button"
                              className="btn danger small"
                              onClick={() => handleDeleteItem(item)}
                            >
                              <Trash2 size={13} />
                            </button>
                          </div>
                        </div>
                      );
                    })
                  ) : (
                    <Empty>No dishes added yet.</Empty>
                  )}
                </div>

                <form className="card form" onSubmit={handleSaveItem}>
                  <div className="card-header">
                    <h2>{editingItemId ? 'Edit menu item' : 'Add menu item'}</h2>
                    {editingItemId && (
                      <button
                        type="button"
                        className="btn ghost small"
                        onClick={() => {
                          setEditingItemId(null);
                          setItemForm((prev) => ({ ...EMPTY_ITEM, categoryId: prev.categoryId }));
                        }}
                      >
                        Cancel edit
                      </button>
                    )}
                  </div>
                  <Field label="Category">
                    <select
                      required
                      value={itemForm.categoryId}
                      onChange={(e) => setItemForm({ ...itemForm, categoryId: e.target.value })}
                    >
                      <option value="">Select category…</option>
                      {categories
                        .filter((c) => c.isActive !== false)
                        .map((cat) => (
                          <option key={cat.id} value={cat.id}>
                            {cat.categoryName}
                          </option>
                        ))}
                    </select>
                  </Field>
                  <div className="form-grid">
                    <Field label="Dish name">
                      <input
                        required
                        placeholder="e.g. Margherita Pizza"
                        value={itemForm.foodName}
                        onChange={(e) => setItemForm({ ...itemForm, foodName: e.target.value })}
                      />
                    </Field>
                    <Field label="Price (₹)">
                      <input
                        type="number"
                        step="0.01"
                        min="0.01"
                        required
                        value={itemForm.price}
                        onChange={(e) => setItemForm({ ...itemForm, price: e.target.value })}
                      />
                    </Field>
                    <Field label="Food type">
                      <select
                        value={itemForm.foodType}
                        onChange={(e) => setItemForm({ ...itemForm, foodType: e.target.value })}
                      >
                        <option value="VEG">VEG</option>
                        <option value="NON_VEG">NON_VEG</option>
                      </select>
                    </Field>
                    <Field label="Prep time (mins)">
                      <input
                        type="number"
                        min="1"
                        value={itemForm.preparationTime}
                        onChange={(e) =>
                          setItemForm({ ...itemForm, preparationTime: e.target.value })
                        }
                      />
                    </Field>
                  </div>
                  <Field label="Description">
                    <textarea
                      rows={2}
                      value={itemForm.description}
                      onChange={(e) =>
                        setItemForm({ ...itemForm, description: e.target.value })
                      }
                    />
                  </Field>
                  <Field label="Image URL (optional)">
                    <input
                      type="url"
                      placeholder="https://..."
                      value={itemForm.imageUrl}
                      onChange={(e) => setItemForm({ ...itemForm, imageUrl: e.target.value })}
                    />
                  </Field>
                  <button
                    type="submit"
                    className="btn primary"
                    disabled={categories.filter((c) => c.isActive !== false).length === 0}
                  >
                    {editingItemId ? 'Update item' : 'Add menu item'}
                  </button>
                </form>
              </div>
            </div>
          )}
        </>
      )}
    </section>
  );
}
