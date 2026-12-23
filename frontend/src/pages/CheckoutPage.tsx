import { useState, FormEvent } from 'react';
import { useNavigate } from 'react-router-dom';
import toast from 'react-hot-toast';
import { useAppStore } from '../store';

export default function CheckoutPage() {
  const [address, setAddress] = useState('');
  const [city, setCity] = useState('');
  const [paymentMethod, setPaymentMethod] = useState('CASH_ON_DELIVERY');
  const [cardNumber, setCardNumber] = useState('');
  const [loading, setLoading] = useState(false);
  const { cart, cartTotal, placeOrder, userId } = useAppStore();
  const navigate = useNavigate();

  if (cart.length === 0) {
    return (
      <div className="page" style={{ textAlign: 'center', padding: '4rem 0' }}>
        <h2>Nothing to check out</h2>
        <p style={{ color: 'var(--text-muted)', marginBottom: '1rem' }}>Your cart is empty.</p>
      </div>
    );
  }

  const isCard = paymentMethod === 'CREDIT_CARD' || paymentMethod === 'DEBIT_CARD';

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setLoading(true);
    try {
      const order = await placeOrder(address, city);
      toast.success(`Order ${order.orderNumber} placed!`);
      navigate(`/orders/${order.id}`);
    } catch (err: any) {
      toast.error(err.response?.data?.message || 'Failed to place order');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="page" style={{ maxWidth: 600, margin: '0 auto' }}>
      <h1 style={{ fontSize: '1.75rem', fontWeight: 700, marginBottom: '1.5rem' }}>Checkout</h1>

      <div className="card" style={{ marginBottom: '1.5rem' }}>
        <div className="card-body">
          <h3 style={{ marginBottom: '1rem', fontWeight: 600 }}>Delivery Address</h3>
          <div className="form-group">
            <label className="form-label">Street Address</label>
            <input
              className="form-input"
              value={address}
              onChange={e => setAddress(e.target.value)}
              placeholder="123 Main Street, Apt 4B"
              required
            />
          </div>
          <div className="form-group">
            <label className="form-label">City</label>
            <input
              className="form-input"
              value={city}
              onChange={e => setCity(e.target.value)}
              placeholder="Mumbai"
              required
            />
          </div>
        </div>
      </div>

      <div className="card" style={{ marginBottom: '1.5rem' }}>
        <div className="card-body">
          <h3 style={{ marginBottom: '1rem', fontWeight: 600 }}>Payment Method</h3>
          <div style={{ display: 'flex', gap: '0.75rem', marginBottom: '1rem' }}>
            {[
              { label: 'Cash on Delivery', value: 'CASH_ON_DELIVERY' },
              { label: 'Credit Card', value: 'CREDIT_CARD' },
              { label: 'Debit Card', value: 'DEBIT_CARD' },
              { label: 'UPI', value: 'UPI' },
            ].map(m => (
              <button
                key={m.value}
                type="button"
                className={`btn btn-sm ${paymentMethod === m.value ? 'btn-primary' : 'btn-outline'}`}
                onClick={() => setPaymentMethod(m.value)}
              >
                {m.label}
              </button>
            ))}
          </div>

          {isCard && (
            <div className="form-group">
              <label className="form-label">Card Number</label>
              <input
                className="form-input"
                value={cardNumber}
                onChange={e => setCardNumber(e.target.value)}
                placeholder="4111 1111 1111 1111"
                maxLength={19}
              />
            </div>
          )}
        </div>
      </div>

      <div className="card">
        <div className="card-body">
          <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '0.5rem' }}>
            <span style={{ color: 'var(--text-muted)' }}>Items ({cart.reduce((s, i) => s + i.quantity, 0)})</span>
            <span>₹{cartTotal.toFixed(2)}</span>
          </div>
          <div style={{ display: 'flex', justifyContent: 'space-between', fontWeight: 700, fontSize: '1.1rem', borderTop: '1px solid var(--border)', paddingTop: '0.5rem' }}>
            <span>Total</span>
            <span style={{ color: 'var(--primary)' }}>₹{cartTotal.toFixed(2)}</span>
          </div>
        </div>
      </div>

      <button
        className="btn btn-primary"
        style={{ width: '100%', justifyContent: 'center', marginTop: '1.5rem', padding: '0.9rem' }}
        onClick={handleSubmit}
        disabled={loading || (isCard && cardNumber.length < 16)}
      >
        {loading ? 'Placing order…' : `Place Order · ₹${cartTotal.toFixed(2)}`}
      </button>
    </div>
  );
}
