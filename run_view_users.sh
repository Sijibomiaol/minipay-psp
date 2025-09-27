#!/bin/bash

# Script to view all users in the MiniPay database
# Make sure PostgreSQL is running and accessible

# Load environment variables from .env file if it exists
if [ -f .env ]; then
  export $(cat .env | xargs)
fi

DB_USER=${DB_USER:-minipay}
DB_NAME=${DB_NAME:-minipay}
DB_HOST=${DB_HOST:-localhost}
DB_PORT=${DB_PORT:-5432}

echo "Connecting to PostgreSQL database: $DB_NAME on $DB_HOST:$DB_PORT as user $DB_USER"
PGPASSWORD=$DB_PASS psql -h $DB_HOST -p $DB_PORT -U $DB_USER -d $DB_NAME -f view_users.sql