# REST verification evidence

Captured on 6 December 2026. Initial CRUD/GUI evidence uses port 8080;
statistics review evidence uses port 8082 with a separate local H2 file.

The HTTP screenshots show browser-rendered reports of actual requests and responses
captured by `scripts/verify_api.py`; they are not Postman screenshots.
Raw headers and bodies are in [http-transcript.txt](rest/http-transcript.txt).
The full successful test log is [maven-tests.txt](rest/maven-tests.txt).

## Actual Java 21 / Spring Boot startup and file H2 log

![Actual Java 21 / Spring Boot startup and file H2 log](rest/00-local-startup.jpg)

## Existing Vaadin GUI running locally

![Existing Vaadin GUI running locally](rest/01-local-gui.jpg)

## POST: 201 and Location

![POST: 201 and Location](rest/02-post.jpg)

## GET list: 200

![GET list: 200](rest/03-get-list.jpg)

## GET by ID: 200

![GET by ID: 200](rest/04-get-id.jpg)

## PUT: 200, URL ID overrides the supplied body ID

![PUT: 200, URL ID overrides the supplied body ID](rest/05-put.jpg)

## Mixed-case substring filter: 200

![Mixed-case substring filter: 200](rest/06-filter.jpg)

## Validation: invalid email returns 400

![Validation: invalid email returns 400](rest/07-invalid-body.jpg)

## Missing ID returns 404

![Missing ID returns 404](rest/08-not-found.jpg)

## DELETE: 204 and empty body

![DELETE: 204 and empty body](rest/09-delete.jpg)

## Deleted ID returns 404

![Deleted ID returns 404](rest/10-deleted-not-found.jpg)

## Public application metadata: student ID 73438, version 2.0.0

![Public application metadata: student ID 73438, version 2.0.0](rest/11-info.jpg)

## POST creates John SharedStorage with ID 5

![POST creates John SharedStorage with ID 5](rest/12-shared-storage-api.jpg)

## The same ID 5 is visible in the Vaadin GUI after page refresh

![The same ID 5 is visible in the Vaadin GUI after page refresh](rest/13-shared-storage-gui.jpg)

## Create through the GUI

![Create through the GUI](rest/14-gui-create.jpg)

## Update through the GUI

![Update through the GUI](rest/15-gui-update.jpg)

## Delete through the GUI

![Delete through the GUI](rest/16-gui-delete.jpg)

## Statistics

Maria's [PR #1](https://github.com/valeriia73438/First-Java-CRUD-REST/pull/1) is merged.
These are browser screenshots of reports containing actual HTTP requests and responses
from the reviewed PR, whose application code is now in main.
All responses were HTTP 200 with contributorStudentId `"73952"`.

| Stage | totalStudents |
| --- | --- |
| Before POST | 3 |
| After POST (201) | 4 |
| After DELETE (204) | 3 |

Raw requests and responses: [statistics/http-transcript.txt](rest/statistics/http-transcript.txt).
Successful 12-test logs: [reviewed PR](rest/statistics/maven-tests.txt) and
[merged main](rest/statistics/maven-merged-tests.txt).

### Before creation

![Statistics before creation: 3 students](rest/statistics/01-before-create.jpg)

### After creation

![Statistics after creation: 4 students](rest/statistics/02-after-create.jpg)

### After deletion

![Statistics after deletion: 3 students](rest/statistics/03-after-delete.jpg)

Historical screenshots in `original-assignment/` belong to the previous assignment.
