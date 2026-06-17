#!/bin/bash

#
# Copyright 2026 EPAM Systems.
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#     http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.
#

function generate_secret() {
    RANDOM_STR=$(head /dev/urandom | LC_ALL=C tr -dc A-Za-z0-9 | head -c $1)
    echo $RANDOM_STR
}

exec &> >(tee -a "preconfig-$(date +'%d.%m.%Y').log")

SYNDICATE_WORKING_DIR=${SYNDICATE_WORKING_DIR:-/home/syndicate}

S3_ACCESSKEY=$(generate_secret 16)
S3_SECRETKEY=$(generate_secret 32)
SDK_ACCESS_KEY=$(generate_secret 16)
SERVER_SDK_ACCESS_KEY=$(generate_secret 16)
TERRAFORM_SDK_ACCESS_KEY=$(generate_secret 16)
SDK_SECRET_KEY=$(generate_secret 32)
SERVER_SDK_SECRET_KEY=$(generate_secret 32)
SERVER_SDK_SECRET_KEY=$(generate_secret 32)
TERRAFORM_SDK_SECRET_KEY=$(generate_secret 32)
TERRAFORM_SDK_SECRET_KEY=$(generate_secret 32)
RABBITMQ_PASSWORD=$(generate_secret 16)

sed -i "s/S3_ACCESSKEY=.*/S3_ACCESSKEY=$S3_ACCESSKEY/" $SYNDICATE_WORKING_DIR/components/.env $SYNDICATE_WORKING_DIR/components/backend.env
sed -i "s/S3_SECRETKEY=.*/S3_SECRETKEY=$S3_SECRETKEY/" $SYNDICATE_WORKING_DIR/components/.env $SYNDICATE_WORKING_DIR/components/backend.env
sed -i "s/AWS_ACCESSKEY=.*/AWS_ACCESSKEY=$S3_ACCESSKEY/" $SYNDICATE_WORKING_DIR/components/backend.env
sed -i "s/AWS_SECRETKEY=.*/AWS_SECRETKEY=$S3_SECRETKEY/" $SYNDICATE_WORKING_DIR/components/backend.env

sed -i "s/RABBITMQ_PASSWORD=.*/RABBITMQ_PASSWORD=$RABBITMQ_PASSWORD/" $SYNDICATE_WORKING_DIR/components/.env $SYNDICATE_WORKING_DIR/components/backend.env
sed -i "s/RABBITMQ_USERNAME=.*/RABBITMQ_USERNAME=syndicate_server/" $SYNDICATE_WORKING_DIR/components/.env $SYNDICATE_WORKING_DIR/components/backend.env
sed -i "s/MS_TEAMS_RABBIT_USER=.*/MS_TEAMS_RABBIT_USER=syndicate_server/" $SYNDICATE_WORKING_DIR/components/backend.env
sed -i "s/MS_TEAMS_RABBIT_PASSWORD=.*/MS_TEAMS_RABBIT_PASSWORD=$RABBITMQ_PASSWORD/" $SYNDICATE_WORKING_DIR/components/backend.env
sed -i "s/M3_RABBITMQ_PASSWORD=.*/M3_RABBITMQ_PASSWORD=$RABBITMQ_PASSWORD/" $SYNDICATE_WORKING_DIR/components/backend.env
sed -i "s/REDIS_USER=.*/REDIS_USER=admin/" $SYNDICATE_WORKING_DIR/components/.env $SYNDICATE_WORKING_DIR/components/backend.env

sed -i "s/REDIS_USER_PASSWORD=.*/REDIS_USER_PASSWORD=$(generate_secret 32)/" $SYNDICATE_WORKING_DIR/components/.env $SYNDICATE_WORKING_DIR/components/backend.env

sed -i "s/M3_ADMIN_SDK_ACCESS_KEY=.*/M3_ADMIN_SDK_ACCESS_KEY=$SDK_ACCESS_KEY/" $SYNDICATE_WORKING_DIR/components/backend.env
sed -i "s/SERVER_EXTENSION_ACCESS_KEY=.*/SERVER_EXTENSION_ACCESS_KEY=$SERVER_SDK_ACCESS_KEY/" $SYNDICATE_WORKING_DIR/components/backend.env
sed -i "s/M3_ADMIN_SDK_SECRET_KEY=.*/M3_ADMIN_SDK_SECRET_KEY=$SDK_SECRET_KEY/" $SYNDICATE_WORKING_DIR/components/backend.env
sed -i "s/SERVER_EXTENSION_SECRET_KEY=.*/SERVER_EXTENSION_SECRET_KEY=$SERVER_SDK_SECRET_KEY/" $SYNDICATE_WORKING_DIR/components/backend.env
sed -i "s/TERRAFORM_M3_ACCESS_KEY=.*/TERRAFORM_M3_ACCESS_KEY=$TERRAFORM_SDK_ACCESS_KEY/" $SYNDICATE_WORKING_DIR/components/backend.env
sed -i "s/TERRAFORM_M3_SECRET_KEY=.*/TERRAFORM_M3_SECRET_KEY=$TERRAFORM_SDK_SECRET_KEY/" $SYNDICATE_WORKING_DIR/components/backend.env

