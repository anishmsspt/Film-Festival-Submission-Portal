package edu.sst.filmfestivalsubmissionportal.service;

import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Package-private utility for trimming and deduplicating tags consistently across services.
 */
final class TagNormalizer {

    private TagNormalizer() {
    }

    static Set<String> normalizeTags(Collection<String> rawTags) {
        Set<String> normalized = new LinkedHashSet<>();
        if (rawTags == null) {
            return normalized;
        }
        Set<String> seenLowercase = new HashSet<>();
        for (String raw : rawTags) {
            if (raw == null) {
                continue;
            }
            String trimmed = raw.trim();
            if (!trimmed.isEmpty() && seenLowercase.add(trimmed.toLowerCase(Locale.ROOT))) {
                normalized.add(trimmed);
            }
        }
        return normalized;
    }
}
