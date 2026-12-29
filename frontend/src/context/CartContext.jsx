import { createContext, useCallback, useContext, useMemo, useState } from 'react';

const CART_KEY = 'swiftbite_cart';

const CartContext = createContext(null);

function loadCart() {
  try {
    const raw = localStorage.getItem(CART_KEY) || sessionStorage.getItem(CART_KEY);
    if (!raw) return null;
    const parsed = JSON.parse(raw);
    if (!parsed || !Array.isArray(parsed.items) || parsed.items.length === 0) {
      return null;
    }
    return parsed;
  } catch {
    return null;
  }
}

function persistCart(cart) {
  if (!cart || !cart.items?.length) {
    localStorage.removeItem(CART_KEY);
    sessionStorage.removeItem(CART_KEY);
    return;
  }
  localStorage.setItem(CART_KEY, JSON.stringify(cart));
  sessionStorage.removeItem(CART_KEY);
}

export function CartProvider({ children }) {
  const [cart, setCart] = useState(loadCart);

  const addItem = useCallback((restaurant, item, quantityDelta = 1) => {
    const itemId = item.id || item._id;
    const unitPrice = Number(item.price || 0);
    const restaurantId = Number(restaurant.id);
    const restaurantName = restaurant.restaurantName || restaurant.name || `Restaurant #${restaurantId}`;

    setCart((prev) => {
      const sameRestaurant = prev && prev.restaurantId === restaurantId;
      const baseItems = sameRestaurant ? [...prev.items] : [];
      const index = baseItems.findIndex((entry) => entry.menuItemId === itemId);

      if (index >= 0) {
        const nextQty = baseItems[index].quantity + quantityDelta;
        if (nextQty <= 0) {
          baseItems.splice(index, 1);
        } else {
          baseItems[index] = { ...baseItems[index], quantity: nextQty };
        }
      } else if (quantityDelta > 0) {
        baseItems.push({
          menuItemId: itemId,
          foodName: item.foodName || item.name,
          foodType: item.foodType,
          unitPrice,
          quantity: quantityDelta,
        });
      }

      const nextCart =
        baseItems.length === 0
          ? null
          : {
              restaurantId,
              restaurantName,
              items: baseItems,
              total: baseItems.reduce(
                (sum, entry) => sum + Number(entry.unitPrice) * entry.quantity,
                0
              ),
            };

      persistCart(nextCart);
      return nextCart;
    });
  }, []);

  const setItemQuantity = useCallback((menuItemId, quantity) => {
    setCart((prev) => {
      if (!prev) return null;
      const nextItems = prev.items
        .map((entry) =>
          entry.menuItemId === menuItemId ? { ...entry, quantity } : entry
        )
        .filter((entry) => entry.quantity > 0);

      const nextCart =
        nextItems.length === 0
          ? null
          : {
              ...prev,
              items: nextItems,
              total: nextItems.reduce(
                (sum, entry) => sum + Number(entry.unitPrice) * entry.quantity,
                0
              ),
            };
      persistCart(nextCart);
      return nextCart;
    });
  }, []);

  const clearCart = useCallback(() => {
    persistCart(null);
    setCart(null);
  }, []);

  const getItemQuantity = useCallback(
    (restaurantId, menuItemId) => {
      if (!cart || cart.restaurantId !== Number(restaurantId)) return 0;
      return cart.items.find((entry) => entry.menuItemId === menuItemId)?.quantity || 0;
    },
    [cart]
  );

  const itemCount = useMemo(
    () => (cart ? cart.items.reduce((sum, entry) => sum + entry.quantity, 0) : 0),
    [cart]
  );

  const value = useMemo(
    () => ({
      cart,
      itemCount,
      addItem,
      setItemQuantity,
      clearCart,
      getItemQuantity,
    }),
    [cart, itemCount, addItem, setItemQuantity, clearCart, getItemQuantity]
  );

  return <CartContext.Provider value={value}>{children}</CartContext.Provider>;
}

export const useCart = () => useContext(CartContext);
