package web.sisos.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import web.sisos.model.Quote;

public interface QuoteRepository extends JpaRepository<Quote, Long> {
}
