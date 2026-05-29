import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { portalList } from '../../api/articleApi'

export default function PortalHome(){
  const [items, setItems] = useState([])
  useEffect(()=>{ portalList().then(setItems).catch(e=>alert(e?.response?.data?.message || '오류')) },[])
  return <div><h2>Portal</h2><ul>{items.map(a=><li key={a.id}><Link to={`/portal/article/${a.slug}`}>{a.title}</Link></li>)}</ul></div>
}
