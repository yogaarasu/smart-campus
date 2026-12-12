import { DependencyList, useCallback, useEffect, useState } from 'react'
import { errorMessage } from '../api/client'

/** Loads data on mount / when deps change. `reload()` refetches after a mutation. */
export function useAsync<T>(fn: () => Promise<T>, deps: DependencyList = [], enabled = true) {
  const [data, setData] = useState<T | null>(null)
  const [loading, setLoading] = useState(enabled)
  const [error, setError] = useState('')
  const run = useCallback(() => {
    if (!enabled) return
    setLoading(true)
    fn().then((d) => { setData(d); setError('') }).catch((e) => setError(errorMessage(e))).finally(() => setLoading(false))
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [...deps, enabled])
  useEffect(run, [run])
  return { data, loading, error, reload: run, setData }
}
