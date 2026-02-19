import { useEffect, useState } from 'react';
import { useConnectionStore } from '../store/connectionStore';
import { useConnections } from '../hooks/useConnections';
import ConnectionForm from '../components/connections/ConnectionForm';
import ConnectionCard from '../components/connections/ConnectionCard';
import { Plus } from 'lucide-react';

export default function ConnectionsPage() {
  const { connections, fetchConnections, loading } = useConnectionStore();
  const { testConnection, removeConnection, testing, testResult } = useConnections();
  const [showForm, setShowForm] = useState(false);

  useEffect(() => {
    fetchConnections();
  }, [fetchConnections]);

  return (
    <div className="p-6 max-w-4xl mx-auto">
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-2xl font-bold text-gray-900">Database Connections</h1>
        <button
          onClick={() => setShowForm(!showForm)}
          className="flex items-center gap-2 px-4 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700"
        >
          <Plus className="w-4 h-4" />
          Add Connection
        </button>
      </div>

      {showForm && (
        <div className="mb-6">
          <ConnectionForm onSuccess={() => setShowForm(false)} />
        </div>
      )}

      {loading ? (
        <p className="text-gray-500">Loading connections...</p>
      ) : connections.length === 0 ? (
        <p className="text-gray-500">No connections yet. Add one to get started.</p>
      ) : (
        <div className="grid gap-4">
          {connections.map((conn) => (
            <ConnectionCard
              key={conn.id}
              connection={conn}
              onTest={() => testConnection(conn.id)}
              onDelete={() => removeConnection(conn.id)}
              testing={testing === conn.id}
              testResult={testing === conn.id ? null : testResult}
            />
          ))}
        </div>
      )}
    </div>
  );
}
