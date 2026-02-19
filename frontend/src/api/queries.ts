import client from './client';
import type { QueryRequest, QueryResponse, QueryHistoryItem, PageResponse } from '../types';

export const executeQuery = (data: QueryRequest) =>
  client.post<QueryResponse>('/queries', data);

export const getQueryHistory = (connectionId?: string, page = 0, size = 20) => {
  const params = new URLSearchParams();
  if (connectionId) params.set('connectionId', connectionId);
  params.set('page', String(page));
  params.set('size', String(size));
  return client.get<PageResponse<QueryHistoryItem>>(`/queries?${params}`);
};
