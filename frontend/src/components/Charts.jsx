export function MovementBarChart({ data = [] }) {
  if (!data.length) {
    return <div className="empty-state">No movement data available yet.</div>;
  }

  const maxVal = Math.max(
    10,
    ...data.flatMap((d) => [d.stockIn || 0, d.stockOut || 0])
  );

  return (
    <div>
      <div style={{ display: 'flex', gap: 16, marginBottom: 14, fontSize: '0.8rem', color: '#475569' }}>
        <span style={{ display: 'inline-flex', alignItems: 'center', gap: 6 }}>
          <span style={{ width: 10, height: 10, borderRadius: 3, background: '#059669' }} />
          Incoming (IN)
        </span>
        <span style={{ display: 'inline-flex', alignItems: 'center', gap: 6 }}>
          <span style={{ width: 10, height: 10, borderRadius: 3, background: '#4f46e5' }} />
          Outgoing (OUT)
        </span>
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: `repeat(${data.length}, minmax(0, 1fr))`, gap: 10, alignItems: 'end', height: 210, paddingTop: 12 }}>
        {data.map((item) => {
          const inHeight = Math.round(((item.stockIn || 0) / maxVal) * 155);
          const outHeight = Math.round(((item.stockOut || 0) / maxVal) * 155);
          return (
            <div key={item.date} style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 8 }}>
              <div style={{ display: 'flex', alignItems: 'flex-end', gap: 4, height: 165 }}>
                <div
                  title={`${item.date} IN: ${item.stockIn} units`}
                  style={{
                    width: 14,
                    height: Math.max(inHeight, item.stockIn > 0 ? 6 : 2),
                    background: item.stockIn > 0 ? '#059669' : '#e2e8f0',
                    borderRadius: '4px 4px 0 0',
                    transition: 'height 0.3s ease'
                  }}
                />
                <div
                  title={`${item.date} OUT: ${item.stockOut} units`}
                  style={{
                    width: 14,
                    height: Math.max(outHeight, item.stockOut > 0 ? 6 : 2),
                    background: item.stockOut > 0 ? '#4f46e5' : '#e2e8f0',
                    borderRadius: '4px 4px 0 0',
                    transition: 'height 0.3s ease'
                  }}
                />
              </div>
              <span style={{ fontSize: '0.72rem', color: '#64748b', fontWeight: 500 }}>{item.date}</span>
            </div>
          );
        })}
      </div>
    </div>
  );
}

const COLORS = ['#4f46e5', '#059669', '#0284c7', '#d97706', '#dc2626', '#7c3aed'];

export function CategoryStockChart({ data = [] }) {
  if (!data.length) {
    return <div className="empty-state">No category stock data available.</div>;
  }

  const totalStock = data.reduce((sum, item) => sum + (item.totalStock || 0), 0) || 1;

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
      {data.map((item, idx) => {
        const pct = Math.round(((item.totalStock || 0) / totalStock) * 100);
        const color = COLORS[idx % COLORS.length];
        return (
          <div key={item.categoryName}>
            <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.84rem', marginBottom: 6 }}>
              <span style={{ fontWeight: 600, color: '#0f172a' }}>
                {item.categoryName} <span style={{ color: '#64748b', fontWeight: 400 }}>({item.productCount} items)</span>
              </span>
              <span style={{ fontWeight: 700, color: '#334155' }}>
                {item.totalStock} units ({pct}%)
              </span>
            </div>
            <div style={{ height: 10, background: '#f1f5f9', borderRadius: 999, overflow: 'hidden' }}>
              <div
                style={{
                  width: `${pct}%`,
                  height: '100%',
                  background: color,
                  borderRadius: 999,
                  transition: 'width 0.3s ease'
                }}
              />
            </div>
          </div>
        );
      })}
    </div>
  );
}
