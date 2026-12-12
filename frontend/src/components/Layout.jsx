import { useState, useEffect } from 'react';
import { NavLink, Outlet, useLocation, Link } from 'react-router-dom';
import {
  LayoutDashboard,
  Package,
  ArrowLeftRight,
  Tags,
  BarChart3,
  LogOut,
  Menu,
  X,
  Bell,
  Boxes
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import api from '../services/api';

const PAGE_TITLES = {
  '/': 'Admin Dashboard',
  '/products': 'Product Management',
  '/categories': 'Category Management',
  '/inventory': 'Inventory Stock Control',
  '/reports': 'Reports & Analytics'
};

export default function Layout() {
  const { user, logout, isAdmin } = useAuth();
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [alertCount, setAlertCount] = useState(0);
  const location = useLocation();

  useEffect(() => {
    setSidebarOpen(false);
    api.get('/inventory/alerts')
      .then((res) => setAlertCount(res.data.length))
      .catch(() => {});
  }, [location.pathname]);

  const title = PAGE_TITLES[location.pathname] || 'Inventory System';
  const initials = (user?.fullName || user?.username || 'U')
    .split(' ')
    .map((p) => p[0])
    .join('')
    .slice(0, 2)
    .toUpperCase();

  return (
    <div className="app-shell">
      <div
        className={`sidebar-overlay ${sidebarOpen ? 'open' : ''}`}
        onClick={() => setSidebarOpen(false)}
      />

      <aside className={`sidebar ${sidebarOpen ? 'open' : ''}`}>
        <div className="sidebar-header">
          <div className="sidebar-logo">
            <div className="sidebar-logo-icon">
              <Boxes size={20} />
            </div>
            <div>
              <div className="sidebar-logo-text">InventoryHub</div>
              <div className="sidebar-logo-sub">Monitoring & Reports</div>
            </div>
          </div>
          <button
            className="mobile-menu-btn"
            style={{ color: '#cbd5e1', borderColor: 'rgba(255,255,255,0.15)' }}
            onClick={() => setSidebarOpen(false)}
            aria-label="Close menu"
          >
            <X size={18} />
          </button>
        </div>

        <nav className="sidebar-nav">
          <div className="nav-section-label">Overview</div>
          <NavLink to="/" end className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
            <LayoutDashboard size={18} />
            <span>Dashboard</span>
          </NavLink>

          <div className="nav-section-label">Operations</div>
          <NavLink to="/products" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
            <Package size={18} />
            <span>Products</span>
          </NavLink>
          <NavLink to="/categories" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
            <Tags size={18} />
            <span>Categories</span>
          </NavLink>
          <NavLink to="/inventory" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
            <ArrowLeftRight size={18} />
            <span>Stock Movements</span>
          </NavLink>

          <div className="nav-section-label">Intelligence</div>
          <NavLink to="/reports" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
            <BarChart3 size={18} />
            <span>Reports</span>
          </NavLink>
        </nav>

        <div className="sidebar-footer">
          <div className="user-pill">
            <div className="user-avatar">{initials}</div>
            <div className="user-meta">
              <div className="user-name">{user?.fullName || user?.username}</div>
              <div className="user-role">{isAdmin ? 'Administrator' : 'Warehouse Staff'}</div>
            </div>
          </div>
          <button className="btn btn-outline btn-full btn-sm" onClick={logout}>
            <LogOut size={15} />
            <span>Sign Out</span>
          </button>
        </div>
      </aside>

      <div className="main-area">
        <header className="topbar">
          <div className="topbar-left">
            <button
              className="mobile-menu-btn"
              onClick={() => setSidebarOpen(true)}
              aria-label="Open menu"
            >
              <Menu size={20} />
            </button>
            <h1 className="page-heading">{title}</h1>
          </div>

          <div className="topbar-right">
            <Link
              to="/inventory"
              className={`alert-indicator ${alertCount > 0 ? 'has-alerts' : ''}`}
              title="View low-stock & out-of-stock alerts"
            >
              <Bell size={16} />
              <span>{alertCount} Stock Alert{alertCount === 1 ? '' : 's'}</span>
            </Link>
          </div>
        </header>

        <main className="page-content">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
