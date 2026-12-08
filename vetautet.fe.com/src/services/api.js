import axios from 'axios';

const API_ORIGIN = (import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080').replace(/\/$/, '');
const API_V1 = `${API_ORIGIN}/api/v1`;
const API_BASE_URL = `${API_V1}/ticket`;

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

const orderApi = axios.create({
  baseURL: `${API_V1}/order`,
  headers: { 'Content-Type': 'application/json' },
});

const authApi = axios.create({
  baseURL: `${API_V1}/auth`,
  headers: { 'Content-Type': 'application/json' },
});

const paymentApi = axios.create({
  baseURL: `${API_V1}/payment`,
  headers: { 'Content-Type': 'application/json' },
});

// Interceptor to add Authorization header
const authInterceptor = (config) => {
  const token = localStorage.getItem('accessToken');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
};

api.interceptors.request.use(authInterceptor);
orderApi.interceptors.request.use(authInterceptor);
paymentApi.interceptors.request.use(authInterceptor);

export const authService = {
  login: async (email, password) => {
    const response = await authApi.post('/login', { email, password });
    return response.data.result;
  },
  register: async (email, password) => {
    const response = await authApi.post('/register', { email, password });
    return response.data.result;
  },
  googleLogin: async (idToken) => {
    const response = await authApi.post('/google', { idToken });
    return response.data.result;
  },
  logout: () => {
    localStorage.removeItem('accessToken');
    localStorage.removeItem('refreshToken');
    localStorage.removeItem('user');
  }
};

export const ticketService = {
  getActiveTickets: async () => {
    try {
      const response = await api.get('/active');
      return response.data.result; // Backend uses 'result' field
    } catch (error) {
      console.error('Error fetching active tickets:', error);
      throw error;
    }
  },
  getTicketById: async (id) => {
    try {
      const response = await api.get(`/${id}`);
      return response.data.result;
    } catch (error) {
      console.error(`Error fetching ticket ${id}:`, error);
      throw error;
    }
  },
  createBooking: async ({ ticketId, quantity }) => {
    try {
      const response = await orderApi.post('/sync', { ticketId, quantity });
      if (!response.data.success) {
        return { success: false, message: response.data.message, code: response.data.code };
      }
      return { success: true, ...response.data.result }; 
    } catch (error) {
      console.error('Error creating booking:', error);
      throw error;
    }
  },
};
export const paymentService = {
  createPaymentUrl: async (orderNumber, method = 'VNPAY') => {
    const response = await paymentApi.post('', { orderNumber, method });
    return response.data.result;
  }
};

export const managerService = {
  // --- Ticket ---
  createEvent: async (payload) => {
    const response = await api.post('', payload);
    return response.data.result;
  },
  getAllTickets: async () => {
    const response = await api.get('/active');
    return response.data.result;
  },
  activateTicket: async (id) => {
    const response = await api.put(`/${id}/active`);
    return response.data.result;
  },
  deactivateTicket: async (id) => {
    const response = await api.put(`/${id}/inactive`);
    return response.data.result;
  },
  deleteTicket: async (id) => {
    const response = await api.delete(`/${id}`);
    return response.data.result;
  },
  // --- Orders ---
  // V1: load toàn bộ, không phân trang (SELECT * FROM table — có thể chậm với 10M rows)
  getOrdersAll: async (yearMonth) => {
    const response = await orderApi.get(`/list?ntable=${yearMonth}`);
    return response.data.result; // List<TicketOrderDTO>
  },
  // V2: cursor-based pagination (WHERE id < cursor ORDER BY id DESC LIMIT 50 — O(1))
  getOrders: async (yearMonth, cursor = 0, limit = 50) => {
    const response = await orderApi.get(`/list/page?ntable=${yearMonth}&cursor=${cursor}&limit=${limit}`);
    return response.data.result; // { items, nextCursor, hasMore }
  },
  cancelOrder: async ({ userId, orderNumber }) => {
    const response = await orderApi.put(`/${orderNumber}/cancel`);
    return response.data.result;
  },
};

export default api;
