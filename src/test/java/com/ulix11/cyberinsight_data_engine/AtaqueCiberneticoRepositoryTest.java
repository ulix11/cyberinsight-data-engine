package com.ulix11.cyberinsight_data_engine;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class AtaqueCiberneticoRepositoryTest {

	@Autowired
	private AtaqueCiberneticoRepository repository;

	@BeforeEach
	void limpar() {
		repository.deleteAll();
	}

	@Test
	void existsByHashRetornaVerdadeiroParaGravadoEFalsoParaOutro() {
		AtaqueCibernetico ataque = new AtaqueCibernetico();
		ataque.setHash("abc123hash");
		ataque.setTimestamp(LocalDateTime.of(2024, 1, 1, 10, 20, 30));
		ataque.setSourceIp("10.0.0.1");
		ataque.setDestinationIp("10.0.0.2");
		ataque.setSourcePort(1234);
		ataque.setDestinationPort(80);
		ataque.setPacketLength(100);
		ataque.setAnomalyScores(0.5);
		repository.save(ataque);

		assertTrue(repository.existsByHash("abc123hash"));
		assertFalse(repository.existsByHash("hash-inexistente"));
	}
}
