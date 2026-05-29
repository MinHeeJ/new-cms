import { useEffect, useState } from 'react'
import { createFolder, deleteFolder, getFolderTree } from '../../api/folderApi'

function flat(nodes, out=[]){ nodes.forEach(n=>{out.push(n); if(n.children) flat(n.children,out)}); return out }

export default function AdminFolders(){
  const [name,setName]=useState(''); const [slug,setSlug]=useState(''); const [tree,setTree]=useState([])
  const load=()=>getFolderTree().then(setTree).catch(e=>alert(e?.response?.data?.message||'오류'))
  useEffect(load,[])
  return <div><h2>폴더 관리</h2><form onSubmit={async e=>{e.preventDefault(); await createFolder({name,slug,parentId:null,sortOrder:0}); setName(''); setSlug(''); load()}}>
    <input value={name} onChange={e=>setName(e.target.value)} placeholder='name' required />
    <input value={slug} onChange={e=>setSlug(e.target.value)} placeholder='slug' required />
    <button>생성</button></form>
    <ul>{flat(tree).map(f=><li key={f.id}>{f.name} ({f.slug}) <button onClick={async()=>{await deleteFolder(f.id); load()}}>삭제</button></li>)}</ul></div>
}
