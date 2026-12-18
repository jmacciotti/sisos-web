ALTER TABLE public.service_provider
ADD COLUMN user_id bigint,
ADD FOREIGN KEY (user_id) REFERENCES public.app_user (id),
ADD CONSTRAINT uk_service_provider_user_id UNIQUE (user_id);
