import { api } from './client'
export const getFolderTree = async () => (await api.get('/admin/folders/tree')).data
export const createFolder = async (payload) => (await api.post('/admin/folders', payload)).data
export const updateFolder = async (id, payload) => (await api.put(`/admin/folders/${id}`, payload)).data
export const deleteFolder = async (id) => (await api.delete(`/admin/folders/${id}`)).data
