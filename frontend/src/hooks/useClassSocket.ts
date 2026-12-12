import { Client } from '@stomp/stompjs'
import { useEffect, useRef } from 'react'
import { tokenStore } from '../api/client'

/** Subscribes to live updates for one class. The server re-checks access on every subscribe. */
export function useClassSocket<T>(classId: string | undefined, onMessage: (m: T) => void) {
  const handler = useRef(onMessage)
  handler.current = onMessage

  useEffect(() => {
    if (!classId) return
    const proto = location.protocol === 'https:' ? 'wss' : 'ws'
    const client = new Client({
      brokerURL: `${proto}://${location.host}/ws`,
      connectHeaders: { Authorization: `Bearer ${tokenStore.get()}` },
      reconnectDelay: 5000,
      onConnect: () => client.subscribe(`/topic/class/${classId}`, (f) => handler.current(JSON.parse(f.body) as T)),
    })
    client.activate()
    return () => { void client.deactivate() }
  }, [classId])
}
