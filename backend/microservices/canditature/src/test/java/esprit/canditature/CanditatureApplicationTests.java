package esprit.canditature;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {"eureka.client.enabled=false", "spring.profiles.active=h2"})
class CanditatureApplicationTests {

	@Test
	void contextLoads() {
	}

}
