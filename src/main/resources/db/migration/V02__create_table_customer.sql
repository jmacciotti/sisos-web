CREATE TABLE public.customer
(
    id bigserial NOT NULL,
    name text NOT NULL,
    cpf text NOT NULL,
    email text NOT NULL,
    phone text NOT NULL,
    address text NOT NULL,
    status text NOT NULL,
    PRIMARY KEY (id)
);
