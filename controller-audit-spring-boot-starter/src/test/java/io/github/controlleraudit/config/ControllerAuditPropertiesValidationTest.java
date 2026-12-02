package io.github.controlleraudit.config;

import io.github.controlleraudit.annotation.Audit;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class ControllerAuditPropertiesValidationTest {

    private final WebApplicationContextRunner contextRunner = new WebApplicationContextRunner()
            .withUserConfiguration(TestConfig.class)
            .withPropertyValues(
                    "spring.datasource.url=jdbc:h2:mem:audit-validation;DB_CLOSE_DELAY=-1",
                    "controller-audit.mode=SYNC"
            );

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @Audit
    static class TestConfig {
    }

    @Test
    void startsWithValidDefaults() {
        contextRunner.run(context -> assertThat(context).hasNotFailed());
    }

    @Test
    void rejectsNegativeSamplingRate() {
        assertFailsWith("controller-audit.sampling-rate=-1", "controller-audit.sampling-rate");
    }

    @Test
    void rejectsSamplingRateAboveOne() {
        assertFailsWith("controller-audit.sampling-rate=2", "controller-audit.sampling-rate");
    }

    @Test
    void rejectsZeroMaxBodySize() {
        assertFailsWith("controller-audit.capture.max-body-size=0", "controller-audit.capture.max-body-size");
    }

    @Test
    void rejectsZeroQueueCapacity() {
        assertFailsWith("controller-audit.async.queue-capacity=0", "controller-audit.async.queue-capacity");
    }

    @Test
    void rejectsZeroWorkerThreads() {
        assertFailsWith("controller-audit.async.worker-threads=0", "controller-audit.async.worker-threads");
    }

    @Test
    void rejectsZeroBatchSize() {
        assertFailsWith("controller-audit.async.batch-size=0", "controller-audit.async.batch-size");
    }

    @Test
    void acceptsBoundaryValidValues() {
        contextRunner
                .withPropertyValues(
                        "controller-audit.sampling-rate=0.0",
                        "controller-audit.capture.max-body-size=1",
                        "controller-audit.async.queue-capacity=1",
                        "controller-audit.async.worker-threads=1",
                        "controller-audit.async.batch-size=1"
                )
                .run(context -> assertThat(context).hasNotFailed());
    }

    private void assertFailsWith(String property, String expectedMessageFragment) {
        contextRunner
                .withPropertyValues(property)
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure())
                            .hasStackTraceContaining(expectedMessageFragment);
                });
    }
}
