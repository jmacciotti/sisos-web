CREATE TABLE public.service_request
(
    id bigserial NOT NULL,
    title text NOT NULL,
    description text NOT NULL,
    request_date date NOT NULL,
    desired_date date NOT NULL,
    preferred_time time NOT NULL,
    status text NOT NULL,
    customer_id bigint NOT NULL,
    category_id bigint NOT NULL,
    PRIMARY KEY (id),
    FOREIGN KEY (customer_id) REFERENCES public.customer (id),
    FOREIGN KEY (category_id) REFERENCES public.category (id)
);
