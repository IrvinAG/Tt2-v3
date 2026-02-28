import { useAuth } from '../context/AuthContext';
import { useNavigate } from 'react-router-dom';

const rolLabels = {
  ROLE_MEDICO: 'Médico',
  ROLE_AUDITOR: 'Auditor',
  ROLE_ADMIN: 'Administrador',
};

export default function Layout({ children, title }) {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <div style={{ minHeight: '100vh', background: '#f0f2f5' }}>
      <header style={{ background: '#1a365d', color: 'white', padding: '0.75rem 1.5rem', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <div>
          <strong style={{ fontSize: '1.1rem' }}>HCE Blockchain</strong>
          <span style={{ marginLeft: '1rem', opacity: 0.8, fontSize: '0.9rem' }}>{title}</span>
        </div>
        <div style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
          <span style={{ fontSize: '0.9rem' }}>
            {user?.nombreCompleto} ({rolLabels[user?.rol] || user?.rol})
          </span>
          <button onClick={handleLogout}
            style={{ background: '#e53e3e', color: 'white', border: 'none', padding: '0.4rem 0.8rem', borderRadius: '4px', cursor: 'pointer' }}>
            Cerrar sesión
          </button>
        </div>
      </header>
      <main style={{ padding: '1.5rem', maxWidth: '1200px', margin: '0 auto' }}>
        {children}
      </main>
    </div>
  );
}
