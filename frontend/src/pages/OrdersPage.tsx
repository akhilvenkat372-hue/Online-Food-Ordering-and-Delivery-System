import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { orderApi } from '../api';
import { useAppStore } from '../store';
import type { Order } from '../types';
import toast from 'react-hot-toast';

const statusBadgeClass: Record<string, string> = {
  PLACED: 'badge-info',
  CONFIRMED: 'badge-info',
  PACKING: 'badge-warning',
  OUT_FOR_DELIVERY: 'badge-warning',
  DELIVERED: 'badge-success',
  CANCELLED: 'badge-danger',
};

export default function OrdersPage() {
  const [orders, setOrders] = useState<Order[]>([]);
  const [loading, setLoading] = useState(true);
  const { userId } = useAppStore();

  useEffect(() => {
    const load = async () => {
      if (!userId) return;
      setLoading(true);
      try {
        setOrders(await orderApi.userOrders(userId));
      } catch {
        toast.error('Failed to load orders');
      } finally {
        setLoading(false);
      }
    };
    load();
  }, [userId]);

  if (loading) return <div className="page"><p style={{ textAlign: 'center', padding: '2rem' }}>Loading orders…</p></div>;

  if (orders.length === 0) {
    return (
      <div className="page" style={{ textAlign: 'center', padding: '4rem 0' }}>
        <div style={{ fontSize: '3rem', marginBottom: '1rem' }}>📦</div>
        <h2>No orders yet</h2>
        <p style={{ color: 'var(--text-muted)', marginBottom: '1.5rem' }}>
          Your order history will appear here once you place an order.
        </p>
        <Link to="/products" className="btn btn-primary">Browse Products</Link>
      </div>
    );
  }

  return (
    <div className="page">
      <h1 style={{ fontSize: '1.75rem', fontWeight: 700, marginBottom: '1.5rem' }}>My Orders</h1>
      <div className="card">
        <table className="table">
          <thead>
            <tr>
              <th>Order #</th>
              <th>Date</th>
              <th>Items</th>
              <th>Total</th>
              <th>Status</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {orders.map(order => (
              <tr key={order.id} style={{ cursor: 'pointer' }} onClick={() => { window.location.href = `/orders/${order.id}`; }}>
                <td style={{ fontWeight: 600 }}>{order.orderNumber}</td>
                <td>{new Date(order.createdAt).toLocaleDateString()}</td>
                <td>{order.items?.length ?? 0} item(s)</td>
                <td style={{ fontWeight: 600 }}>₹{order.totalAmount.toFixed(2)}</td>
                <td>
                  <span className={`badge ${statusBadgeClass[order.status] || 'badge-info'}`}>
                    {order.status.replace(/_/g, ' ')}
                  </span>
                </td>
                <td><Link to={`/orders/${order.id}`} onClick={e => e.stopPropagation()}>View</Link></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
