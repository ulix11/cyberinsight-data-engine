package com.ulix11.cyberinsight_data_engine;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.junit.jupiter.api.Test;

class ConversorRegistroTest {

	private final ConversorRegistro conversor = new ConversorRegistro();

	@Test
	void convertePrimeiroRegistroDaAmostra() throws IOException {
		CSVRecord primeiro;
		try (
			Reader reader = new InputStreamReader(
				getClass().getResourceAsStream("/amostra.csv"),
				StandardCharsets.UTF_8
			);
			CSVParser parser = CSVParser.parse(
				reader,
				CSVFormat.DEFAULT.builder()
					.setHeader()
					.setSkipHeaderRecord(true)
					.setAllowMissingColumnNames(true)
					.build()
			)
		) {
			primeiro = parser.iterator().next();
		}

		AtaqueCibernetico ataque = conversor.converter(primeiro);

		assertEquals(HashRegistro.calcular(primeiro), ataque.getHash());
		assertEquals(LocalDateTime.of(2023, 5, 30, 6, 33, 58), ataque.getTimestamp());
		assertEquals("103.216.15.12", ataque.getSourceIp());
		assertEquals("84.9.164.252", ataque.getDestinationIp());
		assertEquals(31225, ataque.getSourcePort());
		assertEquals(17616, ataque.getDestinationPort());
		assertEquals("ICMP", ataque.getProtocol());
		assertEquals(503, ataque.getPacketLength());
		assertEquals("Data", ataque.getPacketType());
		assertEquals("HTTP", ataque.getTrafficType());
		assertEquals(
			"Qui natus odio asperiores nam. Optio nobis iusto accusamus ad perferendis esse at. Asperiores neque at ad.\n"
				+ "Maiores possimus ipsum saepe vitae. Ad possimus veritatis.",
			ataque.getPayloadData()
		);
		assertEquals("IoC Detected", ataque.getMalwareIndicators());
		assertEquals(28.67, ataque.getAnomalyScores());
		assertEquals("", ataque.getAlertsWarnings());
		assertEquals("Malware", ataque.getAttackType());
		assertEquals("Known Pattern B", ataque.getAttackSignature());
		assertEquals("Logged", ataque.getActionTaken());
		assertEquals("Low", ataque.getSeverityLevel());
		assertEquals("Reyansh Dugal", ataque.getUserInformation());
		assertEquals("Mozilla/5.0 (compatible; MSIE 8.0; Windows NT 6.2; Trident/5.0)", ataque.getDeviceInformation());
		assertEquals("Segment A", ataque.getNetworkSegment());
		assertEquals("Jamshedpur, Sikkim", ataque.getGeoLocationData());
		assertEquals("150.9.97.135", ataque.getProxyInformation());
		assertEquals("Log Data", ataque.getFirewallLogs());
		assertEquals("", ataque.getIdsIpsAlerts());
		assertEquals("Server", ataque.getLogSource());
	}

	@Test
	void converteCamposDeTextoSemAlteracao() throws IOException {
		String csv = "2024-01-02 03:04:05,192.168.0.1,192.168.0.2,443,8080,TCP,256,Control,DNS,"
			+ "\"Linha 1\nLinha 2\",Malware Ind,12.5,Alerta,DDoS,Sig A,Blocked,High,User X,Dev Y,"
			+ "Seg 1,\"City, State\",1.2.3.4,FW Log,IDS Alert,Firewall";
		CSVRecord record;
		try (CSVParser parser = CSVParser.parse(csv, CSVFormat.DEFAULT)) {
			record = parser.getRecords().getFirst();
		}

		AtaqueCibernetico ataque = conversor.converter(record);

		assertEquals(HashRegistro.calcular(record), ataque.getHash());
		assertEquals("TCP", ataque.getProtocol());
		assertEquals("Control", ataque.getPacketType());
		assertEquals("DNS", ataque.getTrafficType());
		assertEquals("Linha 1\nLinha 2", ataque.getPayloadData());
		assertEquals("Malware Ind", ataque.getMalwareIndicators());
		assertEquals("Alerta", ataque.getAlertsWarnings());
		assertEquals("DDoS", ataque.getAttackType());
		assertEquals("Sig A", ataque.getAttackSignature());
		assertEquals("Blocked", ataque.getActionTaken());
		assertEquals("High", ataque.getSeverityLevel());
		assertEquals("User X", ataque.getUserInformation());
		assertEquals("Dev Y", ataque.getDeviceInformation());
		assertEquals("Seg 1", ataque.getNetworkSegment());
		assertEquals("City, State", ataque.getGeoLocationData());
		assertEquals("1.2.3.4", ataque.getProxyInformation());
		assertEquals("FW Log", ataque.getFirewallLogs());
		assertEquals("IDS Alert", ataque.getIdsIpsAlerts());
		assertEquals("Firewall", ataque.getLogSource());
	}
}
