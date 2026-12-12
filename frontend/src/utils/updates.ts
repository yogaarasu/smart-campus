/** Staff-facing labels and the plain-language message students see for each class update. */
export const UPDATE_TYPES: { type: string; label: string; student: string; tone: 'ok' | 'warn' | 'bad' | 'info' }[] = [
  { type: 'TAKING_CLASS', label: 'Taking class', student: 'Class is in progress.', tone: 'ok' },
  { type: 'TEN_MINUTE_BREAK', label: 'Going for a 10-minute break', student: 'Staff is on a 10-minute break. Please wait in the classroom.', tone: 'warn' },
  { type: 'WILL_RETURN_SHORTLY', label: 'Will return shortly', student: 'Staff will return shortly. Please wait in the classroom.', tone: 'warn' },
  { type: 'RETURNED_TO_CLASS', label: 'Returned to class', student: 'Staff is back. Class has resumed.', tone: 'ok' },
  { type: 'DELAYED', label: 'Delayed', student: 'Staff is running late. Please wait in the classroom.', tone: 'warn' },
  { type: 'NOT_COMING_TODAY', label: 'Not coming today', student: 'Staff is absent today. You are not marked absent for this hour.', tone: 'bad' },
  { type: 'CLASS_CANCELLED', label: 'Class cancelled', student: 'This class is cancelled. You are not marked absent for this hour.', tone: 'bad' },
  { type: 'SUBSTITUTE_ASSIGNED', label: 'Substitute staff assigned', student: 'A substitute staff member will take this hour.', tone: 'info' },
  { type: 'FREE_HOUR_CONFIRMED', label: 'Free hour confirmed', student: 'This hour is free. You may use it for self-study.', tone: 'info' },
]
export const updateInfo = (type: string) => UPDATE_TYPES.find((u) => u.type === type)
