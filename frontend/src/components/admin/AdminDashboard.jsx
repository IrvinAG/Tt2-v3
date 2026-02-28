import { useState, useEffect } from 'react';
import Layout from '../Layout';
import { crearUsuario, listarUsuarios, revocarUsuario } from '../../services/api';

export default function AdminDashboard() {
  const [usuarios, setUsuarios] = useState([]);
  const [form, setForm] = useState({
    username: '', password: '', cedulaProfesional: '',
    nombreCompleto: '', tipoPersonal: 'Médico Tratante', rol: 'ROLE_MEDICO'
  });
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const cargarUsuarios = async () => {
    try {
      const res = await listarUsuarios();
      setUsuarios(res.data);
    } catch (err) {
      setError('Error al cargar usuarios');
    }
  };

  useEffect(() => { cargarUsuarios(); }, []);

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(''); setSuccess('');
    try {
      await crearUsuario(form);
      setSuccess('Usuario creado exitosamente');
      setForm({ username: '', password: '', cedulaProfesional: '', nombreCompleto: '', tipoPersonal: 'Médico Tratante', rol: 'ROLE_MEDICO' });
      cargarUsuarios();
    } catch (err) {
      setError(err.response?.data?.error || 'Error al crear usuario');
    }
  };

  const handleRevocar = async (id, nombre) => {
    if (!window.confirm(`¿Revocar acceso de ${nombre}? Su certificado será invalidado.`)) return;
    try {
      await revocarUsuario(id);
      setSuccess(`Usuario ${nombre} revocado`);
      cargarUsuarios();
    } catch (err) {
      setError('Error al revocar');
    }
  };

  const inputStyle = { width: '100%', padding: '0.5rem', border: '1px solid #ddd', borderRadius: '4px', boxSizing: 'border-box' };
  const rolLabels = { ROLE_MEDICO: 'Médico', ROLE_AUDITOR: 'Auditor', ROLE_ADMIN: 'Admin' };

  return (
    <Layout title="Panel Administrador">
      {error && <div style={{ background: '#fed7d7', color: '#c53030', padding: '0.75rem', borderRadius: '4px', marginBottom: '1rem' }}>{error}</div>}
      {success && <div style={{ background: '#c6f6d5', color: '#276749', padding: '0.75rem', borderRadius: '4px', marginBottom: '1rem' }}>{success}</div>}

      {/* Crear usuario */}
      <div style={{ background: 'white', padding: '1.5rem', borderRadius: '8px', boxShadow: '0 1px 3px rgba(0,0,0,0.1)', marginBottom: '1.5rem' }}>
        <h2 style={{ marginTop: 0 }}>Registrar Nuevo Usuario</h2>
        <form onSubmit={handleSubmit}>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr 1fr', gap: '1rem' }}>
            <div>
              <label style={{ fontWeight: 'bold' }}>Username</label>
              <input name="username" value={form.username} onChange={handleChange} style={inputStyle} required />
            </div>
            <div>
              <label style={{ fontWeight: 'bold' }}>Contraseña</label>
              <input name="password" type="password" value={form.password} onChange={handleChange} style={inputStyle} required />
            </div>
            <div>
              <label style={{ fontWeight: 'bold' }}>Cédula Profesional</label>
              <input name="cedulaProfesional" value={form.cedulaProfesional} onChange={handleChange} style={inputStyle} required />
            </div>
            <div>
              <label style={{ fontWeight: 'bold' }}>Nombre Completo</label>
              <input name="nombreCompleto" value={form.nombreCompleto} onChange={handleChange} style={inputStyle} required />
            </div>
            <div>
              <label style={{ fontWeight: 'bold' }}>Tipo Personal</label>
              <input name="tipoPersonal" value={form.tipoPersonal} onChange={handleChange} style={inputStyle} />
            </div>
            <div>
              <label style={{ fontWeight: 'bold' }}>Rol</label>
              <select name="rol" value={form.rol} onChange={handleChange} style={inputStyle}>
                <option value="ROLE_MEDICO">Médico</option>
                <option value="ROLE_AUDITOR">Auditor</option>
                <option value="ROLE_ADMIN">Administrador</option>
              </select>
            </div>
          </div>
          <button type="submit"
            style={{ marginTop: '1rem', padding: '0.75rem 2rem', background: '#2b6cb0', color: 'white', border: 'none', borderRadius: '4px', cursor: 'pointer', fontWeight: 'bold' }}>
            Crear Usuario + Certificado X.509
          </button>
        </form>
      </div>

      {/* Lista de usuarios */}
      <div style={{ background: 'white', padding: '1.5rem', borderRadius: '8px', boxShadow: '0 1px 3px rgba(0,0,0,0.1)' }}>
        <h2 style={{ marginTop: 0 }}>Usuarios Registrados</h2>
        <table style={{ width: '100%', borderCollapse: 'collapse' }}>
          <thead>
            <tr style={{ background: '#edf2f7' }}>
              <th style={{ padding: '0.5rem', textAlign: 'left' }}>ID</th>
              <th style={{ padding: '0.5rem', textAlign: 'left' }}>Username</th>
              <th style={{ padding: '0.5rem', textAlign: 'left' }}>Nombre</th>
              <th style={{ padding: '0.5rem', textAlign: 'left' }}>Cédula</th>
              <th style={{ padding: '0.5rem', textAlign: 'left' }}>Rol</th>
              <th style={{ padding: '0.5rem', textAlign: 'left' }}>Acción</th>
            </tr>
          </thead>
          <tbody>
            {usuarios.map(u => (
              <tr key={u.id} style={{ borderBottom: '1px solid #eee' }}>
                <td style={{ padding: '0.5rem' }}>{u.id}</td>
                <td style={{ padding: '0.5rem' }}>{u.username}</td>
                <td style={{ padding: '0.5rem' }}>{u.nombreCompleto}</td>
                <td style={{ padding: '0.5rem' }}>{u.cedulaProfesional}</td>
                <td style={{ padding: '0.5rem' }}>{rolLabels[u.rol] || u.rol}</td>
                <td style={{ padding: '0.5rem' }}>
                  <button onClick={() => handleRevocar(u.id, u.nombreCompleto)}
                    style={{ padding: '0.25rem 0.5rem', background: '#e53e3e', color: 'white', border: 'none', borderRadius: '4px', cursor: 'pointer', fontSize: '0.85rem' }}>
                    Revocar
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </Layout>
  );
}
