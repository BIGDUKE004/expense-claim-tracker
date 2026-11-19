# Expense Claims Frontend

React + TypeScript frontend for the existing Spring Boot Expense Claims backend.

## Backend contract used

Base URL:

`http://localhost:8080`

The frontend uses the backend exactly as it currently exists:

- `X-Employee-Id` for the acting employee
- `X-Access-Key` for claim operations
- `/api/employees/public` to load employee names before login
- `/api/employees` for manager-only employee CRUD
- `/api/claims` for claim submission/listing
- `/api/claims/{id}/approve`
- `/api/claims/{id}/reject`

The public employee list returns only employee IDs and names; access keys are never fetched from this endpoint.

## Run

```bash
npm install
cp .env.example .env
npm run dev
```

Open the Vite URL, normally:

`http://localhost:5173`

## Important login behavior

The login screen loads employee names from `/api/employees/public`. The employee selects their name and enters their access key. The frontend validates credentials through the claims endpoint and determines manager/staff access by checking the manager-only employee endpoint.

No backend changes are required for this frontend.
