INSERT INTO public.app_user (username, password, role, enabled) VALUES
('admin', '{argon2}$argon2id$v=19$m=16384,t=2,p=1$TxCGRVOcOOOcHq1t28hCxA$EHoKrI3a9sGQ+7Z3FjRPY5ow7BKW3nOROaAVYGNOG94', 'ADMIN', true),
('ana.ribeiro', '{argon2}$argon2id$v=19$m=16384,t=2,p=1$LQ6devbWB/Bkq2SKm7cKbg$0ODGNP7jw0G08t0fzeibCQB2Fjuo5yVSKMIas0Wrhaw', 'CUSTOMER', true),
('bruno.lima', '{argon2}$argon2id$v=19$m=16384,t=2,p=1$CCGSiXUbLYH+rzMGOLAmZg$2whDE4omW06xctDncZbK5tiD/zM4TRE+e7hpeiCaaxA', 'CUSTOMER', true),
('carla.souza', '{argon2}$argon2id$v=19$m=16384,t=2,p=1$3hY71bhfr52LgipIqmHRiw$fBKP77pPkjIDbbOIWkwq+mKxF+wDWWaVQgKrs8TQIrs', 'CUSTOMER', true),
('diego.rocha', '{argon2}$argon2id$v=19$m=16384,t=2,p=1$R9Y1JOTbPhGO6UesSLz56Q$voVHOwFWeLjH7qpnIqi/l1w/+ehiQ44WPUBNZPNHnIE', 'CUSTOMER', true),
('eletrosilva', '{argon2}$argon2id$v=19$m=16384,t=2,p=1$PsqyuTdh6Ctk1AMxBfwpjA$GFRSRni3CiH7PeDgjdNLuY+EddL2qSAzxtoPKOvxx34', 'PROVIDER', true),
('marcos.pereira', '{argon2}$argon2id$v=19$m=16384,t=2,p=1$M8DmrV5LqdZuM0mRdcIkyw$SpV1yhBWTAv1ReDT2wRHMvv+LLcJdNf8Aj0dus+Kuvw', 'PROVIDER', true),
('hidrofacil', '{argon2}$argon2id$v=19$m=16384,t=2,p=1$lbq6bw571ucx3tYeHtUAiw$dEGpvbLXi5gvuYPNU2Iy5OJUY4kkQrLRBhs/5AKJmXI', 'PROVIDER', true),
('jose.alves', '{argon2}$argon2id$v=19$m=16384,t=2,p=1$B7FS43T5siEI4cM21lChQA$vEdgDme9ecoNME0YJbBWOM4Nlo4f8xMILemveuf2jSI', 'PROVIDER', true),
('renata.gomes', '{argon2}$argon2id$v=19$m=16384,t=2,p=1$SERH9d2fxiUkVn/Xc2HKfQ$qI1GvrcuegfjIdFSv4pgYC3OYVgl3YEtfgzIlYgxNiM', 'PROVIDER', true),
('paulo.dias', '{argon2}$argon2id$v=19$m=16384,t=2,p=1$xwImOF1+wqwmMSduQ5Kgjg$XvIjFZ5l6KlaYt1AYVzmYvSvOSrLvrX+XlcWMUDfUbQ', 'PROVIDER', true),
('luiz.costa', '{argon2}$argon2id$v=19$m=16384,t=2,p=1$3gyLvWWH8Lgg90fq1NCI7w$/if0eqZw9hkq5301bwwHWM0q+tv7PLlGJdGMb9j1954', 'PROVIDER', true),
('climafrio', '{argon2}$argon2id$v=19$m=16384,t=2,p=1$Ww96hFJGujKKp4P5CUYkDA$uL9wdcYhY+Tg21O7qh1iMm+0MqLHAG3A7Ku+Xr4o4cs', 'PROVIDER', true);

UPDATE public.customer SET user_id = (SELECT id FROM public.app_user WHERE username = 'ana.ribeiro') WHERE cpf = '15881399803';
UPDATE public.customer SET user_id = (SELECT id FROM public.app_user WHERE username = 'bruno.lima') WHERE cpf = '69879730917';
UPDATE public.customer SET user_id = (SELECT id FROM public.app_user WHERE username = 'carla.souza') WHERE cpf = '11417075350';
UPDATE public.customer SET user_id = (SELECT id FROM public.app_user WHERE username = 'diego.rocha') WHERE cpf = '64556815177';

UPDATE public.service_provider SET user_id = (SELECT id FROM public.app_user WHERE username = 'eletrosilva') WHERE document = '77848648000147';
UPDATE public.service_provider SET user_id = (SELECT id FROM public.app_user WHERE username = 'marcos.pereira') WHERE document = '88447294072';
UPDATE public.service_provider SET user_id = (SELECT id FROM public.app_user WHERE username = 'hidrofacil') WHERE document = '87663440000107';
UPDATE public.service_provider SET user_id = (SELECT id FROM public.app_user WHERE username = 'jose.alves') WHERE document = '55761698757';
UPDATE public.service_provider SET user_id = (SELECT id FROM public.app_user WHERE username = 'renata.gomes') WHERE document = '16897684600';
UPDATE public.service_provider SET user_id = (SELECT id FROM public.app_user WHERE username = 'paulo.dias') WHERE document = '97880932054';
UPDATE public.service_provider SET user_id = (SELECT id FROM public.app_user WHERE username = 'luiz.costa') WHERE document = '81967273138';
UPDATE public.service_provider SET user_id = (SELECT id FROM public.app_user WHERE username = 'climafrio') WHERE document = '02978753000100';
