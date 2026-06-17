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

package team.syndicate.utils;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.ValidationException;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import java.util.Set;

public final class ValidationUtils {

    private static final ValidatorFactory VALIDATOR_FACTORY = Validation.byDefaultProvider()
            .configure()
            .addProperty("hibernate.validator.fail_fast", "true") // Enable fail-fast validation
            .buildValidatorFactory();
    private static final Validator VALIDATOR = VALIDATOR_FACTORY.getValidator();

    /**
     * Validates the given object and throws an exception if validation fails.
     *
     * @param object the object to validate
     * @param <T>    the type of the object
     * @throws ValidationException if validation fails
     */
    public static <T> void validate(final T object) {
        // This will stop validation as soon as the first error is encountered
        final Set<ConstraintViolation<T>> violations = VALIDATOR.validate(object);
        if (!violations.isEmpty()) {
            final ConstraintViolation<T> firstViolation = violations.iterator().next();
            final String message = firstViolation.getMessage();
            throw new ValidationException(message);
        }
    }

    private ValidationUtils() {
        throw new UnsupportedOperationException("Class is not designed for instantiation");
    }
}