sed -i "s/M3_MODULAR_DEFAULT_USER_PASSWORD=.*/M3_MODULAR_DEFAULT_USER_PASSWORD=$(generate_secret 24)/" $SYNDICATE_WORKING_DIR/components/backend.env
sed -i "s/M3_MODULAR_ADMIN_PASSPHRASE=.*/M3_MODULAR_ADMIN_PASSPHRASE=$(generate_secret 16)/" $SYNDICATE_WORKING_DIR/components/backend.env

docker compose -f $SYNDICATE_WORKING_DIR/components/docker-compose.yml up -d vault minio
sleep 90
docker exec -i syndicate-vault-1 sh -c "vault operator init -key-shares=1 -key-threshold=1" > $SYNDICATE_WORKING_DIR/components/vault_init_output
VAULT_UNSEAL_KEY=$(cat $SYNDICATE_WORKING_DIR/components/vault_init_output | grep "Unseal Key" | awk -F ": " {'print $2'})
VAULT_ROOT_TOKEN=$(cat $SYNDICATE_WORKING_DIR/components/vault_init_output | grep "Initial Root Token" | awk -F ": " {'print $2'})

sed -i "s,VAULT_KEY=.*,VAULT_KEY=$VAULT_UNSEAL_KEY," $SYNDICATE_WORKING_DIR/components/.env
sed -i "s,VAULT_TOKEN=.*,VAULT_TOKEN=$VAULT_ROOT_TOKEN," $SYNDICATE_WORKING_DIR/components/backend.env $SYNDICATE_WORKING_DIR/components/.env
sed -i "s,MODULAR_CLI_VAULT_TOKEN=.*,MODULAR_CLI_VAULT_TOKEN=$VAULT_ROOT_TOKEN," $SYNDICATE_WORKING_DIR/components/backend.env
sed -i "s,M3_ONPREM_VAULT_TOKEN=.*,M3_ONPREM_VAULT_TOKEN=$VAULT_ROOT_TOKEN," $SYNDICATE_WORKING_DIR/components/backend.env

#---- Create buckets
export PATH=$PATH:$SYNDICATE_WORKING_DIR/minio-binaries/
mc alias set minio http://localhost:9000 $S3_ACCESSKEY $S3_SECRETKEY
mc mb minio/terraform-templates
mc mb minio/reporting

#---- Create vault kv engine
. $SYNDICATE_WORKING_DIR/components/backend.env
docker exec syndicate-vault-1 vault operator unseal $VAULT_KEY
docker exec syndicate-vault-1 vault login -no-print $VAULT_TOKEN
docker exec syndicate-vault-1 sh -c "vault secrets enable -path=kv kv-v2"

ls -la $SYNDICATE_WORKING_DIR/components/artifacts
cd $SYNDICATE_WORKING_DIR/components
docker compose build
make build-edu
make build-admin

make start

#---- Configure Modular API user
sleep 180
docker exec syndicate-modular-admin-1 sh -c "modular policy add --policy "m3admin-administrator" --policy_path "\${M3ADMIN_CONF}/m3admin_policy.json""
docker exec syndicate-modular-admin-1 sh -c "modular group add --group "admin" --policy m3admin-administrator"
docker exec syndicate-modular-admin-1 sh -c "modular user add --username admin --password "\${M3_MODULAR_DEFAULT_USER_PASSWORD}" --group admin"

modularcli="docker exec syndicate-modular-cli-python-1 /bin/bash -c"
$modularcli "m3admin setup --username admin --password \$M3_MODULAR_DEFAULT_USER_PASSWORD --api_path http://modular-admin:8085"
$modularcli "m3admin login"
KEY_EXPIRATION_DATE=$(date -d "+365 days" '+%Y-%m-%d')

$modularcli "m3admin environment register_sdk_key \
    --access_key \"${M3_ADMIN_SDK_ACCESS_KEY}\" \
    --secret_key \"${M3_ADMIN_SDK_SECRET_KEY}\" \
    --key_type SYSTEM --principal SYSTEM \
    --expiration "${KEY_EXPIRATION_DATE}" \
    --json"
