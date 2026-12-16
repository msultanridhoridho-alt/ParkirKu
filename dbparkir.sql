--
-- PostgreSQL database dump
--

\restrict 6Z72PaSxH8wH97QykUAcaTZmbmgoCXg4R7kGt313G7z3aQmztFK2NaeUHf8zrKh

-- Dumped from database version 18.7
-- Dumped by pg_dump version 18.7

-- Started on 2026-12-16 10:24:34

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- TOC entry 220 (class 1259 OID 16423)
-- Name: jenis_kendaraan; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.jenis_kendaraan (
    id_jenis integer NOT NULL,
    nama_jenis character varying(20) NOT NULL
);


ALTER TABLE public.jenis_kendaraan OWNER TO postgres;

--
-- TOC entry 219 (class 1259 OID 16422)
-- Name: jenis_kendaraan_id_jenis_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.jenis_kendaraan_id_jenis_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.jenis_kendaraan_id_jenis_seq OWNER TO postgres;

--
-- TOC entry 5072 (class 0 OID 0)
-- Dependencies: 219
-- Name: jenis_kendaraan_id_jenis_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.jenis_kendaraan_id_jenis_seq OWNED BY public.jenis_kendaraan.id_jenis;


--
-- TOC entry 222 (class 1259 OID 16434)
-- Name: kendaraan; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.kendaraan (
    id_kendaraan integer NOT NULL,
    nomor_plat character varying(20) NOT NULL,
    id_jenis integer NOT NULL
);


ALTER TABLE public.kendaraan OWNER TO postgres;

--
-- TOC entry 221 (class 1259 OID 16433)
-- Name: kendaraan_id_kendaraan_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.kendaraan_id_kendaraan_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.kendaraan_id_kendaraan_seq OWNER TO postgres;

--
-- TOC entry 5073 (class 0 OID 0)
-- Dependencies: 221
-- Name: kendaraan_id_kendaraan_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.kendaraan_id_kendaraan_seq OWNED BY public.kendaraan.id_kendaraan;


--
-- TOC entry 224 (class 1259 OID 16451)
-- Name: slot_parkir; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.slot_parkir (
    id_slot integer NOT NULL,
    nomor_slot character varying(10) NOT NULL,
    id_jenis integer NOT NULL,
    keterangan character varying(80) DEFAULT ''::character varying NOT NULL
);


ALTER TABLE public.slot_parkir OWNER TO postgres;

--
-- TOC entry 223 (class 1259 OID 16450)
-- Name: slot_parkir_id_slot_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.slot_parkir_id_slot_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.slot_parkir_id_slot_seq OWNER TO postgres;

--
-- TOC entry 5074 (class 0 OID 0)
-- Dependencies: 223
-- Name: slot_parkir_id_slot_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.slot_parkir_id_slot_seq OWNED BY public.slot_parkir.id_slot;


--
-- TOC entry 226 (class 1259 OID 16468)
-- Name: tarif_parkir; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.tarif_parkir (
    id_tarif integer NOT NULL,
    id_jenis integer NOT NULL,
    tarif_per_jam numeric(12,0) NOT NULL,
    CONSTRAINT tarif_parkir_tarif_per_jam_check CHECK ((tarif_per_jam > (0)::numeric))
);


ALTER TABLE public.tarif_parkir OWNER TO postgres;

--
-- TOC entry 225 (class 1259 OID 16467)
-- Name: tarif_parkir_id_tarif_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.tarif_parkir_id_tarif_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.tarif_parkir_id_tarif_seq OWNER TO postgres;

--
-- TOC entry 5075 (class 0 OID 0)
-- Dependencies: 225
-- Name: tarif_parkir_id_tarif_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.tarif_parkir_id_tarif_seq OWNED BY public.tarif_parkir.id_tarif;


--
-- TOC entry 228 (class 1259 OID 16484)
-- Name: transaksi_parkir; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.transaksi_parkir (
    id_transaksi integer NOT NULL,
    id_kendaraan integer NOT NULL,
    id_slot integer NOT NULL,
    id_tarif integer NOT NULL,
    waktu_masuk timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    waktu_keluar timestamp with time zone,
    total_biaya numeric(12,0),
    CONSTRAINT transaksi_parkir_check CHECK ((waktu_keluar >= waktu_masuk)),
    CONSTRAINT transaksi_parkir_total_biaya_check CHECK ((total_biaya >= (0)::numeric))
);


ALTER TABLE public.transaksi_parkir OWNER TO postgres;

--
-- TOC entry 227 (class 1259 OID 16483)
-- Name: transaksi_parkir_id_transaksi_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.transaksi_parkir_id_transaksi_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.transaksi_parkir_id_transaksi_seq OWNER TO postgres;

