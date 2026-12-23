import { useState, useEffect } from 'react';
import { orderApi, deliveryApi, productApi, categoryApi, inventoryApi, paymentApi } from '../api';
import type { Order, Delivery, Product, Category, Payment } from '../types';
import toast from 'react-hot-toast';

export default function AdminDashboard() {
  const [activeTab, setActiveTab] = useState<'orders' | 'deliveries' | 'products' | 'inventory'>('orders');
  const [orders, setOrders] = useState<Order[]>([]);
  const [deliveries, setDeliveries] = useState<Delivery[]>([]);
  const [products, setProducts] = useState<Product[]>([]);
  const [stockItems, setStockItems] = useState<any[]>([]);

  const [newOrderStatus, setNewOrderStatus] = useState('CONFIRMED');
  const [newStage, setNewStage] = useState('IN_TRANSIT');

  const loadAll = async () => {
    try {
      const [d] = await Promise.all([
        deliveryApi.all().then(setDeliveries).catch(() => setDeliveries([])),
        productApi.list({ size: 100 }).then(setProducts).catch(() => setProducts([])),
        inventoryApi.all().then(setStockItems).catch(() => setStockItems([])),
      ]);
    } catch {
      toast.error('Failed to load admin data');
    }
  };

  useEffect(() => { loadAll(); }, [activeTab]);

  const advanceOrder = async (orderId: number, status: string) => {
    try {
      await orderApi.updateStatus(orderId, status);
      toast.success(`Order ${orderId} → ${status}`);
      loadAll();
    } catch (err: any) {
      toast.error(err.response?.data?.message || 'Failed to update order');
    }
  };

  const advanceDelivery = async (delivery: Delivery) => {
    try {
      if (delivery.status === 'COMPLETED') return;
      const stages = ['PICKED_UP', 'IN_TRANSIT', 'OUT_FOR_DELIVERY', 'DELIVERED'];
      const idx = stages.indexOf(delivery.currentStage || 'PICKED_UP');
      const next = stages[Math.min(idx + 1, stages.length - 1)];
      const completed = next === 'DELIVERED';
      await deliveryApi.updateStage(delivery.orderNumber, next, completed);
      toast.success(`Delivery for ${delivery.orderNumber} → ${next}`);
      loadAll();
    } catch (err: any) {
      toast.error(err.response?.data?.message || 'Failed to update delivery');
    }
  };

  const addProduct = async () => {
    const name = prompt('Product name:');
    if (!name) return;
    const price = prompt('Price:') || '0';
    const catId = prompt('Category ID (default 1):') || '1';
    try {
      await productApi.create({ name, price: Number(price), categoryId: Number(catId), rating: 0 });
      toast.success('Product added');
      loadAll();
    } catch (err: any) {
      toast.error(err.response?.data?.message || 'Failed to add product');
    }
  };

  const restock = async () => {
    const productId = prompt('Product ID:');
    const qty = prompt('Quantity:');
    if (!productId || !qty) return;
    try {
      await inventoryApi.upsert({ productId: Number(productId), quantity: Number(qty) });
      toast.success('Stock updated');
      loadAll();
    } catch (err: any) {
      toast.error(err.response?.data?.message || 'Failed to update stock');
    }
  };

  return (
    <div className="page">
      <h1 style={{ fontSize: '1.75rem', fontWeight: 700, marginBottom: '1rem' }}>Admin Dashboard</h1>

      <div style={{ display: 'flex', gap: '0.5rem', marginBottom: '1.5rem' }}>
        {(['orders', 'deliveries', 'products', 'inventory'] as const).map(tab => (
          <button
            key={tab}
            className={`btn btn-sm ${activeTab === tab ? 'btn-primary' : 'btn-outline'}`}
            onClick={() => setActiveTab(tab)}
          >
            {tab.charAt(0).toUpperCase() + tab.slice(1)}
          </button>
        ))}
      </div>

      {/* Deliveries tab */}
      {activeTab === 'deliveries' && (
        <div className="card">
          <div className="card-body">
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem' }}>
              <h3 style={{ fontWeight: 600 }}>All Deliveries</h3>
            </div>
            {deliveries.length === 0 ? (
              <p style={{ color: 'var(--text-muted)' }}>No deliveries yet.</p>
            ) : (
              <table className="table">
                <thead>
                  <tr><th>Order #</th><th>Partner</th><th>Stage</th><th>Status</th><th>Action</th></tr>
                </thead>
                <tbody>
                  {deliveries.map(d => (
                    <tr key={d.id}>
                      <td style={{ fontWeight: 600 }}>{d.orderNumber}</td>
                      <td>{d.deliveryPartnerName}</td>
                      <td>{d.currentStage}</td>
                      <td>
                        <span className={`badge ${d.status === 'COMPLETED' ? 'badge-success' : 'badge-warning'}`}>
                          {d.status}
                        </span>
                      </td>
                      <td>
                        {d.status !== 'COMPLETED' && (
                          <button className="btn btn-primary btn-sm" onClick={() => advanceDelivery(d)}>
                            Advance
                          </button>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </div>
        </div>
      )}

      {/* Products tab */}
      {activeTab === 'products' && (
        <div className="card">
          <div className="card-body">
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem' }}>
              <h3 style={{ fontWeight: 600 }}>Products</h3>
              <button className="btn btn-primary btn-sm" onClick={addProduct}>+ Add Product</button>
            </div>
            {products.length === 0 ? (
              <p style={{ color: 'var(--text-muted)' }}>No products found.</p>
            ) : (
              <table className="table">
                <thead>
                  <tr><th>ID</th><th>Name</th><th>Price</th><th>Category</th><th>Rating</th></tr>
                </thead>
                <tbody>
                  {products.map(p => (
                    <tr key={p.id}>
                      <td>{p.id}</td>
                      <td style={{ fontWeight: 500 }}>{p.name}</td>
                      <td>₹{p.price.toFixed(2)}</td>
                      <td>{p.category?.name ?? '—'}</td>
                      <td>{p.rating?.toFixed(1) ?? '—'}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </div>
        </div>
      )}

      {/* Inventory tab */}
      {activeTab === 'inventory' && (
        <div className="card">
          <div className="card-body">
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem' }}>
              <h3 style={{ fontWeight: 600 }}>Stock Levels</h3>
              <button className="btn btn-primary btn-sm" onClick={restock}>+ Restock</button>
            </div>
            {stockItems.length === 0 ? (
              <p style={{ color: 'var(--text-muted)' }}>No stock records yet.</p>
            ) : (
              <table className="table">
                <thead>
                  <tr><th>Product ID</th><th>Name</th><th>Total Qty</th><th>Reserved</th><th>Available</th></tr>
                </thead>
                <tbody>
                  {stockItems.map(s => (
                    <tr key={s.id}>
                      <td>{s.productId}</td>
                      <td>{s.productName || '—'}</td>
                      <td>{s.quantity}</td>
                      <td>{s.reservedQuantity}</td>
                      <td style={{ fontWeight: 600, color: (s.quantity - s.reservedQuantity) <= 5 ? 'var(--danger)' : 'var(--success)' }}>
                        {s.quantity - s.reservedQuantity}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </div>
        </div>
      )}

      {/* Orders tab — placeholder since orders API is per-user */}
      {activeTab === 'orders' && (
        <div className="card">
          <div className="card-body">
            <h3 style={{ fontWeight: 600, marginBottom: '1rem' }}>Orders</h3>
            <p style={{ color: 'var(--text-muted)' }}>
              Use the <strong>Deliveries</strong> tab to manage order lifecycle.
              Each order has an associated delivery record that tracks stage progression
              (PICKED_UP → IN_TRANSIT → OUT_FOR_DELIVERY → DELIVERED).
            </p>
            <div style={{ marginTop: '1rem', padding: '1rem', background: '#f9fafb', borderRadius: '8px' }}>
              <div style={{ fontWeight: 600, marginBottom: '0.5rem' }}>Available order statuses</div>
              <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap' }}>
                {['PLACED', 'CONFIRMED', 'PACKING', 'OUT_FOR_DELIVERY', 'DELIVERED', 'CANCELLED'].map(s => (
                  <span key={s} className="badge badge-info">{s.replace(/_/g, ' ')}</span>
                ))}
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
