import { useEffect, useState, useCallback } from 'react';
import { Download, Filter, RefreshCw } from 'lucide-react';
import api, { extractErrorMessage } from '../services/api';

export default function ReportsPage() {
  const [activeTab, setActiveTab] = useState('summary');
  const [startDate, setStartDate] = useState('');
  const [endDate, setEndDate] = useState('');
  const [categoryId, setCategoryId] = useState('');
  const [movementType, setMovementType] = useState('');

  const [categories, setCategories] = useState([]);
  const [summaryReport, setSummaryReport] = useState(null);
  const [productReport, setProductReport] = useState([]);
  const [lowStockReport, setLowStockReport] = useState([]);
  const [movementReport, setMovementReport] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    api.get('/categories')
      .then((res) => setCategories(res.data))
      .catch(() => {});
  }, []);

  const loadReports = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const dateParams = {};
      if (startDate) dateParams.startDate = startDate;
      if (endDate) dateParams.endDate = endDate;

      const productParams = { ...dateParams };
      if (categoryId) productParams.categoryId = categoryId;

      const moveParams = { ...dateParams };
      if (movementType) moveParams.type = movementType;

      const [sumRes, prodRes, lowRes, movRes] = await Promise.all([
        api.get('/reports/summary', { params: dateParams }),
        api.get('/reports/products', { params: productParams }),
        api.get('/reports/low-stock'),
        api.get('/reports/movements', { params: moveParams })
      ]);

      setSummaryReport(sumRes.data);
      setProductReport(prodRes.data);
      setLowStockReport(lowRes.data);
      setMovementReport(movRes.data);
    } catch (err) {
      setError(extractErrorMessage(err, 'Failed to generate reports'));
    } finally {
      setLoading(false);
    }
  }, [startDate, endDate, categoryId, movementType]);

  useEffect(() => {
    loadReports();
  }, [loadReports]);

  const exportCsv = () => {
    let headers = [];
    let rows = [];
    let filename = 'inventory-report.csv';

    if (activeTab === 'products') {
      filename = 'product-wise-stock-report.csv';
      headers = ['Code', 'Name', 'Category', 'Unit Price', 'Quantity', 'Threshold', 'Total Value', 'IN', 'OUT', 'Status'];
      rows = productReport.map((p) => [
        p.productCode, p.name, p.categoryName, p.unitPrice, p.currentQuantity,
        p.lowStockThreshold, p.totalValuation, p.totalIncoming, p.totalOutgoing, p.status
      ]);
    } else if (activeTab === 'low-stock') {
      filename = 'low-stock-report.csv';
      headers = ['Code', 'Name', 'Category', 'Quantity', 'Threshold', 'Status'];
      rows = lowStockReport.map((p) => [
        p.productCode, p.name, p.categoryName, p.quantity, p.lowStockThreshold, p.stockStatus
      ]);
    } else if (activeTab === 'movements') {
      filename = 'stock-movement-history.csv';
      headers = ['Date', 'Code', 'Product', 'Type', 'Qty', 'Previous', 'New', 'User', 'Notes'];
      rows = movementReport.map((t) => [
        t.transactionDate, t.productCode, t.productName, t.transactionType,
        t.quantity, t.previousQuantity, t.newQuantity, t.performedBy, t.notes || ''
      ]);
    } else if (summaryReport) {
      filename = 'inventory-summary-report.csv';
      headers = ['Category', 'Product Count', 'Total Stock', 'Total Value'];
      rows = summaryReport.categoryBreakdown.map((c) => [
        c.categoryName, c.productCount, c.totalStock, c.totalValue
      ]);
    }

    const csvContent = [headers, ...rows]
      .map((row) => row.map((cell) => `"${String(cell ?? '').replace(/"/g, '""')}"`).join(','))
      .join('\n');

    const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.setAttribute('download', filename);
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    URL.revokeObjectURL(url);
  };

  const resetFilters = () => {
    setStartDate('');
    setEndDate('');
    setCategoryId('');
    setMovementType('');
  };

  return (
    <div>
      {error && <div className="alert-banner alert-error">{error}</div>}

      <div className="card">
        <div className="card-header">
          <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
            <Filter size={17} color="#4f46e5" />
            <span className="card-title">Report Filters</span>
          </div>
          <div style={{ display: 'flex', gap: 10 }}>
            <button className="btn btn-outline btn-sm" onClick={resetFilters}>
              <RefreshCw size={14} /> Reset
            </button>
            <button className="btn btn-primary btn-sm" onClick={exportCsv}>
              <Download size={14} /> Export CSV
            </button>
          </div>
        </div>
        <div className="card-body">
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(180px, 1fr))', gap: 14 }}>
            <div>
              <label className="form-label">Start Date</label>
              <input
                type="date"
                className="input"
                value={startDate}
                onChange={(e) => setStartDate(e.target.value)}
              />
            </div>
            <div>
              <label className="form-label">End Date</label>
              <input
                type="date"
                className="input"
                value={endDate}
                onChange={(e) => setEndDate(e.target.value)}
              />
            </div>
            <div>
              <label className="form-label">Category (Product Report)</label>
              <select className="select" value={categoryId} onChange={(e) => setCategoryId(e.target.value)}>
                <option value="">All Categories</option>
                {categories.map((c) => (
                  <option key={c.id} value={c.id}>{c.name}</option>
                ))}
              </select>
            </div>
            <div>
              <label className="form-label">Movement Type</label>
              <select className="select" value={movementType} onChange={(e) => setMovementType(e.target.value)}>
                <option value="">All Movements</option>
                <option value="IN">Incoming (IN)</option>
                <option value="OUT">Outgoing (OUT)</option>
              </select>
            </div>
          </div>
        </div>
      </div>

      <div className="tabs">
        <button className={`tab-btn ${activeTab === 'summary' ? 'active' : ''}`} onClick={() => setActiveTab('summary')}>
          Inventory Summary
        </button>
        <button className={`tab-btn ${activeTab === 'products' ? 'active' : ''}`} onClick={() => setActiveTab('products')}>
          Product-Wise Stock
        </button>
        <button className={`tab-btn ${activeTab === 'low-stock' ? 'active' : ''}`} onClick={() => setActiveTab('low-stock')}>
          Low-Stock Alerts ({lowStockReport.length})
        </button>
        <button className={`tab-btn ${activeTab === 'movements' ? 'active' : ''}`} onClick={() => setActiveTab('movements')}>
          Stock Movement History ({movementReport.length})
        </button>
      </div>

      {loading ? (
        <div className="card"><div className="empty-state">Generating report...</div></div>
      ) : activeTab === 'summary' && summaryReport ? (
        <div>
          <div className="kpi-grid">
            <div className="kpi-card">
              <div>
                <div className="kpi-label">Total Inventory Valuation</div>
                <div className="kpi-value">${Number(summaryReport.totalInventoryValuation || 0).toLocaleString(undefined, { minimumFractionDigits: 2 })}</div>
              </div>
            </div>
            <div className="kpi-card">
              <div>
                <div className="kpi-label">Total Stock Units</div>
                <div className="kpi-value">{summaryReport.totalStockUnits.toLocaleString()}</div>
                <div className="kpi-sub">{summaryReport.inStockCount} healthy / {summaryReport.lowStockCount} low / {summaryReport.outOfStockCount} empty</div>
              </div>
            </div>
            <div className="kpi-card">
              <div>
                <div className="kpi-label">Incoming Units (Period)</div>
                <div className="kpi-value" style={{ color: '#059669' }}>+{summaryReport.totalIncomingUnits}</div>
              </div>
            </div>
            <div className="kpi-card">
              <div>
                <div className="kpi-label">Outgoing Units (Period)</div>
                <div className="kpi-value" style={{ color: '#4f46e5' }}>-{summaryReport.totalOutgoingUnits}</div>
              </div>
            </div>
          </div>

          <div className="card">
            <div className="card-header">
              <div className="card-title">Category Breakdown</div>
            </div>
            <div className="table-wrap">
              <table className="table">
                <thead>
                  <tr>
                    <th>Category</th>
                    <th>Products</th>
                    <th>Total Units</th>
                    <th>Valuation</th>
                  </tr>
                </thead>
                <tbody>
                  {summaryReport.categoryBreakdown.map((c) => (
                    <tr key={c.categoryName}>
                      <td style={{ fontWeight: 600 }}>{c.categoryName}</td>
                      <td>{c.productCount}</td>
                      <td>{c.totalStock}</td>
                      <td style={{ fontWeight: 600 }}>${Number(c.totalValue).toLocaleString(undefined, { minimumFractionDigits: 2 })}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      ) : activeTab === 'products' ? (
        <div className="card">
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>Code</th>
                  <th>Product</th>
                  <th>Category</th>
                  <th>Price</th>
                  <th>Current Stock</th>
                  <th>IN (Period)</th>
                  <th>OUT (Period)</th>
                  <th>Valuation</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {productReport.length === 0 ? (
                  <tr><td colSpan="9" className="empty-state">No products found.</td></tr>
                ) : (
                  productReport.map((p) => (
                    <tr key={p.id}>
                      <td style={{ fontWeight: 700, color: '#4f46e5' }}>{p.productCode}</td>
                      <td style={{ fontWeight: 600 }}>{p.name}</td>
                      <td>{p.categoryName}</td>
                      <td>${Number(p.unitPrice).toFixed(2)}</td>
                      <td style={{ fontWeight: 700 }}>{p.currentQuantity}</td>
                      <td style={{ color: '#059669', fontWeight: 600 }}>+{p.totalIncoming}</td>
                      <td style={{ color: '#4f46e5', fontWeight: 600 }}>-{p.totalOutgoing}</td>
                      <td>${Number(p.totalValuation).toFixed(2)}</td>
                      <td>
                        <span className={`badge ${p.status === 'OUT_OF_STOCK' ? 'badge-danger' : p.status === 'LOW_STOCK' ? 'badge-warning' : 'badge-success'}`}>
                          {p.status.replace('_', ' ')}
                        </span>
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>
      ) : activeTab === 'low-stock' ? (
        <div className="card">
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>Code</th>
                  <th>Product Name</th>
                  <th>Category</th>
                  <th>Current Qty</th>
                  <th>Threshold</th>
                  <th>Shortfall</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {lowStockReport.length === 0 ? (
                  <tr><td colSpan="7" className="empty-state">No low-stock or out-of-stock products!</td></tr>
                ) : (
                  lowStockReport.map((p) => (
                    <tr key={p.id}>
                      <td style={{ fontWeight: 700 }}>{p.productCode}</td>
                      <td style={{ fontWeight: 600 }}>{p.name}</td>
                      <td>{p.categoryName}</td>
                      <td style={{ fontWeight: 700 }}>{p.quantity}</td>
                      <td>{p.lowStockThreshold}</td>
                      <td>{Math.max(0, p.lowStockThreshold - p.quantity)}</td>
                      <td>
                        <span className={`badge ${p.quantity === 0 ? 'badge-danger' : 'badge-warning'}`}>
                          {p.quantity === 0 ? 'Out of Stock' : 'Low Stock'}
                        </span>
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>
      ) : (
        <div className="card">
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>Date & Time</th>
                  <th>Product</th>
                  <th>Type</th>
                  <th>Qty</th>
                  <th>Balance</th>
                  <th>Performed By</th>
                  <th>Notes</th>
                </tr>
              </thead>
              <tbody>
                {movementReport.length === 0 ? (
                  <tr><td colSpan="7" className="empty-state">No stock movements match the selected filters.</td></tr>
                ) : (
                  movementReport.map((tx) => (
                    <tr key={tx.id}>
                      <td style={{ fontSize: '0.82rem', whiteSpace: 'nowrap' }}>
                        {new Date(tx.transactionDate).toLocaleString()}
                      </td>
                      <td>
                        <div style={{ fontWeight: 600 }}>{tx.productName}</div>
                        <div style={{ fontSize: '0.75rem', color: '#64748b' }}>{tx.productCode}</div>
                      </td>
                      <td>
                        <span className={`badge ${tx.transactionType === 'IN' ? 'badge-success' : 'badge-info'}`}>
                          {tx.transactionType}
                        </span>
                      </td>
                      <td style={{ fontWeight: 700 }}>
                        {tx.transactionType === 'IN' ? `+${tx.quantity}` : `-${tx.quantity}`}
                      </td>
                      <td>{tx.previousQuantity} → <strong>{tx.newQuantity}</strong></td>
                      <td>{tx.performedBy}</td>
                      <td>{tx.notes || '—'}</td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
}
