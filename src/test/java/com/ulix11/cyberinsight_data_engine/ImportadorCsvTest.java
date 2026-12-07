package com.ulix11.cyberinsight_data_engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

@SpringBootTest
@ExtendWith(OutputCaptureExtension.class)
class ImportadorCsvTest {

	private static final String CABECALHO = "Timestamp,Source IP Address,Destination IP Address,"
		+ "Source Port,Destination Port,Protocol,Packet Length,Packet Type,Traffic Type,Payload Data,"
		+ "Malware Indicators,Anomaly Scores,Alerts/Warnings,Attack Type,Attack Signature,Action Taken,"
		+ "Severity Level,User Information,Device Information,Network Segment,Geo-location Data,"
		+ "Proxy Information,Firewall Logs,IDS/IPS Alerts,Log Source\n";

	@Autowired
	private ImportadorCsv importador;

	@Autowired
	private AtaqueCiberneticoRepository repository;

	@BeforeEach
	void limpar() {
		repository.deleteAll();
	}

	private InputStream stream(String... linhas) {
		String conteudo = CABECALHO + String.join("\n", linhas);
		return new ByteArrayInputStream(conteudo.getBytes(StandardCharsets.UTF_8));
	}

	private String linhaValida(String sourceIp) {
		return linhaValidaComProtocolo(sourceIp, "TCP");
	}

	private String linhaValidaComProtocolo(String sourceIp, String protocolo) {
		return String.join(",",
			"2024-01-01 10:20:30",
			sourceIp,
			"10.0.0.2",
			"1234",
			"80",
			protocolo,
			"100",
			"Data",
			"Normal",
			"payload",
			"IoC Detected",
			"0.5",
			"None",
			"Malware",
			"Known Pattern",
			"Allowed",
			"Low",
			"user",
			"device",
			"Segment A",
			"US",
			"None",
			"None",
			"None",
			"Firewall"
		);
	}

	@Test
	void contaRegistrosSemCabecalho() throws IOException {
		try (InputStream in = getClass().getResourceAsStream("/amostra.csv")) {
			ImportadorCsv.Resultado resultado = importador.importar(in);
			assertEquals(10, resultado.lidos());
			assertEquals(10, resultado.importados());
			assertEquals(0, resultado.duplicados());
			assertEquals(0, resultado.rejeitados());
		}
	}

	@Test
	void primeiraImportacaoGravaUmaLinhaPorRegistro() throws IOException {
		try (InputStream in = getClass().getResourceAsStream("/amostra.csv")) {
			ImportadorCsv.Resultado resultado = importador.importar(in);
			assertEquals(10, resultado.importados());
			assertEquals(resultado.importados(), repository.count());
		}
	}

	@Test
	void rejeitaFormatoInvalidoERegistraMotivo(CapturedOutput output) throws IOException {
		String linhaInvalida = linhaValida("999.0.0.1");

		ImportadorCsv.Resultado resultado = importador.importar(stream(linhaInvalida));

		assertEquals(1, resultado.lidos());
		assertEquals(0, resultado.importados());
		assertEquals(0, resultado.duplicados());
		assertEquals(1, resultado.rejeitados());
		assertEquals(0, repository.count());
		assertTrue(output.getOut().contains("Registro 1 rejeitado: Source IP Address inválido"));
	}

	@Test
	void rejeitaNumeroDeColunasDiferente(CapturedOutput output) throws IOException {
		String menosColunas = "2024-01-01 10:20:30,10.0.0.1,10.0.0.2";
		String maisColunas = linhaValida("10.0.0.4") + ",extra";

		ImportadorCsv.Resultado resultado = importador.importar(stream(menosColunas, maisColunas));

		assertEquals(2, resultado.lidos());
		assertEquals(0, resultado.importados());
		assertEquals(2, resultado.rejeitados());
		assertEquals(0, repository.count());
		assertTrue(output.getOut().contains("Registro 1 rejeitado: número de colunas esperado 25, encontrado 3"));
		assertTrue(output.getOut().contains("Registro 2 rejeitado: número de colunas esperado 25, encontrado 26"));
	}

