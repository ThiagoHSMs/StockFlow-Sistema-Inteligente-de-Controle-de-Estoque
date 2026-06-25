import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import { AuthProvider } from './contexts/AuthContext'
import { ToastProvider } from './contexts/ToastContext'
import PrivateRoute from './components/PrivateRoute'
import Layout from './components/Layout'
import Login from './pages/Login'
import Dashboard from './pages/Dashboard'
import Produtos from './pages/Produtos'
import Movimentacoes from './pages/Movimentacoes'
import Alertas from './pages/Alertas'
import Usuarios from './pages/Usuarios'

function AppRoutes() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/" element={<Navigate to="/dashboard" replace />} />
      <Route path="/dashboard" element={
        <PrivateRoute><Layout><Dashboard /></Layout></PrivateRoute>
      } />
      <Route path="/produtos" element={
        <PrivateRoute><Layout><Produtos /></Layout></PrivateRoute>
      } />
      <Route path="/movimentacoes" element={
        <PrivateRoute><Layout><Movimentacoes /></Layout></PrivateRoute>
      } />
      <Route path="/alertas" element={
        <PrivateRoute><Layout><Alertas /></Layout></PrivateRoute>
      } />
      <Route path="/usuarios" element={
        <PrivateRoute><Layout><Usuarios /></Layout></PrivateRoute>
      } />
      <Route path="*" element={<Navigate to="/dashboard" replace />} />
    </Routes>
  )
}

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <ToastProvider>
          <AppRoutes />
        </ToastProvider>
      </AuthProvider>
    </BrowserRouter>
  )
}
