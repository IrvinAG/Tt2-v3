import { useState } from 'react';
import Layout from '../Layout';
import { consultarBitacora, verificarIntegridad } from '../../services/api';

const opColors = {
  CREAR: '#38a169',
  LEER: '#3182ce',
  MODIFICAR: '#d69e2e',
  ARCO_CANCELACION: '#e53e3e',
};

export default function AuditorDashboard() {
  const [expedienteId, setExpedienteId] = useState('');
  const [notaId, setNotaId] = useState('');
  const [bitacora, setBitacora] = useState([]);
  const [verificacion, setVerificacion] = useState(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const cargarBitacora = async () => {
    setError(''); setBitacora([]); setLoading(true);
    try {
      const res = await consultarBitacora(Number(expedienteId));
      setBitacora(res.data);
    } catch (err) {
      setError(err.response?.data?.error || 'Error al consultar bitácora');
    } finally {
      setLoading(false);
    }
  };

  const handleVerificar = async () => {
    setError(''); setVerificacion(null);
    try {
      const res = await verificarIntegridad(Number(notaId));
      setVerificacion(res.data);
    } catch (err) {
      setError(err.response?.data?.error || 'Error al verificar');
    }
  };

  const inputStyle = { padding: '0.5rem', border: '1px solid #ddd', borderRadius: '4px' };

  return (
    <Layout title="Panel Auditor">
      {error && <div style={{ background: '#fed7d7', color: '#c53030', padding: '0.75rem', borderRadius: '4px', marginBottom: '1rem' }}>{error}</div>}

      {/* Bitácora */}
      <div style={{ background: 'white', padding: '1.5rem', borderRadius: '8px', boxShadow: '0 1px 3px rgba(0,0,0,0.1)', marginBottom: '1.5rem' }}>
        <h2 style={{ marginTop: 0 }}>Bitácora de Operaciones</h2>
        <p style={{ color: '#666', fontSize: '0.9rem' }}>
          Consulta qué operaciones se realizaron sobre un expediente: quién, cuándo y qué tipo de acción (CREAR / LEER / MODIFICAR / ARCO_CANCELACION).
          Nunca se muestra contenido clínico.
        </p>

        <div style={{ display: 'flex', gap: '0.5rem', marginBottom: '1rem' }}>
          <input value={expedienteId} onChange={e => setExpedienteId(e.target.value)} placeholder="ID Expediente" style={inputStyle} />
          <button onClick={cargarBitacora} disabled={loading}
            style={{ padding: '0.5rem 1rem', background: '#2b6cb0', color: 'white', border: 'none', borderRadius: '4px', cursor: 'pointer' }}>
            {loading ? 'Consultando...' : 'Consultar Bitácora'}
          </button>
        </div>

        {bitacora.length > 0 && (
          <table style={{ width: '100%', borderCollapse: 'collapse' }}>
            <thead>
              <tr style={{ background: '#edf2f7' }}>
                <th style={{ padding: '0.5rem', textAlign: 'left' }}>TX ID</th>
                <th style={{ padding: '0.5rem', textAlign: 'left' }}>Timestamp</th>
                <th style={{ padding: '0.5rem', textAlign: 'left' }}>Profesional</th>
                <th style={{ padding: '0.5rem', textAlign: 'left' }}>Operación</th>
                <th style={{ padding: '0.5rem', textAlign: 'left' }}>ID Nota</th>
                <th style={{ padding: '0.5rem', textAlign: 'left' }}>Hash</th>
              </tr>
            </thead>
            <tbody>
              {bitacora.map((reg, i) => (
                <tr key={i} style={{ borderBottom: '1px solid #eee' }}>
                  <td style={{ padding: '0.5rem', fontFamily: 'monospace', fontSize: '0.8rem' }}>{reg.txBlockchainId}</td>
                  <td style={{ padding: '0.5rem', fontSize: '0.85rem' }}>{reg.timestamp}</td>
                  <td style={{ padding: '0.5rem' }}>{reg.profesionalNombre || `ID: ${reg.profesionalId}`}</td>
                  <td style={{ padding: '0.5rem' }}>
                    <span style={{
                      background: opColors[reg.tipoOperacion] || '#999',
                      color: 'white', padding: '0.15rem 0.5rem', borderRadius: '3px', fontSize: '0.8rem', fontWeight: 'bold'
                    }}>
                      {reg.tipoOperacion}
                    </span>
                  </td>
                  <td style={{ padding: '0.5rem' }}>{reg.idNota}</td>
                  <td style={{ padding: '0.5rem', fontFamily: 'monospace', fontSize: '0.75rem' }}>{reg.hashNota?.substring(0, 16)}...</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>

      {/* Verificación de Integridad */}
      <div style={{ background: 'white', padding: '1.5rem', borderRadius: '8px', boxShadow: '0 1px 3px rgba(0,0,0,0.1)' }}>
        <h2 style={{ marginTop: 0 }}>Verificación de Integridad</h2>
        <p style={{ color: '#666', fontSize: '0.9rem' }}>
          Recalcula el hash SHA-256 del documento off-chain y lo compara con el valor almacenado on-chain (blockchain).
        </p>

        <div style={{ display: 'flex', gap: '0.5rem', marginBottom: '1rem' }}>
          <input value={notaId} onChange={e => setNotaId(e.target.value)} placeholder="ID Nota" style={inputStyle} />
          <button onClick={handleVerificar}
            style={{ padding: '0.5rem 1rem', background: '#805ad5', color: 'white', border: 'none', borderRadius: '4px', cursor: 'pointer' }}>
            Verificar Hash
          </button>
        </div>

        {verificacion && (
          <div style={{
            padding: '1rem', borderRadius: '6px', border: '2px solid',
            borderColor: verificacion.integridadValidada ? '#38a169' : '#e53e3e',
            background: verificacion.integridadValidada ? '#f0fff4' : '#fff5f5',
          }}>
            <h3 style={{ marginTop: 0, color: verificacion.integridadValidada ? '#276749' : '#c53030' }}>
              {verificacion.integridadValidada ? 'Integridad Validada' : 'ALERTA DE TAMPERING'}
            </h3>
            <p><strong>Nota ID:</strong> {verificacion.idNota}</p>
            <p><strong>Hash On-Chain:</strong> <code style={{ fontSize: '0.8rem' }}>{verificacion.hashOnChain}</code></p>
            <p><strong>Hash Recalculado:</strong> <code style={{ fontSize: '0.8rem' }}>{verificacion.hashRecalculado}</code></p>
            <p><strong>Mensaje:</strong> {verificacion.mensaje}</p>
          </div>
        )}
      </div>
    </Layout>
  );
}
