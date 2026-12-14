# Course Registration – Java Assessment

A small Java 17/Maven service implementing one course offering's enrollment, dropping, and FIFO waitlist promotion.

## Assumptions and policy
- One `EnrollmentService` instance manages one `CourseOffering`.
- Student IDs are unique identifiers.
- A course has a fixed positive capacity and either one required prerequisite code or no prerequisite.
- A student must satisfy the prerequisite to enroll or join the waitlist.
- Eligibility is checked again at promotion time.
- **Waitlist policy:** ineligible students are skipped for that promotion but remain in their original queue position. If they later become eligible, they can be promoted when a seat becomes available.
- Duplicate enroll requests are idempotent: an already-enrolled or already-waitlisted student receives a clear result and is not added again.
- A drop for a student who is not enrolled returns a clear result and changes no state.
- Operations are synchronized on the service instance to make each state transition atomic in this in-memory implementation.

## Requirements
- JDK 17+
- Maven 3.8+ (or IntelliJ IDEA's bundled Maven support)

## Run
From the project root:

```bash
mvn clean test
```

Run the small demonstration:

```bash
mvn -q -DskipTests package
java -cp target/classes com.assessment.course.App
```

## IntelliJ IDEA
1. Extract the ZIP.
2. IntelliJ IDEA → Open → select the extracted `course-registration-java` folder.
3. Choose the `pom.xml` as a Maven project if prompted.
4. Set Project SDK to JDK 17 or later.
5. Open the Maven tool window and reload the project.
6. Run `EnrollmentServiceTest` or execute `mvn clean test` in the Terminal.

## Main classes
- `model/Student`: student identity and completed prerequisite codes.
- `model/CourseOffering`: immutable course configuration and capacity.
- `service/EnrollmentService`: enrollment, dropping, waitlist and promotion logic.
- `service/EnrollmentResult`: explicit operation outcomes.

This is intentionally a service slice, not a web application or complete registration platform.
