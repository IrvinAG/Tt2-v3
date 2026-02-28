import { useState } from 'react';
import { buscarSSE } from '../../services/api';

export default function BusquedaSSE() {
  const [campo, setCampo] = useState('nombre_paciente');
  const [termino, setTermino] = useState('');
  const [expedienteId, setExpedienteId] = useState('');
  const [resultados, setResultados] = useState([]);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const [searched, setSearched] = useState(false);

  const handleSearch = async (e) => {
    e.preventDefault();
    setError(''); setResultados([]); setLoading(true); setSearched(true);
    try {
      const res = await buscarSSE(campo, termino, Number(expedienteId));
      setResultados(res.data);
    } catch (err) {
      setError(err.response?.data?.error || 'Error en búsqueda');
    } finally {
      setLoading(false);
    }
  };

  const inputStyle = { width: '100%', padding: '0.5rem', border: '1px solid #ddd', borderRadius: '4px', boxSizing: 'border-box' };

  return (
    <div style={{ background: 'white', padding: '1.5rem', borderRadius: '8px', boxShadow: '0 1px 3px rgba(0,0,0,0.1)' }}>
      <h2 style={{ marginTop: 0 }}>Búsqueda Cifrada (SSE)</h2>
      <p style={{ color: '#666', fontSize: '0.9rem' }}>
        El término de búsqueda se convierte en un token HMAC-SHA256 antes de enviarse al servidor.
        La BD nunca ve el texto plano del término buscado.
      </p>

      {error && <div style={{ background: '#fed7d7', color: '#c53030', padding: '0.75rem', borderRadius: '4px', marginBottom: '1rem' }}>{error}</div>}

      <form onSubmit={handleSearch} style={{ display: 'flex', gap: '0.5rem', marginBottom: '1rem', flexWrap: 'wrap' }}>
        <select value={campo} onChange={e => setCampo(e.target.value)} style={{ ...inputStyle, width: '180px' }}>
          <option value="nombre_paciente">Nombre Paciente</option>
          <option value="cie10">Código CIE-10</option>
          <option value="tipo_nota">Tipo de Nota</option>
        </select>
        <input value={termino} onChange={e => setTermino(e.target.value)} placeholder="Término de búsqueda..." style={{ ...inputStyle, flex: 1 }} required />
        <input value={expedienteId} onChange={e => setExpedienteId(e.target.value)} placeholder="ID Expediente" style={{ ...inputStyle, width: '130px' }} required />
        <button type="submit" disabled={loading}
          style={{ padding: '0.5rem 1rem', background: '#2b6cb0', color: 'white', border: 'none', borderRadius: '4px', cursor: 'pointer' }}>
          {loading ? 'Buscando...' : 'Buscar'}
        </button>
      </form>

      {searched && resultados.length === 0 && !loading && (
        <p style={{ color: '#999' }}>Sin resultados.</p>
      )}

      {resultados.length > 0 && (
        <table style={{ width: '100%', borderCollapse: 'collapse' }}>
          <thead>
            <tr style={{ background: '#edf2f7' }}>
              <th style={{ padding: '0.5rem', textAlign: 'left', borderBottom: '2px solid #ddd' }}>ID Nota</th>
              <th style={{ padding: '0.5rem', textAlign: 'left', borderBottom: '2px solid #ddd' }}>Tipo</th>
              <th style={{ padding: '0.5rem', textAlign: 'left', borderBottom: '2px solid #ddd' }}>Fecha</th>
              <th style={{ padding: '0.5rem', textAlign: 'left', borderBottom: '2px solid #ddd' }}>Hash</th>
              <th style={{ padding: '0.5rem', textAlign: 'left', borderBottom: '2px solid #ddd' }}>TX Blockchain</th>
            </tr>
          </thead>
          <tbody>
            {resultados.map(nota => (
              <tr key={nota.id} style={{ borderBottom: '1px solid #eee' }}>
                <td style={{ padding: '0.5rem' }}>{nota.id}</td>
                <td style={{ padding: '0.5rem' }}>{nota.tipoNota}</td>
                <td style={{ padding: '0.5rem' }}>{nota.fechaHoraRegistro}</td>
                <td style={{ padding: '0.5rem', fontFamily: 'monospace', fontSize: '0.8rem' }}>{nota.hashContenido?.substring(0, 16)}...</td>
                <td style={{ padding: '0.5rem', fontFamily: 'monospace', fontSize: '0.8rem' }}>{nota.txBlockchainId}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}
