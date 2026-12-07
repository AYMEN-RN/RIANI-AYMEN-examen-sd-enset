import axios from 'axios'

const GATEWAY_URL = 'http://localhost:8888'

export const api = axios.create({
  baseURL: GATEWAY_URL,
  headers: { 'Content-Type': 'application/json' },
})

export const beneficiaryApi = {
  getAll: () => api.get('/beneficiary-service/queries/beneficiaries'),
  getById: (id) => api.get(`/beneficiary-service/queries/beneficiaries/${id}`),
  create: (beneficiary) =>
    api.post('/beneficiary-service/commands/beneficiaries', beneficiary),
}

export const transferApi = {
  getAll: () => api.get('/transfer-service/queries/transfers'),
  getById: (id) => api.get(`/transfer-service/queries/transfers/${id}`),
  create: (transfer) => api.post('/transfer-service/commands/transfers', transfer),
  changeStatus: (id, state) =>
    api.put(`/transfer-service/commands/transfers/${id}/status`, { state }),
}

export const chatApi = {
  send: (query) => api.post('/chat-bot-service/chat', { query }),
}

export default api
