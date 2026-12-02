package org.example.contactlist.support;

import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class TestLog implements TestWatcher {

    private final List<String> entries = new ArrayList<>();

    public void step(String message) {
        entries.add(Instant.now() + "  " + message);
    }

    @Override
    public void testSuccessful(ExtensionContext context) {
        step("PASS " + context.getDisplayName());
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        step("FAIL " + context.getDisplayName() + " | "
                + cause.getClass().getSimpleName() + " | " + cause.getMessage());
    }

    public void save(Path path) throws IOException {
        Files.createDirectories(path.getParent());
        Files.write(path, entries, StandardCharsets.UTF_8);
    }
}
