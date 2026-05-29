import ReactMarkdown from 'react-markdown'
export default function MarkdownPreview({ value }) { return <div className="markdown"><ReactMarkdown>{value || ''}</ReactMarkdown></div> }
