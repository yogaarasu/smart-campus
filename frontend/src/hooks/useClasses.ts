import { listClasses } from '../api/org'
import { useAuth } from '../context/AuthContext'
import { useAsync } from './useAsync'

/** Classes the signed-in user may see (server filters by role). Principal must pass a departmentId. */
export function useClasses(departmentId?: string) {
  const { user } = useAuth()
  const needsDept = user?.role === 'PRINCIPAL' && !departmentId
  return useAsync(() => listClasses(departmentId), [departmentId, user?.id], !needsDept)
}
