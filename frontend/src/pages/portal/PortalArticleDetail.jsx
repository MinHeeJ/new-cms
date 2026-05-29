import { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import { portalDetail } from '../../api/articleApi'
import MarkdownPreview from '../../components/article/MarkdownPreview'

export default function PortalArticleDetail(){
  const { slug } = useParams(); const [item, setItem] = useState(null)
  useEffect(()=>{ portalDetail(slug).then(setItem).catch(()=>alert('게시글을 찾을 수 없습니다.')) },[slug])
  if(!item) return null
  return <div><h2>{item.title}</h2><p>{item.publishedAt}</p><MarkdownPreview value={item.markdownContent} /></div>
}
