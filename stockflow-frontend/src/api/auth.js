import api from './client'
export const login = (data) => api.post('/auth/login', data)
