import client from './client';
import type { Connection, CreateConnectionRequest, TestConnectionResponse } from '../types';

export const getConnections = () =>
  client.get<Connection[]>('/connections');

export const createConnection = (data: CreateConnectionRequest) =>
  client.post<Connection>('/connections', data);

export const testConnection = (id: string) =>
  client.post<TestConnectionResponse>(`/connections/${id}/test`);

export const deleteConnection = (id: string) =>
  client.delete(`/connections/${id}`);
