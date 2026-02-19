import client from './client';
import type { AuthResponse, User } from '../types';

export const register = (email: string, password: string, name: string) =>
  client.post<AuthResponse>('/auth/register', { email, password, name });

export const login = (email: string, password: string) =>
  client.post<AuthResponse>('/auth/login', { email, password });

export const getMe = () =>
  client.get<User>('/auth/me');
