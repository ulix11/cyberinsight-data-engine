package com.ulix11.cyberinsight_data_engine;

import org.apache.commons.csv.CSVRecord;

public interface ValidadorRegistro {

	void validar(CSVRecord record) throws RegistroInvalidoException;
}
