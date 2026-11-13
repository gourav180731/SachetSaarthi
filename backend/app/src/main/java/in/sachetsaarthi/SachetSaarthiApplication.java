package in.sachetsaarthi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * SachetSaarthi backend application entry point.
 *
 * <p>SachetSaarthi is a complementary citizen-assistance layer that helps citizens
 * understand official emergency warnings. It is not a replacement for official
 * warning infrastructure (see NON_NEGOTIABLE_RULES.md).</p>
 */
@SpringBootApplication
@EnableScheduling
public class SachetSaarthiApplication {

    public static void main(String[] args) {
        SpringApplication.run(SachetSaarthiApplication.class, args);
    }
}
