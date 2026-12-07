package com.ulix11.cyberinsight_data_engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.ConfigurableApplicationContext;

@ExtendWith(OutputCaptureExtension.class)
class ImportacaoRunnerTest {

	@Test
	void importaAoIniciar() {
		try (
			ConfigurableApplicationContext context = new SpringApplicationBuilder(CyberinsightDataEngineApplication.class)
				.properties(
					"app.csv.path=src/test/resources/amostra.csv",
					"spring.datasource.url=jdbc:h2:mem:runner_importa;DB_CLOSE_DELAY=-1"
				)
				.run()
		) {
			AtaqueCiberneticoRepository repository = context.getBean(AtaqueCiberneticoRepository.class);
			assertEquals(10, repository.count());
		}
	}

	@Test
	void arquivoInexistenteNaoGrava(CapturedOutput output) {
		try (
			ConfigurableApplicationContext context = new SpringApplicationBuilder(CyberinsightDataEngineApplication.class)
				.properties(
					"app.csv.path=dados/arquivo-inexistente.csv",
					"spring.datasource.url=jdbc:h2:mem:runner_inexistente;DB_CLOSE_DELAY=-1"
				)
				.run()
		) {
			AtaqueCiberneticoRepository repository = context.getBean(AtaqueCiberneticoRepository.class);
			assertEquals(0, repository.count());
		}
		assertTrue(output.getOut().contains("Arquivo CSV não encontrado: dados/arquivo-inexistente.csv"));
	}
}
