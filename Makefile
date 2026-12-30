# Usa podman o docker (override: make COMPOSE="docker compose" up)
COMPOSE ?= $(shell command -v podman-compose >/dev/null 2>&1 && echo podman-compose || echo docker compose)

export DB_USER     ?= biglietteria
export DB_PASSWORD ?= biglietteria
export DB_PORT     ?= 5432
export DB_URL      ?= jdbc:postgresql://localhost:$(DB_PORT)/ticketing

.PHONY: up down reset psql run build test
up:      ## avvia PostgreSQL (schema + dati demo al primo avvio)
	$(COMPOSE) up -d db
down:    ## ferma il database (i dati restano nel volume)
	$(COMPOSE) down
reset:   ## cancella il volume e ricrea il database da zero
	$(COMPOSE) down -v && $(COMPOSE) up -d db
psql:    ## shell SQL
	$(COMPOSE) exec db psql -U $(DB_USER) ticketing
build:
	mvn -q package
run: up  ## avvia l'app Swing contro il DB nel container
	mvn -q compile exec:java
test: up  ## esegue i test (servono il DB e le variabili qui sopra)
	mvn -q verify
