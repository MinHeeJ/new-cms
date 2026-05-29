import { Navigate, Route, Routes } from 'react-router-dom'
import MainLayout from '../layouts/MainLayout'
import PortalHome from '../pages/portal/PortalHome'
import PortalArticleDetail from '../pages/portal/PortalArticleDetail'
import AdminFolders from '../pages/admin/AdminFolders'
import AdminArticles from '../pages/admin/AdminArticles'
import AdminArticleFormPage from '../pages/admin/AdminArticleFormPage'

export function AppRoutes(){
  return (
    <Routes>
      <Route path="/" element={<Navigate to="/portal" replace />} />
      <Route element={<MainLayout />}>
        <Route path="/portal" element={<PortalHome />} />
        <Route path="/portal/article/:slug" element={<PortalArticleDetail />} />
        <Route path="/admin/folders" element={<AdminFolders />} />
        <Route path="/admin/articles" element={<AdminArticles />} />
        <Route path="/admin/articles/new" element={<AdminArticleFormPage />} />
        <Route path="/admin/articles/:id" element={<AdminArticleFormPage />} />
      </Route>
    </Routes>
  )
}
