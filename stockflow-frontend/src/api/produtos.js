import api from './client'
export const getProdutos = (params) => api.get('/produtos', { params })
export const getProduto = (id) => api.get(`/produtos/${id}`)
export const createProduto = (data) => api.post('/produtos', data)
export const updateProduto = (id, data) => api.put(`/produtos/${id}`, data)
export const deleteProduto = (id) => api.delete(`/produtos/${id}`)
export const exportCsv = () => api.get('/produtos/exportar/csv', { responseType: 'blob' })
export const exportPdf = () => api.get('/produtos/exportar/pdf', { responseType: 'blob' })
