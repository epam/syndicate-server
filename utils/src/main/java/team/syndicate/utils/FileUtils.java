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

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

public final class FileUtils {

    private FileUtils() {
        throw new UnsupportedOperationException("Class is not designed for an instantiation");
    }

    public static boolean clearDirectory(final Path directoryPath) {
        try (Stream<Path> walk = Files.walk(directoryPath)) {
            return walk.sorted(Comparator.reverseOrder())
                    .allMatch(FileUtils::deleteFile);
        } catch (Exception e) {
            return false;
        }
    }

    private static boolean deleteFile(final Path filePath) {
        try {
            return filePath.toFile().delete();
        } catch (Exception e) {
            return false;
        }
    }
}
