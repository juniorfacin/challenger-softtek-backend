package br.com.softtek.challengersofttek;

import br.com.softtek.challengersofttek.config.AuditMongoTestConfig;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("test")
@SpringBootTest(classes = ChallengerSofttekApplication.class)
@Import(AuditMongoTestConfig.class)
class ChallengerSoftekApplicationTests {

    @Test
    void contextLoads() {
    }

}
