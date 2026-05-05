# rika-stockbit

Automation test project submitted as part of the Stockbit/Bibit QA Engineer selection process.

Covers three testing layers:
- **Mobile** - Android app automation using Appium + UIAutomator2
- **Web** - Browser automation on the Bibit website using Selenium WebDriver
- **API** - REST API testing against JSONPlaceholder using REST Assured

All scenarios are written in Gherkin (BDD) and executed via Cucumber + TestNG on Java 11.

---

## Tech Stack

| Layer | Library | Version |
|---|---|---|
| Language | Java | 11 |
| BDD | Cucumber | 7.14.0 |
| Mobile driver | Appium Java Client | 8.6.0 |
| Browser driver | Selenium Java | 4.15.0 |
| Driver management | WebDriverManager | 5.6.3 |
| API testing | REST Assured | 5.3.2 |
| Test runner | TestNG | 7.8.0 |
| Build tool | Maven | 3.8+ |

---

## What's Tested

### Mobile (Android)
Target app: [SauceDemo Android v2.2.0](https://github.com/saucelabs/my-demo-app-android/releases/tag/2.2.0)

| Tag | Scenario |
|---|---|
| `@login` | Login with valid credentials - lands on catalog |
| `@purchase` | Open Sauce Labs Backpack - select Blue - qty 2 - add to cart - verify cart |
| `@sort` | Sort catalog Name Z-A - verify order |
| `@sort` | Sort catalog Price low-high - verify order |

### Web (Bibit)
Target: [app.bibit.id](https://app.bibit.id) in a logged-in state

Bibit uses OTP-based login which cannot be automated. Web tests connect to an
existing Chrome session via remote debugging (port 9222). Login must be completed
manually before running web tests. PIN entry is handled automatically from config.

| Tag | Scenario |
|---|---|
| `@search-reksa-dana` | Search "Mandiri" in Reksa Dana Explore - results appear |
| `@search-saham` | Search "Saham" in Explore - results appear |
| `@search-fund` | Search "Schroder" - result labels mention "Schroder" |
| `@logout` | Navigate to Profile - scroll to Log Out - verify redirect to login |

### API (JSONPlaceholder)
Target: [jsonplaceholder.typicode.com](https://jsonplaceholder.typicode.com)

| Tag | Endpoint | What is verified |
|---|---|---|
| `@post-create` | POST `/posts` | title, body, userId echoed back; id is non-null; schema valid |
| `@post-retrieve` | GET `/posts` | loop through all 100 posts, every id non-null; schema valid |
| `@post-delete` | DELETE `/posts/1` | HTTP 200; body is `{}`; schema valid |
| `@post-update` | PUT `/posts/1` | updated title/body/userId returned; schema valid |

---

## Project Layout

```
rika-stockbit/
├── pom.xml
├── testng.xml
├── scripts/
│   ├── run_tests.sh
│   └── push_to_github.sh
├── test-evidence/
│   └── recordings/           <- screen recordings of test runs
└── src/test/
    ├── java/id/rika/stockbit/
    │   ├── android/
    │   │   ├── pages/
    │   │   │   ├── LoginScreen.java
    │   │   │   ├── CatalogScreen.java
    │   │   │   ├── ItemDetailScreen.java
    │   │   │   └── CartScreen.java
    │   │   └── steps/
    │   │       └── MobileSteps.java
    │   ├── web/
    │   │   ├── pages/
    │   │   │   └── BibitExplorePage.java
    │   │   └── steps/
    │   │       └── BrowserSteps.java
    │   ├── api/
    │   │   └── steps/
    │   │       └── JsonPlaceholderSteps.java
    │   ├── runners/
    │   │   ├── MobileTestRunner.java
    │   │   ├── BrowserTestRunner.java
    │   │   └── ApiTestRunner.java
    │   ├── hooks/
    │   │   └── ScenarioLifecycle.java
    │   └── utils/
    │       ├── TestConfig.java
    │       └── AppSession.java
    └── resources/
        ├── config.properties
        ├── features/
        │   ├── android/saucedemo_mobile.feature
        │   ├── web/bibit_explore_search.feature
        │   ├── web/bibit_logout.feature
        │   └── api/jsonplaceholder_crud.feature
        └── schemas/
            ├── post_schema.json
            ├── posts_array_schema.json
            └── delete_schema.json
```

---

## Prerequisites

Java 11+ and Maven are required. For Android tests, also install Appium:

```bash
npm install -g appium
appium driver install uiautomator2
appium doctor --android
```

If Node.js is not installed:
```bash
brew install node
```

---

## First-time Setup

**1. Clone and install dependencies**
```bash
git clone https://github.com/YOUR_USERNAME/rika-stockbit.git
cd rika-stockbit
mvn clean install -DskipTests
```

**2. Adjust `src/test/resources/config.properties`**

```properties
# Android
android.device.name=Pixel_9_Pro_XL
android.platform.version=16
android.username=bod@example.com
android.password=10203040

# Web
web.base.url=https://app.bibit.id
web.bibit.pin=YOUR_PIN_HERE

# API
api.base.url=https://jsonplaceholder.typicode.com
```

**3. Create an AVD in Android Studio**

`Android Studio -> Device Manager -> Create Virtual Device -> Pixel 9 Pro XL -> API 35 -> Finish`

**4. Download the APK**
```bash
mkdir -p src/test/resources/apps
curl -L -o src/test/resources/apps/mda-2.2.0-25.apk \
  "https://github.com/saucelabs/my-demo-app-android/releases/download/2.2.0/mda-2.2.0-25.apk"
```

---

## Running the Tests

Make scripts executable once:
```bash
chmod +x scripts/run_tests.sh scripts/push_to_github.sh
```

**API only** (no emulator or browser needed):
```bash
./scripts/run_tests.sh api
```

**Android only**:
```bash
# Terminal 1 - start Appium
export ANDROID_HOME=$HOME/Library/Android/sdk
appium --address 127.0.0.1 --port 4723

# Terminal 2 - run tests
./scripts/run_tests.sh android
```

**Web only**:
```bash
# Step 1 - close all Chrome instances

# Step 2 - open Chrome with remote debugging
/Applications/Google\ Chrome.app/Contents/MacOS/Google\ Chrome \
  --remote-debugging-port=9222 \
  --user-data-dir=/tmp/chrome-bibit \
  "--remote-allow-origins=*"

# Step 3 - manually log in to app.bibit.id

# Step 4 - run tests in a separate terminal
./scripts/run_tests.sh web
```

**Everything**:
```bash
./scripts/run_tests.sh all
```

**Single tag**:
```bash
mvn test -Dcucumber.filter.tags="@api"
mvn test -Dcucumber.filter.tags="@android"
mvn test -Dcucumber.filter.tags="@web"
mvn test -Dcucumber.filter.tags="@purchase"
mvn test -Dcucumber.filter.tags="@logout"
```

---

## Pushing to GitHub

1. Create a new empty repository named `rika-stockbit` on [github.com/new](https://github.com/new)
2. Run:
```bash
./scripts/push_to_github.sh YOUR_GITHUB_USERNAME
```

Use a [Personal Access Token](https://github.com/settings/tokens) when prompted for a password.

---

## Test Reports

HTML reports are written to:
```
target/cucumber-reports/
├── api-report.html
├── web-report.html
└── android-report.html
```

Open one:
```bash
open target/cucumber-reports/api-report.html
```

---

## Troubleshooting

**`INSTALL_FAILED_UPDATE_INCOMPATIBLE`**
Uninstall the app from the emulator first, or set `noReset=true` in `config.properties`.

**Appium can't find device**
```bash
adb devices
lsof -ti:4723 | xargs kill -9
```

**ANDROID_HOME not found**
```bash
export ANDROID_HOME=$HOME/Library/Android/sdk
export PATH=$PATH:$ANDROID_HOME/platform-tools
export PATH=$PATH:$ANDROID_HOME/emulator
```

**Maven can't find test classes**
```bash
mvn clean compile test-compile
```
