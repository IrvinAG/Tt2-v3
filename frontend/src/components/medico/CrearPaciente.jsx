import { useState } from 'react';
import { crearPaciente, registrarConsentimiento } from '../../services/api';

const initialForm = {
  curp: '', nombre: '', apellidoPaterno: '', apellidoMaterno: '',
  fechaNacimiento: '', sexo: 'Masculino', domicilio: '', telefono: '',
  ocupacion: '', establecimiento: 'Clínica de Acupuntura / Particular',
};

export default function CrearPaciente() {
  const [form, setForm] = useState(initialForm);
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(''); setResult(null); setLoading(true);
    try {
      const res = await crearPaciente(form);
      // Registrar consentimiento automático
      await registrarConsentimiento({
        pacienteId: res.data.pacienteId,
        tipoConsentimiento: 'Tratamiento y Manejo de Datos'
      });
      setResult({ ...res.data, consentimiento: 'Registrado' });
      setForm(initialForm);
    } catch (err) {
      setError(err.response?.data?.error || 'Error al crear paciente');
    } finally {
      setLoading(false);
    }
  };

  const inputStyle = { width: '100%', padding: '0.5rem', border: '1px solid #ddd', borderRadius: '4px', boxSizing: 'border-box' };

  return (
    <div style={{ background: 'white', padding: '1.5rem', borderRadius: '8px', boxShadow: '0 1px 3px rgba(0,0,0,0.1)' }}>
      <h2 style={{ marginTop: 0 }}>Registrar Nuevo Paciente</h2>

      {error && <div style={{ background: '#fed7d7', color: '#c53030', padding: '0.75rem', borderRadius: '4px', marginBottom: '1rem' }}>{error}</div>}
      {result && <div style={{ background: '#c6f6d5', color: '#276749', padding: '0.75rem', borderRadius: '4px', marginBottom: '1rem' }}>
        Paciente creado (ID: {result.pacienteId}). Expediente: {result.expedienteId}. Consentimiento: {result.consentimiento}
      </div>}

      <form onSubmit={handleSubmit}>
        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
          <div>
            <label style={{ fontWeight: 'bold', display: 'block', marginBottom: '0.25rem' }}>CURP</label>
            <input name="curp" value={form.curp} onChange={handleChange} style={inputStyle} required />
          </div>
          <div>
            <label style={{ fontWeight: 'bold', display: 'block', marginBottom: '0.25rem' }}>Nombre</label>
            <input name="nombre" value={form.nombre} onChange={handleChange} style={inputStyle} required />
          </div>
          <div>
            <label style={{ fontWeight: 'bold', display: 'block', marginBottom: '0.25rem' }}>Apellido Paterno</label>
            <input name="apellidoPaterno" value={form.apellidoPaterno} onChange={handleChange} style={inputStyle} required />
          </div>
          <div>
            <label style={{ fontWeight: 'bold', display: 'block', marginBottom: '0.25rem' }}>Apellido Materno</label>
            <input name="apellidoMaterno" value={form.apellidoMaterno} onChange={handleChange} style={inputStyle} />
          </div>
          <div>
            <label style={{ fontWeight: 'bold', display: 'block', marginBottom: '0.25rem' }}>Fecha Nacimiento</label>
            <input name="fechaNacimiento" type="date" value={form.fechaNacimiento} onChange={handleChange} style={inputStyle} required />
          </div>
          <div>
            <label style={{ fontWeight: 'bold', display: 'block', marginBottom: '0.25rem' }}>Sexo</label>
            <select name="sexo" value={form.sexo} onChange={handleChange} style={inputStyle}>
              <option>Masculino</option><option>Femenino</option><option>Otro</option>
            </select>
          </div>
          <div>
            <label style={{ fontWeight: 'bold', display: 'block', marginBottom: '0.25rem' }}>Teléfono</label>
            <input name="telefono" value={form.telefono} onChange={handleChange} style={inputStyle} />
          </div>
          <div>
            <label style={{ fontWeight: 'bold', display: 'block', marginBottom: '0.25rem' }}>Ocupación</label>
            <input name="ocupacion" value={form.ocupacion} onChange={handleChange} style={inputStyle} />
          </div>
          <div style={{ gridColumn: '1 / -1' }}>
            <label style={{ fontWeight: 'bold', display: 'block', marginBottom: '0.25rem' }}>Domicilio</label>
            <input name="domicilio" value={form.domicilio} onChange={handleChange} style={inputStyle} />
          </div>
          <div style={{ gridColumn: '1 / -1' }}>
            <label style={{ fontWeight: 'bold', display: 'block', marginBottom: '0.25rem' }}>Establecimiento</label>
            <input name="establecimiento" value={form.establecimiento} onChange={handleChange} style={inputStyle} required />
          </div>
        </div>
        <button type="submit" disabled={loading}
          style={{ marginTop: '1rem', padding: '0.75rem 2rem', background: '#2b6cb0', color: 'white', border: 'none', borderRadius: '4px', cursor: 'pointer', fontWeight: 'bold' }}>
          {loading ? 'Creando...' : 'Crear Paciente + Expediente + Consentimiento'}
        </button>
      </form>
    </div>
  );
}
