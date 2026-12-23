import { create } from 'zustand';
import { authApi, cartApi, orderApi, paymentApi, userApi } from './api';
import type { CartItem, Order, OrderRequest } from './types';
import toast from 'react-hot-toast';

interface AuthState {
  token: string | null;
  userId: number | null;
  userName: string | null;
  userRole: string | null;
  isAuthenticated: boolean;
}

interface AppState extends AuthState {
  cart: CartItem[];
  cartTotal: number;

  // Auth
  login: (email: string, password: string) => Promise<void>;
  register: (email: string, password: string, name?: string) => Promise<void>;
  logout: () => void;

  // Cart
  fetchCart: () => Promise<void>;
  addToCart: (productId: number, productName: string, price: number, quantity?: number) => Promise<void>;
  updateCartQuantity: (productId: number, quantity: number) => Promise<void>;
  removeFromCart: (productId: number) => Promise<void>;
  clearCart: () => Promise<void>;

  // Orders
  placeOrder: (address: string, city: string) => Promise<Order>;
  trackOrder: (orderId: number) => Promise<Order>;
}

// Hydrate from localStorage
const initialToken = localStorage.getItem('token');
const initialUserId = localStorage.getItem('userId');
const initialUserName = localStorage.getItem('userName');
const initialUserRole = localStorage.getItem('userRole');

export const useAppStore = create<AppState>((set, get) => ({
  token: initialToken,
  userId: initialUserId ? Number(initialUserId) : null,
  userName: initialUserName,
  userRole: initialUserRole,
  isAuthenticated: !!initialToken,
  cart: [],
  cartTotal: 0,

  // ─── Auth ───────────────────────────────────────────────
  login: async (email, password) => {
    try {
      const res = await authApi.login({ email, password });
      localStorage.setItem('token', res.token);
      localStorage.setItem('userId', String(res.userId));
      localStorage.setItem('userName', res.name);
      localStorage.setItem('userRole', res.role);
      set({
        token: res.token,
        userId: res.userId,
        userName: res.name,
        userRole: res.role,
        isAuthenticated: true,
      });
      toast.success(`Welcome back, ${res.name}!`);
    } catch (err: any) {
      toast.error(err.response?.data?.message || 'Login failed');
      throw err;
    }
  },

  register: async (email, password, name) => {
    try {
      const res = await authApi.register({ email, password, name });
      localStorage.setItem('token', res.token);
      localStorage.setItem('userId', String(res.userId));
      localStorage.setItem('userName', res.name);
      localStorage.setItem('userRole', res.role);
      set({
        token: res.token,
        userId: res.userId,
        userName: res.name,
        userRole: res.role,
        isAuthenticated: true,
      });
      toast.success('Account created successfully!');
    } catch (err: any) {
      toast.error(err.response?.data?.message || 'Registration failed');
      throw err;
    }
  },

  logout: () => {
    localStorage.removeItem('token');
    localStorage.removeItem('userId');
    localStorage.removeItem('userName');
    localStorage.removeItem('userRole');
    set({
      token: null,
      userId: null,
      userName: null,
      userRole: null,
      isAuthenticated: false,
      cart: [],
      cartTotal: 0,
    });
    toast.success('Logged out');
  },

  // ─── Cart ───────────────────────────────────────────────
  fetchCart: async () => {
    const { userId } = get();
    if (!userId) return;
    try {
      const items = await cartApi.get(userId);
      const total = items.reduce((sum, i) => sum + i.totalPrice, 0);
      set({ cart: items, cartTotal: total });
    } catch {
      /* ignore */
    }
  },

  addToCart: async (productId, productName, price, quantity = 1) => {
    const { userId } = get();
    if (!userId) return;
    try {
      await cartApi.add(userId, { productId, quantity, productName, price });
      await get().fetchCart();
      toast.success(`Added ${productName} to cart`);
    } catch (err: any) {
      toast.error(err.response?.data?.message || 'Failed to add to cart');
    }
  },

  updateCartQuantity: async (productId, quantity) => {
    const { userId } = get();
    if (!userId || quantity < 1) return;
    try {
      await cartApi.updateQuantity(userId, productId, quantity);
      await get().fetchCart();
    } catch (err: any) {
      toast.error('Failed to update quantity');
    }
  },

  removeFromCart: async (productId) => {
    const { userId } = get();
    if (!userId) return;
    try {
      await cartApi.remove(userId, productId);
      await get().fetchCart();
      toast.success('Item removed from cart');
    } catch (err: any) {
      toast.error('Failed to remove item');
    }
  },

  clearCart: async () => {
    const { userId } = get();
    if (!userId) return;
    try {
      await cartApi.clear(userId);
      set({ cart: [], cartTotal: 0 });
      toast.success('Cart cleared');
    } catch {
      /* ignore */
    }
  },

  // ─── Orders ─────────────────────────────────────────────
  placeOrder: async (address, city) => {
    const { userId, cart, isAuthenticated } = get();
    if (!userId || !isAuthenticated) throw new Error('Not authenticated');

    const orderRequest: OrderRequest = {
      userId,
      address,
      city,
      items: cart.map((c) => ({
        productId: c.productId,
        productName: c.productName,
        unitPrice: c.price,
        quantity: c.quantity,
      })),
    };

    const order = await orderApi.place(orderRequest);

    // Process payment (COD by default)
    try {
      await paymentApi.process({
        orderId: order.id,
        userId,
        amount: order.totalAmount,
        method: 'CASH_ON_DELIVERY',
      });
      toast.success('Payment registered (COD)');
    } catch (err: any) {
      toast.error('Payment step failed: ' + (err.response?.data?.message || 'unknown'));
    }

    await get().clearCart();
    return order;
  },

  trackOrder: async (orderId) => {
    return orderApi.get(orderId);
  },
}));
