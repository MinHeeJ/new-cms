import { api } from './client'
export const adminListArticles = async (folderId) => (await api.get('/admin/articles', { params: folderId ? { folderId } : {} })).data
export const getArticle = async (id) => (await api.get(`/admin/articles/${id}`)).data
export const createArticle = async (payload) => (await api.post('/admin/articles', payload)).data
export const updateArticle = async (id, payload) => (await api.put(`/admin/articles/${id}`, payload)).data
export const changeArticleStatus = async (id, status) => (await api.patch(`/admin/articles/${id}/status`, { status })).data
export const deleteArticle = async (id) => (await api.delete(`/admin/articles/${id}`)).data
export const portalList = async () => (await api.get('/portal/articles')).data
export const portalDetail = async (slug) => (await api.get(`/portal/articles/${slug}`)).data
