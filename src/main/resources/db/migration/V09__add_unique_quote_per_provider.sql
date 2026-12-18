ALTER TABLE public.quote
ADD CONSTRAINT uk_quote_service_request_service_provider
UNIQUE (service_request_id, service_provider_id);
