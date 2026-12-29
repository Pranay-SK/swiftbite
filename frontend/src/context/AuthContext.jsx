import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import api, { decodeJwt, isJwtExpired, setUnauthorizedHandler } from '../api';

const TOKEN_KEY = 'swiftbite_token';
const USER_KEY = 'swiftbite_user';

const AuthContext = createContext(null);

function normalizeRole(role) {
  return String(role || 'CUSTOMER')
    .replace(/^ROLE_/i, '')
    .toUpperCase();
}

function loadInitialSession() {
  const storedToken = localStorage.getItem(TOKEN_KEY);
  if (!storedToken || isJwtExpired(storedToken)) {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
    return { token: null, user: null };
  }

  let storedUser = null;
  try {
    storedUser = JSON.parse(localStorage.getItem(USER_KEY) || 'null');
  } catch {
    storedUser = null;
  }

  const claims = decodeJwt(storedToken);
  if (claims) {
    storedUser = {
      userId: storedUser?.userId ?? claims.userId ?? claims.id ?? null,
      email: storedUser?.email || claims.sub || '',
      role: normalizeRole(storedUser?.role || claims.role),
      fullName:
        storedUser?.fullName ||
        (claims.sub ? claims.sub.split('@')[0] : 'Account'),
    };
  }

  return { token: storedToken, user: storedUser };
}

export function AuthProvider({ children }) {
  const [session, setSession] = useState(loadInitialSession);

  const logout = useCallback(() => {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
    setSession({ token: null, user: null });
  }, []);

  useEffect(() => {
    setUnauthorizedHandler(() => {
      logout();
    });
    return () => setUnauthorizedHandler(null);
  }, [logout]);

  // Periodically check token expiry so users are not stuck with stale JWTs.
  useEffect(() => {
    if (!session.token) return undefined;
    const timer = setInterval(() => {
      if (isJwtExpired(session.token)) {
        logout();
      }
    }, 30000);
    return () => clearInterval(timer);
  }, [session.token, logout]);

  const updateUser = useCallback((partial) => {
    setSession((prev) => {
      if (!prev.user) return prev;
      const nextUser = { ...prev.user, ...partial };
      localStorage.setItem(USER_KEY, JSON.stringify(nextUser));
      return { ...prev, user: nextUser };
    });
  }, []);

  const login = useCallback(async (email, password) => {
    const { data } = await api.post('/api/auth/login', {
      email: email.trim().toLowerCase(),
      password,
    });

    const jwt = data.token || data.accessToken || data.jwt;
    if (!jwt) {
      throw new Error('Login response has no token field. Check Auth Service response.');
    }

    const claims = decodeJwt(jwt) || {};
    const resolvedEmail = data.email || claims.sub || email.trim().toLowerCase();
    const userObj = {
      userId: data.userId ?? data.id ?? claims.userId ?? claims.id ?? null,
      email: resolvedEmail,
      role: normalizeRole(data.role || claims.role),
      fullName: data.fullName || data.name || resolvedEmail.split('@')[0],
    };

    localStorage.setItem(TOKEN_KEY, jwt);
    localStorage.setItem(USER_KEY, JSON.stringify(userObj));
    setSession({ token: jwt, user: userObj });

    // Best-effort profile enrichment from User Service (ignore 404/uncreated profile).
    try {
      const profileRes = await api.get('/api/users/me');
      if (profileRes.data?.fullName) {
        const enriched = { ...userObj, fullName: profileRes.data.fullName };
        localStorage.setItem(USER_KEY, JSON.stringify(enriched));
        setSession({ token: jwt, user: enriched });
        return enriched;
      }
    } catch {
      // User may not have created a profile in User Service yet.
    }

    return userObj;
  }, []);

  const register = useCallback(
    async ({ fullName, email, password }, accountType = 'CUSTOMER') => {
      const payload = {
        fullName: fullName.trim(),
        email: email.trim().toLowerCase(),
        password,
      };
      const normalizedType =
        accountType === true ? 'RESTAURANT_OWNER' : String(accountType || 'CUSTOMER').toUpperCase();
      const endpointMap = {
        CUSTOMER: '/api/auth/register',
        RESTAURANT_OWNER: '/api/auth/register/restaurant-owner',
        DELIVERY_PARTNER: '/api/auth/register/delivery-partner',
      };
      const endpoint = endpointMap[normalizedType] || endpointMap.CUSTOMER;
      const { data } = await api.post(endpoint, payload);
      return data;
    },
    []
  );

  const value = useMemo(
    () => ({
      token: session.token,
      user: session.user,
      login,
      register,
      logout,
      updateUser,
      isAuthenticated: Boolean(session.token),
    }),
    [session.token, session.user, login, register, logout, updateUser]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export const useAuth = () => useContext(AuthContext);
