import { useEffect, useMemo, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { ArrowLeft, Clock, MapPin, Minus, Plus, Phone, UtensilsCrossed } from 'lucide-react';
import api, { formatCurrency, unwrap } from '../api';
import { useCart } from '../context/CartContext';
import { Alert, Empty, Loading, Status, Title } from '../components/UI';

export default function RestaurantDetailPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { cart, addItem, getItemQuantity, itemCount } = useCart();

  const [restaurant, setRestaurant] = useState(null);
  const [categories, setCategories] = useState([]);
  const [items, setItems] = useState([]);
  const [selectedCategory, setSelectedCategory] = useState('ALL');
  const [vegFilter, setVegFilter] = useState('ALL');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    const load = async () => {
      setLoading(true);
      setError('');
      try {
        const [restRes, itemsRes, catRes] = await Promise.all([
          api.get(`/api/restaurants/${id}`),
          api.get(`/api/menu/items/restaurant/${id}`),
          api.get(`/api/menu/categories/restaurant/${id}`).catch(() => ({ data: [] })),
        ]);
        if (!active) return;
        setRestaurant(restRes.data);
        setItems(unwrap(itemsRes.data) || []);
        setCategories(unwrap(catRes.data) || []);
      } catch (err) {
        if (active) setError(err.message);
      } finally {
        if (active) setLoading(false);
      }
    };
    load();
    return () => {
      active = false;
    };
  }, [id]);

  const categoryMap = useMemo(() => {
    const map = {};
    categories.forEach((c) => {
      map[c.id] = c.categoryName;
    });
    return map;
  }, [categories]);

  const filteredItems = useMemo(() => {
    return items.filter((item) => {
      if (selectedCategory !== 'ALL' && item.categoryId !== selectedCategory) return false;
      if (vegFilter === 'VEG' && String(item.foodType).toUpperCase() !== 'VEG') return false;
      if (vegFilter === 'NON_VEG' && String(item.foodType).toUpperCase() === 'VEG') return false;
      return true;
    });
  }, [items, selectedCategory, vegFilter]);

  const isClosed = restaurant && restaurant.isOpen === false;
  const cartBelongsHere = cart && cart.restaurantId === Number(id);
  const cartBelongsElsewhere = cart && cart.restaurantId !== Number(id);

  const handleAdjust = (item, delta) => {
    if (delta > 0 && cartBelongsElsewhere) {
      const ok = window.confirm(
        `Your basket has items from ${cart.restaurantName}. Replace it with items from ${restaurant?.restaurantName || 'this restaurant'}?`
      );
      if (!ok) return;
    }
    addItem(restaurant || { id: Number(id), restaurantName: `Restaurant #${id}` }, item, delta);
  };

  if (loading) {
    return (
      <section className="container content">
        <Loading label="Loading menu…" />
      </section>
    );
  }

  return (
    <section className="container content">
      <Link to="/restaurants" className="back-link">
        <ArrowLeft size={16} /> All restaurants
      </Link>

      <div className="detail">
        <div className="detail-top">
          <div>
            <small>RESTAURANT MENU</small>
            <h1>{restaurant?.restaurantName || restaurant?.name || `Restaurant #${id}`}</h1>
            {restaurant?.description && <p className="detail-desc">{restaurant.description}</p>}
            <div className="detail-meta">
              {restaurant?.cuisineType && (
                <span>
                  <UtensilsCrossed size={14} /> {restaurant.cuisineType}
                </span>
              )}
              {(restaurant?.addressLine || restaurant?.city) && (
                <span>
                  <MapPin size={14} />{' '}
                  {[restaurant.addressLine, restaurant.city, restaurant.state, restaurant.pincode]
                    .filter(Boolean)
                    .join(', ')}
                </span>
              )}
              {restaurant?.phoneNumber && (
                <span>
                  <Phone size={14} /> {restaurant.phoneNumber}
                </span>
              )}
            </div>
          </div>
          {restaurant && <Status value={restaurant.isOpen ? 'OPEN' : 'CLOSED'} />}
        </div>
      </div>

      {isClosed && (
        <Alert info="This restaurant is currently closed and cannot accept new orders right now." />
      )}
      <Alert error={error} />

      <Title title="Menu" sub="Choose your favourites and add them to your basket." />

      <div className="filter-bar">
        {categories.length > 0 && (
          <div className="chip-row">
            <button
              type="button"
              className={selectedCategory === 'ALL' ? 'chip chip-active' : 'chip'}
              onClick={() => setSelectedCategory('ALL')}
            >
              All ({items.length})
            </button>
            {categories.map((cat) => (
              <button
                type="button"
                key={cat.id}
                className={selectedCategory === cat.id ? 'chip chip-active' : 'chip'}
                onClick={() => setSelectedCategory(cat.id)}
              >
                {cat.categoryName}
              </button>
            ))}
          </div>
        )}

        <div className="chip-row">
          {['ALL', 'VEG', 'NON_VEG'].map((type) => (
            <button
              type="button"
              key={type}
              className={vegFilter === type ? 'chip chip-active' : 'chip'}
              onClick={() => setVegFilter(type)}
            >
              {type === 'ALL' ? 'All types' : type === 'VEG' ? 'Veg' : 'Non-Veg'}
            </button>
          ))}
        </div>
      </div>

      {filteredItems.length > 0 ? (
        <div className="dish-list">
          {filteredItems.map((item) => {
            const itemId = item.id || item._id;
            const qty = getItemQuantity(id, itemId);
            const isVeg = String(item.foodType || '').toUpperCase() === 'VEG';

            return (
              <article className="dish card" key={itemId}>
                <div className="dishpic">
                  {item.imageUrl ? (
                    <img src={item.imageUrl} alt={item.foodName} loading="lazy" />
                  ) : isVeg ? (
                    '🥗'
                  ) : (
                    '🍗'
                  )}
                </div>

                <div className="grow">
                  <div className="dish-heading">
                    <span
                      className={`food-dot ${isVeg ? 'veg' : 'nonveg'}`}
                      title={isVeg ? 'Vegetarian' : 'Non-Vegetarian'}
                    />
                    <b>{item.foodName || item.name}</b>
                    {item.categoryId && categoryMap[item.categoryId] && (
                      <span className="tag-pill">{categoryMap[item.categoryId]}</span>
                    )}
                  </div>
                  <p>{item.description || 'Freshly prepared'}</p>
                  <div className="dish-meta">
                    <strong>{formatCurrency(item.price)}</strong>
                    {item.preparationTime && (
                      <span className="prep-time">
                        <Clock size={13} /> {item.preparationTime} min
                      </span>
                    )}
                  </div>
                  {(item.variants?.length > 0 || item.addOns?.length > 0) && (
                    <div className="extras-note">
                      {item.variants?.length > 0 && (
                        <span>
                          Variants:{' '}
                          {item.variants
                            .map((v) => `${v.variantName} (+${formatCurrency(v.additionalPrice)})`)
                            .join(', ')}
                        </span>
                      )}
                      {item.addOns?.length > 0 && (
                        <span>
                          Add-ons:{' '}
                          {item.addOns
                            .map((a) => `${a.addOnName} (+${formatCurrency(a.additionalPrice)})`)
                            .join(', ')}
                        </span>
                      )}
                    </div>
                  )}
                </div>

                <div className="qty">
                  <button
                    type="button"
                    disabled={qty === 0}
                    onClick={() => handleAdjust(item, -1)}
                    aria-label={`Remove one ${item.foodName}`}
                  >
                    <Minus size={15} />
                  </button>
                  <span className="qty-count">{qty}</span>
                  <button
                    type="button"
                    disabled={Boolean(isClosed)}
                    onClick={() => handleAdjust(item, 1)}
                    aria-label={`Add one ${item.foodName}`}
                  >
                    <Plus size={15} />
                  </button>
                </div>
              </article>
            );
          })}
        </div>
      ) : (
        <Empty>No available menu items match your filter.</Empty>
      )}

      {itemCount > 0 && (
        <div className="cartbar">
          <div>
            <b>
              {itemCount} {itemCount === 1 ? 'item' : 'items'} · {formatCurrency(cart?.total)}
            </b>
            {!cartBelongsHere && cart?.restaurantName && (
              <div className="cartbar-sub">From {cart.restaurantName}</div>
            )}
          </div>
          <button type="button" className="btn primary" onClick={() => navigate('/checkout')}>
            Proceed to checkout
          </button>
        </div>
      )}
    </section>
  );
}
