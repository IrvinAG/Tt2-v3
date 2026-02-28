import { useState } from 'react';
import Layout from '../Layout';
import CrearPaciente from './CrearPaciente';
import CrearNota from './CrearNota';
import BusquedaSSE from './BusquedaSSE';
import ExpedienteView from './ExpedienteView';

export default function MedicoDashboard() {
  const [activeTab, setActiveTab] = useState('pacientes');

  const tabs = [
    { id: 'pacientes', label: 'Nuevo Paciente' },
    { id: 'notas', label: 'Nueva Nota' },
    { id: 'busqueda', label: 'Búsqueda SSE' },
    { id: 'expediente', label: 'Ver Expediente' },
  ];

  return (
    <Layout title="Panel Médico">
      <div style={{ display: 'flex', gap: '0.5rem', marginBottom: '1.5rem', flexWrap: 'wrap' }}>
        {tabs.map(tab => (
          <button key={tab.id} onClick={() => setActiveTab(tab.id)}
            style={{
              padding: '0.5rem 1rem', border: 'none', borderRadius: '4px', cursor: 'pointer',
              background: activeTab === tab.id ? '#2b6cb0' : '#e2e8f0',
              color: activeTab === tab.id ? 'white' : '#333', fontWeight: activeTab === tab.id ? 'bold' : 'normal'
            }}>
            {tab.label}
          </button>
        ))}
      </div>

      {activeTab === 'pacientes' && <CrearPaciente />}
      {activeTab === 'notas' && <CrearNota />}
      {activeTab === 'busqueda' && <BusquedaSSE />}
      {activeTab === 'expediente' && <ExpedienteView />}
    </Layout>
  );
}
