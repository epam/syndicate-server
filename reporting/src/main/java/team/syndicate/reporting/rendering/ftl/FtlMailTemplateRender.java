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
import freemarker.core.ParseException;
import freemarker.core.TemplateClassResolver;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import freemarker.template.TemplateMethodModelEx;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import team.syndicate.reporting.exception.TemplateRenderingException;
import team.syndicate.reporting.exception.TemplateValidationException;
import team.syndicate.reporting.rendering.IMailTemplateRender;
import team.syndicate.reporting.util.TemplatePathUtils;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.Writer;
import java.util.Map;

@Component
public class FtlMailTemplateRender implements IMailTemplateRender {

    private final Configuration configuration;

    @Autowired
    public FtlMailTemplateRender(TemplateLoader templateLoader, Map<String, TemplateMethodModelEx> customMethods) {
        this.configuration = new Configuration(Configuration.VERSION_2_3_32);
        configuration.setTemplateLoader(templateLoader);
        configuration.setLocalizedLookup(false);
        // Prevent template injection: restrict class instantiation inside templates
        configuration.setNewBuiltinClassResolver(TemplateClassResolver.SAFER_RESOLVER);
        customMethods.forEach(configuration::setSharedVariable);
    }

    @Override
    public String doRender(final String templateOwner, final String notificationId, final Object dataModel) {
        try (final Writer writer = new StringWriter()) {
            final String templateName = TemplatePathUtils.getTemplateFullName(templateOwner, notificationId);
            final Template template = configuration.getTemplate(templateName);
            template.process(dataModel, writer);
            writer.flush();
            return writer.toString();
        } catch (IOException | TemplateException e) {
            throw new TemplateRenderingException(e.getMessage(), e);
        }
    }

    @Override
    public void validate(final String templateOwner, final String notificationId, final String templateContent) {
        final String templateName = TemplatePathUtils.getTemplateFullName(templateOwner, notificationId);
        try (final Reader templateContentReader = new StringReader(templateContent)) {
            new Template(templateName, templateContentReader, configuration);
        } catch (ParseException e) {
            throw new TemplateValidationException(String.format("Syntax error in template : line %d, column %d",
                    e.getLineNumber(), e.getColumnNumber()));
        } catch (Exception e) {
            throw new TemplateValidationException("Unexpected error during template validation: " + e.getMessage());
        }
    }
}
