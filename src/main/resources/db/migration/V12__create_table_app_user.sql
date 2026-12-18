CREATE TABLE public.app_user
(
    id bigserial NOT NULL,
    username text NOT NULL,
    password text NOT NULL,
    role text NOT NULL,
    enabled boolean NOT NULL,
    PRIMARY KEY (id)
);

CREATE UNIQUE INDEX idx_app_user_username_lower ON public.app_user (lower(username));
