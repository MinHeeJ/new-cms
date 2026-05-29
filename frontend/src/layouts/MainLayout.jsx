import { Link, Outlet, useLocation } from 'react-router-dom'
import { useEffect, useState } from 'react'
import FolderTree from '../components/folder/FolderTree'
import { getFolderTree } from '../api/folderApi'

export default function MainLayout(){
  const loc = useLocation()
  const [tree, setTree] = useState([])
  useEffect(()=>{ getFolderTree().then(setTree).catch(()=>{}) }, [loc.pathname])
  return <div className="layout"><header><Link to="/portal">Portal</Link> | <Link to="/admin/folders">Admin</Link></header><aside><FolderTree nodes={tree} /></aside><main><Outlet/></main></div>
}
