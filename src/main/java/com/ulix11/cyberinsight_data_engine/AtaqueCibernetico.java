package com.ulix11.cyberinsight_data_engine;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;

@Entity
@Table(
	name = "ataque_cibernetico",
	uniqueConstraints = @UniqueConstraint(name = "uk_ataque_hash", columnNames = "hash")
)
public class AtaqueCibernetico {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true)
	private String hash;

	private LocalDateTime timestamp;
	private String sourceIp;
	private String destinationIp;
	private Integer sourcePort;
	private Integer destinationPort;
	private String protocol;
	private Integer packetLength;
	private String packetType;
	private String trafficType;

	@Column(columnDefinition = "TEXT")
	private String payloadData;

	private String malwareIndicators;
	private Double anomalyScores;
	private String alertsWarnings;
	private String attackType;
	private String attackSignature;
	private String actionTaken;
	private String severityLevel;
	private String userInformation;

	@Column(columnDefinition = "TEXT")
	private String deviceInformation;

	private String networkSegment;
	private String geoLocationData;
	private String proxyInformation;
	private String firewallLogs;
	private String idsIpsAlerts;
	private String logSource;

	public Long getId() {
		return id;
	}

	public String getHash() {
		return hash;
	}

	public void setHash(String hash) {
		this.hash = hash;
	}

	public LocalDateTime getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(LocalDateTime timestamp) {
		this.timestamp = timestamp;
	}

	public String getSourceIp() {
		return sourceIp;
	}

	public void setSourceIp(String sourceIp) {
		this.sourceIp = sourceIp;
	}

	public String getDestinationIp() {
		return destinationIp;
	}

	public void setDestinationIp(String destinationIp) {
		this.destinationIp = destinationIp;
	}

	public Integer getSourcePort() {
		return sourcePort;
	}

	public void setSourcePort(Integer sourcePort) {
		this.sourcePort = sourcePort;
	}

	public Integer getDestinationPort() {
		return destinationPort;
	}

	public void setDestinationPort(Integer destinationPort) {
		this.destinationPort = destinationPort;
	}

	public String getProtocol() {
		return protocol;
	}

	public void setProtocol(String protocol) {
		this.protocol = protocol;
	}

	public Integer getPacketLength() {
		return packetLength;
	}

	public void setPacketLength(Integer packetLength) {
		this.packetLength = packetLength;
	}

	public String getPacketType() {
		return packetType;
	}

	public void setPacketType(String packetType) {
		this.packetType = packetType;
	}

	public String getTrafficType() {
		return trafficType;
	}

	public void setTrafficType(String trafficType) {
		this.trafficType = trafficType;
	}

	public String getPayloadData() {
		return payloadData;
	}

	public void setPayloadData(String payloadData) {
		this.payloadData = payloadData;
	}

	public String getMalwareIndicators() {
		return malwareIndicators;
	}

	public void setMalwareIndicators(String malwareIndicators) {
		this.malwareIndicators = malwareIndicators;
	}

	public Double getAnomalyScores() {
		return anomalyScores;
	}

	public void setAnomalyScores(Double anomalyScores) {
		this.anomalyScores = anomalyScores;
	}

	public String getAlertsWarnings() {
		return alertsWarnings;
	}

	public void setAlertsWarnings(String alertsWarnings) {
		this.alertsWarnings = alertsWarnings;
	}

	public String getAttackType() {
		return attackType;
	}

	public void setAttackType(String attackType) {
		this.attackType = attackType;
	}

	public String getAttackSignature() {
		return attackSignature;
	}

	public void setAttackSignature(String attackSignature) {
		this.attackSignature = attackSignature;
	}

	public String getActionTaken() {
		return actionTaken;
	}

	public void setActionTaken(String actionTaken) {
		this.actionTaken = actionTaken;
	}

	public String getSeverityLevel() {
		return severityLevel;
	}

	public void setSeverityLevel(String severityLevel) {
		this.severityLevel = severityLevel;
	}

	public String getUserInformation() {
		return userInformation;
	}

	public void setUserInformation(String userInformation) {
		this.userInformation = userInformation;
	}

	public String getDeviceInformation() {
		return deviceInformation;
	}

	public void setDeviceInformation(String deviceInformation) {
		this.deviceInformation = deviceInformation;
	}

	public String getNetworkSegment() {
		return networkSegment;
	}

	public void setNetworkSegment(String networkSegment) {
		this.networkSegment = networkSegment;
	}

	public String getGeoLocationData() {
		return geoLocationData;
	}

	public void setGeoLocationData(String geoLocationData) {
		this.geoLocationData = geoLocationData;
	}

	public String getProxyInformation() {
		return proxyInformation;
	}

	public void setProxyInformation(String proxyInformation) {
		this.proxyInformation = proxyInformation;
	}

	public String getFirewallLogs() {
		return firewallLogs;
	}

	public void setFirewallLogs(String firewallLogs) {
		this.firewallLogs = firewallLogs;
	}

	public String getIdsIpsAlerts() {
		return idsIpsAlerts;
	}

	public void setIdsIpsAlerts(String idsIpsAlerts) {
		this.idsIpsAlerts = idsIpsAlerts;
	}

	public String getLogSource() {
		return logSource;
	}

	public void setLogSource(String logSource) {
		this.logSource = logSource;
	}
}
