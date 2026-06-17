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

import org.slf4j.MDC;
import team.syndicate.utils.StringUtils;

import java.util.Collections;
import java.util.Deque;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

public class NDC2 {

    private static final String DEFAULT_PREFIX_KEY = "prefix";
    private static final String LEFT_BRACKET = "[";
    private static final String RIGHT_BRACKET = "]";
    private static final ThreadLocal<Deque<String[]>> PREFIX_DEQUE = new ThreadLocal<>();

    public static void push(String tag) {
        pushToKey(tag);
    }

    public static void push(String... tags) {
        pushToKey(tags);
    }

    public static String pop() {
        return popFromKey();
    }

    public static String[] getPrefixArray() {
        Deque<String[]> prefixDeque = getPrefixDeque();
        List<String> tags = new LinkedList<>();
        Iterator<String[]> iterator = prefixDeque.descendingIterator();
        while (iterator.hasNext()) {
            String[] currentTags = iterator.next();
            Collections.addAll(tags, currentTags);
        }
        return tags.toArray(new String[0]);
    }

    static String get() {
        // yes, we know that is strongly not recommended to use this method directly,
        // but more likely this recommendation concerns some kind of Logger implementation.
        // in our use case, it is necessary to get full NDC message of current thread
        // and pass it to new thread or over the rabbit
        return MDC.get(DEFAULT_PREFIX_KEY);
    }

    protected static void clear() {
        MDC.remove(DEFAULT_PREFIX_KEY);
        PREFIX_DEQUE.remove();
    }

    private static void pushToKey(String tag) {
        getPrefixDeque().push(new String[]{tag});

        String currentPrefix = MDC.get(DEFAULT_PREFIX_KEY);
        MDC.put(DEFAULT_PREFIX_KEY, currentPrefix == null ? getPrefix(tag) : currentPrefix + getPrefix(tag));
    }

    private static void pushToKey(String... tags) {
        getPrefixDeque().push(tags);

        String currentPrefix = MDC.get(DEFAULT_PREFIX_KEY);
        MDC.put(DEFAULT_PREFIX_KEY, currentPrefix == null ? getPrefix(tags) : currentPrefix + getPrefix(tags));
    }

    private static String popFromKey() {
        String currentPrefix = MDC.get(DEFAULT_PREFIX_KEY);
        if (StringUtils.isNotBlank(currentPrefix)) {
            String[] tags = getPrefixDeque().pop();
            String prefix = currentPrefix.replace(getPrefix(tags), "");
            MDC.put(DEFAULT_PREFIX_KEY, prefix);
        }
        return MDC.get(DEFAULT_PREFIX_KEY);
    }

    private static String getPrefix(String... tags) {
        StringBuilder prefix = new StringBuilder();
        for (String tag : tags) {
            prefix.append(LEFT_BRACKET).append(tag).append(RIGHT_BRACKET);
        }
        return prefix.toString();
    }

    private static Deque<String[]> getPrefixDeque() {
        Deque<String[]> deque = PREFIX_DEQUE.get();
        if (deque == null) {
            deque = new LinkedList<>();
            PREFIX_DEQUE.set(deque);
        }
        return deque;
    }

    private NDC2() {
        throw new UnsupportedOperationException("Instantiation is forbidden.");
    }
}
