# TaxDoc Intake Portal

A full-stack tax document intake portal where clients upload tax documents (1040, W-2, 1099 variants), the system extracts key fields from PDFs using Apache PDFBox, stores them in Couchbase Capella, and a preparer reviews all submissions from a dashboard.

## Tech Stack

- **Frontend:** React 18 + Vite, React Router, Ant Design, react-dropzone, Recharts, Axios
- **Backend:** Java 17+ Spring Boot 3.x, Spring Data Couchbase, Apache PDFBox, Jakarta Validation
- **Database:** Couchbase Capella (free tier)

## Prerequisites

- Java 17+
- Node.js 18+
- Couchbase Capella account (free tier)

## Couchbase Capella Setup

1. **Create a free tier cluster** at [cloud.couchbase.com](https://cloud.couchbase.com)
2. **Create a bucket** named `taxdoc-portal`
3. **Create two collections** under the `_default` scope:
   - `clients`
   - `tax_documents`
4. **Create database credentials** (username/password) with read/write access to the `taxdoc-portal` bucket
5. **Configure Allowed IP addresses** — add your development machine's IP (or `0.0.0.0/0` for development)
6. **Copy the connection string** from the cluster's Connect tab (starts with `couchbases://`)

## Running the Backend

```bash
cd backend

# Set environment variables
export COUCHBASE_CONNECTION_STRING=couchbases://cb.xxxxx.cloud.couchbase.com
export COUCHBASE_USERNAME=your-username
export COUCHBASE_PASSWORD=your-password

# Run
./mvnw spring-boot:run
```

The backend starts on `http://localhost:8080`.

## Running the Frontend

```bash
cd frontend

# Install dependencies
npm install

# (Optional) Set API URL if backend is not on localhost:8080
export VITE_API_URL=http://localhost:8080

# Run development server
npm run dev
```

The frontend starts on `http://localhost:5173`.

## API Endpoints

### Clients
- `POST /api/clients` — Register a new client
- `GET /api/clients?status=&taxYear=&search=` — List/search clients
- `GET /api/clients/{id}` — Get client with documents
- `PUT /api/clients/{id}` — Update client
- `DELETE /api/clients/{id}` — Delete client and documents

### Documents
- `POST /api/clients/{clientId}/documents/upload` — Upload PDF
- `GET /api/clients/{clientId}/documents` — List client documents
- `GET /api/documents/{id}` — Get document details
- `PUT /api/documents/{id}/review` — Mark as reviewed
- `DELETE /api/documents/{id}` — Delete document

### Dashboard
- `GET /api/dashboard/stats` — Aggregate statistics

## Deployment

### Backend on Railway

1. Go to [Railway](https://railway.app) and create a new project
2. Select "Deploy from GitHub repo" and choose `mijimathews/taxApp`
3. Railway will detect the `backend/Dockerfile` — set the root directory to `/` (the `railway.toml` references `backend/Dockerfile`)
4. Add these environment variables in the Railway service settings:
   - `COUCHBASE_CONNECTION_STRING` — your Capella connection string
   - `COUCHBASE_USERNAME` — your Capella username
   - `COUCHBASE_PASSWORD` — your Capella password
5. Railway will auto-deploy and provide a public URL (e.g., `https://taxapp-production.up.railway.app`)

### Frontend on Render

1. Go to [Render](https://render.com) and click "New" → "Static Site"
2. Connect your GitHub repo `mijimathews/taxApp`
3. Set **Root Directory** to `frontend`
4. **Build Command:** `npm install && npm run build`
5. **Publish Directory:** `dist`
6. Add environment variable: `VITE_API_URL` = your Railway backend URL (e.g., `https://taxapp-production.up.railway.app`)
7. Under "Redirects/Rewrites", add a rewrite rule: source `/*` → destination `/index.html` (for SPA routing)

> **Note:** The repo includes a `render.yaml` for Blueprint deploys if you prefer that approach.
