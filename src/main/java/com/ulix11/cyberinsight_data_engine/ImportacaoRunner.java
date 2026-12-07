package com.ulix11.cyberinsight_data_engine;

import java.io.File;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class ImportacaoRunner implements CommandLineRunner {

	private static final Logger log = LoggerFactory.getLogger(ImportacaoRunner.class);

	private final ImportadorCsv importador;
	private final String caminho;

	public ImportacaoRunner(
		ImportadorCsv importador,
		@Value("${app.csv.path:dados/cybersecurity_attacks.csv}") String caminho
	) {
		this.importador = importador;
		this.caminho = caminho;
	}

	@Override
	public void run(String... args) {
		File arquivo = new File(caminho);
		if (!arquivo.exists() || !arquivo.isFile()) {
			log.error("Arquivo CSV não encontrado: {}", caminho);
			return;
		}
		try {
			importador.importar(arquivo);
		} catch (Exception e) {
			log.error("Falha ao importar CSV {}", caminho, e);
		}
	}
}