	@Test
	void continuaDepoisDaRejeicao() throws IOException {
		String invalida = linhaValida("10.0.0.1").replace(",0.5,", ",-5.0,");
		String valida = linhaValida("10.0.0.3");

		ImportadorCsv.Resultado resultado = importador.importar(stream(invalida, valida));

		assertEquals(2, resultado.lidos());
		assertEquals(1, resultado.importados());
		assertEquals(0, resultado.duplicados());
		assertEquals(1, resultado.rejeitados());
		assertEquals(1, repository.count());
	}

	@Test
	void continuaDepoisDeFalhaDePersistencia(CapturedOutput output) throws IOException {
		String primeira = linhaValida("10.0.0.1");
		String falhaPersistencia = linhaValidaComProtocolo("10.0.0.2", "P".repeat(300));
		String terceira = linhaValida("10.0.0.3");

		ImportadorCsv.Resultado resultado = importador.importar(stream(primeira, falhaPersistencia, terceira));

		assertEquals(3, resultado.lidos());
		assertEquals(2, resultado.importados());
		assertEquals(0, resultado.duplicados());
		assertEquals(1, resultado.rejeitados());
		assertEquals(2, repository.count());
		assertTrue(output.getOut().contains("Registro 2 rejeitado:"));
	}

	@Test
	void registraResumoFinal(CapturedOutput output) throws IOException {
		String primeira = linhaValida("10.0.0.1");
		String duplicada = linhaValida("10.0.0.1");
		String invalida = linhaValida("999.0.0.1");

		importador.importar(stream(primeira, duplicada, invalida));

		assertTrue(output.getOut().contains("Resumo da importação: lidos=3, importados=1, duplicados=1, rejeitados=1"));
	}

	@Test
	void segundaImportacaoNaoInsere() throws IOException {
		try (InputStream primeira = getClass().getResourceAsStream("/amostra.csv")) {
			ImportadorCsv.Resultado r1 = importador.importar(primeira);
			assertEquals(10, r1.importados());
		}

		try (InputStream segunda = getClass().getResourceAsStream("/amostra.csv")) {
			ImportadorCsv.Resultado r2 = importador.importar(segunda);
			assertEquals(10, r2.lidos());
			assertEquals(0, r2.importados());
			assertEquals(10, r2.duplicados());
			assertEquals(0, r2.rejeitados());
		}
		assertEquals(10, repository.count());
	}

	@Test
	void linhasIdenticasNoMesmoCsv() throws IOException {
		String linha = linhaValida("10.0.0.5");

		ImportadorCsv.Resultado resultado = importador.importar(stream(linha, linha));

		assertEquals(2, resultado.lidos());
		assertEquals(1, resultado.importados());
		assertEquals(1, resultado.duplicados());
		assertEquals(0, resultado.rejeitados());
		assertEquals(1, repository.count());
	}

	@Test
	void csvApenasComCabecalho() throws IOException {
		ImportadorCsv.Resultado resultado = importador.importar(
			new ByteArrayInputStream(CABECALHO.getBytes(StandardCharsets.UTF_8))
		);

		assertEquals(0, resultado.lidos());
		assertEquals(0, resultado.importados());
		assertEquals(0, resultado.duplicados());
		assertEquals(0, resultado.rejeitados());
		assertEquals(0, repository.count());
	}

	@Test
	void fluxoCompleto() throws IOException {
		String valida1 = linhaValida("10.0.0.1");
		String invalida = linhaValida("256.0.0.1");
		String valida2 = linhaValida("10.0.0.2");

		ImportadorCsv.Resultado primeira = importador.importar(stream(valida1, invalida, valida2));
		assertEquals(3, primeira.lidos());
		assertEquals(2, primeira.importados());
		assertEquals(0, primeira.duplicados());
		assertEquals(1, primeira.rejeitados());
		assertEquals(2, repository.count());

		ImportadorCsv.Resultado segunda = importador.importar(stream(valida1, valida2));
		assertEquals(2, segunda.lidos());
		assertEquals(0, segunda.importados());
		assertEquals(2, segunda.duplicados());
		assertEquals(0, segunda.rejeitados());
		assertEquals(2, repository.count());
	}
}
