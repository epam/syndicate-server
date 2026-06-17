.DEFAULT_GOAL := help
.PHONY: help $(MAKECMDGOALS)
include .env

define COMPOSE_BUILD
docker compose $(1) build --no-cache --parallel --force-rm --compress $(2)
endef

# ========== DOCKER TASKS =======================

start:
	docker compose down
	@echo "Starting infrastructure services (vault, minio, rabbitmq, redis)..."
	docker compose -f docker-compose.yml up -d vault minio rabbitmq redis
	@echo "Waiting for Vault to be ready..."
	@timeout=60; counter=0; \
	until docker exec $(COMPOSE_PROJECT_NAME)-vault-1 vault status 2>&1 | grep -q "Initialized"; do \
		sleep 2; \
		counter=$$((counter + 2)); \
		if [ $$counter -ge $$timeout ]; then \
			echo "Timeout waiting for Vault to start"; \
			exit 1; \
		fi; \
	done
	@echo "Unsealing Vault..."
	docker exec $(COMPOSE_PROJECT_NAME)-vault-1 vault operator unseal $(VAULT_KEY)
	@echo "Vault unsealed successfully. Starting application services..."
	docker compose -f docker-compose.yml -f docker-compose.admin.yml -f docker-compose.edu.yml up -d
	@echo "All services started successfully!"

start-admin: ##@dev Start only admin containers
	docker compose -f docker-compose.yml -f docker-compose.edu.yml -f docker-compose.admin.yml up -d modular-admin modular-cli-python

start-monitoring: ##@dev Start only monitoring containers
	docker compose -f docker-compose.yml -f docker-compose.admin.yml -f docker-compose.monitoring.yml  up -d prometheus grafana

stop:
	docker compose -f docker-compose.yml -f docker-compose.admin.yml -f docker-compose.edu.yml down --remove-orphans

build: ##@build Build all artifacts
	docker volume rm -f $(COMPOSE_PROJECT_NAME)_artifacts-data $(COMPOSE_PROJECT_NAME)_terraform-artifacts-data
	$(call COMPOSE_BUILD,-f docker-compose.yml -f docker-compose.edu.yml -f docker-compose.admin.yml)

unseal-vault: ##@vault Unseal the Vault
	@docker exec $(COMPOSE_PROJECT_NAME)-vault-1 vault operator unseal $(VAULT_KEY)

build-admin: ##@admin Build Admin artifacts
	$(call COMPOSE_BUILD,-f docker-compose.yml -f docker-compose.edu.yml -f docker-compose.admin.yml, modular-admin modular-cli-python)

use-modular-admin: ##@admin Log in to m3modular admin container
	docker compose -f docker-compose.admin.yml -f docker-compose.yml exec modular-admin bash

use-modular-cli: ##@admin Log in to m3modular cli container
	docker compose -f docker-compose.admin.yml -f docker-compose.yml exec modular-cli-python bash

start-edu: ##@dev Start only edu container
	docker compose -f docker-compose.yml -f docker-compose.edu.yml up -d syndicate-edu

build-edu: ##@build Build edu artifacts
	docker volume rm -f artifacts-edu-data
	$(call COMPOSE_BUILD,-f docker-compose.yml -f docker-compose.edu.yml,syndicate-edu)

get-logs:
	@if [ -z "$(filter-out $@,$(MAKECMDGOALS))" ]; then \
	  echo "Error: Container name required. Usage: make get-logs <container_name>"; \
	  false; \
	else \
	  journalctl -e --no-pager CONTAINER_NAME=$(filter-out $@,$(MAKECMDGOALS)); \
	fi

docker-prune: ##@dev Prune docker unused resources (images, build cache)
	docker image prune -f
	docker builder prune -f
