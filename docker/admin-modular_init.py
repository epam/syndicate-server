from os import path, getenv

import json

mongo_uris_str = json.dumps({
    "main": getenv("M3ADMIN_MONGO_URI"),
    "secondary": getenv("M3ADMIN_MONGO_URI_SECONDARY")
})

mongo_table_mapping_str = json.dumps({
    "secondary": ["Customers", "Tenants", "Parents", "Applications"]
})

POLICY_CONF_PATH = path.join(getenv("M3ADMIN_CONF"), "m3admin_policy.json")
SDCT_ALIASES_CONF_PATH = path.join(getenv("M3ADMIN_CONF"), "m3admin_aliases.conf")
M3_CONF_PATH = path.join(getenv("M3ADMIN_CONF"), "m3admin.conf")
WEB_CONF_PATH =  path.join(getenv("M3ADMIN_CONF"), "m3-modular-admin/modular_api/.env")

M3_CONF_CONTENT = f"""rabbit_connection_url=amqp://{getenv("RABBITMQ_USERNAME")}:{getenv("RABBITMQ_PASSWORD")}@{getenv("RABBITMQ_HOST")}:{getenv("RABBITMQ_PORT")}/{getenv("RABBITMQ_VHOST")}
rabbit_request_queue={getenv("RABBITMQ_ADMIN_SYNC_QUEUE")}
rabbit_response_queue={getenv("M3_RABBIT_RESPONSE_QUEUE")}
rabbit_audit_queue={getenv("M3_RABBIT_AUDIT_QUEUE")}
rabbit_timeout={getenv("M3_RABBIT_TIMEOUT")}
m3admin_bucket=m3-deployment-bundle-repo
dry_run=False
debug_mode=False
api_mode=True
api_mode_handler_invocation=True
check_relevance=False
send_audit=False
stand_alone_audit=False
report_bucket=m3admin-temp-bucket

maestro_user=SYSTEM
sdk_access_key={getenv("M3_ADMIN_SDK_ACCESS_KEY")}
sdk_secret_key={getenv("M3_ADMIN_SDK_SECRET_KEY")}

deploy_target_bucket=admin_bucket
region=eu-central-1
account_id={getenv("HOME_ACCOUNT_ID")}
use_remote_tenant_config=true
build_projects_mapping=mvn:/
resources_suffix={getenv("RESOURCE_SUFFIX")}
resources_prefix={getenv("RESOURCE_PREIX")}
project_path=/source/m3admin

mode=onprem
mongo_uris={mongo_uris_str}
mongo_table_mapping={mongo_table_mapping_str}
onprem_vault_uri=vault://:{getenv("VAULT_TOKEN")}@{getenv("VAULT_HOST")}:{getenv("VAULT_PORT")}/
onprem_minio_uri=minio://{getenv("AWS_ACCESSKEY")}:{getenv("AWS_SECRETKEY")}@{getenv("S3_HOST")}:{getenv("S3_PORT")}/minio/login
CUSTOM_VAULT_POINT=kv
"""

M3_ADMIN_POLICY = r"""[{
    "Effect": "Allow",
    "Module": "*",
    "Resources": ["*"]
  }]
"""

M3_ADMIN_ALIASES = r"""public_s3_content_bucket=public-s3-content
"""

WEB_ADMIN_CONFIG = f"""
MODULAR_API_SECRET_KEY={getenv("M3_MODULAR_ADMIN_PASSPHRASE")}
MODULAR_API_MODE=onprem
MODULAR_API_CALLS_PER_SECOND_LIMIT=10
MODULAR_API_MIN_CLI_VERSION=2.0.0
MODULAR_API_ENABLE_PRIVATE_MODE=false

# logs configuration
MODULAR_API_SERVER_LOG_LEVEL=DEBUG
MODULAR_API_CLI_LOG_LEVEL=DEBUG
MODULAR_API_LOG_PATH="/var/log/.modular_api/root/"

# mongo db configuration, for onprem/private api mode
MODULAR_API_MONGO_URI={getenv("modular_mongo_uri")}
MODULAR_API_MONGO_DATABASE={getenv("modular_mongo_db_name")}
MODULAR_API_RATE_LIMITS_MONGO_DATABASE={getenv("modular_mongo_db_name")}
MODULAR_CLI_VAULT_TOKEN={getenv("VAULT_TOKEN")}
MODULAR_CLI_VAULT_ADDR=http://vault:8200
"""


def write_file(name, content):
    with open(name, "w") as file:
        file.write(content)


write_file(M3_CONF_PATH, M3_CONF_CONTENT)
write_file(SDCT_ALIASES_CONF_PATH, M3_ADMIN_ALIASES)
write_file(WEB_CONF_PATH, WEB_ADMIN_CONFIG)
write_file(POLICY_CONF_PATH, M3_ADMIN_POLICY)
