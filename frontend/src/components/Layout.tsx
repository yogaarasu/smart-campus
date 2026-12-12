import { useState } from 'react'
import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { NAV } from '../utils/nav'
import { useAsync } from '../hooks/useAsync'
import { unreadCount } from '../api/misc'
import { label } from '../utils/format'

export default function Layout() {
  const { user, signOut } = useAuth()
  const nav = useNavigate()
  const [open, setOpen] = useState(false)
  const unread = useAsync(unreadCount, [])
  const items = NAV.filter((n) => user && n.roles.includes(user.role))

  return (
    <div className="min-h-screen md:flex">
      <aside className={`${open ? 'block' : 'hidden'} md:block w-full md:w-64 shrink-0 bg-ink text-white md:min-h-screen`}>
        <div className="px-5 py-4 border-b border-ink-line">
          <p className="font-bold text-lg">Smart Campus</p>
          <p className="text-xs text-slate-300">{user && label(user.role)}</p>
        </div>
        <nav className="p-2 space-y-0.5" aria-label="Main">
          {items.map((n) => (
            <NavLink key={n.to} to={n.to} end={n.to === '/'} onClick={() => setOpen(false)}
              className={({ isActive }) => `block px-3 py-2 rounded text-sm ${isActive ? 'bg-teal text-white font-semibold' : 'text-slate-200 hover:bg-ink-soft'}`}>
              {n.label}
              {n.to === '/notifications' && !!unread.data && <span className="ml-2 bg-marker text-ink text-xs font-bold px-1.5 rounded">{unread.data}</span>}
            </NavLink>
          ))}
        </nav>
      </aside>
      <div className="flex-1 min-w-0">
        <header className="flex items-center justify-between bg-white border-b border-slate-200 px-4 py-3">
          <button className="md:hidden btn-ghost" onClick={() => setOpen(!open)} aria-expanded={open}>Menu</button>
          <p className="text-sm hidden md:block text-slate-600">Signed in as <strong>{user?.fullName}</strong></p>
          <button className="btn-ghost" onClick={() => { signOut(); nav('/login') }}>Sign out</button>
        </header>
        <main className="p-4 md:p-6 max-w-6xl"><Outlet /></main>
      </div>
    </div>
  )
}
