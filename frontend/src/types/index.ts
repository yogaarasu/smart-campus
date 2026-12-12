export type Role = 'PRINCIPAL' | 'HOD' | 'TUTOR' | 'SUBJECT_STAFF' | 'STUDENT'
export type AttendanceStatus = 'PRESENT' | 'ABSENT' | 'LATE' | 'ON_DUTY'

export interface UserView { id: string; username: string; fullName: string; role: Role; departmentId?: string; profileId?: string; classId?: string }
export interface Department { id: string; code: string; name: string; hodUserId?: string }
export interface Programme { id: string; departmentId: string; type: 'UG' | 'PG'; name: string }
export interface Session { id: string; name: string; startDate: string; endDate: string }
export interface ClassRoom { id: string; departmentId: string; displayName: string; studyYear: number; shift: string; section: string; tutorUserId?: string }
export interface Student { id: string; userId: string; registrationNumber: string; name: string; classId: string; email?: string; phone?: string; parentName?: string; address?: string; bloodGroup?: string; dob?: string; photoFile?: string }
export interface Staff { id: string; userId: string; role?: string; name: string; employeeId: string; designation?: string; phone?: string }
export interface Subject { id: string; code: string; name: string }
export interface SubjectAssignment { id: string; classId: string; subjectId: string; staffUserId: string }
export interface Slot { id: string; dayOfWeek: string; period: number; subjectId: string; subjectCode: string; subjectName: string; staffUserId: string; staffName: string; startTime: string; endTime: string }
export interface NowNext { current?: Slot; next?: Slot; today: Slot[] }
export interface Permission { id: string; classId: string; staffUserId: string; period: number; date?: string; active: boolean }
export interface AttRecord { id: string; studentId: string; date: string; period: number; status: AttendanceStatus; history: Record<string, string>[] }
export interface PeriodOverview { period: number; subjectName?: string; staffName?: string; state: string; marked: number; total: number; note?: string }
export interface Summary { studentId: string; name: string; registrationNumber: string; attended: number; total: number; percentage: number }
export interface ClassUpdate { id: string; classId: string; period: number; staffName: string; type: string; message?: string; createdAt: string }
export interface Exam { id: string; classId: string; semester: number; subjectCode: string; subjectName: string; internalMax: number; externalMax: number; totalMax: number; passMark: number; status: string; markEntryStaffId: string }
export interface Mark { id: string; studentId: string; internal: number; external: number }
export interface ResultRow { examId: string; semester: number; subjectCode: string; subjectName: string; internal: number; external: number; total: number; internalMax: number; externalMax: number; totalMax: number; percentage: number; grade: string; passed: boolean }
export interface ResultSummary { rows: ResultRow[]; arrears: number; overallPercentage: number }
export interface BusPass { id: string; studentId: string; fromLocation: string; toLocation: string; route: string; status: string; passNumber?: string; validTill?: string }
export interface Announcement { id: string; scope: string; title: string; body: string; createdByName: string; createdAt: string }
export interface Notice { id: string; title: string; body: string; read: boolean; createdAt: string }
export interface Leave { id: string; requesterName: string; requesterRole: Role; fromDate: string; toDate: string; reason: string; status: string }
export interface Page<T> { content: T[]; totalPages: number; number: number; totalElements: number }
