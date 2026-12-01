#!/bin/bash
set -eu

for database in customers inventory orders; do
    case "$database" in
        customers) password="$CUSTOMER_DB_PASSWORD" ;;
        inventory) password="$INVENTORY_DB_PASSWORD" ;;
        orders) password="$ORDER_DB_PASSWORD" ;;
    esac

    if [[ ! "$password" =~ ^[a-zA-Z0-9_-]+$ ]]; then
        echo "Mot de passe invalide pour $database. Caractères admis : a-z A-Z 0-9 _ -" >&2
        exit 1
    fi

    mysql --protocol=socket -uroot -p"$MYSQL_ROOT_PASSWORD" <<SQL
CREATE DATABASE IF NOT EXISTS \`$database\`;
CREATE USER IF NOT EXISTS '$database'@'%' IDENTIFIED BY '$password';
GRANT ALL PRIVILEGES ON \`$database\`.* TO '$database'@'%';
SQL
done
