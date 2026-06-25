import api from './client'
export const getMovimentacoes = (params) => api.get('/movimentacoes', { params })
export const registrarMovimentacao = (data) => api.post('/movimentacoes', data)
