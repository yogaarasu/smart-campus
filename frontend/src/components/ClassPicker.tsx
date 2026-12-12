import { useEffect } from 'react'
import { ClassRoom } from '../types'
import { Select } from './ui'

/** Dropdown of classes; auto-selects the first one so screens are usable immediately. */
export function ClassPicker({ classes, value, onChange }: { classes: ClassRoom[]; value: string; onChange: (id: string) => void }) {
  useEffect(() => { if (!value && classes.length) onChange(classes[0].id) }, [classes, value, onChange])
  return (
    <div className="max-w-md">
      <label className="label" htmlFor="class-picker">Class</label>
      <Select id="class-picker" value={value} onChange={(e) => onChange(e.target.value)}>
        {classes.length === 0 && <option value="">No classes available</option>}
        {classes.map((c) => <option key={c.id} value={c.id}>{c.displayName}</option>)}
      </Select>
    </div>
  )
}