--
-- TOC entry 5076 (class 0 OID 0)
-- Dependencies: 227
-- Name: transaksi_parkir_id_transaksi_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.transaksi_parkir_id_transaksi_seq OWNED BY public.transaksi_parkir.id_transaksi;


--
-- TOC entry 4876 (class 2604 OID 16426)
-- Name: jenis_kendaraan id_jenis; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.jenis_kendaraan ALTER COLUMN id_jenis SET DEFAULT nextval('public.jenis_kendaraan_id_jenis_seq'::regclass);


--
-- TOC entry 4877 (class 2604 OID 16437)
-- Name: kendaraan id_kendaraan; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.kendaraan ALTER COLUMN id_kendaraan SET DEFAULT nextval('public.kendaraan_id_kendaraan_seq'::regclass);


--
-- TOC entry 4878 (class 2604 OID 16454)
-- Name: slot_parkir id_slot; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.slot_parkir ALTER COLUMN id_slot SET DEFAULT nextval('public.slot_parkir_id_slot_seq'::regclass);


--
-- TOC entry 4880 (class 2604 OID 16471)
-- Name: tarif_parkir id_tarif; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.tarif_parkir ALTER COLUMN id_tarif SET DEFAULT nextval('public.tarif_parkir_id_tarif_seq'::regclass);


--
-- TOC entry 4881 (class 2604 OID 16487)
-- Name: transaksi_parkir id_transaksi; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.transaksi_parkir ALTER COLUMN id_transaksi SET DEFAULT nextval('public.transaksi_parkir_id_transaksi_seq'::regclass);


--
-- TOC entry 5058 (class 0 OID 16423)
-- Dependencies: 220
-- Data for Name: jenis_kendaraan; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.jenis_kendaraan (id_jenis, nama_jenis) FROM stdin;
1	Motor
2	Mobil
3	Bus
4	Truk
5	Sepeda
\.


--
-- TOC entry 5060 (class 0 OID 16434)
-- Dependencies: 222
-- Data for Name: kendaraan; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.kendaraan (id_kendaraan, nomor_plat, id_jenis) FROM stdin;
1	DEMO005	1
2	DEMO003	1
3	DEMO001	1
4	DEMO004	2
5	DEMO002	2
\.


--
-- TOC entry 5062 (class 0 OID 16451)
-- Dependencies: 224
-- Data for Name: slot_parkir; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.slot_parkir (id_slot, nomor_slot, id_jenis, keterangan) FROM stdin;
1	A01	1	
2	B01	2	
3	A02	1	
4	B02	2	
5	A03	1	
6	B03	2	
7	A04	1	
8	B04	2	
9	A05	1	
10	B05	2	
11	A06	1	
12	B06	2	
13	A07	1	
14	B07	2	
15	A08	1	
16	B08	2	
17	A09	1	
18	B09	2	
19	A10	1	
20	B10	2	
\.


--
-- TOC entry 5064 (class 0 OID 16468)
-- Dependencies: 226
-- Data for Name: tarif_parkir; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.tarif_parkir (id_tarif, id_jenis, tarif_per_jam) FROM stdin;
2	2	5000
3	1	3000
4	5	1000
5	4	15000
6	3	10000
\.


--
-- TOC entry 5066 (class 0 OID 16484)
-- Dependencies: 228
-- Data for Name: transaksi_parkir; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.transaksi_parkir (id_transaksi, id_kendaraan, id_slot, id_tarif, waktu_masuk, waktu_keluar, total_biaya) FROM stdin;
1	1	1	3	2026-12-11 10:00:00+07	2026-12-11 10:30:00+07	3000
2	2	1	3	2026-12-13 10:00:00+07	2026-12-13 10:30:00+07	3000
3	3	1	3	2026-12-15 10:00:00+07	2026-12-15 10:30:00+07	3000
4	4	2	2	2026-12-12 10:00:00+07	2026-12-12 10:30:00+07	5000
5	5	2	2	2026-12-14 10:00:00+07	2026-12-14 10:30:00+07	5000
\.


--
-- TOC entry 5077 (class 0 OID 0)
-- Dependencies: 219
-- Name: jenis_kendaraan_id_jenis_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.jenis_kendaraan_id_jenis_seq', 5, true);


--
-- TOC entry 5078 (class 0 OID 0)
-- Dependencies: 221
-- Name: kendaraan_id_kendaraan_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.kendaraan_id_kendaraan_seq', 5, true);


--
-- TOC entry 5079 (class 0 OID 0)
-- Dependencies: 223
-- Name: slot_parkir_id_slot_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.slot_parkir_id_slot_seq', 20, true);


--
-- TOC entry 5080 (class 0 OID 0)
-- Dependencies: 225
-- Name: tarif_parkir_id_tarif_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.tarif_parkir_id_tarif_seq', 6, true);


