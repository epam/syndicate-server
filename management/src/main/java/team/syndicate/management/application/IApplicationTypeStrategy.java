/*
 * Copyright 2026 EPAM Systems.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package team.syndicate.management.application;

import team.syndicate.entity.application.AddApplicationParams;
import team.syndicate.entity.application.SavedSecretData;
import team.syndicate.entity.db.application.Application;
import team.syndicate.entity.db.application.ApplicationType;
import team.syndicate.entity.application.ValidatedSecret;

public interface IApplicationTypeStrategy {

    ApplicationType supportedType();

    /**
     * Validates the secret in params (e.g. cert connectivity, token acquisition).
     * Returns a parsed/validated representation to avoid re-decoding downstream.
     */
    ValidatedSecret validate(AddApplicationParams params);

    SavedSecretData saveSecret(Application application, AddApplicationParams params, ValidatedSecret validatedSecret);

}
