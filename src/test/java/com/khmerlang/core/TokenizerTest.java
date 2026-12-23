package com.khmerlang.core;

import junit.framework.TestCase;
import org.elasticsearch.analysis.KhmerlangConfig;
import org.elasticsearch.common.settings.Settings;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class TokenizerTest extends TestCase {

    public void testSegmentFromSeveralThreads() throws Exception {
        KhmerlangConfig config = new KhmerlangConfig(Settings.EMPTY);
        Tokenizer tokenizer = Tokenizer.getInstance(config.dictPath);
        String[] texts = {"អ្នកចេះនិយាយភាសាខ្មែរទេ", "ខ្ញុំស្រលាញ់កម្ពុជា", "១២៣៤ ភាសាខ្មែរ 1234"};
        String[] expected = new String[texts.length];
        for (int i = 0; i < texts.length; i++) {
            expected[i] = describe(tokenizer.segment(texts[i], config));
        }

        ExecutorService threads = Executors.newFixedThreadPool(8);
        try {
            List<Future<String>> results = new ArrayList<>();
            for (int i = 0; i < 6000; i++) {
                String text = texts[i % texts.length];
                results.add(threads.submit(() -> describe(tokenizer.segment(text, config))));
            }
            for (int i = 0; i < results.size(); i++) {
                assertEquals(expected[i % texts.length], results.get(i).get());
            }
        } finally {
            threads.shutdownNow();
        }
    }

    private static String describe(List<Token> tokens) {
        StringBuilder result = new StringBuilder();
        for (Token token : tokens) {
            result.append(token.getText()).append('@').append(token.getPos()).append('-').append(token.getEndPos()).append(' ');
        }
        return result.toString();
    }
}
