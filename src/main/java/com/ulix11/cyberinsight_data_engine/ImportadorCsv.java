package com.ulix11.cyberinsight_data_engine;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ImportadorCsv {

	private static final Logger log = LoggerFactory.getLogger(ImportadorCsv.class);

	private final AtaqueCiberneticoRepository repository;
	private final ValidadorRegistro validador;
	private final ConversorRegistro conversor = new ConversorRegistro();

	public ImportadorCsv(AtaqueCiberneticoRepository repository, ValidadorRegistro validador) {
		this.repository = repository;
		this.validador = validador;
	}

	public record Resultado(long lidos, long importados, long duplicados, long rejeitados) {}

	public Resultado importar(InputStream in) throws IOException {
		long lidos = 0;
		long importados = 0;
		long duplicados = 0;
		long rejeitados = 0;

		CSVFormat formato = CSVFormat.DEFAULT.builder()
			.setHeader()
			.setSkipHeaderRecord(true)
			.setAllowMissingColumnNames(true)
			.build();

		try (
			Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8);
			CSVParser parser = CSVParser.parse(reader, formato)
		) {
			for (CSVRecord record : parser) {
				lidos++;
				try {
					validador.validar(record);
					AtaqueCibernetico ataque = conversor.converter(record);
					if (repository.existsByHash(ataque.getHash())) {
						duplicados++;
					} else {
						repository.save(ataque);
						importados++;
					}
				} catch (Exception e) {
					rejeitados++;
					log.warn("Registro {} rejeitado: {}", record.getRecordNumber(), e.getMessage());
				}
			}
		}

		log.info(
			"Resumo da importação: lidos={}, importados={}, duplicados={}, rejeitados={}",
			lidos,
			importados,
			duplicados,
			rejeitados
		);
		return new Resultado(lidos, importados, duplicados, rejeitados);
	}

	public Resultado importar(File arquivo) throws IOException {
		try (InputStream in = new FileInputStream(arquivo)) {
			return importar(in);
		}
	}
}
