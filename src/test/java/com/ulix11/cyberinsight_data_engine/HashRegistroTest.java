package com.ulix11.cyberinsight_data_engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.io.IOException;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.junit.jupiter.api.Test;

class HashRegistroTest {

	private CSVRecord registro(String linha) throws IOException {
		try (CSVParser parser = CSVParser.parse(linha, CSVFormat.DEFAULT)) {
			return parser.getRecords().getFirst();
		}
	}

	@Test
	void mesmaLinhaProduzMesmoHash() throws IOException {
		String linha = "2023-05-30 06:33:58,103.216.15.12,84.9.164.252,31225,17616,ICMP,503,Data,HTTP,payload,IoC,28.67,,Malware,Known,Logged,Low,User,Device,SegA,Loc,Proxy,Log,,Server";
		String hash1 = HashRegistro.calcular(registro(linha));
		String hash2 = HashRegistro.calcular(registro(linha));

		assertEquals(64, hash1.length());
		assertEquals(hash1, hash2);
	}

	@Test
	void alterarUmValorAlteraHash() throws IOException {
		String linha1 = "2023-05-30 06:33:58,103.216.15.12,84.9.164.252,31225,17616,ICMP,503,Data,HTTP,payload,IoC,28.67,,Malware,Known,Logged,Low,User,Device,SegA,Loc,Proxy,Log,,Server";
		String linha2 = "2023-05-30 06:33:58,103.216.15.12,84.9.164.252,31225,17616,TCP,503,Data,HTTP,payload,IoC,28.67,,Malware,Known,Logged,Low,User,Device,SegA,Loc,Proxy,Log,,Server";

		assertNotEquals(
			HashRegistro.calcular(registro(linha1)),
			HashRegistro.calcular(registro(linha2))
		);
	}

	@Test
	void separadorEvitaColisaoDeConcatenacao() throws IOException {
		CSVRecord r1 = registro("ab,c");
		CSVRecord r2 = registro("a,bc");

		assertNotEquals(HashRegistro.calcular(r1), HashRegistro.calcular(r2));
	}
}
