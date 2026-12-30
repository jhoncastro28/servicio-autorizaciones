package com.amparosalud.autorizaciones;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(EntornoPrueba.class)
class AutorizacionesApplicationTests {

	@Test
	void contextLoads() {
	}

}
