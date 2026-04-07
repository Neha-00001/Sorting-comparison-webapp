# Sorting Comparison Web App

This is a separate full-stack project built beside your Swing app. Your original `SortingVisualizer.java` stays unchanged.

## Project structure

- `backend/src` contains the Java backend server and sorting logic
- `frontend` contains the browser UI

## How to run locally

1. Open a terminal in `sorting-comparison-webapp`
2. Compile the backend:

```powershell
javac -d out backend/src/*.java
```

3. Start the backend:

```powershell
java -cp out SortingServer
```

4. Open [http://localhost:8080](http://localhost:8080) in your browser

## Best deployment option

This project is best deployed on `Render`.

Why Render is the best fit here:

- your project is a plain Java web server, and Render supports long-running Java web services directly
- the frontend is already served by the backend, so you only need one deployment
- no frontend/backend split is required

## Render deployment

1. Push this folder to a GitHub repository
2. Sign in to Render
3. Create a new `Blueprint` or `Web Service` from your GitHub repo
4. Use `Docker` as the Render runtime, or let Render read `render.yaml`
5. Render will build using the included `Dockerfile`
6. Deploy and open the generated Render URL

## Deployment files included

- `render.yaml` for Render service setup
- `Dockerfile` for Render Docker deployment
- `.gitignore` so compiled output does not get committed

## Features

- frontend and backend separated into different folders
- backend API at `/api/sort`
- `POST /api/sort` support for custom arrays
- bubble, selection, insertion, merge, quick, and heap sort
- live animation in the browser
- comparisons and swaps/writes counters
- complexity display for each algorithm
- custom comma-separated array input in the frontend
- compare-all mode to benchmark all algorithms on the same input

## Notes

- This project uses only core Java, so you do not need Maven or Gradle.
- The backend also serves the frontend files for simplicity.
- For custom input, enter values like `45, 12, 99, 3, 18`.
