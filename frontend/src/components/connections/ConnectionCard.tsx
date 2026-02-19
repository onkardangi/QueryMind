import type { Connection, TestConnectionResponse } from '../../types';
import { Activity, Trash2, Loader2 } from 'lucide-react';
import { clsx } from 'clsx';

interface ConnectionCardProps {
  connection: Connection;
  onTest: () => void;
  onDelete: () => void;
  testing: boolean;
  testResult: TestConnectionResponse | null;
}

export default function ConnectionCard({ connection, onTest, onDelete, testing }: ConnectionCardProps) {
  return (
    <div className="bg-white border border-gray-200 rounded-xl p-4">
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-3">
          <span
            className={clsx(
              'w-3 h-3 rounded-full',
              connection.lastTestSuccess === true ? 'bg-green-500' : 'bg-gray-400'
            )}
          />
          <div>
            <h3 className="font-medium text-gray-900">{connection.name}</h3>
            <p className="text-xs text-gray-500">
              {connection.host}:{connection.port}/{connection.databaseName}
            </p>
          </div>
        </div>

        <div className="flex items-center gap-2">
          {connection.lastTestLatencyMs != null && (
            <span className="text-xs text-gray-400">{connection.lastTestLatencyMs}ms</span>
          )}
          <button
            onClick={onTest}
            disabled={testing}
            className="flex items-center gap-1 px-3 py-1.5 text-sm text-indigo-600 hover:bg-indigo-50 rounded-lg disabled:opacity-50"
          >
            {testing ? <Loader2 className="w-4 h-4 animate-spin" /> : <Activity className="w-4 h-4" />}
            Test
          </button>
          <button
            onClick={onDelete}
            className="p-1.5 text-gray-400 hover:text-red-600 hover:bg-red-50 rounded-lg"
          >
            <Trash2 className="w-4 h-4" />
          </button>
        </div>
      </div>
    </div>
  );
}
