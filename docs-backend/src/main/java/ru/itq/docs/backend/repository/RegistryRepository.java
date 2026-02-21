package ru.itq.docs.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.itq.docs.backend.entity.RegistryEntry;

public interface RegistryRepository extends JpaRepository<RegistryEntry, Long> {
}