--
-- TOC entry 5081 (class 0 OID 0)
-- Dependencies: 227
-- Name: transaksi_parkir_id_transaksi_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.transaksi_parkir_id_transaksi_seq', 5, true);


--
-- TOC entry 4887 (class 2606 OID 16432)
-- Name: jenis_kendaraan jenis_kendaraan_nama_jenis_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.jenis_kendaraan
    ADD CONSTRAINT jenis_kendaraan_nama_jenis_key UNIQUE (nama_jenis);


--
-- TOC entry 4889 (class 2606 OID 16430)
-- Name: jenis_kendaraan jenis_kendaraan_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.jenis_kendaraan
    ADD CONSTRAINT jenis_kendaraan_pkey PRIMARY KEY (id_jenis);


--
-- TOC entry 4891 (class 2606 OID 16444)
-- Name: kendaraan kendaraan_nomor_plat_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.kendaraan
    ADD CONSTRAINT kendaraan_nomor_plat_key UNIQUE (nomor_plat);


--
-- TOC entry 4893 (class 2606 OID 16442)
-- Name: kendaraan kendaraan_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.kendaraan
    ADD CONSTRAINT kendaraan_pkey PRIMARY KEY (id_kendaraan);


--
-- TOC entry 4895 (class 2606 OID 16461)
-- Name: slot_parkir slot_parkir_nomor_slot_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.slot_parkir
    ADD CONSTRAINT slot_parkir_nomor_slot_key UNIQUE (nomor_slot);


--
-- TOC entry 4897 (class 2606 OID 16459)
-- Name: slot_parkir slot_parkir_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.slot_parkir
    ADD CONSTRAINT slot_parkir_pkey PRIMARY KEY (id_slot);


--
-- TOC entry 4899 (class 2606 OID 16477)
-- Name: tarif_parkir tarif_parkir_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.tarif_parkir
    ADD CONSTRAINT tarif_parkir_pkey PRIMARY KEY (id_tarif);


--
-- TOC entry 4903 (class 2606 OID 16497)
-- Name: transaksi_parkir transaksi_parkir_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.transaksi_parkir
    ADD CONSTRAINT transaksi_parkir_pkey PRIMARY KEY (id_transaksi);


--
-- TOC entry 4900 (class 1259 OID 16514)
-- Name: kendaraan_aktif; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX kendaraan_aktif ON public.transaksi_parkir USING btree (id_kendaraan) WHERE (waktu_keluar IS NULL);


--
-- TOC entry 4901 (class 1259 OID 16513)
-- Name: slot_aktif; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX slot_aktif ON public.transaksi_parkir USING btree (id_slot) WHERE (waktu_keluar IS NULL);


--
-- TOC entry 4904 (class 2606 OID 16445)
-- Name: kendaraan kendaraan_id_jenis_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.kendaraan
    ADD CONSTRAINT kendaraan_id_jenis_fkey FOREIGN KEY (id_jenis) REFERENCES public.jenis_kendaraan(id_jenis);


--
-- TOC entry 4905 (class 2606 OID 16462)
-- Name: slot_parkir slot_parkir_id_jenis_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.slot_parkir
    ADD CONSTRAINT slot_parkir_id_jenis_fkey FOREIGN KEY (id_jenis) REFERENCES public.jenis_kendaraan(id_jenis);


--
-- TOC entry 4906 (class 2606 OID 16478)
-- Name: tarif_parkir tarif_parkir_id_jenis_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.tarif_parkir
    ADD CONSTRAINT tarif_parkir_id_jenis_fkey FOREIGN KEY (id_jenis) REFERENCES public.jenis_kendaraan(id_jenis);


--
-- TOC entry 4907 (class 2606 OID 16498)
-- Name: transaksi_parkir transaksi_parkir_id_kendaraan_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.transaksi_parkir
    ADD CONSTRAINT transaksi_parkir_id_kendaraan_fkey FOREIGN KEY (id_kendaraan) REFERENCES public.kendaraan(id_kendaraan);


--
-- TOC entry 4908 (class 2606 OID 16503)
-- Name: transaksi_parkir transaksi_parkir_id_slot_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.transaksi_parkir
    ADD CONSTRAINT transaksi_parkir_id_slot_fkey FOREIGN KEY (id_slot) REFERENCES public.slot_parkir(id_slot);


--
-- TOC entry 4909 (class 2606 OID 16508)
-- Name: transaksi_parkir transaksi_parkir_id_tarif_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.transaksi_parkir
    ADD CONSTRAINT transaksi_parkir_id_tarif_fkey FOREIGN KEY (id_tarif) REFERENCES public.tarif_parkir(id_tarif);


-- Completed on 2026-12-16 10:24:35

--
-- PostgreSQL database dump complete
--

\unrestrict 6Z72PaSxH8wH97QykUAcaTZmbmgoCXg4R7kGt313G7z3aQmztFK2NaeUHf8zrKh

