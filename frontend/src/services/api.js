import axios from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_URL || `http://${window.location.hostname}:8080/api`;

const api = axios.create({
  baseURL: API_BASE_URL,
  timeout: 15000,
});

// Interceptor: add JWT to each request
api.interceptors.request.use((config) => {
  const token = sessionStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Interceptor: handle 401/403
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401 || error.response?.status === 403) {
      sessionStorage.removeItem('token');
      sessionStorage.removeItem('user');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

// Auth
export const login = (username, password) =>
  api.post('/auth/login', { username, password });

// Pacientes
export const crearPaciente = (data) => api.post('/pacientes', data);
export const listarPacientes = () => api.get('/pacientes');
export const obtenerPaciente = (id) => api.get(`/pacientes/${id}`);

// Notas Medicas
export const crearNota = (data) => api.post('/notas', data);
export const consultarNota = (id) => api.get(`/notas/${id}`);
export const listarNotasExpediente = (expedienteId) =>
  api.get(`/notas/expediente/${expedienteId}`);

// Busqueda SSE
export const buscarSSE = (campo, termino, expedienteId) =>
  api.get('/buscar', { params: { campo, termino, expedienteId } });

// Consentimiento
export const registrarConsentimiento = (data) =>
  api.post('/consentimiento', data);
export const listarConsentimientos = (pacienteId) =>
  api.get(`/consentimiento/paciente/${pacienteId}`);

// ARCO
export const cancelarExpediente = (expedienteId) =>
  api.post(`/arco/cancelar/${expedienteId}`);

// Auditoria
export const consultarBitacora = (expedienteId) =>
  api.get(`/auditoria/bitacora/${expedienteId}`);
export const verificarIntegridad = (notaId) =>
  api.get(`/auditoria/verificar/${notaId}`);

// Admin
export const crearUsuario = (data) => api.post('/admin/usuarios', data);
export const listarUsuarios = () => api.get('/admin/usuarios');
export const revocarUsuario = (id) => api.delete(`/admin/usuarios/${id}`);

export default api;
