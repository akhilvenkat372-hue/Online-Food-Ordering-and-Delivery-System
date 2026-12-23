import { Link, useNavigate } from 'react-router-dom';
import { useEffect } from 'react';
import { useAppStore } from '../store';

export default function Navbar() {
  const { isAuthenticated, userName, userRole, cart, cartTotal, logout, fetchCart } = useAppStore();
  const navigate = useNavigate();

  useEffect(() => {
    if (isAuthenticated) fetchCart();
  }, [isAuthenticated]);

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <nav className="navbar">
      <div className="navbar-inner">
        <Link to="/" className="navbar-brand">
          🍔 FoodOrder
        </Link>
        <ul className="navbar-links">
          <li><Link to="/products">Browse</Link></li>
          {isAuthenticated && (
            <>
              <li>
                <Link to="/cart">
                  🛒 Cart
                  {cart.length > 0 && (
                    <span className="badge badge-warning" style={{ marginLeft: '0.25rem' }}>
                      {cart.reduce((s, i) => s + i.quantity, 0)}
                    </span>
                  )}
                </Link>
              </li>
              <li><Link to="/orders">My Orders</Link></li>
              {userRole === 'ADMIN' && <li><Link to="/admin">Admin</Link></li>}
            </>
          )}
          {isAuthenticated ? (
            <>
              <li>
                <span style={{ fontSize: '0.85rem', color: 'var(--text-muted)', marginRight: '0.5rem' }}>
                  Hi, {userName}
                </span>
              </li>
              <li>
                <button className="btn btn-outline btn-sm" onClick={handleLogout}>
                  Logout
                </button>
              </li>
            </>
          ) : (
            <>
              <li><Link to="/login">Login</Link></li>
              <li><Link to="/register">Register</Link></li>
            </>
          )}
        </ul>
      </div>
    </nav>
  );
}
