# CodeWalnut Product Search Assignment

Implements the Greenfield product search specification (`GET /api/products/search`) using a Spring Boot (Java 17) backend and a React + Vite frontend.

## Scope & Design Decisions
Per the assignment instructions:
- **Search-focused scope:** Implemented the product search API and UI only (login/JWT auth, admin visibility updates, and deployment were intentionally omitted).
- **Seeded in-memory repository:** Preloaded with the 7 specification fixtures (`FIX-001` through `FIX-007`, with `FIX-004` inactive).
- **Exact spec compliance:**
    - Trimmed, case-insensitive **literal** prefix matching (`startsWith` on lowercased `nameKey`, no regex evaluation).
    - Exact case-sensitive `category` enum validation (`TOOLS`, `OFFICE`, `ELECTRONICS`).
    - Deterministic sorting (`nameKey ASC, id ASC`).
    - Strict parameter validation returning `400 Bad Request` on invalid categories, out-of-range bounds (`page`, `size`, `q` length), or non-numeric query parameters.
    - Server-side pagination with accurate `total`, `totalPages`, and empty `items` on valid out-of-range pages.
- **Resilient frontend:** 300 ms debounced search input, `AbortController` cancellation for stale in-flight requests, and automatic page reset on filter changes.

## How to Run

### Backend (Spring Boot)
    cd backend
    mvn test
    mvn spring-boot:run

Runs on `http://localhost:8080`.

### Frontend (React + Vite)
    cd frontend
    npm install
    npm run dev

Runs on `http://localhost:5173` and proxies `/api/*` requests to `http://localhost:8080`.

## AI Usage & Verification
I used an AI assistant for initial boilerplate scaffolding and test case drafting, then reviewed, adjusted, and debugged the implementation against the Greenfield specification (`A3`–`A7`):
- Aligned the Maven build to Java 17 (`Eclipse Temurin 17`) and cleaned up exception handler return types and file encoding issues caught during compilation.
- Ran `mvn package` and confirmed all **7 automated tests pass** (`BUILD SUCCESS`), covering:
    - Trimmed, case-insensitive prefix matching excluding inactive `FIX-004` (`q="  ALPHA  "` + `TOOLS` → `FIX-001`, `FIX-002`, `FIX-003`).
    - Literal matching without regex evaluation (`A+B` → `FIX-005`; `.*` → `0` results).
    - Exact category filtering and invalid/lowercase category rejection (`400`).
    - Pagination math and valid out-of-range pages (`page=2`, `size=2` → empty items, `total=3`, `totalPages=2`).
    - Strict parameter bounds and non-numeric query parameter handling (`400`).
- *Note on frontend build:* Local `vite build` was blocked by Windows Application Control on the native `@rollup/rollup-win32-x64-msvc` binary in this environment.