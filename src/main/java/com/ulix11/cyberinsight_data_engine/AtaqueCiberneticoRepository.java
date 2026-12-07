package com.ulix11.cyberinsight_data_engine;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AtaqueCiberneticoRepository extends JpaRepository<AtaqueCibernetico, Long> {

	boolean existsByHash(String hash);
}
