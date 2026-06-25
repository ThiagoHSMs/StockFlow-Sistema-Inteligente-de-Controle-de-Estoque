import { useEffect, useState, useCallback } from 'react'
import { getUsuarios, createUsuario } from '../api/usuarios'
import { useToast } from '../contexts/ToastContext'

const perfilBadge = { ADMIN: 'badge-blue', OPERADOR: 'badge-gray' }

function UserModal({ onClose, onSave }) {
  const [form, setForm] = useState({ username: '', password: '', nome: '', email: '', perfil: 'OPERADOR' })
  const [loading, setLoading] = useState(false)
  const toast = useToast()

  const set = (k, v) => setForm(f => ({ ...f, [k]: v }))

  const submit = async e => {
    e.preventDefault()
    if (!form.username || !form.password || !form.nome) {
      toast('Preencha os campos obrigatórios.', 'error'); return
    }
    setLoading(true)
    try {
      await createUsuario(form)
      toast('Usuário cadastrado!')
      onSave()
    } catch (err) {
      toast(err.response?.data?.message || 'Erro ao cadastrar usuário.', 'error')
    } finally { setLoading(false) }
  }

  return (
    <div className="modal-backdrop" onClick={e => e.target === e.currentTarget && onClose()}>
      <div className="modal">
        <div className="modal-header">
          <h3>Novo Usuário</h3>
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
                <label className="form-label">Username <span>*</span></label>
                <input className="form-input" value={form.username} onChange={e => set('username', e.target.value)} placeholder="Ex: joao.silva" />
              </div>
              <div className="form-group">
                <label className="form-label">Senha <span>*</span></label>
                <input className="form-input" type="password" value={form.password} onChange={e => set('password', e.target.value)} placeholder="••••••••" />
              </div>
            </div>
            <div className="form-group">
              <label className="form-label">Nome Completo <span>*</span></label>
              <input className="form-input" value={form.nome} onChange={e => set('nome', e.target.value)} placeholder="João Silva" />
            </div>
            <div className="form-row">
              <div className="form-group">
                <label className="form-label">E-mail</label>
                <input className="form-input" type="email" value={form.email} onChange={e => set('email', e.target.value)} placeholder="joao@empresa.com" />
              </div>
              <div className="form-group" style={{ marginBottom: 0 }}>
                <label className="form-label">Perfil</label>
                <select className="form-select" value={form.perfil} onChange={e => set('perfil', e.target.value)}>
                  <option value="OPERADOR">Operador</option>
                  <option value="ADMIN">Administrador</option>
                </select>
              </div>
            </div>
          </div>
          <div className="modal-footer">
            <button type="button" className="btn btn-outline" onClick={onClose}>Cancelar</button>
            <button type="submit" className="btn btn-primary" disabled={loading}>
              {loading ? <span className="spinner" /> : 'Cadastrar'}
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}

export default function Usuarios() {
  const [usuarios, setUsuarios] = useState([])
  const [loading, setLoading] = useState(true)
  const [modal, setModal] = useState(false)

  const load = useCallback(() => {
    setLoading(true)
    getUsuarios().then(r => setUsuarios(r.data)).finally(() => setLoading(false))
  }, [])

  useEffect(() => { load() }, [load])

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <h2>Usuários</h2>
          <p>{usuarios.length} usuário{usuarios.length !== 1 ? 's' : ''} cadastrado{usuarios.length !== 1 ? 's' : ''}</p>
        </div>
        <button className="btn btn-primary" onClick={() => setModal(true)}>
          <svg viewBox="0 0 20 20" fill="currentColor"><path d="M10.75 4.75a.75.75 0 00-1.5 0v4.5h-4.5a.75.75 0 000 1.5h4.5v4.5a.75.75 0 001.5 0v-4.5h4.5a.75.75 0 000-1.5h-4.5v-4.5z" /></svg>
          Novo Usuário
        </button>
      </div>

      <div className="card">
        <div className="table-wrap">
          {loading ? (
            <div className="loading-page"><span className="spinner spinner-dark" /></div>
          ) : usuarios.length === 0 ? (
            <div className="empty-state">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5"><path d="M15 19.128a9.38 9.38 0 002.625.372 9.337 9.337 0 004.121-.952 4.125 4.125 0 00-7.533-2.493M15 19.128v-.003c0-1.113-.285-2.16-.786-3.07M15 19.128v.106A12.318 12.318 0 018.624 21c-2.331 0-4.512-.645-6.374-1.766l-.001-.109a6.375 6.375 0 0111.964-3.07M12 6.375a3.375 3.375 0 11-6.75 0 3.375 3.375 0 016.75 0zm8.25 2.25a2.625 2.625 0 11-5.25 0 2.625 2.625 0 015.25 0z" /></svg>
              <p>Nenhum usuário encontrado.</p>
            </div>
          ) : (
            <table>
              <thead>
                <tr>
                  <th>Usuário</th>
                  <th>Nome</th>
                  <th>E-mail</th>
                  <th>Perfil</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {usuarios.map(u => (
                  <tr key={u.id}>
                    <td>
                      <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
                        <div style={{
                          width: 32, height: 32, borderRadius: '50%',
                          background: u.perfil === 'ADMIN' ? 'var(--blue-light)' : 'var(--bg)',
                          border: '1px solid var(--border)',
                          display: 'flex', alignItems: 'center', justifyContent: 'center',
                          fontSize: 12, fontWeight: 700,
                          color: u.perfil === 'ADMIN' ? 'var(--blue)' : 'var(--text-muted)',
                          flexShrink: 0
                        }}>
                          {u.username?.slice(0, 2).toUpperCase()}
                        </div>
                        <span style={{ fontFamily: 'var(--mono)', fontSize: 13 }}>{u.username}</span>
                      </div>
                    </td>
                    <td><strong style={{ fontSize: 13 }}>{u.nome}</strong></td>
                    <td><span style={{ fontSize: 13, color: 'var(--text-muted)' }}>{u.email || '—'}</span></td>
                    <td><span className={`badge ${perfilBadge[u.perfil]}`}>{u.perfil}</span></td>
                    <td>
                      {u.ativo
                        ? <span className="badge badge-green">● Ativo</span>
                        : <span className="badge badge-gray">● Inativo</span>}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      </div>

      {modal && <UserModal onClose={() => setModal(false)} onSave={() => { setModal(false); load() }} />}
    </div>
  )
}
