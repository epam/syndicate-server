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

package team.syndicate.entity.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.io.UnsupportedEncodingException;

public class MaxSizeValidator implements ConstraintValidator<MaxSize, String> {

    private int maxSize;
    private String encoding;

    @Override
    public void initialize(final MaxSize constraintAnnotation) {
        this.maxSize = constraintAnnotation.max();
        this.encoding = constraintAnnotation.encoding();
    }

    @Override
    public boolean isValid(final String value, final ConstraintValidatorContext context) {
        if (value == null) {
            return true; // Null values are considered valid (use @NotNull for null checks)
        }
        try {
            final int actualSize = value.getBytes(encoding).length;
            return actualSize <= maxSize;
        } catch (UnsupportedEncodingException e) {
            return false;
        }
    }
}
