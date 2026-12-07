package com.ulix11.cyberinsight_data_engine;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.apache.commons.csv.CSVRecord;

public class ConversorRegistro {

	private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

	public AtaqueCibernetico converter(CSVRecord record) {
		AtaqueCibernetico ataque = new AtaqueCibernetico();
		ataque.setHash(HashRegistro.calcular(record));
		ataque.setTimestamp(LocalDateTime.parse(record.get(0), TIMESTAMP_FORMATTER));
		ataque.setSourceIp(record.get(1));
		ataque.setDestinationIp(record.get(2));
		ataque.setSourcePort(Integer.valueOf(record.get(3)));
		ataque.setDestinationPort(Integer.valueOf(record.get(4)));
		ataque.setProtocol(record.get(5));
		ataque.setPacketLength(Integer.valueOf(record.get(6)));
		ataque.setPacketType(record.get(7));
		ataque.setTrafficType(record.get(8));
		ataque.setPayloadData(record.get(9));
		ataque.setMalwareIndicators(record.get(10));
		ataque.setAnomalyScores(Double.valueOf(record.get(11)));
		ataque.setAlertsWarnings(record.get(12));
		ataque.setAttackType(record.get(13));
		ataque.setAttackSignature(record.get(14));
		ataque.setActionTaken(record.get(15));
		ataque.setSeverityLevel(record.get(16));
		ataque.setUserInformation(record.get(17));
		ataque.setDeviceInformation(record.get(18));
		ataque.setNetworkSegment(record.get(19));
		ataque.setGeoLocationData(record.get(20));
		ataque.setProxyInformation(record.get(21));
		ataque.setFirewallLogs(record.get(22));
		ataque.setIdsIpsAlerts(record.get(23));
		ataque.setLogSource(record.get(24));
		return ataque;
	}
}
