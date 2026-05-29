export default function FolderTree({ nodes=[] }){
  const render = (arr) => <ul>{arr.map(n => <li key={n.id}>{n.name}{n.children?.length ? render(n.children) : null}</li>)}</ul>
  return render(nodes)
}
