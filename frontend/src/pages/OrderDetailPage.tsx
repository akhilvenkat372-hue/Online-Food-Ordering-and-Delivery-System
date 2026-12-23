import { useState, useEffect } from 'react';
import { useParams, Link } from 'react-router-dom';
import { orderApi, deliveryApi, paymentApi } from '../api';
import { useAppStore } from '../store';
import type { Order, Delivery, Payment, Review } from '../types';
import toast from 'react-hot-toast';

const STATUS_STAGES = ['PLACED', 'CONFIRMED', 'PACKING', 'OUT_FOR_DELIVERY', 'DELIVERED'];

function statusIndex(status: string): number {
  return STATUS_STAGES.indexOf(status);
}

export default function OrderDetailPage() {
  const { id } = useParams<{ id: string }>();
  const orderId = Number(id);
  const [order, setOrder] = useState<Order | null>(null);
  const [delivery, setDelivery] = useState<Delivery | null>(null);
  const [payments, setPayments] = useState<Payment[]>([]);
  const [reviews, setReviews] = useState<Review[]>([]);
  const [loading, setLoading] = useState(true);
  const [rating, setRating] = useState(5);
  const [comment, setComment] = useState('');
  const [submittingReview, setSubmittingReview] = useState(false);
  const { userId } = useAppStore();

  useEffect(() => {
    const load = async () => {
      try {
        const [o, pms] = await Promise.all([
          orderApi.get(orderId),
          paymentApi.forOrder(orderId),
        ]);
        setOrder(o);
        setPayments(pms);

        // Try to load delivery
        try {
          const d = await deliveryApi.getByOrderNumber(o.orderNumber);
          setDelivery(d);
        } catch {
          setDelivery(null);
        }

        // Load product reviews for first item
        if (o.items && o.items.length > 0) {
          try {
            setReviews(await orderApi.productReviews(o.items[0].productId));
          } catch {
            /* no reviews yet */
          }
        }
      } catch {
        toast.error('Failed to load order');
      } finally {
        setLoading(false);
      }
    };
    load();
  }, [orderId]);

  const submitReview = async () => {
    if (!order || !userId) return;
    if (!order.items || order.items.length === 0) return;
    setSubmittingReview(true);
    try {
      await orderApi.addReview(order.id, {
        productId: order.items[0].productId,
        rating,
        comment: comment || undefined,
        userId,
      });
      toast.success('Thank you for your review!');
      setReviews(await orderApi.productReviews(order.items[0].productId));
    } catch (err: any) {
      toast.error(err.response?.data?.message || 'Failed to submit review');
    } finally {
      setSubmittingReview(false);
    }
  };

  if (loading) return <div className="page"><p style={{ textAlign: 'center', padding: '2rem' }}>Loading order…</p></div>;
  if (!order) return <div className="page"><p>Order not found.</p><Link to="/orders">← Back to orders</Link></div>;

  const currentIdx = statusIndex(order.status);

  return (
    <div className="page" style={{ maxWidth: 700, margin: '0 auto' }}>
      <Link to="/orders" style={{ fontSize: '0.9rem', color: 'var(--text-muted)', display: 'inline-block', marginBottom: '1rem' }}>← Back to orders</Link>

      <h1 style={{ fontSize: '1.75rem', fontWeight: 700, marginBottom: '0.25rem' }}>{order.orderNumber}</h1>
      <p style={{ color: 'var(--text-muted)', marginBottom: '1.5rem' }}>
        Placed on {new Date(order.createdAt).toLocaleDateString()} · {order.address}, {order.city}
      </p>

      {/* Status timeline */}
      <div className="card" style={{ marginBottom: '1.5rem' }}>
        <div className="card-body">
          <h3 style={{ marginBottom: '1rem', fontWeight: 600 }}>Order Status</h3>
          <div className="timeline">
            {STATUS_STAGES.map((stage, i) => {
              const isDone = i < currentIdx || order.status === 'DELIVERED';
              const isCurrent = i === currentIdx;
              return (
                <div key={stage} className="timeline-item">
                  <div className={`timeline-dot ${isDone ? 'active' : isCurrent ? 'current' : ''}`} />
                  <div>
                    <div style={{ fontWeight: 600, fontSize: '0.9rem' }}>{stage.replace(/_/g, ' ')}</div>
                    {isCurrent && <div style={{ fontSize: '0.8rem', color: 'var(--accent)' }}>In progress</div>}
                  </div>
                </div>
              );
            })}
          </div>
          {delivery && (
            <div style={{ marginTop: '1rem', paddingTop: '1rem', borderTop: '1px solid var(--border)', fontSize: '0.875rem' }}>
              <div><strong>Partner:</strong> {delivery.deliveryPartnerName}</div>
              {delivery.deliveryPartnerPhone && <div><strong>Phone:</strong> {delivery.deliveryPartnerPhone}</div>}
              {delivery.currentStage && <div><strong>Stage:</strong> {delivery.currentStage}</div>}
            </div>
          )}
        </div>
      </div>

      {/* Order items */}
      <div className="card" style={{ marginBottom: '1.5rem' }}>
        <div className="card-body">
          <h3 style={{ marginBottom: '0.75rem', fontWeight: 600 }}>Items</h3>
          <table className="table">
            <thead>
              <tr><th>Product</th><th>Price</th><th>Qty</th><th>Total</th></tr>
            </thead>
            <tbody>
              {order.items?.map(item => (
                <tr key={item.id}>
                  <td>{item.productName}</td>
                  <td>₹{item.unitPrice.toFixed(2)}</td>
                  <td>{item.quantity}</td>
                  <td style={{ fontWeight: 600 }}>₹{item.totalPrice.toFixed(2)}</td>
                </tr>
              ))}
              <tr style={{ borderTop: '2px solid var(--border)' }}>
                <td colSpan={3} style={{ textAlign: 'right', fontWeight: 600 }}>Total</td>
                <td style={{ fontWeight: 700, fontSize: '1.1rem', color: 'var(--primary)' }}>₹{order.totalAmount.toFixed(2)}</td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

      {/* Payments */}
      {payments.length > 0 && (
        <div className="card" style={{ marginBottom: '1.5rem' }}>
          <div className="card-body">
            <h3 style={{ marginBottom: '0.75rem', fontWeight: 600 }}>Payment</h3>
            {payments.map(p => (
              <div key={p.id} style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                <div>
                  <span className={`badge ${p.status === 'SUCCESS' ? 'badge-success' : p.status === 'FAILED' ? 'badge-danger' : 'badge-warning'}`}>
                    {p.status}
                  </span>{' '}
                  <span style={{ fontWeight: 600 }}>₹{p.amount.toFixed(2)}</span>
                  <span style={{ color: 'var(--text-muted)', fontSize: '0.85rem' }}> · {p.method}</span>
                </div>
                {p.transactionRef && <span style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>{p.transactionRef}</span>}
              </div>
            ))}
          </div>
        </div>
      )}

      {/* Review section */}
      {order.status === 'DELIVERED' && (
        <div className="card" style={{ marginBottom: '1.5rem' }}>
          <div className="card-body">
            <h3 style={{ marginBottom: '1rem', fontWeight: 600 }}>Rate this order</h3>
            <div style={{ display: 'flex', gap: '0.5rem', marginBottom: '1rem' }}>
              {[1, 2, 3, 4, 5].map(n => (
                <button
                  key={n}
                  className={`btn btn-sm ${n <= rating ? 'btn-primary' : 'btn-outline'}`}
                  onClick={() => setRating(n)}
                >
                  ★ {n}
                </button>
              ))}
            </div>
            <div className="form-group">
              <label className="form-label">Comment (optional)</label>
              <textarea
                className="form-input"
                rows={3}
                value={comment}
                onChange={e => setComment(e.target.value)}
                placeholder="What did you think?"
              />
            </div>
            <button className="btn btn-primary" onClick={submitReview} disabled={submittingReview}>
              {submittingReview ? 'Submitting…' : 'Submit Review'}
            </button>
          </div>
        </div>
      )}

      {/* Existing reviews */}
      {reviews.length > 0 && (
        <div className="card">
          <div className="card-body">
            <h3 style={{ marginBottom: '1rem', fontWeight: 600 }}>Customer Reviews</h3>
            {reviews.map(r => (
              <div key={r.id} style={{ padding: '0.75rem 0', borderBottom: '1px solid var(--border)' }}>
                <div style={{ color: 'var(--accent)', fontSize: '0.9rem' }}>{'★'.repeat(r.rating)}{'☆'.repeat(5 - r.rating)}</div>
                {r.comment && <div style={{ marginTop: '0.25rem', fontSize: '0.9rem', color: 'var(--text-muted)' }}>{r.comment}</div>}
                <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)', marginTop: '0.25rem' }}>
                  {new Date(r.createdAt).toLocaleDateString()}
                </div>
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}
