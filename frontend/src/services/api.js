import axios from 'axios';

const api = axios.create({
  baseURL: (import.meta.env.VITE_API_URL || 'http://localhost:8080') + '/api',
});

// Client APIs
export const createClient = (data) => api.post('/clients', data);
export const getClients = (params) => api.get('/clients', { params });
export const getClient = (id) => api.get(`/clients/${id}`);
export const updateClient = (id, data) => api.put(`/clients/${id}`, data);
export const deleteClient = (id) => api.delete(`/clients/${id}`);

// Document APIs
export const uploadDocument = (clientId, file, onProgress) => {
  const formData = new FormData();
  formData.append('file', file);
  return api.post(`/clients/${clientId}/documents/upload`, formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
    onUploadProgress: onProgress,
  });
};
export const getClientDocuments = (clientId) => api.get(`/clients/${clientId}/documents`);
export const getDocument = (id) => api.get(`/documents/${id}`);
export const reviewDocument = (id, data) => api.put(`/documents/${id}/review`, data);
export const deleteDocument = (id) => api.delete(`/documents/${id}`);

// Dashboard APIs
export const getDashboardStats = () => api.get('/dashboard/stats');

export default api;
