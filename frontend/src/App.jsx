import { Navigate, Route, Routes } from 'react-router-dom';
import Layout from './components/Layout';
import { useAuth } from './context/AuthContext';
import HomePage from './pages/HomePage';
import AuthPage from './pages/AuthPage';
import RestaurantsPage from './pages/RestaurantsPage';
import RestaurantDetailPage from './pages/RestaurantDetailPage';
import CheckoutPage from './pages/CheckoutPage';
import OrdersPage from './pages/OrdersPage';
import ProfilePage from './pages/ProfilePage';
import OwnerDashboardPage from './pages/OwnerDashboardPage';
import AdminDashboardPage from './pages/AdminDashboardPage';
import DeliveryDashboardPage from './pages/DeliveryDashboardPage';

function Guard({ roles, children }) {
  const { isAuthenticated, user } = useAuth();
  if (!isAuthenticated) return <Navigate to="/login" replace />;
  if (roles && !roles.includes(user?.role)) return <Navigate to="/" replace />;
  return children;
}

export default function App() {
  return (
    <Routes>
      <Route element={<Layout />}>
        <Route index element={<HomePage />} />
        <Route path="login" element={<AuthPage mode="login" />} />
        <Route path="register" element={<AuthPage mode="register" />} />
        <Route path="restaurants" element={<RestaurantsPage />} />
        <Route path="restaurants/:id" element={<RestaurantDetailPage />} />
        <Route
          path="checkout"
          element={
            <Guard roles={['CUSTOMER']}>
              <CheckoutPage />
            </Guard>
          }
        />
        <Route
          path="orders"
          element={
            <Guard roles={['CUSTOMER']}>
              <OrdersPage />
            </Guard>
          }
        />
        <Route
          path="profile"
          element={
            <Guard>
              <ProfilePage />
            </Guard>
          }
        />
        <Route
          path="owner"
          element={
            <Guard roles={['RESTAURANT_OWNER']}>
              <OwnerDashboardPage />
            </Guard>
          }
        />
        <Route
          path="admin"
          element={
            <Guard roles={['ADMIN']}>
              <AdminDashboardPage />
            </Guard>
          }
        />
        <Route
          path="delivery"
          element={
            <Guard roles={['DELIVERY_PARTNER']}>
              <DeliveryDashboardPage />
            </Guard>
          }
        />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Route>
    </Routes>
  );
}
