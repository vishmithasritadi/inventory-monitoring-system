import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Package,
  Layers,
  AlertTriangle,
  XCircle,
  DollarSign,
  ArrowUpRight,
  ArrowDownRight
} from 'lucide-react';
import api, { extractErrorMessage } from '../services/api';
import { CategoryStockChart, MovementBarChart } from '../components/Charts';

export default function DashboardPage() {
  const [summary, setSummary] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    api.get('/dashboard/summary')
      .then((res) => setSummary(res.data))
      .catch((err) => setError(extractErrorMessage(err, 'Failed to load dashboard data')))
      .finally(() => setLoading(false));
  }, []);

  if (loading) {
    return <div className="card"><div className="empty-state">Loading dashboard metrics...</div></div>;
  }

  if (error) {
    return <div className="alert-banner alert-error">{error}</div>;
  }

  return (
    <div>
      <div className="kpi-grid">
        <div className="kpi-card">
          <div>
            <div className="kpi-label">Total Products</div>
            <div className="kpi-value">{summary.totalProducts}</div>
            <div className="kpi-sub">Across {summary.totalCategories} categories</div>
          </div>
          <div className="kpi-icon indigo"><Package size={22} /></div>
        </div>

        <div className="kpi-card">
          <div>
            <div className="kpi-label">Total Available Stock</div>
            <div className="kpi-value">{summary.totalAvailableStock.toLocaleString()}</div>
            <div className="kpi-sub">Total units in warehouse</div>
          </div>
          <div className="kpi-icon green"><Layers size={22} /></div>
        </div>

        <div className="kpi-card">
          <div>
            <div className="kpi-label">Low-Stock Alerts</div>
            <div className="kpi-value">{summary.lowStockCount}</div>
            <div className="kpi-sub">At or below reorder threshold</div>
          </div>
          <div className="kpi-icon amber"><AlertTriangle size={22} /></div>
        </div>

        <div className="kpi-card">
          <div>
            <div className="kpi-label">Out-of-Stock Items</div>
            <div className="kpi-value">{summary.outOfStockCount}</div>
            <div className="kpi-sub">Requires immediate restock</div>
          </div>
          <div className="kpi-icon red"><XCircle size={22} /></div>
        </div>

        <div className="kpi-card">
          <div>
            <div className="kpi-label">Inventory Valuation</div>
            <div className="kpi-value">${Number(summary.totalInventoryValue || 0).toLocaleString(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 })}</div>
            <div className="kpi-sub">Current asset value</div>
          </div>
          <div className="kpi-icon blue"><DollarSign size={22} /></div>
        </div>
      </div>

      <div className="grid-2">
        <div className="card" style={{ marginBottom: 0 }}>
          <div className="card-header">
            <div>
              <div className="card-title">7-Day Stock Movement Trend</div>
              <div className="card-subtitle">Daily incoming vs outgoing units</div>
            </div>
          </div>
          <div className="card-body">
            <MovementBarChart data={summary.movementTrend} />
          </div>
        </div>

        <div className="card" style={{ marginBottom: 0 }}>
          <div className="card-header">
            <div>
              <div className="card-title">Stock by Category</div>
              <div className="card-subtitle">Unit distribution across product groups</div>
            </div>
          </div>
          <div className="card-body">
            <CategoryStockChart data={summary.categoryDistribution} />
          </div>
        </div>
      </div>

      <div className="grid-2" style={{ marginTop: 20 }}>
        <div className="card" style={{ marginBottom: 0 }}>
          <div className="card-header">
            <div>
              <div className="card-title">Low-Stock & Out-of-Stock Alerts</div>
              <div className="card-subtitle">Products needing replenishment</div>
            </div>
            <Link to="/inventory" className="btn btn-outline btn-sm">Manage Stock</Link>
          </div>
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>Product</th>
                  <th>Qty</th>
                  <th>Threshold</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {[...summary.outOfStockProducts, ...summary.lowStockAlerts].length === 0 ? (
                  <tr>
                    <td colSpan="4" className="empty-state">All products are well stocked!</td>
                  </tr>
                ) : (
                  [...summary.outOfStockProducts, ...summary.lowStockAlerts].map((item) => (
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

        <div className="card" style={{ marginBottom: 0 }}>
          <div className="card-header">
            <div>
              <div className="card-title">Recent Inventory Transactions</div>
              <div className="card-subtitle">Latest stock movements</div>
            </div>
            <Link to="/reports" className="btn btn-outline btn-sm">Full History</Link>
          </div>
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>Product</th>
                  <th>Type</th>
                  <th>Qty</th>
                  <th>Balance</th>
                  <th>By</th>
                </tr>
              </thead>
              <tbody>
                {summary.recentTransactions.length === 0 ? (
                  <tr>
                    <td colSpan="5" className="empty-state">No transactions recorded yet.</td>
                  </tr>
                ) : (
                  summary.recentTransactions.map((tx) => (
                    <tr key={tx.id}>
                      <td>
                        <div style={{ fontWeight: 600 }}>{tx.productName}</div>
                        <div style={{ fontSize: '0.76rem', color: '#64748b' }}>
                          {new Date(tx.transactionDate).toLocaleString()}
                        </div>
                      </td>
                      <td>
                        {tx.transactionType === 'IN' ? (
                          <span className="badge badge-success">
                            <ArrowUpRight size={13} /> IN
                          </span>
                        ) : (
                          <span className="badge badge-info">
                            <ArrowDownRight size={13} /> OUT
                          </span>
                        )}
                      </td>
                      <td style={{ fontWeight: 700 }}>
                        {tx.transactionType === 'IN' ? `+${tx.quantity}` : `-${tx.quantity}`}
                      </td>
                      <td>{tx.newQuantity}</td>
                      <td>{tx.performedBy}</td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  );
}
