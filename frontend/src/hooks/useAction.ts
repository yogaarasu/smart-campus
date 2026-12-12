import { useState } from 'react'
import { errorMessage } from '../api/client'
import { useToast } from '../context/ToastContext'

/** Wraps a mutation: busy flag, success toast, error toast. Returns true when it succeeded. */
export function useAction() {
  const toast = useToast()
  const [busy, setBusy] = useState(false)
  const run = async (fn: () => Promise<unknown>, successText: string): Promise<boolean> => {
    setBusy(true)
    try { await fn(); toast.success(successText); return true }
    catch (e) { toast.error(errorMessage(e)); return false }
    finally { setBusy(false) }
  }
  return { busy, run }
}
