# Smart Campus – College Management System

Java 21 + Spring Boot 3 · MongoDB · React + TypeScript + Tailwind · JWT · STOMP WebSocket

## Run it

**1. Configure secrets (`backend/.env`)** – every password and secret lives here, nothing is hard-coded.
```
MONGODB_URI=mongodb+srv://smart_campus:YOUR_DB_PASSWORD@cluster0.cbfhc7q.mongodb.net/smart_campus?retryWrites=true&w=majority&appName=Cluster0
JWT_SECRET=<long random text, 32+ chars - a random one is already filled in>
PRINCIPAL_PASSWORD=<first Principal password>
```
- Replace `YOUR_DB_PASSWORD` (URL-encode special characters, e.g. `@` -> `%40`).
- In MongoDB Atlas: **Network Access -> Add IP Address** (your IP, or `0.0.0.0/0` for testing) and make sure the `smart_campus` database user has read/write access.
- `.env` is git-ignored. Use `backend/.env.example` as the template.

**2. Backend** (Java 21, Maven) – start it from inside `backend/` so `.env` is found:
```bash
cd backend && mvn spring-boot:run
```
**3. Frontend** (Node 20+):
```bash
cd frontend && npm install && npm run dev      # http://localhost:5173
```
**Docker alternative:** `docker compose up --build` (reads `backend/.env`, opens on http://localhost:8081).

First login: username `principal`, password = `PRINCIPAL_PASSWORD`.

## Passwords
- **Change password** (signed in): Profile page, needs the current password.
- **Forgot password** (signed out): user enters username + verification (staff: employee ID; students: date of birth `yyyy-mm-dd` or registered phone). A request is created only if these match the college records, and the screen gives the same answer either way.
- **Approval:** student -> class tutor or HOD; tutor/subject staff -> HOD; HOD -> Principal. The approver opens **Password resets**, approves, and receives an 8-character one-time code (shown once, valid 30 minutes, stored only as a BCrypt hash, 5 wrong tries locks it). They give it to the user in person or by phone.
- **Reset:** the user opens "I have a reset code", enters username + code + new password.
- Approvers can also create a code without a request (e.g. student with no DOB on file).
- **Principal recovery:** no one is above the Principal, so set `PRINCIPAL_PASSWORD` in `.env` and `PRINCIPAL_PASSWORD_RESET=true` for one start-up, then set it back to `false`.

## First-time setup order
1. Principal: **Departments** → create → **Assign HOD**.
2. HOD: **Programmes and classes** → programme (UG/PG), session, class (year, shift, section).
3. HOD: **Faculty** → add Tutors and Subject staff. Assign a tutor to each class.
4. HOD/Tutor: **Subjects** → add subjects, assign staff to subjects per class.
5. Tutor: **Students** (add, photo, signature or Excel import) → **Timetable** → **Attendance permissions**.
6. Staff mark attendance and post live class updates; students watch **Live class status**.

## Folder structure
```
backend/src/main/java/com/smartcampus
  model/            MongoDB documents (+ enums/, @Ref ObjectId marker, compound unique indexes)
  repository/       One Spring Data repository per collection
  security/         JWT, SecurityConfig, CurrentUser, AccessGuard  <- ALL authorization rules
  websocket/        STOMP config + subscribe-time class authorization
  common/           Audit, notifications, file storage, clock, user factory, error handling
  feature/<module>/ dto/  service/ (one file per action)  controller/
     auth org people timetable attendance classupdate exam idcard buspass
     announcement leave report document(PDF/QR) passwordreset
frontend/src
  api/ (one file per module) · context/ · hooks/ · components/ · pages/ (+ dashboard/) · utils/
```

## Rules enforced on the server (not just hidden in the UI)
| Rule | Where |
|---|---|
| HOD sees only own department; Principal sees all | `AccessGuard.requireDepartmentAdmin / Member` |
| Tutor manages only classes assigned to them | `AccessGuard.manageableClass` |
| Staff mark only permitted class + hour (+ optional date) | `AccessGuard.requirePeriodAccess` |
| Student reads only own record, marks, pass, ID | `AccessGuard.currentStudent / viewableStudent` |
| Live updates: subscribe checked per class | `StompAuthInterceptor`; clients cannot publish |
| Staff absent / cancelled / free hour never count as absence | `NeutralPeriods` + `MarkAttendanceService` blocks marking |
| Results visible only when PUBLISHED; student queries never edit marks | `ViewMyResultsService`, `ResultRequestService` |
| Result flow: staff submit → tutor review → HOD publish | `ExamWorkflowService` |
| Attendance corrections need a reason and keep history + audit log | `CorrectAttendanceService` |

## Security notes
- BCrypt(12) passwords, 8+ chars with letter and digit; login throttling (5 fails / 15 min per username).
- Stateless JWT in `Authorization` header (no auth cookies, so CSRF does not apply; keep it that way or re-enable CSRF).
- The token is kept in `sessionStorage`; strict CSP on your hosting is therefore important (XSS). React escapes output by default and no `dangerouslySetInnerHTML` is used.
- NoSQL injection: no string-built queries; only typed repository methods and validated DTOs.
- Uploads: JPG/PNG only, magic-byte check, random server filenames, 2 MB limit, served only to signed-in users.
- Excel exports neutralise formula-injection characters.
- Set a strong `JWT_SECRET` (32+ bytes) and change the seeded principal password.

## Known scope notes (be aware before production)
- **Not compiled/tested in the authoring environment** – run `mvn -q package` first and fix any small compile issues. The frontend builds and type-checks.
- Optional **parent access** and general **document management** are not implemented.
- Rate limiting is in-memory (single node). Use Redis/gateway limits for clusters.
- Add automated tests (service-level tests for `AccessGuard` are the most valuable).
- Photo files are visible to any signed-in user who knows the random file name; add per-owner checks if your policy requires.
