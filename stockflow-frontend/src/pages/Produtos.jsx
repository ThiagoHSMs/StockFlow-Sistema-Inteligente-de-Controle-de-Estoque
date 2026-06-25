import { useEffect, useState, useCallback } from 'react'
import { getProdutos, createProduto, updateProduto, deleteProduto, exportCsv, exportPdf } from '../api/produtos'
import { useToast } from '../contexts/ToastContext'
import { useAuth } from '../contexts/AuthContext'

const empty = { sku: '', nome: '', descricao: '', categoria: '', precoCompra: '', precoVenda: '', estoqueMinimo: '' }
const fmt = v => new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(v || 0)

function StockBar({ atual, minimo }) {
  const pct = minimo > 0 ? Math.min((atual / (minimo * 2)) * 100, 100) : 100
  const cls = atual <= 0 ? 'critical' : atual <= minimo ? 'low' : 'ok'
  return (
    <div className="stock-bar-wrap">
      <div className="stock-bar-bg">
        <div className="stock-bar-fill" style={{ width: `${pct}%` }} data-status={cls}
          className={`stock-bar-fill ${cls}`} />
      </div>
      <span className="stock-qty" style={{ color: cls === 'ok' ? 'var(--green)' : cls === 'low' ? 'var(--amber)' : 'var(--red)' }}>
        {atual}
      </span>
    </div>
  )
}

