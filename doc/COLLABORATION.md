# REST collaboration record

Owner: valeriia73438, student ID 73438. Partner: Maria (73952id), student ID 73952.

Both required REST Pull Requests are **Merged**, verified on GitHub on 6 December 2026.

| Direction | Pull Request | Merged (Europe/Warsaw) |
| --- | --- | --- |
| Maria → this repository | [Add dynamic student statistics endpoint](https://github.com/valeriia73438/First-Java-CRUD-REST/pull/1) | 6 December 2026, 14:39 |
| valeriia73438 → Maria's repository | [Add dynamic customer statistics endpoint](https://github.com/73952id/First-Java-CRUD-REST/pull/1) | 6 December 2026, 14:25 |

## Incoming review and verification

Reviewed Maria's commit `588d093d4f5d6ee2023f9458f7fd06627dda65b6` before merging.
It changes only the student controller, service and REST integration tests.
No blocking defects were found. The owner explicitly confirmed review and merge.
Merge commit: `f9bfd97`.

- `GET /api/students/statistics` returns HTTP 200, numeric `totalStudents` and string `contributorStudentId` equal to `"73952"`.
- `StudentService.count()` calls `StudentRepository.count()` against the same application database as CRUD and the GUI.
- The literal statistics route is compatible with `GET /api/students/{id}`.
- All 12 automated tests passed on Java 21, including the existing CRUD, validation and GUI tests.
- Real HTTP verification on port 8082 confirmed counts 3 → 4 → 3. POST returned 201, GET by the created ID returned 200, DELETE returned 204.
- Review used a separate local H2 file (`data/review-statistics.mv.db`) so the previously running application database was preserved. The GUI and REST API of that instance share its H2 database.

The Student entity and `/api/students` routes were retained from the original application,
as permitted by the assignment. The equivalent customer contribution in Maria's repository
returns numeric `totalCustomers` and contributor ID `"73438"` through the same repository/service pattern.

## Evidence and submission

The three statistics screenshots, captured HTTP transcript and test log are in `doc/rest/statistics`.
See [SCREENSHOTS.md](SCREENSHOTS.md) for the complete evidence index.
Both actual merged PR links are included in the repository README.

Choose Online text submission in Platon and submit only:
https://github.com/valeriia73438/First-Java-CRUD-REST

Files in `original-assignment/` are historical evidence for the earlier CRUD assignment.
