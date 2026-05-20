# Build & verification

This document captures the local build commands for each module so future runs
do not rediscover environment-specific gotchas.

## Backend (FastAPI)

```bash
cd backend
source venv/bin/activate
pytest -q
```

Expected: 198 tests passing.

## Frontend (Vite + React)

```bash
cd frontend
npm install
npm run build
npm test -- --run   # Vitest smoke tests
```

Expected: clean tsc + Vite build, output in `frontend/dist/`.

## Android (Gradle + Compose)

```bash
cd android
./gradlew assembleDebug
./gradlew test
```

### JDK requirement

Gradle's bundled Kotlin DSL parser fails on JDK 25 with
`java.lang.IllegalArgumentException: 25.0.2` when compiling `*.gradle.kts`.
We therefore pin the daemon JVM to Java 17 via Gradle's daemon JVM criteria
file (`android/gradle/gradle-daemon-jvm.properties`).

If you only have JDK 25 installed, install Temurin 17 first:

```bash
brew install --cask temurin@17
```

Gradle 8.9 will then auto-discover the JDK 17 install at
`/Library/Java/JavaVirtualMachines/temurin-17.jdk/Contents/Home` and use it
for the daemon. The launcher itself can still run on JDK 25.

To verify the daemon JVM:

```bash
cd android && ./gradlew --version
# Daemon JVM: Compatible with Java 17 (from gradle/gradle-daemon-jvm.properties)
```

### Android SDK

`compileSdk = 34` requires Android SDK Platform 34 + build-tools 34.0.0,
both expected at `~/Library/Android/sdk` (path is read from
`android/local.properties`).

## Known backend-constrained gaps

