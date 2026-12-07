package com.ulix11.cyberinsight_data_engine;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Arrays;
import java.util.regex.Pattern;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Component;

@Component
public class ValidadorFormato implements ValidadorRegistro {

	private static final int TOTAL_COLUNAS = 25;
	private static final Pattern IPV4 = Pattern.compile("(?:\\d{1,3}\\.){3}\\d{1,3}");
	private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter
		.ofPattern("uuuu-MM-dd HH:mm:ss")
		.withResolverStyle(ResolverStyle.STRICT);

	@Override
	public void validar(CSVRecord record) throws RegistroInvalidoException {
		if (record.size() != TOTAL_COLUNAS) {
			throw new RegistroInvalidoException(
				"número de colunas esperado " + TOTAL_COLUNAS + ", encontrado " + record.size()
			);
		}
		validarTimestamp(record.get(0));
		validarIpv4(record.get(1), "Source IP Address");
		validarIpv4(record.get(2), "Destination IP Address");
		validarPorta(record.get(3), "Source Port");
		validarPorta(record.get(4), "Destination Port");
		validarInteiroNaoNegativo(record.get(6), "Packet Length");
		validarDecimalFinitoNaoNegativo(record.get(11), "Anomaly Scores");
	}

	private void exigirNaoVazio(String valor, String campo) throws RegistroInvalidoException {
		if (valor == null || valor.isBlank()) {
			throw new RegistroInvalidoException(campo + " vazio");
		}
	}

	private void validarTimestamp(String valor) throws RegistroInvalidoException {
		exigirNaoVazio(valor, "Timestamp");
		try {
			LocalDateTime.parse(valor, TIMESTAMP_FORMATTER);
		} catch (DateTimeParseException e) {
			throw new RegistroInvalidoException("Timestamp inválido");
		}
	}

	private void validarIpv4(String valor, String campo) throws RegistroInvalidoException {
		exigirNaoVazio(valor, campo);
		if (!IPV4.matcher(valor).matches()) {
			throw new RegistroInvalidoException(campo + " inválido");
		}
		boolean octetoInvalido = Arrays.stream(valor.split("\\."))
			.mapToInt(Integer::parseInt)
			.anyMatch(octeto -> octeto > 255);
		if (octetoInvalido) {
			throw new RegistroInvalidoException(campo + " inválido");
		}
	}

	private void validarPorta(String valor, String campo) throws RegistroInvalidoException {
		exigirNaoVazio(valor, campo);
		try {
			int porta = Integer.parseInt(valor);
			if (porta < 0 || porta > 65535) {
				throw new RegistroInvalidoException(campo + " inválida");
			}
		} catch (NumberFormatException e) {
			throw new RegistroInvalidoException(campo + " inválida");
		}
	}

	private void validarInteiroNaoNegativo(String valor, String campo) throws RegistroInvalidoException {
		exigirNaoVazio(valor, campo);
		try {
			int numero = Integer.parseInt(valor);
			if (numero < 0) {
				throw new RegistroInvalidoException(campo + " negativo");
			}
		} catch (NumberFormatException e) {
			throw new RegistroInvalidoException(campo + " inválido");
		}
	}

	private void validarDecimalFinitoNaoNegativo(String valor, String campo) throws RegistroInvalidoException {
		exigirNaoVazio(valor, campo);
		try {
			double numero = Double.parseDouble(valor);
			if (!Double.isFinite(numero) || numero < 0) {
				throw new RegistroInvalidoException(campo + " inválido");
			}
		} catch (NumberFormatException e) {
			throw new RegistroInvalidoException(campo + " inválido");
		}
	}
}
