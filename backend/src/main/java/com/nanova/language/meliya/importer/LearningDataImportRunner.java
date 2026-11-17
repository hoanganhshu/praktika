package com.nanova.language.meliya.importer;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.Map;

@Component
@ConditionalOnProperty(name = "meliya.import.enabled", havingValue = "true")
public class LearningDataImportRunner implements ApplicationRunner {
    private final LearningDataImporter importer;
    private final AuthoredLearningSeedImporter authoredSeedImporter;
    private final JdbcTemplate jdbc;
    private final ObjectMapper mapper;
    private final Environment environment;
    private final ConfigurableApplicationContext context;

    public LearningDataImportRunner(LearningDataImporter importer, AuthoredLearningSeedImporter authoredSeedImporter,
                                    JdbcTemplate jdbc, ObjectMapper mapper,
                                    Environment environment, ConfigurableApplicationContext context) {
        this.importer = importer;
        this.authoredSeedImporter = authoredSeedImporter;
        this.jdbc = jdbc;
        this.mapper = mapper;
        this.environment = environment;
        this.context = context;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        String configuredRoot = environment.getProperty("meliya.import.root", "").trim();
        String praktikaRoot = environment.getProperty("meliya.import.praktika-curriculum-root", "").trim();
        String praktikaActivityContentRoot = environment.getProperty("meliya.import.praktika-activity-content-root", "").trim();
        String hskVocabularyRoot = environment.getProperty("meliya.import.hsk-vocabulary-root", "").trim();
        boolean importAuthoredSeed = environment.getProperty("meliya.import.authored-seed", Boolean.class, false);
        if (configuredRoot.isEmpty() && praktikaRoot.isEmpty() && praktikaActivityContentRoot.isEmpty()
                && hskVocabularyRoot.isEmpty() && !importAuthoredSeed) {
            throw new IllegalArgumentException("An import root is required");
        }
        Path root = configuredRoot.isEmpty() ? Path.of(praktikaRoot).toAbsolutePath().normalize()
                : Path.of(configuredRoot).toAbsolutePath().normalize();
        Long runId = jdbc.queryForObject("""
                INSERT INTO import_runs(source_name,source_root,status) VALUES ('chinese-learning-dataset',?,'RUNNING')
                RETURNING id
                """, Long.class, root.toString());
        try {
            Map<String, Long> counts = new java.util.LinkedHashMap<>();
            if (!configuredRoot.isEmpty()) counts.putAll(importer.importAll(Path.of(configuredRoot).toAbsolutePath().normalize()));
            if (!praktikaRoot.isEmpty()) counts.putAll(importer.importPraktikaCurriculum(Path.of(praktikaRoot).toAbsolutePath().normalize()));
            if (!praktikaActivityContentRoot.isEmpty()) {
                counts.putAll(importer.importPraktikaActivityContents(
                        Path.of(praktikaActivityContentRoot).toAbsolutePath().normalize()));
            }
            if (!hskVocabularyRoot.isEmpty()) {
                counts.putAll(importer.importHskVocabulary(
                        Path.of(hskVocabularyRoot).toAbsolutePath().normalize()));
            }
            if (importAuthoredSeed) authoredSeedImporter.importAuthoredSeeds()
                    .forEach((key, value) -> counts.merge(key, value, Long::sum));
            jdbc.update("""
                    UPDATE import_runs SET status='COMPLETED',finished_at=now(),imported_counts=CAST(? AS jsonb)
                    WHERE id=?
                    """, mapper.writeValueAsString(counts), runId);
            System.out.println("MELIYA_IMPORT_COMPLETED " + mapper.writeValueAsString(counts));
        } catch (Exception error) {
            jdbc.update("UPDATE import_runs SET status='FAILED',finished_at=now(),error_message=? WHERE id=?",
                    error.toString(), runId);
            throw error;
        } finally {
            if (environment.getProperty("meliya.import.exit-when-finished", Boolean.class, true)) {
                context.close();
            }
        }
    }
}
