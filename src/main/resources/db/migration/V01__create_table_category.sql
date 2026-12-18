CREATE TABLE public.category
(
    id bigserial NOT NULL,
    name text NOT NULL,
    description text,
    status text NOT NULL,
    PRIMARY KEY (id)
);
