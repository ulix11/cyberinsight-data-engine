package com.ulix11.cyberinsight_data_engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.persistence.Column;
import jakarta.persistence.EntityManager;
import jakarta.persistence.metamodel.Attribute;
import jakarta.persistence.metamodel.EntityType;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class AtaqueCiberneticoTest {

	@Autowired
	private EntityManager entityManager;

	@Autowired
	private AtaqueCiberneticoRepository repository;

	@BeforeEach
	void limpar() {
		repository.deleteAll();
	}

	@Test
	void temUmAtributoPorColuna() throws NoSuchFieldException {
		EntityType<AtaqueCibernetico> entityType = entityManager.getMetamodel().entity(AtaqueCibernetico.class);
		Set<String> atributos = entityType.getAttributes().stream()
			.map(Attribute::getName)
			.collect(Collectors.toSet());

		assertEquals(27, atributos.size());
		assertEquals(Set.of(
			"id",
			"hash",
			"timestamp",
			"sourceIp",
			"destinationIp",
			"sourcePort",
			"destinationPort",
			"protocol",
			"packetLength",
			"packetType",
			"trafficType",
			"payloadData",
			"malwareIndicators",
			"anomalyScores",
			"alertsWarnings",
			"attackType",
			"attackSignature",
			"actionTaken",
			"severityLevel",
			"userInformation",
			"deviceInformation",
			"networkSegment",
			"geoLocationData",
			"proxyInformation",
			"firewallLogs",
			"idsIpsAlerts",
			"logSource"
		), atributos);

		Column payloadColumn = AtaqueCibernetico.class.getDeclaredField("payloadData").getAnnotation(Column.class);
		Column deviceColumn = AtaqueCibernetico.class.getDeclaredField("deviceInformation").getAnnotation(Column.class);
		assertNotNull(payloadColumn);
		assertNotNull(deviceColumn);
		assertEquals("TEXT", payloadColumn.columnDefinition());
		assertEquals("TEXT", deviceColumn.columnDefinition());
	}

	@Test
	void gravaELeRegistroComTextosLongos() {
		String payloadLongo = "P".repeat(400) + "\nSegunda linha";
		String deviceLongo = "D".repeat(350);

		AtaqueCibernetico ataque = new AtaqueCibernetico();
		ataque.setHash("hash-teste-longo");
		ataque.setTimestamp(LocalDateTime.of(2023, 5, 30, 6, 33, 58));
		ataque.setSourceIp("103.216.15.12");
		ataque.setDestinationIp("84.9.164.252");
		ataque.setSourcePort(31225);
		ataque.setDestinationPort(17616);
		ataque.setProtocol("ICMP");
		ataque.setPacketLength(503);
		ataque.setPacketType("Data");
		ataque.setTrafficType("HTTP");
		ataque.setPayloadData(payloadLongo);
		ataque.setMalwareIndicators("IoC Detected");
		ataque.setAnomalyScores(28.67);
		ataque.setAlertsWarnings("");
		ataque.setAttackType("Malware");
		ataque.setAttackSignature("Known Pattern B");
		ataque.setActionTaken("Logged");
		ataque.setSeverityLevel("Low");
		ataque.setUserInformation("Reyansh Dugal");
		ataque.setDeviceInformation(deviceLongo);
		ataque.setNetworkSegment("Segment A");
		ataque.setGeoLocationData("Jamshedpur, Sikkim");
		ataque.setProxyInformation("150.9.97.135");
		ataque.setFirewallLogs("Log Data");
		ataque.setIdsIpsAlerts("");
		ataque.setLogSource("Server");

		AtaqueCibernetico salvo = repository.save(ataque);
		assertNotNull(salvo.getId());

		AtaqueCibernetico encontrado = repository.findById(salvo.getId()).orElseThrow();
		assertEquals("hash-teste-longo", encontrado.getHash());
		assertEquals(LocalDateTime.of(2023, 5, 30, 6, 33, 58), encontrado.getTimestamp());
		assertEquals(503, encontrado.getPacketLength());
		assertEquals(28.67, encontrado.getAnomalyScores());
		assertEquals("IoC Detected", encontrado.getMalwareIndicators());
		assertEquals("Malware", encontrado.getAttackType());
		assertEquals(payloadLongo, encontrado.getPayloadData());
		assertEquals(deviceLongo, encontrado.getDeviceInformation());
		assertTrue(encontrado.getPayloadData().length() > 255);
		assertTrue(encontrado.getDeviceInformation().length() > 255);
	}
}
