import { createContext, ReactNode, useCallback, useContext, useState } from 'react'

type Kind = 'success' | 'error'
interface Toast { id: number; kind: Kind; text: string }
const Ctx = createContext<{ success: (t: string) => void; error: (t: string) => void }>({ success: () => {}, error: () => {} })

export function ToastProvider({ children }: { children: ReactNode }) {
  const [items, setItems] = useState<Toast[]>([])
  const push = useCallback((kind: Kind, text: string) => {
    const id = Date.now() + Math.random()
    setItems((x) => [...x, { id, kind, text }])
    setTimeout(() => setItems((x) => x.filter((t) => t.id !== id)), 5000)
  }, [])
  return (
    <Ctx.Provider value={{ success: (t) => push('success', t), error: (t) => push('error', t) }}>
      {children}
      <div className="fixed bottom-4 right-4 z-50 space-y-2 w-80 max-w-[calc(100vw-2rem)]" role="status" aria-live="polite">
        {items.map((t) => (
          <div key={t.id} className={`rounded px-4 py-3 text-sm text-white ${t.kind === 'success' ? 'bg-moss' : 'bg-alarm'}`}>{t.text}</div>
        ))}
      </div>
    </Ctx.Provider>
  )
}
export const useToast = () => useContext(Ctx)
