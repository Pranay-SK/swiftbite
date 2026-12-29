import { useState } from 'react';
import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom';
import { LogOut, Menu as MenuIcon, ShoppingBag, X } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useCart } from '../context/CartContext';

export default function Layout() {
  const { user, logout, isAuthenticated } = useAuth();
  const { itemCount } = useCart();
  const [open, setOpen] = useState(false);
  const navigate = useNavigate();

  const role = user?.role;
  const links = [
    ['/', 'Home', true],
    ['/restaurants', 'Restaurants', false],
    ...(isAuthenticated && role === 'CUSTOMER' ? [['/orders', 'My orders', false]] : []),
    ...(isAuthenticated ? [['/profile', 'Profile', false]] : []),
    ...(role === 'RESTAURANT_OWNER' ? [['/owner', 'Owner panel', false]] : []),
    ...(role === 'ADMIN' ? [['/admin', 'Admin panel', false]] : []),
    ...(role === 'DELIVERY_PARTNER' ? [['/delivery', 'Delivery panel', false]] : []),
  ];

  const handleLogout = () => {
    logout();
    setOpen(false);
    navigate('/');
  };

  return (
    <div className="app-shell">
      <header className="header">
        <div className="nav">
          <Link className="brand" to="/" onClick={() => setOpen(false)}>
            <b>✦</b> Swift<span>Bite</span>
          </Link>

          <nav className={open ? 'links show' : 'links'}>
            {links.map(([to, label, end]) => (
              <NavLink
                key={to}
                to={to}
                end={end}
                onClick={() => setOpen(false)}
              >
                {label}
              </NavLink>
            ))}
          </nav>

          <div className="navright">
            {(!isAuthenticated || role === 'CUSTOMER') && (
              <Link
                className="cart-pill"
                to="/checkout"
                aria-label={`Basket with ${itemCount} items`}
              >
                <ShoppingBag size={16} />
                <span>{itemCount}</span>
              </Link>
            )}

            {isAuthenticated ? (
              <>
                <Link to="/profile" className="user-chip">
                  <span className="user-name">{user?.fullName || user?.email}</span>
                  <span className="user-role">{String(role || '').replaceAll('_', ' ')}</span>
                </Link>
                <button type="button" className="btn ghost small" onClick={handleLogout}>
                  <LogOut size={15} /> Sign out
                </button>
              </>
            ) : (
              <>
                <Link className="btn ghost small" to="/login">
                  Log in
                </Link>
                <Link className="btn primary small" to="/register">
                  Sign up
                </Link>
              </>
            )}
          </div>

          <button
            type="button"
            className="hamb"
            onClick={() => setOpen((prev) => !prev)}
            aria-label="Toggle navigation menu"
          >
            {open ? <X size={20} /> : <MenuIcon size={20} />}
          </button>
        </div>
      </header>

      <main className="main-area">
        <Outlet />
      </main>

      <footer>
        <div className="container foot">
          <Link className="brand" to="/">
            Swift<span>Bite</span>
          </Link>
          <span>Fresh cravings. Fast delivery.</span>
          <span>© {new Date().getFullYear()} SwiftBite</span>
        </div>
      </footer>
    </div>
  );
}
