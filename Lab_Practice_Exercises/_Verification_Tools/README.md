# Verification and local screenshot capture

The scripts here do not manufacture successful responses. They make real HTTP calls or take real browser screenshots after the app starts.

## Backend API outputs (without Postman)
Start the backend day you want to verify, then from the tools folder run:

```cmd
py -m pip install pillow
py verify_http.py ..\Day-04-Exception-Handling --database MySQL
```

Use --database "H2 demo" if running the demo profile. The HTTP verifier stores actual data in verification/http-results.json and makes readable PNG *transcripts* from real responses. They are not Postman screenshots. All requests use real endpoints. For a MySQL or Kafka assessment, capture actual Workbench or broker logs separately.

## React and Angular browser screenshots

In this tools folder:

```cmd
npm install
npx playwright install chromium
node capture-frontends.mjs --install
```

The script installs missing dependencies for individual projects, starts each development server, exercises the UI via browser automation, saves actual screenshots under each day's screenshots/local-browser folder and stops the server. You can run a single day, e.g.:

```cmd
node capture-frontends.mjs --day=18 --install
```

Before days 22, 30, 31, and 32, start Day-04-Exception-Handling on port 8080 with your actual MySQL configuration. The script skips unavailable backend integration rather than inventing data. It can create/delete sample records, so use the dedicated lab database, not a live business database. Do not run another local app on 5173, 4200, 3001, or 8080 while using this automation.

The script is supplied for local use; framework and browser installation restrictions prevented execution here. If automated capture fails, follow the day README and manually capture the actual browser UI.

## TypeScript
In Day-23-TypeScript run npm install, npm run build and npm start. Capture the terminal output.

## Infrastructure-dependent days
Day 09: start Eureka on 8761 and all clients; open the dashboard.
Day 10: start the gateway and compare direct endpoints with gateway endpoints.
Day 11: stop Course Service, invoke fallback, wait and restore it.
Day 12: start Kafka and verify student-events producer/consumer logs.
Day 13: start all mini-project services; run the collection and SQL queries.
Mock/config tests are useful supporting evidence, but do not replace live infrastructure demonstrations.
