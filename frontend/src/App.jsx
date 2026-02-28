import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import Login from './components/auth/Login';
import ProtectedRoute from './components/auth/ProtectedRoute';
import MedicoDashboard from './components/medico/MedicoDashboard';
import AuditorDashboard from './components/auditor/AuditorDashboard';
import AdminDashboard from './components/admin/AdminDashboard';

function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route path="/medico" element={
            <ProtectedRoute allowedRoles={['ROLE_MEDICO']}>
              <MedicoDashboard />
            </ProtectedRoute>
          } />
          <Route path="/auditor" element={
            <ProtectedRoute allowedRoles={['ROLE_AUDITOR']}>
              <AuditorDashboard />
            </ProtectedRoute>
          } />
          <Route path="/admin" element={
            <ProtectedRoute allowedRoles={['ROLE_ADMIN']}>
              <AdminDashboard />
            </ProtectedRoute>
          } />
          <Route path="*" element={<Navigate to="/login" />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}

export default App;
