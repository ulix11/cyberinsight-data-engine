package com.ulix11.cyberinsight_data_engine;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.util.Arrays;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.junit.jupiter.api.Test;

class ValidadorFormatoTest {

	private final ValidadorFormato validador = new ValidadorFormato();

	private String[] linhaBase() {
		return new String[] {
			"2023-05-30 06:33:58",
			"103.216.15.12",
			"84.9.164.252",
			"31225",
			"17616",
			"ICMP",
			"503",
			"Data",
			"HTTP",
			"Payload exemplo",
			"IoC Detected",
			"28.67",
			"Alert Triggered",
			"Malware",
			"Known Pattern B",
			"Logged",
			"Low",
			"Reyansh Dugal",
			"Mozilla/5.0",
			"Segment A",
			"Jamshedpur, Sikkim",
			"150.9.97.135",
			"Log Data",
			"Alert Data",
			"Server"
		};
	}

	private CSVRecord criarRegistro(String... colunas) throws IOException {
		String linha = CSVFormat.DEFAULT.format((Object[]) colunas);
		try (CSVParser parser = CSVParser.parse(linha, CSVFormat.DEFAULT)) {
			return parser.getRecords().getFirst();
		}
	}

	@Test
	void aceitaRegistroValido() throws IOException {
		assertDoesNotThrow(() -> validador.validar(criarRegistro(linhaBase())));

		String[] limites = linhaBase();
		limites[3] = "0";
		limites[4] = "65535";
		limites[6] = "0";
		limites[11] = "0.0";
		assertDoesNotThrow(() -> validador.validar(criarRegistro(limites)));
	}

	@Test
	void rejeitaTimestampInvalido() throws IOException {
		String[] linha = linhaBase();
		linha[0] = "30/05/2023 06:33:58";
		assertThrows(RegistroInvalidoException.class, () -> validador.validar(criarRegistro(linha)));

		String[] dataInexistente = linhaBase();
		dataInexistente[0] = "2023-02-30 06:33:58";
		assertThrows(RegistroInvalidoException.class, () -> validador.validar(criarRegistro(dataInexistente)));
	}

	@Test
	void rejeitaIpInvalido() throws IOException {
		String[] origemInvalida = linhaBase();
		origemInvalida[1] = "256.0.0.1";
		assertThrows(RegistroInvalidoException.class, () -> validador.validar(criarRegistro(origemInvalida)));

		String[] destinoInvalido = linhaBase();
		destinoInvalido[2] = "10.0.1";
		assertThrows(RegistroInvalidoException.class, () -> validador.validar(criarRegistro(destinoInvalido)));
	}

	@Test
	void rejeitaPortaInvalida() throws IOException {
		String[] portaNegativa = linhaBase();
		portaNegativa[3] = "-1";
		assertThrows(RegistroInvalidoException.class, () -> validador.validar(criarRegistro(portaNegativa)));

		String[] portaAcima = linhaBase();
		portaAcima[4] = "65536";
		assertThrows(RegistroInvalidoException.class, () -> validador.validar(criarRegistro(portaAcima)));
	}

	@Test
	void rejeitaPacketLengthInvalido() throws IOException {
		String[] linha = linhaBase();
		linha[6] = "quinhentos";
		assertThrows(RegistroInvalidoException.class, () -> validador.validar(criarRegistro(linha)));
	}

	@Test
	void rejeitaPacketLengthNegativo() throws IOException {
		String[] linha = linhaBase();
		linha[6] = "-1";
		assertThrows(RegistroInvalidoException.class, () -> validador.validar(criarRegistro(linha)));
	}

	@Test
	void rejeitaAnomalyScoresInvalido() throws IOException {
		String[] linha = linhaBase();
		linha[11] = "alto";
		assertThrows(RegistroInvalidoException.class, () -> validador.validar(criarRegistro(linha)));
	}

	@Test
	void rejeitaAnomalyScoresNegativo() throws IOException {
		String[] linha = linhaBase();
		linha[11] = "-0.1";
		assertThrows(RegistroInvalidoException.class, () -> validador.validar(criarRegistro(linha)));
	}

	@Test
	void rejeitaAnomalyScoresNaoFinito() throws IOException {
		String[] nan = linhaBase();
		nan[11] = "NaN";
		assertThrows(RegistroInvalidoException.class, () -> validador.validar(criarRegistro(nan)));

		String[] inf = linhaBase();
		inf[11] = "Infinity";
		assertThrows(RegistroInvalidoException.class, () -> validador.validar(criarRegistro(inf)));

		String[] negInf = linhaBase();
		negInf[11] = "-Infinity";
		assertThrows(RegistroInvalidoException.class, () -> validador.validar(criarRegistro(negInf)));
	}

	@Test
	void rejeitaCampoTipadoVazio() throws IOException {
		int[] indicesTipados = { 0, 1, 2, 3, 4, 6, 11 };
		for (int indice : indicesTipados) {
			String[] linha = linhaBase();
			linha[indice] = "";
			assertThrows(RegistroInvalidoException.class, () -> validador.validar(criarRegistro(linha)));
		}
	}

	@Test
	void aceitaTextoVazio() throws IOException {
		String[] linha = linhaBase();
		int[] indicesTexto = { 5, 7, 8, 9, 10, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24 };
		for (int indice : indicesTexto) {
			linha[indice] = "";
		}
		assertDoesNotThrow(() -> validador.validar(criarRegistro(linha)));
	}

	@Test
	void rejeitaNumeroDeColunasDiferente() throws IOException {
		String[] menosColunas = Arrays.copyOf(linhaBase(), 24);
		assertThrows(RegistroInvalidoException.class, () -> validador.validar(criarRegistro(menosColunas)));

		String[] maisColunas = Arrays.copyOf(linhaBase(), 26);
		maisColunas[25] = "extra";
		assertThrows(RegistroInvalidoException.class, () -> validador.validar(criarRegistro(maisColunas)));
	}
}
