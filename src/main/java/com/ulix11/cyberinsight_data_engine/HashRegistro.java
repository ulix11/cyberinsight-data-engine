package com.ulix11.cyberinsight_data_engine;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import org.apache.commons.csv.CSVRecord;

public final class HashRegistro {

	private static final char SEPARADOR = '\u001f';

	private HashRegistro() {}

	public static String calcular(CSVRecord record) {
		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-256");
			StringBuilder conteudo = new StringBuilder();
			for (int i = 0; i < record.size(); i++) {
				if (i > 0) {
					conteudo.append(SEPARADOR);
				}
				conteudo.append(record.get(i));
			}
			byte[] hashBytes = digest.digest(conteudo.toString().getBytes(StandardCharsets.UTF_8));
			StringBuilder hex = new StringBuilder(hashBytes.length * 2);
			for (byte b : hashBytes) {
				hex.append(String.format("%02x", b));
			}
			return hex.toString();
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}
}
