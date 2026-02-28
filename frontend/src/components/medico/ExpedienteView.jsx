import { useState } from 'react';
import { consultarNota, listarNotasExpediente, cancelarExpediente } from '../../services/api';

export default function ExpedienteView() {
  const [expedienteId, setExpedienteId] = useState('');
  const [notas, setNotas] = useState([]);
  const [notaDetalle, setNotaDetalle] = useState(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const [arcoResult, setArcoResult] = useState(null);

  const cargarNotas = async () => {
    setError(''); setNotas([]); setNotaDetalle(null); setLoading(true);
    try {
      const res = await listarNotasExpediente(Number(expedienteId));
      setNotas(res.data);
    } catch (err) {
      setError(err.response?.data?.error || 'Error');
    } finally {
      setLoading(false);
    }
  };

  const verNota = async (notaId) => {
    setError('');
    try {
      const res = await consultarNota(notaId);
      setNotaDetalle(res.data);
    } catch (err) {
      setError(err.response?.data?.error || 'Error al descifrar nota');
    }
  };

  const ejecutarArco = async () => {
    if (!window.confirm('CRYPTO-SHREDDING: Esta acción destruirá la clave AES del expediente. El contenido será IRRECUPERABLE. ¿Continuar?')) return;
    try {
      const res = await cancelarExpediente(Number(expedienteId));
      setArcoResult(res.data);
    } catch (err) {
      setError(err.response?.data?.error || 'Error ARCO');
    }
  };

  const inputStyle = { padding: '0.5rem', border: '1px solid #ddd', borderRadius: '4px' };

  return (
    <div style={{ background: 'white', padding: '1.5rem', borderRadius: '8px', boxShadow: '0 1px 3px rgba(0,0,0,0.1)' }}>
      <h2 style={{ marginTop: 0 }}>Consultar Expediente</h2>

      {error && <div style={{ background: '#fed7d7', color: '#c53030', padding: '0.75rem', borderRadius: '4px', marginBottom: '1rem' }}>{error}</div>}
      {arcoResult && <div style={{ background: '#fefcbf', color: '#975a16', padding: '0.75rem', borderRadius: '4px', marginBottom: '1rem' }}>
        {arcoResult.mensaje} TX: {arcoResult.txBlockchainId}
      </div>}

      <div style={{ display: 'flex', gap: '0.5rem', marginBottom: '1rem' }}>
        <input value={expedienteId} onChange={e => setExpedienteId(e.target.value)} placeholder="ID Expediente" style={inputStyle} />
        <button onClick={cargarNotas} disabled={loading}
          style={{ padding: '0.5rem 1rem', background: '#2b6cb0', color: 'white', border: 'none', borderRadius: '4px', cursor: 'pointer' }}>
          {loading ? 'Cargando...' : 'Cargar Notas'}
        </button>
        <button onClick={ejecutarArco}
          style={{ padding: '0.5rem 1rem', background: '#e53e3e', color: 'white', border: 'none', borderRadius: '4px', cursor: 'pointer' }}>
          ARCO: Crypto-Shredding
        </button>
      </div>

      {notas.length > 0 && (
        <table style={{ width: '100%', borderCollapse: 'collapse', marginBottom: '1rem' }}>
          <thead>
            <tr style={{ background: '#edf2f7' }}>
              <th style={{ padding: '0.5rem', textAlign: 'left' }}>ID</th>
              <th style={{ padding: '0.5rem', textAlign: 'left' }}>Tipo</th>
              <th style={{ padding: '0.5rem', textAlign: 'left' }}>Fecha</th>
              <th style={{ padding: '0.5rem', textAlign: 'left' }}>Hash</th>
              <th style={{ padding: '0.5rem', textAlign: 'left' }}>Acción</th>
            </tr>
          </thead>
          <tbody>
            {notas.map(nota => (
              <tr key={nota.id} style={{ borderBottom: '1px solid #eee' }}>
                <td style={{ padding: '0.5rem' }}>{nota.id}</td>
                <td style={{ padding: '0.5rem' }}>{nota.tipoNota}</td>
                <td style={{ padding: '0.5rem' }}>{nota.fechaHoraRegistro}</td>
                <td style={{ padding: '0.5rem', fontFamily: 'monospace', fontSize: '0.8rem' }}>{nota.hashContenido?.substring(0, 16)}...</td>
                <td style={{ padding: '0.5rem' }}>
                  <button onClick={() => verNota(nota.id)}
                    style={{ padding: '0.25rem 0.5rem', background: '#38a169', color: 'white', border: 'none', borderRadius: '4px', cursor: 'pointer' }}>
                    Descifrar
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}

      {notaDetalle && (
        <div style={{ background: '#f7fafc', padding: '1rem', borderRadius: '6px', border: '1px solid #e2e8f0' }}>
          <h3 style={{ marginTop: 0 }}>Nota #{notaDetalle.id} — {notaDetalle.tipoNota}</h3>
          <p style={{ fontSize: '0.85rem', color: '#666' }}>
            Fecha: {notaDetalle.fechaHoraRegistro} | TX: {notaDetalle.txBlockchainId} | Hash: <code>{notaDetalle.hashContenido?.substring(0, 24)}...</code>
          </p>
          <pre style={{ background: '#1a202c', color: '#68d391', padding: '1rem', borderRadius: '6px', overflow: 'auto', fontSize: '0.85rem' }}>
            {JSON.stringify(notaDetalle.contenidoClinico, null, 2)}
          </pre>
        </div>
      )}
    </div>
  );
}
