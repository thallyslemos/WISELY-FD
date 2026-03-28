import axios, { AxiosInstance, AxiosError } from 'axios';
import { toast } from 'sonner';

const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api';

export const api: AxiosInstance = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor - add auth token
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('accessToken');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// Response interceptor - handle errors
api.interceptors.response.use(
  (response) => {
    // Show success toast for mutations (POST, PUT, DELETE)
    const method = response.config?.method?.toUpperCase();
    if (method && ['POST', 'PUT', 'DELETE'].includes(method)) {
      const message = (response.data as { message?: string })?.message;
      if (message) {
        toast.success(message);
      }
    }
    return response;
  },
  async (error: AxiosError) => {
    if (error.response?.status === 401) {
      const refreshToken = localStorage.getItem('refreshToken');
      if (refreshToken) {
        try {
          const response = await axios.post(`${API_BASE_URL}/auth/refresh`, {
            refreshToken,
          });
          localStorage.setItem('accessToken', response.data.accessToken);
          
          if (error.config) {
            error.config.headers.Authorization = `Bearer ${response.data.accessToken}`;
            return axios(error.config);
          }
        } catch {
          localStorage.removeItem('accessToken');
          localStorage.removeItem('refreshToken');
          window.location.href = '/login';
        }
      }
    }
    // Show error toast
    const errorData = error.response?.data as { message?: string; error?: string };
    const errorMessage = errorData?.message || errorData?.error || 'Erro na requisição';
    toast.error(errorMessage);
    
    return Promise.reject(error);
  }
);

// API endpoints
export const authApi = {
  login: (data: { username: string; password: string }) =>
    api.post('/auth/login', data),
  refresh: (refreshToken: string) =>
    api.post('/auth/refresh', { refreshToken }),
  logout: () => api.post('/auth/logout'),
};

export const booksApi = {
  getAll: (params?: { search?: string; categoryId?: string; disponivel?: boolean; page?: number; size?: number }) =>
    api.get('/books', { params }),
  getByIsbn: (isbn: string) => api.get(`/books/${isbn}`),
  create: (data: unknown) => api.post('/books', data),
  update: (isbn: string, data: unknown) => api.put(`/books/${isbn}`, data),
  delete: (isbn: string) => api.delete(`/books/${isbn}`),
};

export const loansApi = {
  getAll: (params?: { page?: number; size?: number }) =>
    api.get('/loans', { params }),
  getByStudent: (matricula: string, params?: { page?: number; size?: number }) =>
    api.get(`/loans/student/${matricula}`, { params }),
  getOverdue: (params?: { page?: number; size?: number }) =>
    api.get('/loans/overdue', { params }),
  create: (data: unknown) => api.post('/loans', data),
  return: (id: string, data?: unknown) => api.post(`/loans/${id}/return`, data),
  renew: (id: string) => api.post(`/loans/${id}/renew`),
  calculateFine: (id: string) => api.get(`/loans/${id}/fine`),
};

export const studentsApi = {
  getAll: (params?: { search?: string; status?: string; page?: number; size?: number }) =>
    api.get('/students', { params }),
  getByMatricula: (matricula: string) => api.get(`/students/${matricula}`),
  create: (data: unknown) => api.post('/students', data),
  update: (matricula: string, data: unknown) => api.put(`/students/${matricula}`, data),
  delete: (matricula: string) => api.delete(`/students/${matricula}`),
};

export const reportsApi = {
  getDashboardStats: () => api.get('/reports/dashboard'),
};

export const reservationsApi = {
  getAll: (params?: { search?: string; status?: string; page?: number; size?: number }) =>
    api.get('/reservations', { params }),
  getById: (id: string) => api.get(`/reservations/${id}`),
  cancel: (id: string) => api.post(`/reservations/${id}/cancel`),
};

export const settingsApi = {
  get: () => api.get('/settings'),
  update: (data: unknown) => api.put('/settings', data),
};
