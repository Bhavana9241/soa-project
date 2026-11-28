package soa;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// Runs on an in-memory H2 database with Eureka off, so the build works
// even when PostgreSQL and the Eureka server are not running.
@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:offers;DB_CLOSE_DELAY=-1",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
		"spring.jpa.hibernate.ddl-auto=create-drop",
		"eureka.client.enabled=false"
})
class OfferServiceApplicationTests {

	@Test
	void contextLoads() {
	}

}
