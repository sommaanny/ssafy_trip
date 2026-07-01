#!/usr/bin/env bash
set -Eeuo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
COMPOSE_FILE="${COMPOSE_FILE:-docker-compose.yml}"
DEFAULT_SERVICES=(backend frontend)
ALL_SERVICES=(mysql backend frontend)

compose() {
  docker compose -f "$ROOT_DIR/$COMPOSE_FILE" "$@"
}

usage() {
  cat <<'EOF'
Usage:
  ./scripts/docker.sh <command> [service...]

Commands:
  start [service...]      Build and start services. Defaults to backend frontend.
  start-all               Build and start mysql backend frontend.
  stop [service...]       Stop services. Defaults to backend frontend.
  restart [service...]    Restart services. Defaults to backend frontend.
  rebuild [service...]    Rebuild and recreate services. Defaults to backend frontend.
  logs [service...]       Follow logs. Defaults to backend frontend.
  ps                      Show container status.
  health                  Check backend and frontend endpoints.
  down                    Stop and remove compose containers.
  reset                   Stop containers and remove volumes.

Examples:
  ./scripts/docker.sh start
  ./scripts/docker.sh logs backend
  ./scripts/docker.sh restart frontend
  ./scripts/docker.sh start-all
EOF
}

services_or_default() {
  if [[ "$#" -gt 0 ]]; then
    printf '%s\n' "$@"
  else
    printf '%s\n' "${DEFAULT_SERVICES[@]}"
  fi
}

require_docker() {
  if ! command -v docker >/dev/null 2>&1; then
    echo "docker command not found" >&2
    exit 1
  fi
}

check_health() {
  local failed=0

  if curl -fsS http://localhost:8081/actuator/health >/dev/null; then
    echo "backend: healthy (http://localhost:8081)"
  else
    echo "backend: unavailable (http://localhost:8081)" >&2
    failed=1
  fi

  if curl -fsSI http://localhost:5173 >/dev/null; then
    echo "frontend: healthy (http://localhost:5173)"
  else
    echo "frontend: unavailable (http://localhost:5173)" >&2
    failed=1
  fi

  return "$failed"
}

main() {
  require_docker

  local command="${1:-help}"
  local services=()
  shift || true

  case "$command" in
    start)
      mapfile -t services < <(services_or_default "$@")
      compose up -d --build "${services[@]}"
      ;;
    start-all)
      compose up -d --build "${ALL_SERVICES[@]}"
      ;;
    stop)
      mapfile -t services < <(services_or_default "$@")
      compose stop "${services[@]}"
      ;;
    restart)
      mapfile -t services < <(services_or_default "$@")
      compose restart "${services[@]}"
      ;;
    rebuild)
      mapfile -t services < <(services_or_default "$@")
      compose up -d --build --force-recreate "${services[@]}"
      ;;
    logs)
      mapfile -t services < <(services_or_default "$@")
      compose logs -f --tail=200 "${services[@]}"
      ;;
    ps|status)
      compose ps
      ;;
    health)
      check_health
      ;;
    down)
      compose down --remove-orphans
      ;;
    reset)
      compose down --volumes --remove-orphans
      ;;
    help|-h|--help)
      usage
      ;;
    *)
      echo "Unknown command: $command" >&2
      usage >&2
      exit 1
      ;;
  esac
}

main "$@"
