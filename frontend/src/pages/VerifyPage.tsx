import { useParams } from 'react-router-dom'
import { verify } from '../api/misc'
import { useAsync } from '../hooks/useAsync'
import { Badge, Loading } from '../components/ui'

/** Public page opened by scanning the QR code on an ID card or bus pass. */
export default function VerifyPage() {
  const { kind, token } = useParams()
  const { data, loading, error } = useAsync(() => verify(kind === 'pass' ? 'pass' : 'id', token!), [kind, token])
  return (
    <div className="min-h-screen flex items-center justify-center p-4">
      <div className="panel w-full max-w-sm">
        <h1 className="text-lg font-bold mb-3">Smart Campus verification</h1>
        {loading ? <Loading /> : error ? <p className="text-alarm text-sm">This code is not recognised.</p> : (
          <dl className="text-sm space-y-1">
            <Badge tone={data.valid ? 'ok' : 'bad'}>{data.valid ? 'Valid' : 'Not valid'}</Badge>
            <p className="mt-2"><strong>{data.name}</strong></p><p>{data.registrationNumber}</p><p>{data.department}</p>
            <p>{data.kind} {data.number}</p><p>Valid till {data.validTill}</p>
          </dl>)}
      </div>
    </div>
  )
}
