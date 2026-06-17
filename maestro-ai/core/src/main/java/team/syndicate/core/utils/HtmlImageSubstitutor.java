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

package team.syndicate.core.utils;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import team.syndicate.core.model.ImageAttachment;

import java.util.List;
import java.util.function.Supplier;

/**
 * @author Serhii Akhmetshin
 * Created: 06/08/2025
 */
public class HtmlImageSubstitutor {
    public static String substituteImages(String source, List<ImageAttachment> images) {
        if (source == null || source.isEmpty() || images == null || images.isEmpty()) {
            return source;
        }

        Document doc = Jsoup.parse(source);

        for (Element imgEl : doc.select("img")) {
            ImageAttachment match = findAttachmentForElement(imgEl, images);
            if (match == null || match.getContent() == null) {
                continue;
            }

            String dataUrl = ChatUtils.convertImageToDataUrl(match.getContent(), match.getContentType());
            imgEl.attr("src", dataUrl);
        }

        return doc.body().html();
    }

    private static ImageAttachment findAttachmentForElement(Element imgEl, List<ImageAttachment> all) {

        String idAttr = trim(imgEl.id());
        String src = trim(imgEl.attr("src"));
        for (ImageAttachment cand : all) {
            if (isCand(cand::getFileName, idAttr, src)) {
                return cand;
            }
            if (isCand(cand::getContentId, idAttr, src)) {
                return cand;
            }
        }

        return null;
    }

    private static boolean isCand(Supplier<String> supplier, String idAttr, String src) {
        String key = supplier.get();
        if (key == null) {
            return false;
        }

        if (!idAttr.isEmpty() && idAttr.contains(key)) {
            return true;
        }
        if (!src.isEmpty() && src.contains(key)) {
            return true;
        }
        return false;
    }

    private static String trim(String s) {
        if (s == null) {
            return "";
        }
        return s.trim();
    }
}
