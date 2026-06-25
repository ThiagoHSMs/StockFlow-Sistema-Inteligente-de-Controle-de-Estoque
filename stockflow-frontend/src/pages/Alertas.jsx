import { useEffect, useState } from 'react'
import { getAlertas } from '../api/alertas'

export default function Alertas() {
  const [alertas, setAlertas] = useState([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    getAlertas().then(r => setAlertas(r.data)).finally(() => setLoading(false))
  }, [])

  const criticos = alertas.filter(a => a.quantidadeAtual <= 0)
  const baixos   = alertas.filter(a => a.quantidadeAtual > 0)

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <h2>Alertas de Estoque</h2>
          <p>{alertas.length} produto{alertas.length !== 1 ? 's' : ''} abaixo do estoque mínimo</p>
        </div>
        <button className="btn btn-outline" onClick={() => { setLoading(true); getAlertas().then(r => setAlertas(r.data)).finally(() => setLoading(false)) }}>
          <svg viewBox="0 0 20 20" fill="currentColor" style={{ width: 15, height: 15 }}>
            <path fillRule="evenodd" d="M15.312 11.424a5.5 5.5 0 01-9.201 2.466l-.312-.311h2.433a.75.75 0 000-1.5H3.989a.75.75 0 00-.75.75v4.242a.75.75 0 001.5 0v-2.43l.31.31a7 7 0 0011.712-3.138.75.75 0 00-1.449-.39zm1.23-3.723a.75.75 0 00.219-.53V2.929a.75.75 0 00-1.5 0V5.36l-.31-.31A7 7 0 003.239 8.188a.75.75 0 101.448.389A5.5 5.5 0 0113.89 6.11l.311.31h-2.432a.75.75 0 000 1.5h4.243a.75.75 0 00.53-.219z" clipRule="evenodd" />
          </svg>
          Atualizar
        </button>
      </div>

      {loading ? (
        <div className="loading-page"><span className="spinner spinner-dark" style={{ width: 32, height: 32 }} /></div>
      ) : alertas.length === 0 ? (
        <div className="card">
          <div className="empty-state" style={{ padding: '80px 20px' }}>
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" style={{ width: 56, height: 56, marginBottom: 16 }}>
              <path d="M9 12.75L11.25 15 15 9.75M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
            </svg>
            <p style={{ fontSize: 16, fontWeight: 600, color: 'var(--text)', marginBottom: 4 }}>Tudo certo!</p>
            <p>Todos os produtos estão com estoque adequado.</p>
          </div>
        </div>
      ) : (
        <>
          {criticos.length > 0 && (
            <div className="mb-6">
              <h3 style={{ fontSize: 13, fontWeight: 700, color: 'var(--red)', textTransform: 'uppercase', letterSpacing: '.06em', marginBottom: 12, display: 'flex', alignItems: 'center', gap: 8 }}>
                <span style={{ background: 'var(--red-light)', borderRadius: 99, padding: '2px 10px' }}>🚨 Sem Estoque — {criticos.length}</span>
              </h3>
              <div className="card">
                <div className="table-wrap">
                  <table>
                    <thead>
                      <tr>
                        <th>Produto</th>
                        <th>SKU</th>
                        <th>Categoria</th>
                        <th>Estoque Atual</th>
                        <th>Mínimo</th>
                        <th>Faltam</th>
                      </tr>
                    </thead>
                    <tbody>
                      {criticos.map(a => (
                        <tr key={a.id} style={{ background: 'rgba(220,38,38,.03)' }}>
                          <td><strong>{a.nome}</strong></td>
                          <td><span className="td-mono">{a.sku}</span></td>
                          <td><span className="badge badge-gray">{a.categoria || '—'}</span></td>
                          <td>
                            <span style={{ fontFamily: 'var(--mono)', fontWeight: 700, color: 'var(--red)', fontSize: 15 }}>
                              0
                            </span>
                          </td>
                          <td><span style={{ fontFamily: 'var(--mono)' }}>{a.estoqueMinimo}</span></td>
                          <td>
                            <span className="badge badge-red">+{a.quantidadeFaltante} un.</span>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>
            </div>
          )}

          {baixos.length > 0 && (
            <div>
              <h3 style={{ fontSize: 13, fontWeight: 700, color: 'var(--amber)', textTransform: 'uppercase', letterSpacing: '.06em', marginBottom: 12, display: 'flex', alignItems: 'center', gap: 8 }}>
                <span style={{ background: 'var(--amber-light)', borderRadius: 99, padding: '2px 10px' }}>⚠️ Estoque Baixo — {baixos.length}</span>
              </h3>
              <div className="card">
                <div className="table-wrap">
                  <table>
                    <thead>
                      <tr>
                        <th>Produto</th>
                        <th>SKU</th>
                        <th>Categoria</th>
                        <th>Estoque Atual</th>
                        <th>Mínimo</th>
                        <th>Faltam</th>
                        <th>Nível</th>
                      </tr>
                    </thead>
                    <tbody>
                      {baixos.map(a => {
                        const pct = Math.round((a.quantidadeAtual / a.estoqueMinimo) * 100)
                        return (
                          <tr key={a.id}>
                            <td><strong>{a.nome}</strong></td>
                            <td><span className="td-mono">{a.sku}</span></td>
                            <td><span className="badge badge-gray">{a.categoria || '—'}</span></td>
                            <td>
                              <span style={{ fontFamily: 'var(--mono)', fontWeight: 700, color: 'var(--amber)', fontSize: 14 }}>
                                {a.quantidadeAtual}
                              </span>
                            </td>
                            <td><span style={{ fontFamily: 'var(--mono)' }}>{a.estoqueMinimo}</span></td>
                            <td><span className="badge badge-amber">+{a.quantidadeFaltante} un.</span></td>
                            <td>
                              <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                                <div className="stock-bar-bg" style={{ width: 100 }}>
                                  <div className="stock-bar-fill low" style={{ width: `${Math.min(pct, 100)}%` }} />
                                </div>
                                <span style={{ fontSize: 11, color: 'var(--text-muted)', fontFamily: 'var(--mono)' }}>{pct}%</span>
                              </div>
                            </td>
                          </tr>
                        )
                      })}
                    </tbody>
                  </table>
                </div>
              </div>
            </div>
          )}
        </>
      )}
    </div>
  )
}
