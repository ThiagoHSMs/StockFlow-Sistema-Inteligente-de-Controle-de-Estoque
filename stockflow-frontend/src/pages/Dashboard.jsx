import { useEffect, useState } from 'react'
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, Cell } from 'recharts'
import { getDashboard } from '../api/dashboard'
import { getAlertas } from '../api/alertas'
import { useNavigate } from 'react-router-dom'

const fmt = v => new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(v || 0)
const fmtN = v => new Intl.NumberFormat('pt-BR').format(v || 0)

function StatCard({ icon, label, value, colorClass, sub }) {
  return (
    <div className="stat-card">
      <div className={`stat-icon ${colorClass}`}>{icon}</div>
      <div className="stat-info">
        <div className="stat-value">{value}</div>
        <div className="stat-label">{label}</div>
        {sub && <div style={{ fontSize: 11, color: 'var(--text-light)', marginTop: 2 }}>{sub}</div>}
      </div>
    </div>
  )
}

export default function Dashboard() {
  const [data, setData] = useState(null)
  const [alertas, setAlertas] = useState([])
  const [loading, setLoading] = useState(true)
  const navigate = useNavigate()

  useEffect(() => {
    Promise.all([getDashboard(), getAlertas()])
      .then(([d, a]) => { setData(d.data); setAlertas(a.data) })
      .finally(() => setLoading(false))
  }, [])

  if (loading) return (
    <div className="page loading-page">
      <span className="spinner spinner-dark" style={{ width: 32, height: 32 }} />
    </div>
  )

  const chartData = (data?.produtosMaisMovimentados || []).map(p => ({
    name: p.nomeProduto?.length > 16 ? p.nomeProduto.slice(0, 14) + '…' : p.nomeProduto,
    movimentacoes: p.totalMovimentacoes
  }))

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <h2>Dashboard</h2>
          <p>Visão geral do estoque em tempo real</p>
        </div>
      </div>

      <div className="stats-grid">
        <StatCard
          colorClass="blue"
          label="Total de Produtos"
          value={fmtN(data?.totalProdutos)}
          sub="cadastrados no sistema"
          icon={<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><path d="M20 7l-8-4-8 4m16 0l-8 4m8-4v10l-8 4m0-10L4 7m8 4v10M4 7v10l8 4" /></svg>}
        />
        <StatCard
          colorClass="red"
          label="Estoque Baixo"
          value={fmtN(data?.totalProdutosEstoqueBaixo)}
          sub="requerem reposição"
          icon={<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><path d="M12 9v3.75m-9.303 3.376c-.866 1.5.217 3.374 1.948 3.374h14.71c1.73 0 2.813-1.874 1.948-3.374L13.949 3.378c-.866-1.5-3.032-1.5-3.898 0L2.697 16.126zM12 15.75h.007v.008H12v-.008z" /></svg>}
        />
        <StatCard
          colorClass="green"
          label="Valor de Compra"
          value={fmt(data?.valorTotalEstoqueCompra)}
          sub="custo total do estoque"
          icon={<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><path d="M12 6v12m-3-2.818l.879.659c1.171.879 3.07.879 4.242 0 1.172-.879 1.172-2.303 0-3.182C13.536 12.219 12.768 12 12 12c-.725 0-1.45-.22-2.003-.659-1.106-.879-1.106-2.303 0-3.182s2.9-.879 4.006 0l.415.33M21 12a9 9 0 11-18 0 9 9 0 0118 0z" /></svg>}
        />
        <StatCard
          colorClass="amber"
          label="Valor de Venda"
          value={fmt(data?.valorTotalEstoqueVenda)}
          sub="valor de mercado"
          icon={<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><path d="M2.25 18.75a60.07 60.07 0 0115.797 2.101c.727.198 1.453-.342 1.453-1.096V18.75M3.75 4.5v.75A.75.75 0 013 6h-.75m0 0v-.375c0-.621.504-1.125 1.125-1.125H20.25M2.25 6v9m18-10.5v.75c0 .414.336.75.75.75h.75m-1.5-1.5h.375c.621 0 1.125.504 1.125 1.125v9.75c0 .621-.504 1.125-1.125 1.125h-.375m1.5-1.5H21a.75.75 0 00-.75.75v.75m0 0H3.75m0 0h-.375a1.125 1.125 0 01-1.125-1.125V15m1.5 1.5v-.75A.75.75 0 003 15h-.75M15 10.5a3 3 0 11-6 0 3 3 0 016 0zm3 0h.008v.008H18V10.5zm-12 0h.008v.008H6V10.5z" /></svg>}
        />
      </div>

      <div className="grid-2">
        {/* Gráfico */}
        <div className="card">
          <div className="card-header">
            <h3>Produtos Mais Movimentados</h3>
          </div>
          <div className="card-body">
            {chartData.length === 0 ? (
              <div className="empty-state" style={{ padding: '40px 0' }}>
                <p>Nenhuma movimentação registrada ainda.</p>
              </div>
            ) : (
              <div className="chart-wrap" style={{ height: 240 }}>
                <ResponsiveContainer width="100%" height="100%">
                  <BarChart data={chartData} margin={{ top: 0, right: 0, bottom: 0, left: -20 }}>
                    <XAxis dataKey="name" tick={{ fontSize: 11, fill: '#64748b' }} />
                    <YAxis tick={{ fontSize: 11, fill: '#64748b' }} allowDecimals={false} />
                    <Tooltip
                      contentStyle={{ borderRadius: 8, fontSize: 12, border: '1px solid #e2e8f0' }}
                      formatter={v => [v, 'Movimentações']}
                    />
                    <Bar dataKey="movimentacoes" radius={[4, 4, 0, 0]}>
                      {chartData.map((_, i) => (
                        <Cell key={i} fill={i === 0 ? '#2563eb' : i === 1 ? '#3b82f6' : '#93c5fd'} />
                      ))}
                    </Bar>
                  </BarChart>
                </ResponsiveContainer>
              </div>
            )}
          </div>
        </div>

        {/* Alertas recentes */}
        <div className="card">
          <div className="card-header">
            <h3>⚠️ Alertas de Estoque Baixo</h3>
            {alertas.length > 0 && (
              <button className="btn btn-outline btn-sm" onClick={() => navigate('/alertas')}>
                Ver todos
              </button>
            )}
          </div>
          <div className="card-body" style={{ padding: 0 }}>
            {alertas.length === 0 ? (
              <div className="empty-state">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5">
                  <path d="M9 12.75L11.25 15 15 9.75M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
                </svg>
                <p>Todos os produtos estão com estoque adequado!</p>
              </div>
            ) : (
              <div style={{ maxHeight: 260, overflowY: 'auto' }}>
                {alertas.slice(0, 6).map(a => (
                  <div key={a.id} style={{
                    display: 'flex', alignItems: 'center', justifyContent: 'space-between',
                    padding: '12px 20px', borderBottom: '1px solid var(--border)'
                  }}>
                    <div>
                      <div style={{ fontSize: 13, fontWeight: 600 }}>{a.nome}</div>
                      <div style={{ fontSize: 11, color: 'var(--text-muted)', marginTop: 1 }}>
                        {a.categoria} · SKU {a.sku}
                      </div>
                    </div>
                    <div style={{ textAlign: 'right' }}>
                      <span className="badge badge-red">{a.quantidadeAtual} un.</span>
                      <div style={{ fontSize: 11, color: 'var(--text-muted)', marginTop: 3 }}>
                        mín: {a.estoqueMinimo}
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  )
}
