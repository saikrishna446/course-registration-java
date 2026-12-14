# Design Specification

## Service boundary
`EnrollmentService` manages enrollment state for exactly one `CourseOffering`. It is independent of HTTP, UI, authentication, and external persistence.

## Data model
- `Student`: immutable ID and name, plus a synchronized set of completed prerequisite codes.
- `CourseOffering`: immutable course ID, name, capacity, and optional required prerequisite code.
- `EnrollmentService`: insertion-ordered map of enrolled students and insertion-ordered map of waitlisted students, keyed by student ID.

## API
- `enrollStudent(Student)`: enrolls if eligible and capacity remains; otherwise queues an eligible student once.
- `dropStudent(String)`: removes an enrolled student and triggers promotion.
- `promoteFromWaitlist()`: scans in FIFO order and promotes the earliest currently eligible student.
- Read methods return immutable snapshots.

## Invariants
1. Enrolled count never exceeds course capacity.
2. A student ID cannot appear in both enrolled and waitlisted collections.
3. A student ID appears at most once in each collection.
4. Only eligible students may be newly enrolled or newly waitlisted.
5. A successful drop removes exactly one enrolled student.
6. Promotion fills at most one newly opened seat per invocation.
7. Ineligible waitlisted students are retained and skipped, preserving their relative queue order.

## Waitlist policy
Eligibility is re-evaluated at promotion time. An ineligible student is skipped and retained in the queue. The scan continues, so the earliest eligible student behind them can receive the seat. If the skipped student later completes the prerequisite, a subsequent promotion can select them according to their original queue position.

## Concurrency and persistence
All state-changing service methods are synchronized on the service instance. This serializes operations within one JVM and prevents overbooking in this in-memory prototype. It does not coordinate multiple service instances or application processes. A production persistent implementation would require a database transaction and an appropriate row lock/optimistic concurrency strategy, plus a durable queue ordering key.

## Tradeoffs and limitations
- In-memory state is lost when the process exits.
- No authentication/authorization or learner identity integration is included.
- One prerequisite code is supported for a course.
- The service is scoped to one offering.
- Synchronization is process-local, not distributed.
