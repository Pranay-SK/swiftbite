import { useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { MapPin, RefreshCw, Search, UtensilsCrossed } from 'lucide-react';
import api, { unwrap } from '../api';
import { Alert, Empty, Loading, Status, Title } from '../components/UI';

export default function RestaurantsPage() {
  const [restaurants, setRestaurants] = useState([]);
  const [query, setQuery] = useState('');
  const [cuisine, setCuisine] = useState('ALL');
  const [openOnly, setOpenOnly] = useState(false);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadRestaurants = async () => {
    setLoading(true);
    setError('');
    try {
      const response = await api.get('/api/restaurants');
      setRestaurants(unwrap(response.data) || []);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadRestaurants();
  }, []);

  const cuisines = useMemo(() => {
    const set = new Set();
    restaurants.forEach((r) => {
      if (r.cuisineType) set.add(r.cuisineType);
    });
    return ['ALL', ...Array.from(set).sort()];
  }, [restaurants]);

  const filtered = useMemo(() => {
    const term = query.trim().toLowerCase();
    return restaurants.filter((r) => {
      if (openOnly && !r.isOpen) return false;
      if (cuisine !== 'ALL' && r.cuisineType !== cuisine) return false;
      if (!term) return true;
      return `${r.restaurantName || r.name || ''} ${r.city || ''} ${r.cuisineType || ''} ${r.description || ''}`
        .toLowerCase()
        .includes(term);
    });
  }, [restaurants, query, cuisine, openOnly]);

  return (
    <section className="container content">
      <Title
        tag="EXPLORE LOCAL"
        title="Restaurants"
        sub="Browse approved restaurants and explore their menus."
        action={
          <button type="button" className="btn ghost small" onClick={loadRestaurants}>
            <RefreshCw size={15} /> Refresh
          </button>
        }
      />

      <div className="toolbar">
        <div className="search-wrap">
          <Search size={17} />
          <input
            className="search"
            placeholder="Search restaurant, city, or cuisine…"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
          />
        </div>

        <label className="checkbox-inline">
          <input
            type="checkbox"
            checked={openOnly}
            onChange={(e) => setOpenOnly(e.target.checked)}
          />
          <span>Open now</span>
        </label>
      </div>

      {cuisines.length > 1 && (
        <div className="chip-row">
          {cuisines.map((c) => (
            <button
              type="button"
              key={c}
              className={cuisine === c ? 'chip chip-active' : 'chip'}
              onClick={() => setCuisine(c)}
            >
              {c === 'ALL' ? 'All cuisines' : c}
            </button>
          ))}
        </div>
      )}

      <Alert error={error} />

      {loading ? (
        <Loading label="Loading restaurants…" />
      ) : filtered.length > 0 ? (
        <div className="grid">
          {filtered.map((r) => {
            const name = r.restaurantName || r.name;
            const isOpen = Boolean(r.isOpen);
            return (
              <article className="card rest" key={r.id}>
                <div className="restpic">
                  {r.imageUrl ? (
                    <img src={r.imageUrl} alt={name} loading="lazy" />
                  ) : (
                    '🍽️'
                  )}
                  <span className="rest-badge">
                    <Status value={isOpen ? 'OPEN' : 'CLOSED'} />
                  </span>
                </div>
                <div className="rest-body">
                  <h2>{name}</h2>
                  {r.cuisineType && (
                    <p className="muted-meta">
                      <UtensilsCrossed size={14} /> {r.cuisineType}
                    </p>
                  )}
                  <p className="muted-meta">
                    <MapPin size={14} />{' '}
                    {[r.addressLine, r.city, r.state].filter(Boolean).join(', ') ||
                      'Location coming soon'}
                  </p>
                  {r.description && <p className="rest-desc">{r.description}</p>}
                  <Link className="link" to={`/restaurants/${r.id}`}>
                    View menu →
                  </Link>
                </div>
              </article>
            );
          })}
        </div>
      ) : (
        <Empty>
          No matching restaurants found. Approved restaurants added by owners and approved
          by an admin appear here.
        </Empty>
      )}
    </section>
  );
}
