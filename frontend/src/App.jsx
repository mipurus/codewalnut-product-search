import { useEffect, useState } from 'react';

const PAGE_SIZE = 20;

function formatUsd(priceCents) {
  return new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency: 'USD'
  }).format(priceCents / 100);
}

export default function App() {
  const [query, setQuery] = useState('');
  const [debouncedQuery, setDebouncedQuery] = useState('');
  const [category, setCategory] = useState('');
  const [page, setPage] = useState(0);

  const [data, setData] = useState({ items: [], page: 0, size: PAGE_SIZE, total: 0, totalPages: 0 });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    const timer = setTimeout(() => {
      setDebouncedQuery(query);
    }, 300);
    return () => clearTimeout(timer);
  }, [query]);

  useEffect(() => {
    const controller = new AbortController();

    async function fetchProducts() {
      setLoading(true);
      setError('');
      try {
        const params = new URLSearchParams({
          q: debouncedQuery,
          category,
          page: String(page),
          size: String(PAGE_SIZE)
        });
        const res = await fetch(`/api/products/search?${params.toString()}`, {
          signal: controller.signal
        });
        if (!res.ok) {
          const body = await res.json().catch(() => ({}));
          throw new Error(body.error || `Request failed (${res.status})`);
        }
        const json = await res.json();
        setData(json);
      } catch (err) {
        if (err.name !== 'AbortError') {
          setError(err.message || 'Failed to load products.');
        }
      } finally {
        if (!controller.signal.aborted) {
          setLoading(false);
        }
      }
    }

    fetchProducts();
    return () => controller.abort();
  }, [debouncedQuery, category, page]);

  function handleQueryChange(e) {
    setQuery(e.target.value);
    setPage(0);
  }

  function handleCategoryChange(e) {
    setCategory(e.target.value);
    setPage(0);
  }

  return (
    <main style={{ maxWidth: 800, margin: '2rem auto', padding: '0 1rem', fontFamily: 'system-ui, sans-serif' }}>
      <h1>Product Search</h1>

      <form onSubmit={(e) => e.preventDefault()} style={{ display: 'flex', gap: '1rem', flexWrap: 'wrap', marginBottom: '1.5rem' }}>
        <div style={{ flex: '1 1 260px' }}>
          <label htmlFor="search-input" style={{ display: 'block', fontWeight: 600, marginBottom: 4 }}>
            Product name prefix
          </label>
          <input
            id="search-input"
            type="text"
            value={query}
            onChange={handleQueryChange}
            placeholder="e.g. alpha or A+B"
            maxLength={80}
            style={{ width: '100%', padding: '0.5rem', boxSizing: 'border-box' }}
          />
        </div>

        <div style={{ minWidth: 180 }}>
          <label htmlFor="category-select" style={{ display: 'block', fontWeight: 600, marginBottom: 4 }}>
            Category
          </label>
          <select
            id="category-select"
            value={category}
            onChange={handleCategoryChange}
            style={{ width: '100%', padding: '0.5rem' }}
          >
            <option value="">All Categories</option>
            <option value="TOOLS">TOOLS</option>
            <option value="OFFICE">OFFICE</option>
            <option value="ELECTRONICS">ELECTRONICS</option>
          </select>
        </div>
      </form>

      {error && (
        <div role="alert" style={{ padding: '0.75rem', background: '#fee2e2', color: '#991b1b', borderRadius: 4, marginBottom: '1rem' }}>
          {error}
        </div>
      )}

      <p style={{ color: '#4b5563', marginBottom: '0.75rem' }}>
        {loading ? 'Loading...' : `${data.total} product${data.total === 1 ? '' : 's'} found`}
      </p>

      {!loading && !error && data.items.length === 0 ? (
        <p>No matching active products.</p>
      ) : (
        <table style={{ width: '100%', borderCollapse: 'collapse', marginBottom: '1rem' }}>
          <thead>
            <tr style={{ textAlign: 'left', borderBottom: '2px solid #e5e7eb' }}>
              <th style={{ padding: '0.5rem' }}>ID</th>
              <th style={{ padding: '0.5rem' }}>Name</th>
              <th style={{ padding: '0.5rem' }}>Category</th>
              <th style={{ padding: '0.5rem', textAlign: 'right' }}>Price</th>
            </tr>
          </thead>
          <tbody>
            {data.items.map((item) => (
              <tr key={item.id} style={{ borderBottom: '1px solid #e5e7eb' }}>
                <td style={{ padding: '0.5rem' }}>{item.id}</td>
                <td style={{ padding: '0.5rem' }}>{item.name}</td>
                <td style={{ padding: '0.5rem' }}>{item.category}</td>
                <td style={{ padding: '0.5rem', textAlign: 'right' }}>{formatUsd(item.priceCents)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}

      <nav aria-label="Pagination" style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
        <button
          type="button"
          onClick={() => setPage((p) => Math.max(0, p - 1))}
          disabled={loading || page <= 0}
        >
          Previous
        </button>
        <span>
          Page {data.totalPages === 0 ? 0 : data.page + 1} of {data.totalPages}
        </span>
        <button
          type="button"
          onClick={() => setPage((p) => p + 1)}
          disabled={loading || page + 1 >= data.totalPages}
        >
          Next
        </button>
      </nav>
    </main>
  );
}
