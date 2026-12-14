# AI Usage Record

The assessment requires a truthful record of AI assistance. Replace or extend this template with the prompts and interactions you actually used while completing and reviewing the project. Do not claim that you independently performed checks you have not run.

## Example prompt used for scaffolding
> Help me design a small Java 17 service for one course offering that supports enrollment, dropping, prerequisites, and FIFO waitlist promotion. Identify invariants, edge cases, and focused JUnit tests.

## AI contribution in this starter
- Suggested a bounded service design, Java model classes, synchronization for in-process state transitions, and JUnit tests.
- Suggested an explicit waitlist policy: skip currently ineligible learners while retaining their queue positions.
- The generated implementation should be reviewed and tested by the candidate before submission.

## Candidate review log (complete this honestly)
| Date | Prompt / AI suggestion | Files or decisions affected | Accepted / edited / rejected | Independent verification evidence |
|---|---|---|---|---|
| Add date | Add the actual prompt you used | List files | Record your decision | Record commands/tests you actually ran |
| 2026-12-13 | Initial AI-assisted scaffolding prompt for a bounded Java course-registration service with prerequisites, FIFO waitlist, invariants, JUnit tests, design, and AI-use record. | `src/main/java/**`, `src/test/java/**`, `README.md`, `DESIGN.md`, `AI-USAGE.md` | Accepted core service/design; independently changed or corrected generated test setup where verification exposed an invalid promotion sequence. | `mvn clean test` initially reported 8 tests with 1 error because promotion was requested while full; corrected the test to drop a second enrolled student before reopening a seat, then rerun verification. |

## Verification checklist
- [ ] Read every generated class and can explain it.
- [ ] Run `mvn clean test` and record the actual result.
- [ ] Add or modify tests based on your own review.
- [ ] Check that capacity, duplicate, prerequisite, drop, and FIFO cases are covered.
- [ ] Record any AI suggestions you changed or rejected.
