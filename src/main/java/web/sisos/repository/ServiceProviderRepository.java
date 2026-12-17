package web.sisos.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import web.sisos.model.ServiceProvider;

public interface ServiceProviderRepository extends JpaRepository<ServiceProvider, Long> {
}
