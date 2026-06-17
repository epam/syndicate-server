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

#Params:
# $1 - The size of swap file. Ex: 1G
# $2 - The swappiness value. Ex: 65, default: 60
# $3 - The vfs_cache_pressure value. Ex: 99, default: 100
function add_swap_file() {
  local file_size="$1"
  local swappiness="${2:-60}"
  local vfs_cache_pressure_value="${3:-100}"

  # "=======================Creating a Swap file================"
  fallocate -l "${file_size}" /swapfile
  chmod 600 /swapfile
  mkswap /swapfile
  swapon /swapfile
  cp /etc/fstab /etc/fstab.bak
  echo '/swapfile none swap sw 0 0' | sudo tee -a /etc/fstab
  sysctl vm.swappiness="${swappiness}"
  sysctl vm.vfs_cache_pressure="${vfs_cache_pressure_value}"
}


ECR_REPOSITORY="323549576358.dkr.ecr.eu-central-1.amazonaws.com"
SYNDICATE_WORKING_DIR=${SYNDICATE_WORKING_DIR:-/home/syndicate}

#----Install pre-requisites-----
exec &> >(tee -a "sndk-init-$(date +'%d.%m.%Y').log")

sed -i "/#\$nrconf{restart} = 'i';/s/.*/\$nrconf{restart} = 'a';/" /etc/needrestart/needrestart.conf
sed -i "s/#\$nrconf{kernelhints} = -1;/\$nrconf{kernelhints} = -1;/g" /etc/needrestart/needrestart.conf

#---- Add swap ------
add_swap_file 2G 10

# TODO update and add symlink
#--- Install mc -----
curl https://dl.min.io/client/mc/release/linux-amd64/mc --create-dirs -o $SYNDICATE_WORKING_DIR/minio-binaries/mc
chmod +x $SYNDICATE_WORKING_DIR/minio-binaries/mc

#---- Download bundle ----
# TODO paste downloading script
# aws s3 sync s3://mstr-dev2-sndk-opensource-config/ $SYNDICATE_WORKING_DIR/components --region eu-west-1

aws ecr get-login-password --region eu-central-1 | docker login --username AWS --password-stdin $ECR_REPOSITORY
docker pull $ECR_REPOSITORY/syndicate-server-modular-api:latest
docker pull $ECR_REPOSITORY/syndicate-server-modular-cli:latest
