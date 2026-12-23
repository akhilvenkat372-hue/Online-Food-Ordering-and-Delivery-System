import axios from 'axios';
import type {
  AuthResponse, CartItem, Category, Delivery, Notification,
  Order, OrderRequest, Payment, Product, Review, UserProfile,
} from './types';

const api = axios.create({
  baseURL: '/',
  headers: { 'Content-Type': 'application/json' },
});

// Attach JWT to every request
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// On 401 redirect to login
api.interceptors.response.use(
  (res) => res,
  (err) => {
    if (err.response?.status === 401) {
      localStorage.removeItem('token');
      localStorage.removeItem('userId');
      localStorage.removeItem('userName');
      window.location.href = '/login';
    }
    return Promise.reject(err);
  }
);

// ─── Auth ──────────────────────────────────────────────
export const authApi = {
  register: (data: { email: string; password: string; name?: string }) =>
    api.post<AuthResponse>('/auth/register', data).then(r => r.data),
  login: (data: { email: string; password: string }) =>
    api.post<AuthResponse>('/auth/login', data).then(r => r.data),
};

// ─── Products ───────────────────────────────────────────
export const productApi = {
  list: (params: { categoryId?: number; name?: string; minPrice?: number; maxPrice?: number; page?: number; size?: number }) =>
    api.get<Product[]>('/products', { params }).then(r => r.data),
  get: (id: number) =>
    api.get<Product>(`/products/${id}`).then(r => r.data),
  create: (data: { name: string; description?: string; price: number; imageUrl?: string; rating?: number; categoryId: number }) =>
    api.post<Product>('/products', data).then(r => r.data),
  update: (id: number, data: any) =>
    api.put<Product>(`/products/${id}`, data).then(r => r.data),
  delete: (id: number) =>
    api.delete(`/products/${id}`),
};

// ─── Categories ─────────────────────────────────────────
export const categoryApi = {
  list: () =>
    api.get<Category[]>('/categories').then(r => r.data),
  create: (data: { name: string; description?: string; imageUrl?: string }) =>
    api.post<Category>('/categories', data).then(r => r.data),
  delete: (id: number) =>
    api.delete(`/categories/${id}`),
};

// ─── Cart ───────────────────────────────────────────────
export const cartApi = {
  get: (userId: number) =>
    api.get<CartItem[]>(`/carts/${userId}`).then(r => r.data),
  add: (userId: number, data: { productId: number; quantity: number; productName: string; price: number; imageUrl?: string }) =>
    api.post<CartItem>(`/carts/${userId}`, data).then(r => r.data),
  updateQuantity: (userId: number, productId: number, quantity: number) =>
    api.patch<CartItem>(`/carts/${userId}/${productId}`, { quantity }).then(r => r.data),
  remove: (userId: number, productId: number) =>
    api.delete(`/carts/${userId}/${productId}`),
  clear: (userId: number) =>
    api.delete(`/carts/${userId}`),
};

// ─── Orders ─────────────────────────────────────────────
export const orderApi = {
  place: (data: OrderRequest) =>
    api.post<Order>('/orders', data).then(r => r.data),
  get: (id: number) =>
    api.get<Order>(`/orders/${id}`).then(r => r.data),
  userOrders: (userId: number) =>
    api.get<Order[]>(`/orders/user/${userId}`).then(r => r.data),
  updateStatus: (id: number, status: string) =>
    api.patch<Order>(`/orders/${id}/status`, null, { params: { status } }).then(r => r.data),
  addReview: (orderId: number, data: { productId: number; rating: number; comment?: string; userId: number }) =>
    api.post<Review>(`/orders/${orderId}/review`, data).then(r => r.data),
  productReviews: (productId: number) =>
    api.get<Review[]>(`/orders/review/product/${productId}`).then(r => r.data),
};

// ─── Payments ───────────────────────────────────────────
export const paymentApi = {
  process: (data: { orderId: number; userId: number; amount: number; method: string; cardNumber?: string; upiId?: string }) =>
    api.post<Payment>('/payments', data).then(r => r.data),
  forOrder: (orderId: number) =>
    api.get<Payment[]>(`/payments/order/${orderId}`).then(r => r.data),
  refund: (orderId: number, reason?: string) =>
    api.post<Payment>(`/payments/order/${orderId}/refund`, null, { params: { reason } }).then(r => r.data),
};

// ─── Delivery ───────────────────────────────────────────
export const deliveryApi = {
  getByOrderNumber: (orderNumber: string) =>
    api.get<Delivery>(`/deliveries/${orderNumber}`).then(r => r.data),
  forOrder: (orderId: number) =>
    api.get<Delivery[]>(`/deliveries/order/${orderId}`).then(r => r.data),
  all: () =>
    api.get<Delivery[]>('/deliveries').then(r => r.data),
  updateStage: (orderNumber: string, stage: string, completed = false) =>
    api.patch<Delivery>(`/deliveries/${orderNumber}/stage`, null, { params: { stage, completed } }).then(r => r.data),
  complete: (orderNumber: string) =>
    api.patch<Delivery>(`/deliveries/${orderNumber}/complete`).then(r => r.data),
};

// ─── Notifications ──────────────────────────────────────
export const notificationApi = {
  forUser: (userId: number) =>
    api.get<Notification[]>(`/notifications/user/${userId}`).then(r => r.data),
};

// ─── Users ──────────────────────────────────────────────
export const userApi = {
  get: (userId: number) =>
    api.get<UserProfile>(`/users/${userId}`).then(r => r.data),
  upsert: (userId: number, data: Partial<UserProfile>) =>
    api.post<UserProfile>(`/users/${userId}`, data).then(r => r.data),
};

// ─── Inventory ──────────────────────────────────────────
export const inventoryApi = {
  all: () =>
    api.get<any[]>('/inventory').then(r => r.data),
  forProduct: (productId: number) =>
    api.get<any>(`/inventory/product/${productId}`).then(r => r.data),
  upsert: (data: { productId: number; productName?: string; quantity: number }) =>
    api.post<any>('/inventory', data).then(r => r.data),
};

export default api;
