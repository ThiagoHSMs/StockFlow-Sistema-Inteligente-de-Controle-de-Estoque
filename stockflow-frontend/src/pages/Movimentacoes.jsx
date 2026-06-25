import { useEffect, useState, useCallback } from 'react'
import { getMovimentacoes, registrarMovimentacao } from '../api/movimentacoes'
import { getProdutos } from '../api/produtos'
import { useToast } from '../contexts/ToastContext'

const tipoLabel = { ENTRADA: 'Entrada', SAIDA: 'Saída', AJUSTE: 'Ajuste' }
const tipoBadge = { ENTRADA: 'badge-green', SAIDA: 'badge-red', AJUSTE: 'badge-blue' }
const fmt = d => new Date(d).toLocaleString('pt-BR', { day: '2-digit', month: '2-digit', year: 'numeric', hour: '2-digit', minute: '2-digit' })

function MovModal({ onClose, onSave }) {
  const [form, setForm] = useState({ produtoId: '', tipo: 'ENTRADA', quantidade: '', observacao: '' })
  const [produtos, setProdutos] = useState([])
  const [loading, setLoading] = useState(false)
  const toast = useToast()

  useEffect(() => {
    getProdutos({ size: 200 }).then(r => setProdutos(r.data.content))
  }, [])

  const set = (k, v) => setForm(f => ({ ...f, [k]: v }))

  const submit = async e => {
    e.preventDefault()
    if (!form.produtoId || !form.quantidade) { toast('Preencha todos os campos obrigatórios.', 'error'); return }
    setLoading(true)
    try {
      await registrarMovimentacao({ ...form, produtoId: +form.produtoId, quantidade: +form.quantidade })
      toast('Movimentação registrada!')
      onSave()
    } catch (err) {
      toast(err.response?.data?.message || 'Erro ao registrar movimentação.', 'error')
    } finally { setLoading(false) }
  }

  return (
    <div className="modal-backdrop" onClick={e => e.target === e.currentTarget && onClose()}>
      <div className="modal">
        <div className="modal-header">
          <h3>Registrar Movimentação</h3>
          <button className="btn btn-ghost btn-icon" onClick={onClose}>
            <svg viewBox="0 0 20 20" fill="currentColor" style={{ width: 18, height: 18 }}>
              <path d="M6.28 5.22a.75.75 0 00-1.06 1.06L8.94 10l-3.72 3.72a.75.75 0 101.06 1.06L10 11.06l3.72 3.72a.75.75 0 101.06-1.06L11.06 10l3.72-3.72a.75.75 0 00-1.06-1.06L10 8.94 6.28 5.22z" />
            </svg>
          </button>
        </div>
        <form onSubmit={submit}>
          <div className="modal-body">
            <div className="form-group">
              <label className="form-label">Produto <span>*</span></label>
              <select className="form-select" value={form.produtoId} onChange={e => set('produtoId', e.target.value)}>
                <option value="">Selecione um produto...</option>
                {produtos.map(p => (
                  <option key={p.id} value={p.id}>{p.nome} — {p.sku} (estoque: {p.quantidadeAtual})</option>
                ))}
              </select>
            </div>
            <div className="form-row">
              <div className="form-group">
                <label className="form-label">Tipo <span>*</span></label>
                <select className="form-select" value={form.tipo} onChange={e => set('tipo', e.target.value)}>
                  <option value="ENTRADA">Entrada</option>
                  <option value="SAIDA">Saída</option>
                  <option value="AJUSTE">Ajuste</option>
                </select>
              </div>
              <div className="form-group">
                <label className="form-label">Quantidade <span>*</span></label>
                <input className="form-input" type="number" min="1" value={form.quantidade}
                  onChange={e => set('quantidade', e.target.value)} placeholder="0" />
              </div>
            </div>
            <div className="form-group" style={{ marginBottom: 0 }}>
              <label className="form-label">Observação</label>
              <textarea className="form-textarea" value={form.observacao}
                onChange={e => set('observacao', e.target.value)} placeholder="Opcional..." />
            </div>
          </div>
          <div className="modal-footer">
            <button type="button" className="btn btn-outline" onClick={onClose}>Cancelar</button>
            <button type="submit" className="btn btn-primary" disabled={loading}>
              {loading ? <span className="spinner" /> : 'Registrar'}
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}

export default function Movimentacoes() {
  const [movs, setMovs] = useState([])
  const [total, setTotal] = useState(0)
  const [page, setPage] = useState(0)
  const [size] = useState(12)
  const [loading, setLoading] = useState(true)
  const [modal, setModal] = useState(false)

  const load = useCallback(() => {
    setLoading(true)
    getMovimentacoes({ page, size })
      .then(r => { setMovs(r.data.content); setTotal(r.data.totalElements) })
      .finally(() => setLoading(false))
  }, [page, size])

  useEffect(() => { load() }, [load])

  const totalPages = Math.ceil(total / size)

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <h2>Movimentações</h2>
          <p>{total} movimentaç{total !== 1 ? 'ões' : 'ão'} registrada{total !== 1 ? 's' : ''}</p>
        </div>
        <button className="btn btn-primary" onClick={() => setModal(true)}>
          <svg viewBox="0 0 20 20" fill="currentColor"><path d="M10.75 4.75a.75.75 0 00-1.5 0v4.5h-4.5a.75.75 0 000 1.5h4.5v4.5a.75.75 0 001.5 0v-4.5h4.5a.75.75 0 000-1.5h-4.5v-4.5z" /></svg>
          Registrar Movimentação
        </button>
      </div>

      <div className="card">
        <div className="table-wrap">
          {loading ? (
            <div className="loading-page"><span className="spinner spinner-dark" /></div>
          ) : movs.length === 0 ? (
            <div className="empty-state">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5"><path d="M7 16V4m0 0L3 8m4-4l4 4M17 8v12m0 0l4-4m-4 4l-4-4" /></svg>
              <p>Nenhuma movimentação registrada.</p>
            </div>
          ) : (
            <table>
              <thead>
                <tr>
                  <th>Data</th>
                  <th>Produto</th>
                  <th>SKU</th>
                  <th>Tipo</th>
                  <th>Quantidade</th>
                  <th>Saldo Após</th>
                  <th>Responsável</th>
                  <th>Observação</th>
                </tr>
              </thead>
              <tbody>
                {movs.map(m => (
                  <tr key={m.id}>
                    <td style={{ fontSize: 12, color: 'var(--text-muted)', whiteSpace: 'nowrap' }}>{fmt(m.dataMovimentacao)}</td>
                    <td><strong style={{ fontSize: 13 }}>{m.nomeProduto}</strong></td>
                    <td><span className="td-mono">{m.skuProduto}</span></td>
                    <td>
                      <span className={`badge ${tipoBadge[m.tipo]}`}>
                        {m.tipo === 'ENTRADA' ? '▲' : m.tipo === 'SAIDA' ? '▼' : '⟳'} {tipoLabel[m.tipo]}
                      </span>
                    </td>
                    <td>
                      <span style={{
                        fontFamily: 'var(--mono)', fontSize: 13, fontWeight: 700,
                        color: m.tipo === 'ENTRADA' ? 'var(--green)' : m.tipo === 'SAIDA' ? 'var(--red)' : 'var(--blue)'
                      }}>
                        {m.tipo === 'ENTRADA' ? '+' : m.tipo === 'SAIDA' ? '-' : '~'}{m.quantidade}
                      </span>
                    </td>
                    <td><span style={{ fontFamily: 'var(--mono)', fontSize: 13, fontWeight: 600 }}>{m.saldoAposMovimentacao}</span></td>
                    <td><span style={{ fontSize: 12 }}>{m.usuarioResponsavel}</span></td>
                    <td><span style={{ fontSize: 12, color: 'var(--text-muted)' }}>{m.observacao || '—'}</span></td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>

        {totalPages > 1 && (
          <div className="pagination">
            <span>Mostrando {page * size + 1}–{Math.min((page + 1) * size, total)} de {total}</span>
            <div className="pagination-btns">
              <button className="pg-btn" disabled={page === 0} onClick={() => setPage(p => p - 1)}>‹</button>
              {Array.from({ length: Math.min(totalPages, 5) }, (_, i) => {
                const pg = totalPages <= 5 ? i : Math.max(0, Math.min(page - 2, totalPages - 5)) + i
                return <button key={pg} className={`pg-btn${pg === page ? ' active' : ''}`} onClick={() => setPage(pg)}>{pg + 1}</button>
              })}
              <button className="pg-btn" disabled={page >= totalPages - 1} onClick={() => setPage(p => p + 1)}>›</button>
            </div>
          </div>
        )}
      </div>

      {modal && <MovModal onClose={() => setModal(false)} onSave={() => { setModal(false); load() }} />}
    </div>
  )
}