function Modal({ produto, onClose, onSave }) {
  const [form, setForm] = useState(produto || empty)
  const [loading, setLoading] = useState(false)
  const toast = useToast()

  const set = (k, v) => setForm(f => ({ ...f, [k]: v }))

  const submit = async e => {
    e.preventDefault()
    if (!form.sku || !form.nome) { toast('Preencha SKU e Nome.', 'error'); return }
    setLoading(true)
    try {
      const payload = { ...form, precoCompra: +form.precoCompra, precoVenda: +form.precoVenda, estoqueMinimo: +form.estoqueMinimo }
      if (produto?.id) await updateProduto(produto.id, payload)
      else await createProduto(payload)
      toast(produto?.id ? 'Produto atualizado!' : 'Produto criado!')
      onSave()
    } catch (err) {
      toast(err.response?.data?.message || 'Erro ao salvar produto.', 'error')
    } finally { setLoading(false) }
  }

  return (
    <div className="modal-backdrop" onClick={e => e.target === e.currentTarget && onClose()}>
      <div className="modal">
        <div className="modal-header">
          <h3>{produto?.id ? 'Editar Produto' : 'Novo Produto'}</h3>
          <button className="btn btn-ghost btn-icon" onClick={onClose}>
            <svg viewBox="0 0 20 20" fill="currentColor" style={{ width: 18, height: 18 }}>
              <path d="M6.28 5.22a.75.75 0 00-1.06 1.06L8.94 10l-3.72 3.72a.75.75 0 101.06 1.06L10 11.06l3.72 3.72a.75.75 0 101.06-1.06L11.06 10l3.72-3.72a.75.75 0 00-1.06-1.06L10 8.94 6.28 5.22z" />
            </svg>
          </button>
        </div>
        <form onSubmit={submit}>
          <div className="modal-body">
            <div className="form-row">
              <div className="form-group">
                <label className="form-label">SKU <span>*</span></label>
                <input className="form-input" value={form.sku} onChange={e => set('sku', e.target.value)} placeholder="Ex: SKU-001" />
              </div>
              <div className="form-group">
                <label className="form-label">Categoria</label>
                <input className="form-input" value={form.categoria} onChange={e => set('categoria', e.target.value)} placeholder="Ex: Ferragens" />
              </div>
            </div>
            <div className="form-group">
              <label className="form-label">Nome <span>*</span></label>
              <input className="form-input" value={form.nome} onChange={e => set('nome', e.target.value)} placeholder="Nome do produto" />
            </div>
            <div className="form-group">
              <label className="form-label">Descrição</label>
              <textarea className="form-textarea" value={form.descricao} onChange={e => set('descricao', e.target.value)} placeholder="Descrição opcional" />
            </div>
            <div className="form-row">
              <div className="form-group">
                <label className="form-label">Preço de Compra</label>
                <input className="form-input" type="number" step="0.01" min="0" value={form.precoCompra} onChange={e => set('precoCompra', e.target.value)} placeholder="0,00" />
              </div>
              <div className="form-group">
                <label className="form-label">Preço de Venda</label>
                <input className="form-input" type="number" step="0.01" min="0" value={form.precoVenda} onChange={e => set('precoVenda', e.target.value)} placeholder="0,00" />
              </div>
            </div>
            <div className="form-group" style={{ marginBottom: 0 }}>
              <label className="form-label">Estoque Mínimo</label>
              <input className="form-input" type="number" min="0" value={form.estoqueMinimo} onChange={e => set('estoqueMinimo', e.target.value)} placeholder="0" />
            </div>
          </div>
          <div className="modal-footer">
            <button type="button" className="btn btn-outline" onClick={onClose}>Cancelar</button>
            <button type="submit" className="btn btn-primary" disabled={loading}>
              {loading ? <span className="spinner" /> : (produto?.id ? 'Salvar' : 'Criar Produto')}
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}

function ConfirmModal({ produto, onClose, onConfirm, loading }) {
  return (
    <div className="modal-backdrop" onClick={e => e.target === e.currentTarget && onClose()}>
      <div className="modal" style={{ maxWidth: 420 }}>
        <div className="modal-header">
          <h3>Excluir Produto</h3>
          <button className="btn btn-ghost btn-icon" onClick={onClose}>
            <svg viewBox="0 0 20 20" fill="currentColor" style={{ width: 18, height: 18 }}>
              <path d="M6.28 5.22a.75.75 0 00-1.06 1.06L8.94 10l-3.72 3.72a.75.75 0 101.06 1.06L10 11.06l3.72 3.72a.75.75 0 101.06-1.06L11.06 10l3.72-3.72a.75.75 0 00-1.06-1.06L10 8.94 6.28 5.22z" />
            </svg>
          </button>
        </div>
        <div className="modal-body">
          <p style={{ color: 'var(--text-muted)', fontSize: 14 }}>
            Tem certeza que deseja excluir o produto <strong style={{ color: 'var(--text)' }}>{produto?.nome}</strong>?
            Esta ação não pode ser desfeita.
          </p>
        </div>
        <div className="modal-footer">
          <button className="btn btn-outline" onClick={onClose}>Cancelar</button>
          <button className="btn btn-primary" style={{ background: 'var(--red)' }} onClick={onConfirm} disabled={loading}>
            {loading ? <span className="spinner" /> : 'Excluir'}
          </button>
        </div>
      </div>
    </div>
  )
}

export default function Produtos() {
  const [produtos, setProdutos] = useState([])
  const [total, setTotal] = useState(0)
  const [page, setPage] = useState(0)
  const [size] = useState(10)
  const [search, setSearch] = useState('')
  const [categoria, setCategoria] = useState('')
  const [loading, setLoading] = useState(true)
  const [modal, setModal] = useState(null) // null | { mode: 'create'|'edit'|'delete', produto?: {} }
  const [delLoading, setDelLoading] = useState(false)
  const toast = useToast()
  const { isAdmin } = useAuth()

  const load = useCallback(() => {
    setLoading(true)
    getProdutos({ page, size, nome: search, categoria })
      .then(r => { setProdutos(r.data.content); setTotal(r.data.totalElements) })
      .finally(() => setLoading(false))
  }, [page, size, search, categoria])

  useEffect(() => { load() }, [load])

  const handleDelete = async () => {
    setDelLoading(true)
    try {
      await deleteProduto(modal.produto.id)
      toast('Produto excluído!')
      setModal(null); load()
    } catch (err) {
      toast(err.response?.data?.message || 'Erro ao excluir.', 'error')
    } finally { setDelLoading(false) }
  }

  const handleExport = async (type) => {
    try {
      const res = type === 'csv' ? await exportCsv() : await exportPdf()
      const url = URL.createObjectURL(res.data)
      const a = document.createElement('a')
      a.href = url; a.download = `produtos.${type}`; a.click()
      URL.revokeObjectURL(url)
      toast(`Exportação ${type.toUpperCase()} concluída!`)
    } catch { toast('Erro ao exportar.', 'error') }
  }

  const totalPages = Math.ceil(total / size)

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <h2>Produtos</h2>
          <p>{total} produto{total !== 1 ? 's' : ''} cadastrado{total !== 1 ? 's' : ''}</p>
        </div>
        <div className="flex gap-2">
          <button className="btn btn-outline btn-sm" onClick={() => handleExport('csv')}>
            <svg viewBox="0 0 20 20" fill="currentColor"><path fillRule="evenodd" d="M3 17a1 1 0 011-1h12a1 1 0 110 2H4a1 1 0 01-1-1zm3.293-7.707a1 1 0 011.414 0L9 10.586V3a1 1 0 112 0v7.586l1.293-1.293a1 1 0 111.414 1.414l-3 3a1 1 0 01-1.414 0l-3-3a1 1 0 010-1.414z" clipRule="evenodd" /></svg>
            CSV
          </button>
          <button className="btn btn-outline btn-sm" onClick={() => handleExport('pdf')}>
            <svg viewBox="0 0 20 20" fill="currentColor"><path fillRule="evenodd" d="M3 17a1 1 0 011-1h12a1 1 0 110 2H4a1 1 0 01-1-1zm3.293-7.707a1 1 0 011.414 0L9 10.586V3a1 1 0 112 0v7.586l1.293-1.293a1 1 0 111.414 1.414l-3 3a1 1 0 01-1.414 0l-3-3a1 1 0 010-1.414z" clipRule="evenodd" /></svg>
            PDF
          </button>
          {isAdmin && (
            <button className="btn btn-primary" onClick={() => setModal({ mode: 'create' })}>
              <svg viewBox="0 0 20 20" fill="currentColor"><path d="M10.75 4.75a.75.75 0 00-1.5 0v4.5h-4.5a.75.75 0 000 1.5h4.5v4.5a.75.75 0 001.5 0v-4.5h4.5a.75.75 0 000-1.5h-4.5v-4.5z" /></svg>
              Novo Produto
            </button>
          )}
        </div>
      </div>

      <div className="card">
        {/* Filtros */}
        <div className="card-header">
          <div className="filter-bar">
            <div className="search-wrap">
              <svg viewBox="0 0 20 20" fill="currentColor">
                <path fillRule="evenodd" d="M9 3.5a5.5 5.5 0 100 11 5.5 5.5 0 000-11zM2 9a7 7 0 1112.452 4.391l3.328 3.329a.75.75 0 11-1.06 1.06l-3.329-3.328A7 7 0 012 9z" clipRule="evenodd" />
              </svg>
              <input
                className="search-input"
                placeholder="Buscar por nome..."
                value={search}
                onChange={e => { setSearch(e.target.value); setPage(0) }}
              />
            </div>
            <input
              className="search-input"
              placeholder="Categoria..."
              value={categoria}
              onChange={e => { setCategoria(e.target.value); setPage(0) }}
              style={{ minWidth: 160 }}
            />
          </div>
        </div>

        {/* Tabela */}
        <div className="table-wrap">
          {loading ? (
            <div className="loading-page"><span className="spinner spinner-dark" /></div>
          ) : produtos.length === 0 ? (
            <div className="empty-state">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5"><path d="M20 7l-8-4-8 4m16 0l-8 4m8-4v10l-8 4m0-10L4 7m8 4v10M4 7v10l8 4" /></svg>
              <p>Nenhum produto encontrado.</p>
            </div>
          ) : (
            <table>
              <thead>
                <tr>
                  <th>SKU</th>
                  <th>Nome</th>
                  <th>Categoria</th>
                  <th>Estoque</th>
                  <th>Compra</th>
                  <th>Venda</th>
                  <th>Status</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {produtos.map(p => (
                  <tr key={p.id}>
                    <td><span className="td-mono">{p.sku}</span></td>
                    <td><strong style={{ fontSize: 13 }}>{p.nome}</strong>
                      {p.descricao && <div style={{ fontSize: 11, color: 'var(--text-muted)', marginTop: 1 }} className="truncate">{p.descricao}</div>}
                    </td>
                    <td><span className="badge badge-gray">{p.categoria || '—'}</span></td>
                    <td><StockBar atual={p.quantidadeAtual} minimo={p.estoqueMinimo} /></td>
                    <td style={{ fontFamily: 'var(--mono)', fontSize: 12.5 }}>{fmt(p.precoCompra)}</td>
                    <td style={{ fontFamily: 'var(--mono)', fontSize: 12.5 }}>{fmt(p.precoVenda)}</td>
                    <td>
                      {p.estoqueBaixo
                        ? <span className="badge badge-red">⚠ Baixo</span>
                        : <span className="badge badge-green">✓ OK</span>}
                    </td>
                    <td>
                      <div className="actions-cell">
                        <button className="btn btn-ghost btn-icon btn-sm" title="Editar"
                          onClick={() => setModal({ mode: 'edit', produto: p })}>
                          <svg viewBox="0 0 20 20" fill="currentColor" style={{ width: 15 }}>
                            <path d="M5.433 13.917l1.262-3.155A4 4 0 017.58 9.42l6.92-6.918a2.121 2.121 0 013 3l-6.92 6.918c-.383.383-.84.685-1.343.886l-3.154 1.262a.5.5 0 01-.65-.65z" />
                            <path d="M3.5 5.75c0-.69.56-1.25 1.25-1.25H10A.75.75 0 0010 3H4.75A2.75 2.75 0 002 5.75v9.5A2.75 2.75 0 004.75 18h9.5A2.75 2.75 0 0017 15.25V10a.75.75 0 00-1.5 0v5.25c0 .69-.56 1.25-1.25 1.25h-9.5c-.69 0-1.25-.56-1.25-1.25v-9.5z" />
                          </svg>
                        </button>
                        {isAdmin && (
                          <button className="btn btn-ghost btn-icon btn-sm" title="Excluir"
                            style={{ color: 'var(--red)' }}
                            onClick={() => setModal({ mode: 'delete', produto: p })}>
                            <svg viewBox="0 0 20 20" fill="currentColor" style={{ width: 15 }}>
                              <path fillRule="evenodd" d="M8.75 1A2.75 2.75 0 006 3.75v.443c-.795.077-1.584.176-2.365.298a.75.75 0 10.23 1.482l.149-.022.841 10.518A2.75 2.75 0 007.596 19h4.807a2.75 2.75 0 002.742-2.53l.841-10.52.149.023a.75.75 0 00.23-1.482A41.03 41.03 0 0014 4.193V3.75A2.75 2.75 0 0011.25 1h-2.5zM10 4c.84 0 1.673.025 2.5.075V3.75c0-.69-.56-1.25-1.25-1.25h-2.5c-.69 0-1.25.56-1.25 1.25v.325C8.327 4.025 9.16 4 10 4zM8.58 7.72a.75.75 0 00-1.5.06l.3 7.5a.75.75 0 101.5-.06l-.3-7.5zm4.34.06a.75.75 0 10-1.5-.06l-.3 7.5a.75.75 0 101.5.06l.3-7.5z" clipRule="evenodd" />
                            </svg>
                          </button>
                        )}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>

        {/* Paginação */}
        {totalPages > 1 && (
          <div className="pagination">
            <span>Mostrando {page * size + 1}–{Math.min((page + 1) * size, total)} de {total}</span>
            <div className="pagination-btns">
              <button className="pg-btn" disabled={page === 0} onClick={() => setPage(p => p - 1)}>‹</button>
              {Array.from({ length: Math.min(totalPages, 5) }, (_, i) => {
                const pg = totalPages <= 5 ? i : Math.max(0, Math.min(page - 2, totalPages - 5)) + i
                return (
                  <button key={pg} className={`pg-btn${pg === page ? ' active' : ''}`} onClick={() => setPage(pg)}>{pg + 1}</button>
                )
              })}
              <button className="pg-btn" disabled={page >= totalPages - 1} onClick={() => setPage(p => p + 1)}>›</button>
            </div>
          </div>
        )}
      </div>

      {modal?.mode === 'create' && <Modal onClose={() => setModal(null)} onSave={() => { setModal(null); load() }} />}
      {modal?.mode === 'edit' && <Modal produto={modal.produto} onClose={() => setModal(null)} onSave={() => { setModal(null); load() }} />}
      {modal?.mode === 'delete' && <ConfirmModal produto={modal.produto} onClose={() => setModal(null)} onConfirm={handleDelete} loading={delLoading} />}
    </div>
  )
}
