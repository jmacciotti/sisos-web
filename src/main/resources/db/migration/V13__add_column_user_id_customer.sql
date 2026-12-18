ALTER TABLE public.customer
ADD COLUMN user_id bigint,
ADD FOREIGN KEY (user_id) REFERENCES public.app_user (id),
ADD CONSTRAINT uk_customer_user_id UNIQUE (user_id);
