package in.sachetsaarthi.support;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a test as a REAL PostgreSQL + PostGIS integration test.
 *
 * <p>These tests run against an actual PostgreSQL instance (profile {@code postgres}) and
 * exercise PostGIS spatial features. They are NOT run under the H2 {@code test} profile and
 * are therefore excluded from the default unit-test suite. Run explicitly, e.g.:</p>
 *
 * <pre>
 * mvn test -Dtest='*IT' -Dmaven.compiler.release=22
 * </pre>
 *
 * <p>Connection details come from environment variables ({@code DB_URL}, {@code DB_USERNAME},
 * {@code DB_PASSWORD}) or {@code backend/.env}; see LOCAL_SETUP_GUIDE.md.</p>
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest
@ActiveProfiles("postgres")
public @interface PostgresIntegrationTest {
}
