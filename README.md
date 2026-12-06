# First Java CRUD REST

Vistula Team Project · student ID **73438** · GitHub **valeriia73438** · version **2.0.0**.

REST extension of [First-Java-CRUD](https://github.com/valeriia73438/First-Java-CRUD).
The original repository is preserved. This repository keeps its history and existing
Student Management System GUI. Students are the equivalent entity permitted by the assignment;
therefore the API uses `/api/students` instead of `/api/customers`.

## Run

Requirements: Java 21 JDK and internet access on the first build. Maven is included via the Wrapper.

```sh
git clone https://github.com/valeriia73438/First-Java-CRUD-REST.git
cd First-Java-CRUD-REST
# macOS: select Java 21
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
export PATH="$JAVA_HOME/bin:$PATH"
./mvnw clean test
./mvnw spring-boot:run
```

Open [http://localhost:8080](http://localhost:8080) for the Vaadin GUI.
Stop with Control-C. The service listens on the local computer only.
Vaadin may prepare frontend dependencies on first startup.

## GUI and shared storage

Use **Add Student**, complete the four fields and click **Save**. Select a row to edit it;
**Delete** opens a confirmation dialog. **Clear form** discards unsaved edits.
Validation prevents blank fields and invalid email addresses.

Both `StudentView` and `StudentRestController` call the same `StudentService`,
which uses `StudentRepository` and the same H2 database at `data/students.mv.db`.
Records survive restarts. The database is local and excluded from Git.
Three example students are seeded when the database is empty.
Refresh the GUI page to display external API changes; the table is not automatically pushed.
Tests use separate in-memory databases.

## API

No authentication is configured; `/api/info` is publicly accessible without credentials.
JSON request bodies require `Content-Type: application/json`.
Every student has a generated `id`, `firstName`, `lastName`, `email`, and `course`.
All four text fields are required. Names/course are limited to 100 characters and email to 254.

| Method | Route | Success | Description |
| --- | --- | --- | --- |
| GET | `/api/students` | 200 | All students, sorted by surname, first name and ID |
| GET | `/api/students/{id}` | 200 | One student; 404 if missing |
| POST | `/api/students` | 201 | Create; response includes JSON and a Location header |
| PUT | `/api/students/{id}` | 200 | Replace all four fields; URL ID takes precedence over body ID |
| DELETE | `/api/students/{id}` | 204 | Delete; empty response body; 404 if missing |
| GET | `/api/students?name=John` | 200 | Case-insensitive substring in first name or surname |
| GET | `/api/info` | 200 | studentId, applicationName, version |

An absent or blank `name` returns all students. A filter with no matches returns `[]`.
POST ignores a supplied ID and always creates a new record. PUT requires a complete valid body
and never creates a missing record. Malformed JSON, missing fields, invalid email,
excessive field lengths, or a non-numeric path ID return 400.
Errors use JSON Problem Details (`application/problem+json`).

### Working curl examples

Start the service first. The commands below capture the generated ID, so they work on a fresh
or existing database. Python 3 is used only to read the JSON ID.

```sh
BASE=http://localhost:8080
curl -i "$BASE/api/info"
curl -i "$BASE/api/students"

created=$(curl --fail-with-body -sS -X POST "$BASE/api/students" \
  -H 'Content-Type: application/json' \
  -d '{"firstName":"John","lastName":"Smith","email":"john@example.com","course":"Java"}')
echo "$created"
id=$(echo "$created" | python3 -c 'import json,sys; print(json.load(sys.stdin)["id"])')

curl -i "$BASE/api/students/$id"
curl -i "$BASE/api/students?name=oHn"
curl -i -X PUT "$BASE/api/students/$id" \
  -H 'Content-Type: application/json' \
  -d '{"firstName":"John","lastName":"Smith","email":"john@example.com","course":"Advanced Java"}'
curl -i -X DELETE "$BASE/api/students/$id"
curl -i "$BASE/api/students/$id"  # 404 after deletion
curl -i -X POST "$BASE/api/students" -H 'Content-Type: application/json' -d '{}'  # 400
```

To inspect the 201 Location header, use `curl -i` with the POST request.

## Verification and screenshots

**11 automated tests passed** on Java 21: existing service and GUI tests plus REST integration tests.
They verify CRUD, validation, filtering, missing records, client-supplied IDs and `/api/info`.
The real running service was also exercised over HTTP, and GUI create/update/delete were checked in a browser.

```sh
./mvnw test
# In another terminal while the service is running (requires Python 3):
python3 scripts/verify_api.py
```

The HTTP script creates and deletes a demonstration record, then keeps a `John SharedStorage`
record for checking in the GUI. Repeated runs create another shared-storage demonstration record.
It saves actual HTTP responses, headers, and HTML reports in `doc/rest`.
Screenshots of those reports and of the running GUI are indexed in [doc/SCREENSHOTS.md](doc/SCREENSHOTS.md).
The original assignment evidence is retained separately in `doc/original-assignment`.

## Team collaboration — pending exchange

Maria will implement **GET `/api/students/statistics`** in this repository through her own PR.
The equivalent student response should include a dynamically calculated `totalStudents`
and her `contributorStudentId`. The endpoint is intentionally not implemented in the initial extension.
The repository owner must review and merge that PR and implement the equivalent endpoint
in Maria's repository through another PR.

| Required contribution | Merged Pull Request |
| --- | --- |
| Maria → this REST repository: statistics | Pending partner exchange |
| valeriia73438 → Maria's repository: equivalent statistics | Pending partner exchange |

Statistics verification and its screenshot are pending Maria's contribution.
The previous assignment's Pull Requests do not fulfil this REST collaboration requirement.
Replace both pending entries with the actual merged PR links after the exchange.
See [doc/COLLABORATION.md](doc/COLLABORATION.md) for the checklist.

## Code map

- `Student.java`: JPA entity and Jakarta validation constraints.
- `StudentRepository.java`: shared Spring Data JPA storage.
- `StudentService.java`: CRUD, filtering, transactional update/delete and 404 lookup.
- `StudentView.java`: existing Vaadin GUI using the same service.
- `StudentRestController.java`: HTTP routes, 201 Location and 204 deletion.
- `InfoController.java`: public application metadata from configuration.
- `ApiExceptionHandler.java`: JSON errors for validation, malformed requests and missing IDs.
- `src/test/java`: service, GUI and REST tests.

For Platon, submit only this public repository URL after completing the collaboration exchange:
https://github.com/valeriia73438/First-Java-CRUD-REST
