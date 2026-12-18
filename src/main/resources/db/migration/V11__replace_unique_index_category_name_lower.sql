DROP INDEX public.idx_category_name;

CREATE UNIQUE INDEX idx_category_name_lower ON public.category (lower(name));