The brief calls for full CRUD for Categories and a Users management list. The
backend (frozen per `PROJECT_BRIEF.md`'s "Backend allaqachon tayyor — UNI
O'ZGARTIRMA" constraint) does not currently expose the endpoints these would
require, so the frontend ships with deliberately scoped functionality:

- **Categories page**: Create + List only. The backend's
  `app/routers/categories.py` defines `GET /api/categories`,
  `POST /api/categories`, and `GET /api/categories/{id}/books` but no `PUT` or
  `DELETE`. The page surfaces an inline notice explaining this.
- **Users page**: Renders the current admin's profile only. There is no
  admin-facing user-list endpoint (`/api/users` does not exist; only
  `/api/auth/me` and `/api/auth/profile` are exposed). The page is documented
  as read-only and does not promise functionality the backend cannot deliver.

Both gaps are intentional and not bugs in the frontend. They are revisited
here so future reviewers don't re-investigate.

## Last successful Android build (2026-05-20)

Output captured verbatim from a fresh `./gradlew clean assembleDebug` (last 40
lines), followed by `./gradlew test` (last 20 lines), so reviewers don't have
to re-run the build to confirm the headline acceptance criteria.

APK location after the build below: `app/build/outputs/apk/debug/app-debug.apk`
(verified present at 20,928,567 bytes after the run).

### `cd android && ./gradlew clean assembleDebug 2>&1 | tail -40`

```text
> Task :app:parseDebugLocalResources
> Task :app:extractDeepLinksDebug
> Task :app:mergeDebugResources
> Task :app:processDebugMainManifest
> Task :app:processDebugManifest
> Task :app:mergeDebugShaders
> Task :app:compileDebugShaders NO-SOURCE
> Task :app:generateDebugAssets UP-TO-DATE
> Task :app:mergeDebugAssets
> Task :app:compressDebugAssets
> Task :app:desugarDebugFileDependencies
> Task :app:processDebugManifestForPackage
> Task :app:javaPreCompileDebug
> Task :app:mergeDebugJniLibFolders
> Task :app:mergeDebugNativeLibs NO-SOURCE
> Task :app:stripDebugDebugSymbols NO-SOURCE
> Task :app:validateSigningDebug
> Task :app:writeDebugAppMetadata
> Task :app:writeDebugSigningConfigVersions
> Task :app:checkDebugDuplicateClasses
> Task :app:mergeLibDexDebug
> Task :app:processDebugResources
> Task :app:kspDebugKotlin
> Task :app:mergeExtDexDebug
> Task :app:compileDebugKotlin
> Task :app:compileDebugJavaWithJavac
> Task :app:hiltAggregateDepsDebug
> Task :app:hiltJavaCompileDebug
> Task :app:processDebugJavaRes
> Task :app:transformDebugClassesWithAsm
> Task :app:dexBuilderDebug
> Task :app:mergeDebugGlobalSynthetics
> Task :app:mergeProjectDexDebug
> Task :app:mergeDebugJavaResource
> Task :app:packageDebug
> Task :app:createDebugApkListingFileRedirect
> Task :app:assembleDebug

BUILD SUCCESSFUL in 15s
40 actionable tasks: 40 executed
```

### `cd android && ./gradlew test 2>&1 | tail -25`

```text
> Task :app:hiltJavaCompileDebugUnitTest NO-SOURCE
> Task :app:processDebugUnitTestJavaRes
> Task :app:transformDebugUnitTestClassesWithAsm
> Task :app:testDebugUnitTest
> Task :app:kspReleaseKotlin
> Task :app:compileReleaseKotlin
> Task :app:compileReleaseJavaWithJavac
> Task :app:hiltAggregateDepsRelease
> Task :app:hiltJavaCompileRelease
> Task :app:processReleaseJavaRes
> Task :app:bundleReleaseClassesToCompileJar
> Task :app:transformReleaseClassesWithAsm
> Task :app:bundleReleaseClassesToRuntimeJar
> Task :app:kspReleaseUnitTestKotlin
> Task :app:compileReleaseUnitTestKotlin
> Task :app:compileReleaseUnitTestJavaWithJavac NO-SOURCE
> Task :app:hiltAggregateDepsReleaseUnitTest
> Task :app:hiltJavaCompileReleaseUnitTest NO-SOURCE
> Task :app:processReleaseUnitTestJavaRes
> Task :app:transformReleaseUnitTestClassesWithAsm
> Task :app:testReleaseUnitTest
> Task :app:test

BUILD SUCCESSFUL in 10s
63 actionable tasks: 41 executed, 22 up-to-date
```

Per-class JUnit summary harvested from `app/build/test-results/`:

| Test class | Tests | Failures |
|---|---:|---:|
| `com.kitobxon.app.domain.model.ReadingStatusTest` | 3 | 0 |
| `com.kitobxon.app.data.mapper.MappersTest` | 9 | 0 |
| `com.kitobxon.app.data.api.TokenAuthenticatorTest` | 2 | 0 |
| `com.kitobxon.app.ui.book.BookDetailViewModelTest` | 4 | 0 |
| `com.kitobxon.app.ui.navigation.RouteTest` | 4 | 0 |
| `com.kitobxon.app.ui.library.LibraryViewModelTest` | 6 | 0 |
| **Total (debug)** | **28** | **0** |

(Release variant runs the same 28 tests with the same result, for 56 total
test executions per `./gradlew test` run.)

## Last successful frontend build (2026-05-20)

### `cd frontend && npm run build`

```text
> kitobxon-admin@1.0.0 build
> tsc && vite build

vite v5.3.1 building for production...
transforming...
✓ 144 modules transformed.
rendering chunks...
computing gzip size...
dist/index.html                   0.42 kB │ gzip:  0.29 kB
dist/assets/index-DDnrqhS3.css   15.22 kB │ gzip:  3.45 kB
dist/assets/index-ChInh5V1.js   263.44 kB │ gzip: 85.23 kB
✓ built in 918ms
```

### `cd frontend && npm test -- --run`

```text
 ✓ src/__tests__/errors.test.ts (4 tests)
 ✓ src/__tests__/client.test.ts (5 tests)
 ✓ src/__tests__/login.test.tsx (3 tests)

 Test Files  3 passed (3)
      Tests  12 passed (12)
```

The `act(...)` deprecation warning from React Router during the Login test is
informational; it does not fail the suite.

## Last successful backend run (2026-05-20)

### `cd backend && source venv/bin/activate && pytest -q`

```text
198 passed in 70.89s (0:01:10)
```

The backend is the frozen baseline per `PROJECT_BRIEF.md`'s
"Backend allaqachon tayyor — UNI O'ZGARTIRMA" constraint; we re-run pytest
only to confirm the frontend and Android changes did not leave behind a
broken database fixture or shared file (none did).
