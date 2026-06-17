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

package team.syndicate.core.model;

/**
 * @author Serhii Akhmetshin
 * Created: 31/03/2025
 */
public class RagContextSetting {
    private int topK;
    private double similarityThreshold;
    private RagContextMode contextMode;
    private boolean enabled;
    private boolean imageProcessingEnabled;
    private RagOldDocumentPolicy oldDocumentPolicy;

    public boolean isImageProcessingEnabled() {
        return imageProcessingEnabled;
    }

    public void setImageProcessingEnabled(boolean imageProcessingEnabled) {
        this.imageProcessingEnabled = imageProcessingEnabled;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public RagOldDocumentPolicy getOldDocumentPolicy() {
        return oldDocumentPolicy;
    }

    public void setOldDocumentPolicy(RagOldDocumentPolicy oldDocumentPolicy) {
        this.oldDocumentPolicy = oldDocumentPolicy;
    }

    public int getTopK() {
        return topK;
    }

    public void setTopK(int topK) {
        this.topK = topK;
    }

    public double getSimilarityThreshold() {
        return similarityThreshold;
    }

    public void setSimilarityThreshold(double similarityThreshold) {
        this.similarityThreshold = similarityThreshold;
    }

    public RagContextMode getContextMode() {
        return contextMode;
    }

    public void setContextMode(RagContextMode contextMode) {
        this.contextMode = contextMode;
    }

    public enum RagContextMode {
        FLAT_CONTEXT, HIERARCHICAL_CONTEXT;
    }

    public enum RagOldDocumentPolicy {
        DROP_OLD_ON_UPDATE, NO_ACTION;
    }
}
