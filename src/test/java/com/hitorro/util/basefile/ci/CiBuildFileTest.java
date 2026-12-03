package com.hitorro.util.basefile.ci;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

/** The CI build file must be hermetic: nothing may be written under $HOME. */
class CiBuildFileTest {

    private static final Path ROOT = Path.of("").toAbsolutePath();

    @Test
    void buildFileDoesNotTouchHome() throws Exception {
        String yaml = Files.readString(ROOT.resolve("cloudstack.build.yaml"));
        assertFalse(yaml.contains("HOME"), "cloudstack.build.yaml must not reference $HOME");
    }

    @Test
    void settingsAreCommittedInRepository() {
        assertTrue(Files.isRegularFile(ROOT.resolve(".mvn/ci-settings.xml")),
                ".mvn/ci-settings.xml must be committed to the repository");
    }

    @Test
    void everyMavenCommandUsesExplicitSettingsAndLocalRepo() throws Exception {
        String yaml = Files.readString(ROOT.resolve("cloudstack.build.yaml"));
        String[] mvnLines = Arrays.stream(yaml.split("\n"))
                .map(String::trim)
                .filter(l -> l.startsWith("mvn "))
                .toArray(String[]::new);
        assertTrue(mvnLines.length > 0, "no mvn command found");
        for (String l : mvnLines) {
            assertTrue(l.contains("-s .mvn/ci-settings.xml"), "missing -s .mvn/ci-settings.xml: " + l);
            assertTrue(l.contains("-Dmaven.repo.local="), "missing -Dmaven.repo.local: " + l);
        }
    }
}
