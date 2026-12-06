# REST collaboration checklist

Owner: valeriia73438, student ID 73438. Partner: Maria.

Status: pending partner exchange. No REST statistics contribution or merged PR is claimed yet.

## Maria's PR into this repository

1. Create a branch in a fork or a permitted checkout using Maria's own account and Git identity.
2. Implement `GET /api/students/statistics` using the shared application data.
3. Return JSON with dynamic `totalStudents` and Maria's `contributorStudentId`.
4. Test that POST increases the count and DELETE decreases it; do not hardcode the count.
5. Add a genuine screenshot in `doc/rest` and open a Pull Request.
6. The owner reviews the diff, runs tests and checks HTTP behaviour, then merges it.
7. Record the merged PR link in the README and update the routes table and evidence index.

## Reciprocal contribution

The owner implements equivalent statistics in Maria's repository through a separate PR,
using her own identity. Maria reviews and merges it. Record the second merged PR URL in the README.
The URL of Maria's REST repository is needed for this later exchange.

## Final submission check

- Both REST contributions are visible in merged Pull Request history.
- Statistics returns a dynamic count and the real contributor's student ID.
- The statistics screenshot is committed and README links both merged PRs.
- Submit only the new public repository URL to Platon.

The files in `original-assignment/` document the earlier CRUD assignment only.
