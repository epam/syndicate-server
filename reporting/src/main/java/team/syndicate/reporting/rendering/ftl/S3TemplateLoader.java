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

package team.syndicate.reporting.rendering.ftl;

import freemarker.cache.TemplateLoader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.reporting.storage.IMailTemplateFileManager;
import team.syndicate.reporting.util.TemplatePathUtils;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;

@Component
public class S3TemplateLoader implements TemplateLoader {

    private final IMailTemplateFileManager fileManager;

    @Autowired
    public S3TemplateLoader(IMailTemplateFileManager fileManager) {
        this.fileManager = fileManager;
    }

    @Override
    public Object findTemplateSource(final String name) throws IOException {
        final String normalizedName = TemplatePathUtils.normalizeTemplateFullName(name);
        return fileManager.getFileStream(normalizedName);
    }

    @Override
    public long getLastModified(final Object templateSource) {
        return fileManager.getLastModified((InputStream) templateSource);
    }

    @Override
    public Reader getReader(final Object templateSource, final String encoding) throws IOException {
        return fileManager.getFileReader((InputStream) templateSource, encoding);
    }

    @Override
    public void closeTemplateSource(final Object templateSource) throws IOException {
        fileManager.closeTemplateSource(templateSource);
    }
}
