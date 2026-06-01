# AeroSense QA Notes

## Automated Checks

Run from the repository root:

```bash
python scripts/check_project.py
./gradlew test
```

The GitHub Actions workflow runs both checks on every push and pull request.

## Covered Areas

- User validation and role-based access
- User, object, command controller behavior
- Object creation, update, search, parent/child relationships
- Command creation, lookup, cleanup, and invalid command handling

## Manual Smoke Test

1. Run `docker compose up -d`.
2. Start the app with `./gradlew bootRun`.
3. Open `http://localhost:8084/swagger-ui/index.html`.
4. Create an admin user, an operator user, and an end user.
5. Create active and inactive objects as an operator.
6. Verify end users only see active objects.
7. Invoke a command and confirm it is stored under `/commands`.
