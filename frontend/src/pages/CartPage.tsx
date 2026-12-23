import { Link } from 'react-router-dom';
import { useEffect } from 'react';
import { useAppStore } from '../store';

export default function CartPage() {
  const { cart, cartTotal, updateCartQuantity, removeFromCart, clearCart, fetchCart } = useAppStore();

  useEffect(() => { fetchCart(); }, []);

  if (cart.length === 0) {
    return (
      <div className="page" style={{ textAlign: 'center', padding: '4rem 0' }}>
        <div style={{ fontSize: '3rem', marginBottom: '1rem' }}>🛒</div>
        <h2 style={{ marginBottom: '0.5rem' }}>Your cart is empty</h2>
        <p style={{ color: 'var(--text-muted)', marginBottom: '1.5rem' }}>
          Browse our products and add something you like.
        </p>
        <Link to="/products" className="btn btn-primary">Browse Products</Link>
      </div>
    );
  }

  return (
    <div className="page">
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem' }}>
        <h1 style={{ fontSize: '1.75rem', fontWeight: 700 }}>Shopping Cart</h1>
        <button className="btn btn-outline btn-sm" onClick={clearCart}>Clear Cart</button>
      </div>

      <div className="card">
        <div className="card-body">
          {cart.map(item => (
            <div key={item.id} className="cart-item">
              <div>
                <div style={{ fontWeight: 600 }}>{item.productName}</div>
                <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>
                  ₹{item.price.toFixed(2)} each
                </div>
              </div>
              <div className="quantity-controls">
                <button className="quantity-btn" onClick={() => updateCartQuantity(item.productId, item.quantity - 1)}>−</button>
                <span style={{ minWidth: '2rem', textAlign: 'center', fontWeight: 600 }}>{item.quantity}</span>
                <button className="quantity-btn" onClick={() => updateCartQuantity(item.productId, item.quantity + 1)}>+</button>
              </div>
              <div style={{ fontWeight: 700, minWidth: '5rem', textAlign: 'right' }}>
                ₹{item.totalPrice.toFixed(2)}
              </div>
              <button className="btn btn-danger btn-sm" onClick={() => removeFromCart(item.productId)}>✕</button>
            </div>
          ))}

          <div style={{ marginTop: '1.5rem', paddingTop: '1rem', borderTop: '2px solid var(--border)' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <div>
                <span style={{ fontSize: '1.25rem', fontWeight: 700 }}>Total:</span>{' '}
                <span style={{ fontSize: '1.5rem', fontWeight: 800, color: 'var(--primary)' }}>₹{cartTotal.toFixed(2)}</span>
              </div>
              <Link to="/checkout" className="btn btn-primary">Proceed to Checkout</Link>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
