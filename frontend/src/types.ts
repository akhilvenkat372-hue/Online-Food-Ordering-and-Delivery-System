export interface Category {
  id: number;
  name: string;
  description?: string;
  imageUrl?: string;
}

export interface Product {
  id: number;
  name: string;
  description?: string;
  price: number;
  imageUrl?: string;
  rating: number;
  category?: Category;
  createdAt?: string;
}

export interface CartItem {
  id: number;
  userId: number;
  productId: number;
  productName: string;
  price: number;
  quantity: number;
  imageUrl?: string;
  totalPrice: number;
}

export interface Order {
  id: number;
  orderNumber: string;
  userId: number;
  address: string;
  city: string;
  totalAmount: number;
  status: string;
  createdAt: string;
  items?: OrderItem[];
}

export interface OrderItem {
  id: number;
  productId: number;
  productName: string;
  unitPrice: number;
  quantity: number;
  totalPrice: number;
}

export interface OrderRequest {
  userId: number;
  address: string;
  city: string;
  items: OrderRequestItem[];
}

export interface OrderRequestItem {
  productId: number;
  productName: string;
  unitPrice: number;
  quantity: number;
}

export interface Payment {
  id: number;
  orderId: number;
  userId: number;
  amount: number;
  method: string;
  status: string;
  transactionRef?: string;
  processedAt?: string;
}

export interface Delivery {
  id: number;
  orderId: number;
  orderNumber: string;
  deliveryPartnerName?: string;
  deliveryPartnerPhone?: string;
  status: string;
  currentStage?: string;
  scheduledFor?: string;
  completedAt?: string;
}

export interface Review {
  id: number;
  orderId: number;
  productId: number;
  rating: number;
  comment?: string;
  userId: number;
  createdAt: string;
}

export interface AuthResponse {
  token: string;
  email: string;
  name: string;
  role: string;
  userId: number;
}

export interface Notification {
  id: number;
  userId: number;
  type: string;
  message: string;
  referenceId?: string;
  createdAt: string;
}

export interface UserProfile {
  id: number;
  userId: number;
  name: string;
  phone?: string;
  address?: string;
  city?: string;
  country?: string;
  role: string;
}
