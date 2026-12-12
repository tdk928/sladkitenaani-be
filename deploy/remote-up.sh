#!/bin/sh
set -eu
cd "$(dirname "$0")"

if [ ! -f .env ]; then
  echo "Липсва .env в $(pwd). Попълни го преди първото пускане."
  exit 1
fi

for key in POSTGRES_DB POSTGRES_USER POSTGRES_PASSWORD JWT_SECRET ADMIN_EMAIL ADMIN_PASSWORD; do
  value=$(grep -E "^${key}=" .env | head -n 1 | cut -d= -f2- | tr -d '\r')
  if [ -z "$value" ]; then
    echo "В .env липсва стойност за ${key}."
    exit 1
  fi
done

sudo docker compose up -d --build --remove-orphans
