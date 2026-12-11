#!/usr/bin/env bash

# One-command local runner for the complete WebGoat STQA demonstration.
set -u

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$ROOT"

RUN_ID="$(date '+%Y%m%d-%H%M%S')"
FAILED=0
declare -a RESULTS=()

stage() {
  local name="$1"
  shift
  printf '\n\n========== %s ==========\n' "$name"
  "$@"
  local code=$?
  if [ "$code" -eq 0 ]; then
    RESULTS+=("PASS  $name")
    printf '\n[PASS] %s\n' "$name"
  else
    RESULTS+=("FAIL  $name (exit $code)")
    FAILED=1
    printf '\n[FAIL] %s (exit %s)\n' "$name" "$code"
  fi
}

run_jmeter() {
  local profile="$1"
  local plan="jmeter/${profile}-load-test.jmx"
  local html="reports/jmeter/html/${profile}"
  local jtl="reports/jmeter/results/${profile}.jtl"
  local archive="reports/jmeter/archive/${RUN_ID}"

  mkdir -p reports/jmeter/html reports/jmeter/results
  if [ -e "$html" ]; then
    # JMeter requires an empty dashboard directory. These HTML dashboards are
    # generated and can be rebuilt from the plan and JTL, so replace them.
    rm -rf "$html"
  fi
  if [ -e "$jtl" ]; then
    mkdir -p "$archive/results"
    mv "$jtl" "$archive/results/${profile}.jtl"
  fi

  jmeter -n -t "$plan" -l "$jtl" -e -o "$html"
}

echo "WebGoat STQA complete project runner"
echo "Project: $ROOT"
echo "Run ID:  $RUN_ID"

if ! command -v docker >/dev/null 2>&1; then
  echo "ERROR: Docker is not installed. Install Docker Desktop, then rerun ./run-project.sh."
  exit 1
fi

if ! docker info >/dev/null 2>&1; then
  if [ "$(uname -s)" = "Darwin" ] && command -v open >/dev/null 2>&1; then
    echo "Starting Docker Desktop..."
    open -a Docker >/dev/null 2>&1 || true
  else
    echo "ERROR: Start Docker Desktop (or the Docker daemon), then rerun ./run-project.sh."
    exit 1
  fi

  ready=0
  for _ in $(seq 1 90); do
    if docker info >/dev/null 2>&1; then
      ready=1
      break
    fi
    sleep 2
  done
  if [ "$ready" -ne 1 ]; then
    echo "ERROR: Docker did not become ready. Start Docker Desktop and rerun this file."
    exit 1
  fi
fi

echo "Starting local WebGoat..."
if ! docker compose up -d; then
  echo "ERROR: Docker could not start WebGoat. Check Docker Desktop and compose.yaml."
  exit 1
fi

echo "Waiting for WebGoat at http://127.0.0.1:8090/WebGoat/login ..."
webgoat_ready=0
for _ in $(seq 1 90); do
  if curl -fsS --max-time 3 http://127.0.0.1:8090/WebGoat/login -o /dev/null 2>/dev/null; then
    webgoat_ready=1
    break
  fi
  sleep 2
done
if [ "$webgoat_ready" -ne 1 ]; then
  echo "ERROR: WebGoat did not respond after 3 minutes. Check: docker compose logs webgoat"
  exit 1
fi
echo "WebGoat is ready."

JAVA_21_HOME=""
if [ -d /opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home ]; then
  JAVA_21_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home
elif [ -x /usr/libexec/java_home ]; then
  JAVA_21_HOME="$(/usr/libexec/java_home -v 21 2>/dev/null || true)"
fi
if [ -n "$JAVA_21_HOME" ]; then
  export JAVA_HOME="$JAVA_21_HOME"
  export PATH="$JAVA_HOME/bin:$PATH"
fi

for tool in java mvn node npm jmeter; do
  if ! command -v "$tool" >/dev/null 2>&1; then
    echo "ERROR: Required tool '$tool' is not installed or not on PATH. See documentation/START_TO_FINISH_GUIDE.md."
    exit 1
  fi
done

JAVA_VERSION="$(java -version 2>&1 | head -n 1)"
if [[ "$JAVA_VERSION" != *'"21.'* ]]; then
  echo "ERROR: This project requires Java 21; the selected version is: $JAVA_VERSION"
  echo "Install Java 21, then rerun ./run-project.sh."
  exit 1
fi
echo "Using $JAVA_VERSION"

stage "Selenium: 6 browser scenarios" \
  mvn -f selenium-automation/pom.xml clean test

if [ ! -x cypress-automation/node_modules/.bin/cypress ]; then
  stage "Install Cypress dependencies" bash -c 'cd cypress-automation && npm ci'
fi
stage "Cypress: 1 browser scenario" \
  bash -c 'cd cypress-automation && if [ -n "${ELECTRON_RUN_AS_NODE:-}" ]; then env -u ELECTRON_RUN_AS_NODE npm run cy:run; else npm run cy:run; fi'

stage "JMeter: baseline profile (5 users, 100 planned samples)" \
  run_jmeter baseline
stage "JMeter: normal profile (20 users, 200 planned samples)" \
  run_jmeter normal
stage "JMeter: higher profile (50 users, 500 planned samples)" \
  run_jmeter higher

stage "Refresh HTML reports and website copies" node tools/postprocess_reports.js

printf '\n\n========== RUN SUMMARY ==========\n'
for result in "${RESULTS[@]}"; do
  printf '%s\n' "$result"
done
printf '\nOpen the Selenium report: %s/reports/extent/ExtentReport.html\n' "$ROOT"
printf 'Open JMeter reports:     %s/reports/jmeter/html/{baseline,normal,higher}/index.html\n' "$ROOT"
printf 'Screenshots:              %s/screenshots/\n' "$ROOT"
printf 'Execution log:            %s/logs/selenium-execution.log\n' "$ROOT"
printf 'WebGoat:                  http://127.0.0.1:8090/WebGoat/\n'

if [ "$FAILED" -ne 0 ]; then
  echo "One or more checks failed. Open the relevant report/log above for details."
  exit 1
fi
echo "All configured local test groups completed successfully."
