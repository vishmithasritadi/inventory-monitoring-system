import { useEffect, useState, useCallback } from 'react';
import { ArrowUpRight, ArrowDownRight, AlertTriangle } from 'lucide-react';
import api, { extractErrorMessage } from '../services/api';

export default function InventoryPage() {
  const [products, setProducts] = useState([]);
  const [transactions, setTransactions] = useState([]);
  const [alerts, setAlerts] = useState([]);
  const [selectedProductId, setSelectedProductId] = useState('');
  const [quantity, setQuantity] = useState('1');
  const [notes, setNotes] = useState('');
  const [actionType, setActionType] = useState('IN');
  const [submitting, setSubmitting] = useState(false);

  const [filterProduct, setFilterProduct] = useState('');
  const [filterType, setFilterType] = useState('');
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const loadData = useCallback(async () => {
    try {
      const txParams = {};
      if (filterProduct) txParams.productId = filterProduct;
      if (filterType) txParams.type = filterType;

      const [prodRes, txRes, alertRes] = await Promise.all([
        api.get('/products'),
        api.get('/inventory/transactions', { params: txParams }),
        api.get('/inventory/alerts')
      ]);

      setProducts(prodRes.data);
      setTransactions(txRes.data);
      setAlerts(alertRes.data);
      if (!selectedProductId && prodRes.data.length > 0) {
        setSelectedProductId(String(prodRes.data[0].id));
      }
    } catch (err) {
      setError(extractErrorMessage(err, 'Failed to load inventory data'));
    }
  }, [filterProduct, filterType, selectedProductId]);

  useEffect(() => {
    loadData();
  }, [loadData]);

  const selectedProduct = products.find((p) => String(p.id) === String(selectedProductId));

  const handleStockSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess('');
    setSubmitting(true);

    try {
      const endpoint = actionType === 'IN' ? '/inventory/in' : '/inventory/out';
      const res = await api.post(endpoint, {
        productId: Number(selectedProductId),
        quantity: Number(quantity),
        notes: notes.trim()
      });

      const tx = res.data;
      setSuccess(
        `${tx.transactionType === 'IN' ? 'Added' : 'Dispatched'} ${tx.quantity} unit(s) of ${tx.productName}. New stock: ${tx.newQuantity}.`
      );
      setQuantity('1');
      setNotes('');
      await loadData();
    } catch (err) {
      setError(extractErrorMessage(err, 'Failed to process stock transaction'));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div>
      {error && <div className="alert-banner alert-error">{error}</div>}
      {success && <div className="alert-banner alert-success">{success}</div>}

      {alerts.length > 0 && (
        <div className="alert-banner alert-warning">
          <AlertTriangle size={18} />
          <span>
            <strong>{alerts.length} product(s)</strong> require attention (low stock or out of stock):{' '}
            {alerts.slice(0, 4).map((a) => `${a.name} (${a.quantity})`).join(', ')}
            {alerts.length > 4 ? ` and ${alerts.length - 4} more.` : '.'}
          </span>
        </div>
      )}

      <div className="grid-2">
        <div className="card" style={{ marginBottom: 0 }}>
          <div className="card-header">
            <div>
              <div className="card-title">Record Stock Movement</div>
              <div className="card-subtitle">Incoming replenishment or outgoing dispatch</div>
            </div>
          </div>
          <div className="card-body">
            <div style={{ display: 'flex', gap: 10, marginBottom: 18 }}>
              <button
                type="button"
                className={`btn ${actionType === 'IN' ? 'btn-success' : 'btn-outline'}`}
                style={{ flex: 1 }}
                onClick={() => setActionType('IN')}
              >
                <ArrowUpRight size={17} />
                <span>Incoming Stock (IN)</span>
              </button>
              <button
                type="button"
                className={`btn ${actionType === 'OUT' ? 'btn-primary' : 'btn-outline'}`}
                style={{ flex: 1 }}
                onClick={() => setActionType('OUT')}
              >
                <ArrowDownRight size={17} />
                <span>Outgoing Stock (OUT)</span>
              </button>
            </div>

            <form onSubmit={handleStockSubmit}>
              <div className="form-group">
                <label className="form-label">Select Product</label>
                <select
                  className="select"
                  value={selectedProductId}
                  onChange={(e) => setSelectedProductId(e.target.value)}
                  required
                >
                  {products.map((p) => (
                    <option key={p.id} value={p.id}>
                      {p.productCode} — {p.name} (Available: {p.quantity})
                    </option>
                  ))}
                </select>
              </div>

              {selectedProduct && (
                <div style={{
                  padding: '10px 14px',
                  borderRadius: 9,
                  background: '#f8fafc',
                  border: '1px solid #e2e8f0',
                  marginBottom: 16,
                  fontSize: '0.84rem',
                  display: 'flex',
                  justifyContent: 'space-between'
                }}>
                  <span>Current Stock: <strong>{selectedProduct.quantity}</strong></span>
                  <span>Alert Threshold: <strong>{selectedProduct.lowStockThreshold}</strong></span>
                </div>
              )}

              <div className="form-group">
                <label className="form-label">Quantity</label>
                <input
                  type="number"
                  min="1"
                  className="input"
                  value={quantity}
                  onChange={(e) => setQuantity(e.target.value)}
                  required
                />
              </div>

              <div className="form-group">
                <label className="form-label">Reason / Notes</label>
                <textarea
                  rows="2"
                  className="textarea"
                  placeholder={actionType === 'IN' ? 'e.g. Purchase order #PO-901' : 'e.g. Sales order #SO-214'}
                  value={notes}
                  onChange={(e) => setNotes(e.target.value)}
                />
              </div>

              <button
                type="submit"
                className={`btn btn-full ${actionType === 'IN' ? 'btn-success' : 'btn-primary'}`}
                disabled={submitting || products.length === 0}
              >
                {submitting
                  ? 'Processing...'
                  : actionType === 'IN'
                  ? 'Add Incoming Stock'
                  : 'Record Outgoing Stock'}
              </button>
            </form>
          </div>
        </div>

        <div className="card" style={{ marginBottom: 0 }}>
          <div className="card-header">
            <div>
              <div className="card-title">Low-Stock & Out-of-Stock Watchlist</div>
              <div className="card-subtitle">Real-time inventory threshold monitoring</div>
            </div>
          </div>
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>Product</th>
                  <th>Available</th>
                  <th>Threshold</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {alerts.length === 0 ? (
                  <tr><td colSpan="4" className="empty-state">No active stock alerts.</td></tr>
                ) : (
                  alerts.map((item) => (
                    <tr key={item.id}>
                      <td>
                        <div style={{ fontWeight: 600 }}>{item.name}</div>
                        <div style={{ fontSize: '0.76rem', color: '#64748b' }}>{item.productCode}</div>
                      </td>
                      <td style={{ fontWeight: 700 }}>{item.quantity}</td>
                      <td>{item.lowStockThreshold}</td>
                      <td>
                        {item.quantity === 0 ? (
                          <span className="badge badge-danger">Out of Stock</span>
                        ) : (
                          <span className="badge badge-warning">Low Stock</span>
                        )}
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>
      </div>

      <div className="card" style={{ marginTop: 20 }}>
        <div className="card-header">
          <div>
            <div className="card-title">Transaction History</div>
            <div className="card-subtitle">Audit log of all stock additions and reductions</div>
          </div>
          <div style={{ display: 'flex', gap: 10, flexWrap: 'wrap' }}>
            <select
              className="select"
              style={{ width: 200 }}
              value={filterProduct}
              onChange={(e) => setFilterProduct(e.target.value)}
            >
              <option value="">All Products</option>
              {products.map((p) => (
                <option key={p.id} value={p.id}>{p.name}</option>
              ))}
            </select>
            <select
              className="select"
              style={{ width: 140 }}
              value={filterType}
              onChange={(e) => setFilterType(e.target.value)}
            >
              <option value="">All Types</option>
              <option value="IN">Incoming (IN)</option>
              <option value="OUT">Outgoing (OUT)</option>
            </select>
          </div>
        </div>

        <div className="table-wrap">
          <table className="table">
            <thead>
              <tr>
                <th>Date & Time</th>
                <th>Product</th>
                <th>Type</th>
                <th>Qty</th>
                <th>Prev → New</th>
                <th>Performed By</th>
                <th>Notes</th>
              </tr>
            </thead>
            <tbody>
              {transactions.length === 0 ? (
                <tr><td colSpan="7" className="empty-state">No transactions found.</td></tr>
              ) : (
                transactions.map((tx) => (
                  <tr key={tx.id}>
                    <td style={{ fontSize: '0.82rem', color: '#475569', whiteSpace: 'nowrap' }}>
                      {new Date(tx.transactionDate).toLocaleString()}
                    </td>
                    <td>
                      <div style={{ fontWeight: 600 }}>{tx.productName}</div>
                      <div style={{ fontSize: '0.75rem', color: '#64748b' }}>{tx.productCode}</div>
                    </td>
                    <td>
                      {tx.transactionType === 'IN' ? (
                        <span className="badge badge-success">IN</span>
                      ) : (
                        <span className="badge badge-info">OUT</span>
                      )}
                    </td>
                    <td style={{ fontWeight: 700 }}>
                      {tx.transactionType === 'IN' ? `+${tx.quantity}` : `-${tx.quantity}`}
                    </td>
                    <td>{tx.previousQuantity} → <strong>{tx.newQuantity}</strong></td>
                    <td>{tx.performedBy}</td>
                    <td style={{ color: '#475569' }}>{tx.notes || '—'}</td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
