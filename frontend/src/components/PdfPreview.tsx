import { useEffect, useState } from 'react'
import { api, openFile } from '../api/client'
import { ErrorNote, Loading } from './ui'

/** Fetches a PDF with the auth header and shows it inline; the viewer's own toolbar prints it. */
export function PdfPreview({ url, filename }: { url: string; filename: string }) {
  const [src, setSrc] = useState('')
  const [error, setError] = useState('')
  useEffect(() => {
    let href = ''
    api.get(url, { responseType: 'blob' }).then((r) => { href = URL.createObjectURL(r.data); setSrc(href) })
      .catch(async (e) => { const t = e?.response?.data instanceof Blob ? JSON.parse(await e.response.data.text()) : null; setError(t?.message ?? 'Could not load the document') })
    return () => { if (href) URL.revokeObjectURL(href) }
  }, [url])
  if (error) return <ErrorNote text={error} />
  if (!src) return <Loading />
  return (
    <div>
      <iframe title={filename} src={src} className="w-full h-[420px] border border-slate-200 rounded bg-white" />
      <div className="flex gap-2 mt-3">
        <button className="btn" onClick={() => openFile(url)}>Open to print</button>
        <button className="btn-ghost" onClick={() => openFile(url, undefined, filename)}>Download PDF</button>
      </div>
    </div>
  )
}
