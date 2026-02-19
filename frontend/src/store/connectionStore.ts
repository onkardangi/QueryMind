import { create } from 'zustand';
import type { Connection } from '../types';
import * as connectionsApi from '../api/connections';

interface ConnectionState {
  connections: Connection[];
  activeConnectionId: string | null;
  loading: boolean;
  fetchConnections: () => Promise<void>;
  setActive: (id: string) => void;
}

export const useConnectionStore = create<ConnectionState>((set) => ({
  connections: [],
  activeConnectionId: null,
  loading: false,

  fetchConnections: async () => {
    set({ loading: true });
    const { data } = await connectionsApi.getConnections();
    set({ connections: data, loading: false });
  },

  setActive: (id) => set({ activeConnectionId: id }),
}));
