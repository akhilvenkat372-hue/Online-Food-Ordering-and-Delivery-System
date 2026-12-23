import { useState, useEffect } from 'react';
import { productApi, categoryApi } from '../api';
import { useAppStore } from '../store';
import type { Product, Category } from '../types';
import toast from 'react-hot-toast';

export default function ProductsPage() {
  const [products, setProducts] = useState<Product[]>([]);
  const [categories, setCategories] = useState<Category[]>([]);
  const [loading, setLoading] = useState(true);
  const [name, setName] = useState('');
  const [categoryId, setCategoryId] = useState<number | undefined>();
  const [minPrice, setMinPrice] = useState<number | undefined>();
  const [maxPrice, setMaxPrice] = useState<number | undefined>();
  const { addToCart } = useAppStore();

  const loadProducts = async () => {
    setLoading(true);
    try {
      const data = await productApi.list({ categoryId, name, minPrice, maxPrice });
      setProducts(data);
    } catch (err: any) {
      toast.error('Failed to load products');
    } finally {
      setLoading(false);
    }
  };

  const loadCategories = async () => {
    try {
      setCategories(await categoryApi.list());
    } catch {
      /* ignore */
    }
  };

  useEffect(() => { loadCategories(); }, []);
  useEffect(() => { loadProducts(); }, [categoryId, minPrice, maxPrice]);

  return (
    <div className="page">
      <h1 style={{ fontSize: '1.75rem', fontWeight: 700, marginBottom: '1rem' }}>Browse Products</h1>

      <div className="filter-bar">
        <input
          placeholder="Search products…"
          value={name}
          onChange={e => setName(e.target.value)}
          onKeyDown={e => e.key === 'Enter' && loadProducts()}
          style={{ minWidth: 200 }}
        />
        <select value={categoryId ?? ''} onChange={e => setCategoryId(e.target.value ? Number(e.target.value) : undefined)}>
          <option value="">All categories</option>
          {categories.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}
        </select>
        <input
          type="number"
          placeholder="Min ₹"
          value={minPrice ?? ''}
          onChange={e => setMinPrice(e.target.value ? Number(e.target.value) : undefined)}
          style={{ width: 100 }}
        />
        <input
          type="number"
          placeholder="Max ₹"
          value={maxPrice ?? ''}
          onChange={e => setMaxPrice(e.target.value ? Number(e.target.value) : undefined)}
          style={{ width: 100 }}
        />
        <button className="btn btn-outline btn-sm" onClick={loadProducts}>Search</button>
      </div>

      {loading ? (
        <p style={{ padding: '2rem 0', textAlign: 'center', color: 'var(--text-muted)' }}>Loading products…</p>
      ) : products.length === 0 ? (
        <p style={{ padding: '2rem 0', textAlign: 'center', color: 'var(--text-muted)' }}>No products found.</p>
      ) : (
        <div className="product-grid">
          {products.map(p => (
            <div key={p.id} className="product-card">
              <div className="product-card-img">
                {p.imageUrl ? <img src={p.imageUrl} alt={p.name} style={{ width: '100%', height: '100%', objectFit: 'cover' }} /> : '🍽️'}
              </div>
              <div className="product-card-body">
                <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)', marginBottom: '0.25rem' }}>
                  {p.category?.name}
                </div>
                <div className="product-card-name">{p.name}</div>
                <div style={{ color: 'var(--text-muted)', fontSize: '0.85rem', marginBottom: '0.5rem' }}>
                  {p.description?.slice(0, 60)}{(p.description?.length ?? 0) > 60 ? '…' : ''}
                </div>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                  <span className="product-card-price">₹{p.price.toFixed(2)}</span>
                  <span className="product-card-rating">★ {p.rating?.toFixed(1)}</span>
                </div>
                <button
                  className="btn btn-primary btn-sm"
                  style={{ width: '100%', justifyContent: 'center', marginTop: '0.75rem' }}
                  onClick={() => addToCart(p.id, p.name, p.price)}
                >
                  Add to Cart
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
