import { useState } from 'react';
import type { CreateConnectionRequest, TestConnectionResponse } from '../types';
import * as connectionsApi from '../api/connections';
import { useConnectionStore } from '../store/connectionStore';

export function useConnections() {
  const [testing, setTesting] = useState<string | null>(null);
  const [testResult, setTestResult] = useState<TestConnectionResponse | null>(null);
  const { fetchConnections } = useConnectionStore();

  const addConnection = async (data: CreateConnectionRequest) => {
    await connectionsApi.createConnection(data);
    await fetchConnections();
  };

  const testConnection = async (id: string) => {
    setTesting(id);
    setTestResult(null);
    try {
      const { data } = await connectionsApi.testConnection(id);
      setTestResult(data);
      await fetchConnections();
    } finally {
      setTesting(null);
    }
  };

  const removeConnection = async (id: string) => {
    await connectionsApi.deleteConnection(id);
    await fetchConnections();
  };

  return { addConnection, testConnection, removeConnection, testing, testResult };
}
