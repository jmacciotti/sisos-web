CREATE TABLE public.service_provider
(
    id bigserial NOT NULL,
    name text NOT NULL,
    document text NOT NULL,
    email text NOT NULL,
    phone text NOT NULL,
    status text NOT NULL,
    category_id bigint NOT NULL,
    PRIMARY KEY (id),
    FOREIGN KEY (category_id) REFERENCES public.category (id)
);
