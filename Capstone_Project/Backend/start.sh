#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
if [[ "${1:-}" != "--skip-build" ]]; then
  if command -v mvn >/dev/null 2>&1; then mvn -B clean package; else ./mvnw -B clean package; fi
fi
mkdir -p runtime/logs
pids=()
cleanup() { trap - EXIT; for p in "${pids[@]}"; do kill "$p" 2>/dev/null || true; done; wait || true; }
trap cleanup EXIT
trap 'exit 130' INT TERM
modules=(AuthService PassengerService BusService RouteService BookingService PaymentService NotificationService GatewayService)
artifacts=(auth-service passenger-service bus-service route-service booking-service payment-service notification-service gateway-service)
for i in "${!modules[@]}"; do
  jar="${modules[$i]}/target/${artifacts[$i]}-1.0.0.jar"
  [[ -f "$jar" ]] || { echo "Missing $jar; build the project first."; exit 1; }
  java -Xms32m -Xmx192m -jar "$jar" >"runtime/logs/${modules[$i]}.log" 2>&1 &
  pids+=("$!")
done
echo "Waiting for the eight applications..."
for ((i=0;i<120;i++)); do
  ready=1
  for port in {8080..8087}; do curl -fs "http://127.0.0.1:$port/health" >/dev/null 2>&1 || ready=0; done
  if [[ "$ready" == 1 ]]; then
    echo "BusRise is running: http://localhost:8080"
    echo "Press Ctrl+C to stop all services."
    wait
    exit 0
  fi
  sleep 1
done
echo "Startup timed out. Check runtime/logs/ and ensure ports 8080-8087 are free."
exit 1
