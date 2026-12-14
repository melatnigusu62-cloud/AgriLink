import { apiRequest } from './httpClient';

export const authApi = {
  register: (data) => apiRequest('/api/auth/register', { method: 'POST', body: data }),
  login: (data) => apiRequest('/api/auth/login', { method: 'POST', body: data }),
  me: (token, signal) => apiRequest('/api/auth/me', { token, signal }),
  updateMe: (token, data) => apiRequest('/api/auth/me', { method: 'PATCH', token, body: data }),
};
