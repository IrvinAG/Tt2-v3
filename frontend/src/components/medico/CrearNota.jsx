import { useState } from 'react';
import { crearNota } from '../../services/api';

export default function CrearNota() {
  const [expedienteId, setExpedienteId] = useState('');
  const [tipoNota, setTipoNota] = useState('Nota de Evolución');
  const [nombrePaciente, setNombrePaciente] = useState('');
  const [cie10, setCie10] = useState('');
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  // Secciones del contenido clínico
  const [somatometria, setSomatometria] = useState({ peso_kg: '', talla_cm: '', tension_arterial: '' });
  const [sintomas, setSintomas] = useState('');
  const [observaciones, setObservaciones] = useState('');
  const [dxOccidental, setDxOccidental] = useState('');
  const [dxMtch, setDxMtch] = useState('');
  const [principioTx, setPrincipioTx] = useState('');
  const [puntosPrincipales, setPuntosPrincipales] = useState('');
  const [puntosSecundarios, setPuntosSecundarios] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(''); setResult(null); setLoading(true);

    const contenidoClinico = {
      somatometria: {
        peso_kg: Number(somatometria.peso_kg) || 0,
        talla_cm: Number(somatometria.talla_cm) || 0,
        tension_arterial: somatometria.tension_arterial,
      },
      padecimiento_actual: {
        sintomas: sintomas.split(',').map(s => s.trim()).filter(Boolean),
        observaciones,
      },
      diagnosticos: {
        occidental: dxOccidental ? [{ cie10: cie10, desc: dxOccidental }] : [],
        mtch: dxMtch.split('\n').filter(Boolean).map(line => {
          const [code, ...desc] = line.split('-');
          return { cie10: code?.trim(), desc: desc.join('-').trim() };
        }),
        principio_tratamiento: principioTx,
      },
      plan_terapeutico: {
        puntos_principales: puntosPrincipales.split(',').map(s => s.trim()).filter(Boolean),
        puntos_secundarios: puntosSecundarios.split(',').map(s => s.trim()).filter(Boolean),
      },
    };

    try {
      const res = await crearNota({
        expedienteId: Number(expedienteId),
        tipoNota,
        contenidoClinico,
        nombrePaciente: nombrePaciente || undefined,
        cie10Principal: cie10 || undefined,
      });
      setResult(res.data);
    } catch (err) {
      setError(err.response?.data?.error || 'Error al crear nota');
    } finally {
      setLoading(false);
    }
  };

  const inputStyle = { width: '100%', padding: '0.5rem', border: '1px solid #ddd', borderRadius: '4px', boxSizing: 'border-box' };
  const sectionStyle = { background: '#f7fafc', padding: '1rem', borderRadius: '6px', marginBottom: '1rem' };

  return (
    <div style={{ background: 'white', padding: '1.5rem', borderRadius: '8px', boxShadow: '0 1px 3px rgba(0,0,0,0.1)' }}>
      <h2 style={{ marginTop: 0 }}>Nueva Nota Médica</h2>

      {error && <div style={{ background: '#fed7d7', color: '#c53030', padding: '0.75rem', borderRadius: '4px', marginBottom: '1rem' }}>{error}</div>}
      {result && <div style={{ background: '#c6f6d5', color: '#276749', padding: '0.75rem', borderRadius: '4px', marginBottom: '1rem' }}>
        Nota creada (ID: {result.id}). Hash: {result.hashContenido?.substring(0, 16)}... TX: {result.txBlockchainId}
      </div>}

      <form onSubmit={handleSubmit}>
        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr 1fr', gap: '1rem', marginBottom: '1rem' }}>
          <div>
            <label style={{ fontWeight: 'bold' }}>ID Expediente</label>
            <input value={expedienteId} onChange={e => setExpedienteId(e.target.value)} style={inputStyle} required />
          </div>
          <div>
            <label style={{ fontWeight: 'bold' }}>Tipo de Nota</label>
            <select value={tipoNota} onChange={e => setTipoNota(e.target.value)} style={inputStyle}>
              <option>Nota de Evolución</option><option>Nota de Ingreso</option>
              <option>Nota Preoperatoria</option><option>Nota de Interconsulta</option>
            </select>
          </div>
          <div>
            <label style={{ fontWeight: 'bold' }}>Nombre Paciente (para índice SSE)</label>
            <input value={nombrePaciente} onChange={e => setNombrePaciente(e.target.value)} style={inputStyle} />
          </div>
        </div>

        <div style={sectionStyle}>
          <h3 style={{ marginTop: 0 }}>Somatometría</h3>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr 1fr', gap: '1rem' }}>
            <div>
              <label>Peso (kg)</label>
              <input value={somatometria.peso_kg} onChange={e => setSomatometria({...somatometria, peso_kg: e.target.value})} style={inputStyle} />
            </div>
            <div>
              <label>Talla (cm)</label>
              <input value={somatometria.talla_cm} onChange={e => setSomatometria({...somatometria, talla_cm: e.target.value})} style={inputStyle} />
            </div>
            <div>
              <label>Tensión arterial</label>
              <input value={somatometria.tension_arterial} onChange={e => setSomatometria({...somatometria, tension_arterial: e.target.value})} style={inputStyle} placeholder="120/80 mmHg" />
            </div>
          </div>
        </div>

        <div style={sectionStyle}>
          <h3 style={{ marginTop: 0 }}>Padecimiento Actual</h3>
          <label>Síntomas (separados por coma)</label>
          <input value={sintomas} onChange={e => setSintomas(e.target.value)} style={inputStyle} placeholder="Dolor de espalda, Cefalea, Astenia" />
          <label style={{ marginTop: '0.5rem', display: 'block' }}>Observaciones</label>
          <textarea value={observaciones} onChange={e => setObservaciones(e.target.value)} style={{ ...inputStyle, minHeight: '60px' }} />
        </div>

        <div style={sectionStyle}>
          <h3 style={{ marginTop: 0 }}>Diagnósticos</h3>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
            <div>
              <label>Dx Occidental (CIE-10)</label>
              <input value={cie10} onChange={e => setCie10(e.target.value)} style={inputStyle} placeholder="M169" />
              <input value={dxOccidental} onChange={e => setDxOccidental(e.target.value)} style={{ ...inputStyle, marginTop: '0.25rem' }} placeholder="Descripción: Coxartrosis" />
            </div>
            <div>
              <label>Dx MTCH (uno por línea: CIE10 - Descripción)</label>
              <textarea value={dxMtch} onChange={e => setDxMtch(e.target.value)} style={{ ...inputStyle, minHeight: '80px' }}
                placeholder={"M705 - Bursitis rodilla\nG500 - Neuralgia trigémino"} />
            </div>
          </div>
          <label style={{ marginTop: '0.5rem', display: 'block' }}>Principio de Tratamiento (MTCH)</label>
          <input value={principioTx} onChange={e => setPrincipioTx(e.target.value)} style={inputStyle} placeholder="Calentar el centro y revitalizar el bazo" />
        </div>

        <div style={sectionStyle}>
          <h3 style={{ marginTop: 0 }}>Plan Terapéutico - Puntos de Acupuntura</h3>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
            <div>
              <label>Puntos Principales (separados por coma)</label>
              <input value={puntosPrincipales} onChange={e => setPuntosPrincipales(e.target.value)} style={inputStyle} placeholder="H14, H13, Vb34, H3, Ren6" />
            </div>
            <div>
              <label>Puntos Secundarios</label>
              <input value={puntosSecundarios} onChange={e => setPuntosSecundarios(e.target.value)} style={inputStyle} placeholder="R3, P7, R6, V23" />
            </div>
          </div>
        </div>

        <button type="submit" disabled={loading}
          style={{ padding: '0.75rem 2rem', background: '#2b6cb0', color: 'white', border: 'none', borderRadius: '4px', cursor: 'pointer', fontWeight: 'bold' }}>
          {loading ? 'Cifrando y registrando...' : 'Crear Nota (Cifrar + Hash + Blockchain)'}
        </button>
      </form>
    </div>
  );
}
