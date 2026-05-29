import { useEffect, useState } from 'react'
import MarkdownPreview from './MarkdownPreview'

const statuses = ['DRAFT','PUBLISHED','OFFLINE']

export default function ArticleForm({ initial, folders, onSubmit, onChangeStatus }){
  const [form, setForm] = useState(initial || { title:'', slug:'', folderId:'', markdownContent:'', status:'DRAFT' })
  useEffect(()=>setForm(initial || { title:'', slug:'', folderId:'', markdownContent:'', status:'DRAFT' }), [initial])
  const submit=(e)=>{ e.preventDefault(); onSubmit({ ...form, folderId:Number(form.folderId) }) }
  return <form onSubmit={submit} className="article-form">
    <input placeholder="title" value={form.title} onChange={e=>setForm({...form,title:e.target.value})} required />
    <input placeholder="slug" value={form.slug} onChange={e=>setForm({...form,slug:e.target.value})} required />
    <select value={form.folderId} onChange={e=>setForm({...form,folderId:e.target.value})} required>
      <option value="">폴더 선택</option>{folders.map(f=><option key={f.id} value={f.id}>{f.name}</option>)}
    </select>
    <select value={form.status} onChange={e=>setForm({...form,status:e.target.value})}>{statuses.map(s=><option key={s}>{s}</option>)}</select>
    <textarea rows={12} value={form.markdownContent} onChange={e=>setForm({...form,markdownContent:e.target.value})} />
    <button type="submit">저장</button>
    {initial?.id && statuses.map(s => <button type="button" key={s} onClick={()=>onChangeStatus(initial.id,s)}>{s}로 변경</button>)}
    <MarkdownPreview value={form.markdownContent} />
  </form>
}
