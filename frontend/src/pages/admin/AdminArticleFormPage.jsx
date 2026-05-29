import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import ArticleForm from '../../components/article/ArticleForm'
import { changeArticleStatus, createArticle, getArticle, updateArticle } from '../../api/articleApi'
import { getFolderTree } from '../../api/folderApi'

function flat(nodes, out=[]){ nodes.forEach(n=>{out.push({id:n.id,name:n.name}); if(n.children) flat(n.children,out)}); return out }

export default function AdminArticleFormPage(){
  const { id } = useParams(); const nav = useNavigate(); const [item,setItem]=useState(null); const [folders,setFolders]=useState([])
  useEffect(()=>{ getFolderTree().then(t=>setFolders(flat(t))); if(id) getArticle(id).then(setItem) },[id])
  const submit=async(payload)=>{ try{ if(id) await updateArticle(id,payload); else await createArticle(payload); nav('/admin/articles') }catch(e){alert(e?.response?.data?.message||'오류')} }
  const change=async(articleId,status)=>{ await changeArticleStatus(articleId,status); alert('변경됨') }
  return <div><h2>{id?'게시글 수정':'게시글 생성'}</h2><ArticleForm initial={item} folders={folders} onSubmit={submit} onChangeStatus={change} /></div>
}
