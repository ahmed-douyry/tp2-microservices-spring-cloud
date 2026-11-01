#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p .run
for service in discovery-service config-service customer-service inventory-service billing-service gateway-service; do
 if [[ -f ".run/$service.pid" ]] && kill -0 "$(cat ".run/$service.pid")" 2>/dev/null; then
  echo "$service fonctionne déjà"; continue
 fi
 args=()
 if [[ "$service" == gateway-service ]]; then args+=("--spring.profiles.active=${GATEWAY_PROFILE:-dynamic}"); fi
 java -Xms32m -Xmx160m -XX:+UseSerialGC -jar "$service/target/$service-1.0.0-SNAPSHOT.jar" "${args[@]}" > ".run/$service.log" 2>&1 &
 echo $! > ".run/$service.pid"
 port=8761
 case "$service" in config-service) port=9999;; customer-service) port=8081;; inventory-service) port=8082;; billing-service) port=8083;; gateway-service) port=8888;; esac
 ready=false
 for attempt in {1..90}; do
  if curl --max-time 3 -fsS "http://localhost:$port/actuator/health" >/dev/null 2>&1; then ready=true; break; fi
  sleep 1
 done
 if [[ "$ready" != true ]]; then echo "Échec de $service : consulter .run/$service.log"; exit 1; fi
 echo "$service prêt sur $port"
done
