import { useEffect } from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import { useConnectionStore } from '../../store/connectionStore';
import { Database, Plus, MessageSquare, Settings } from 'lucide-react';
import { clsx } from 'clsx';

export default function Sidebar() {
  const { connections, activeConnectionId, setActive, fetchConnections } = useConnectionStore();
  const navigate = useNavigate();
  const location = useLocation();

  useEffect(() => {
    fetchConnections();
  }, [fetchConnections]);

  return (
    <div className="w-64 bg-white border-r border-gray-200 flex flex-col h-full">
      <div className="p-4 border-b border-gray-200">
        <div className="flex items-center gap-2">
          <Database className="w-6 h-6 text-indigo-600" />
          <span className="font-bold text-lg text-gray-900">QueryMind</span>
        </div>
      </div>

      <nav className="p-2">
        <button
          onClick={() => navigate('/')}
          className={clsx(
            'w-full flex items-center gap-2 px-3 py-2 rounded-lg text-sm',
            location.pathname === '/' ? 'bg-indigo-50 text-indigo-700' : 'text-gray-700 hover:bg-gray-100'
          )}
        >
          <MessageSquare className="w-4 h-4" />
          Query
        </button>
        <button
          onClick={() => navigate('/connections')}
          className={clsx(
            'w-full flex items-center gap-2 px-3 py-2 rounded-lg text-sm',
            location.pathname === '/connections' ? 'bg-indigo-50 text-indigo-700' : 'text-gray-700 hover:bg-gray-100'
          )}
        >
          <Settings className="w-4 h-4" />
          Connections
        </button>
      </nav>

      <div className="flex-1 overflow-auto p-2">
        <p className="px-3 py-1 text-xs font-semibold text-gray-400 uppercase">Databases</p>
        {connections.map((conn) => (
          <button
            key={conn.id}
            onClick={() => {
              setActive(conn.id);
              navigate('/');
            }}
            className={clsx(
              'w-full flex items-center gap-2 px-3 py-2 rounded-lg text-sm text-left',
              activeConnectionId === conn.id ? 'bg-indigo-50 text-indigo-700' : 'text-gray-700 hover:bg-gray-100'
            )}
          >
            <span
              className={clsx(
                'w-2 h-2 rounded-full flex-shrink-0',
                conn.lastTestSuccess === true ? 'bg-green-500' : 'bg-gray-400'
              )}
            />
            <span className="truncate">{conn.name}</span>
          </button>
        ))}
      </div>

      <div className="p-2 border-t border-gray-200">
        <button
          onClick={() => navigate('/connections')}
          className="w-full flex items-center gap-2 px-3 py-2 text-sm text-gray-600 hover:bg-gray-100 rounded-lg"
        >
          <Plus className="w-4 h-4" />
          Add Connection
        </button>
      </div>
    </div>
  );
}
