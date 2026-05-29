import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { adminListArticles, deleteArticle } from '../../api/articleApi'

export default function AdminArticles(){
  const [items,setItems]=useState([])
  const load=()=>adminListArticles().then(setItems).catch(e=>alert(e?.response?.data?.message || '오류'))
  useEffect(load,[])
  return <div><h2>게시글 관리</h2><Link to='/admin/articles/new'>새 글</Link>
  <ul>{items.map(a=><li key={a.id}><Link to={`/admin/articles/${a.id}`}>{a.title}</Link> [{a.status}] <button onClick={async()=>{await deleteArticle(a.id); load()}}>삭제</button></li>)}</ul></div>
}
