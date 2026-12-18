CREATE TABLE public.quote
(
    id bigserial NOT NULL,
    amount numeric(12, 2) NOT NULL,
    deadline_days integer NOT NULL,
    send_date date NOT NULL,
    expiration_date date NOT NULL,
    notes text,
    status text NOT NULL,
    service_request_id bigint NOT NULL,
    service_provider_id bigint NOT NULL,
    PRIMARY KEY (id),
    FOREIGN KEY (service_request_id) REFERENCES public.service_request (id),
    FOREIGN KEY (service_provider_id) REFERENCES public.service_provider (id)
);
