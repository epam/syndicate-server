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

package team.syndicate.reporting.config;

import freemarker.core.Environment;
import freemarker.template.SimpleScalar;
import freemarker.template.TemplateMethodModelEx;
import freemarker.template.TemplateModelException;
import io.awspring.cloud.sqs.config.SqsMessageListenerContainerFactory;
import org.apache.commons.text.StringEscapeUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import team.syndicate.reporting.client.IReportingParentProvider;
import team.syndicate.reporting.client.impl.AwsSqsClientProvider;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.PropertyResourceBundle;
import java.util.ResourceBundle;

@Configuration
@PropertySource("classpath:reporting.properties")
@ComponentScan("team.syndicate.reporting")
public class ReportingConfiguration {

    @Bean("reportingSqsListenerFactory")
    public SqsMessageListenerContainerFactory<Object> reportingSqsListenerFactory(
            IReportingParentProvider reportingParentProvider,
            AwsSqsClientProvider provider) {
        SqsMessageListenerContainerFactory<Object> factory = new SqsMessageListenerContainerFactory<>();
        factory.setSqsAsyncClient(provider.getClient(reportingParentProvider.getParent()));
        return factory;
    }

    @Bean("unescapeJava")
    public TemplateMethodModelEx unescapeJava() {
        return (args) -> {
            String s = args.isEmpty() ? "" : String.valueOf(args.getFirst());
            return new SimpleScalar(
                    StringEscapeUtils.unescapeJava(s)
            );
        };
    }

    @Bean("resourceBundle")
    public TemplateMethodModelEx resourceBundle() {
        return (args) -> {
            if (args.isEmpty()) {
                throw new TemplateModelException("Usage: resourceBundle(baseName [, locale])");
            }
            String baseName = String.valueOf(args.get(0));
            Locale locale = (args.size() >= 2)
                    ? toLocale(args.get(1))
                    : Environment.getCurrentEnvironment().getLocale();
            return ResourceBundle.getBundle(baseName, locale, new UTF8Control());
        };
    }

    private static Locale toLocale(Object o) {
        if (o instanceof Locale l) {
            return l;
        }
        String s = String.valueOf(o).trim();
        if (s.contains("-")) {
            s = s.replace('-', '_');
        }
        String[] p = s.split("_", 3);
        return switch (p.length) {
            case 1 -> Locale.of(p[0]);
            case 2 -> Locale.of(p[0], p[1]);
            default -> Locale.of(p[0], p[1], p[2]);
        };
    }

    // UTF-8 uploader for .properties (ISO-8859-1 - by default)
    private static class UTF8Control extends ResourceBundle.Control {
        @Override
        public ResourceBundle newBundle(
                String baseName, Locale locale, String format, ClassLoader loader, boolean reload
        ) throws IOException {
            String bundleName = toBundleName(baseName, locale);
            String resourceName = toResourceName(bundleName, "properties");
            try (var is = loader.getResourceAsStream(resourceName)) {
                if (is == null) return null;
                try (var reader = new InputStreamReader(is, StandardCharsets.UTF_8)) {
                    return new PropertyResourceBundle(reader);
                }
            }
        }
    }
}
