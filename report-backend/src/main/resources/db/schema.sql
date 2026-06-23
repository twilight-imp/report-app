--
-- PostgreSQL database dump
--
-- Dumped from database version 16.13 (Debian 16.13-1.pgdg13+1)
-- Dumped by pg_dump version 16.13 (Debian 16.13-1.pgdg13+1)

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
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
-- Name: chart_templates; Type: TABLE; Schema: public; Owner: report_user
--

CREATE TABLE public.chart_templates (
    id uuid NOT NULL,
    aggregation character varying(255),
    chart_type character varying(255) NOT NULL,
    created_at timestamp(6) with time zone NOT NULL,
    is_active boolean NOT NULL,
    name character varying(255) NOT NULL,
    x_field character varying(255) NOT NULL,
    y_field character varying(255) NOT NULL,
    dataset_id uuid NOT NULL
);


ALTER TABLE public.chart_templates OWNER TO report_user;

--
-- Name: datasets; Type: TABLE; Schema: public; Owner: report_user
--

CREATE TABLE public.datasets (
    id uuid NOT NULL,
    created_at timestamp(6) with time zone NOT NULL,
    date_field character varying(255),
    description character varying(255),
    is_active boolean NOT NULL,
    name character varying(255) NOT NULL,
    source_name character varying(255) NOT NULL,
    source_type character varying(255) NOT NULL
);


ALTER TABLE public.datasets OWNER TO report_user;

--
-- Name: report_chart_template; Type: TABLE; Schema: public; Owner: report_user
--

CREATE TABLE public.report_chart_template (
    report_id uuid NOT NULL,
    chart_template_id uuid NOT NULL,
    sort_order integer NOT NULL
);


ALTER TABLE public.report_chart_template OWNER TO report_user;

--
-- Name: report_charts; Type: TABLE; Schema: public; Owner: report_user
--

CREATE TABLE public.report_charts (
    id uuid NOT NULL,
    created_at timestamp(6) with time zone NOT NULL,
    data_ref text NOT NULL,
    title character varying(255) NOT NULL,
    chart_template_id uuid NOT NULL,
    report_id uuid NOT NULL
);


ALTER TABLE public.report_charts OWNER TO report_user;

--
-- Name: report_dataset; Type: TABLE; Schema: public; Owner: report_user
--

CREATE TABLE public.report_dataset (
    report_id uuid NOT NULL,
    dataset_id uuid NOT NULL
);


ALTER TABLE public.report_dataset OWNER TO report_user;

--
-- Name: report_files; Type: TABLE; Schema: public; Owner: report_user
--

CREATE TABLE public.report_files (
    id uuid NOT NULL,
    created_at timestamp(6) with time zone NOT NULL,
    file_name character varying(255) NOT NULL,
    file_size_bytes bigint NOT NULL,
    mime_type character varying(255) NOT NULL,
    storage_key character varying(255) NOT NULL,
    report_id uuid NOT NULL
);


ALTER TABLE public.report_files OWNER TO report_user;

--
-- Name: report_schedule_chart_template; Type: TABLE; Schema: public; Owner: report_user
--

CREATE TABLE public.report_schedule_chart_template (
    schedule_id uuid NOT NULL,
    chart_template_id uuid NOT NULL,
    sort_order integer DEFAULT 0 NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL
);


ALTER TABLE public.report_schedule_chart_template OWNER TO report_user;

--
-- Name: report_schedule_dataset; Type: TABLE; Schema: public; Owner: report_user
--

CREATE TABLE public.report_schedule_dataset (
    schedule_id uuid NOT NULL,
    dataset_id uuid NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL
);


ALTER TABLE public.report_schedule_dataset OWNER TO report_user;

--
-- Name: report_schedules; Type: TABLE; Schema: public; Owner: report_user
--

CREATE TABLE public.report_schedules (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    name character varying(255) NOT NULL,
    enabled boolean DEFAULT true NOT NULL,
    archived boolean DEFAULT false NOT NULL,
    frequency character varying(32) NOT NULL,
    period_offset_days integer DEFAULT 0 NOT NULL,
    period_offset_anchor character varying(32) DEFAULT 'AFTER_PERIOD_END'::character varying NOT NULL,
    output_format character varying(16) DEFAULT 'PDF'::character varying NOT NULL,
    created_by uuid NOT NULL,
    last_run_at timestamp with time zone,
    next_run_at timestamp with time zone,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    CONSTRAINT report_schedules_frequency_chk CHECK (((frequency)::text = ANY ((ARRAY['MONTHLY'::character varying, 'QUARTERLY'::character varying, 'HALF_YEAR'::character varying, 'YEARLY'::character varying])::text[]))),
    CONSTRAINT report_schedules_offset_anchor_chk CHECK (((period_offset_anchor)::text = ANY ((ARRAY['BEFORE_PERIOD_END'::character varying, 'AFTER_PERIOD_END'::character varying])::text[]))),
    CONSTRAINT report_schedules_offset_days_chk CHECK (((period_offset_days >= 0) AND (period_offset_days <= 366)))
);


ALTER TABLE public.report_schedules OWNER TO report_user;

--
-- Name: report_text_descriptions; Type: TABLE; Schema: public; Owner: report_user
--

CREATE TABLE public.report_text_descriptions (
    id uuid NOT NULL,
    content text NOT NULL,
    created_at timestamp(6) with time zone NOT NULL,
    llm_model character varying(255) NOT NULL,
    chart_template_id uuid NOT NULL,
    report_id uuid NOT NULL
);


ALTER TABLE public.report_text_descriptions OWNER TO report_user;

--
-- Name: reports; Type: TABLE; Schema: public; Owner: report_user
--

CREATE TABLE public.reports (
    id uuid NOT NULL,
    finished_at timestamp(6) with time zone,
    output_format character varying(16) NOT NULL,
    period_from date NOT NULL,
    period_to date NOT NULL,
    report_name character varying(255) NOT NULL,
    started_at timestamp(6) with time zone,
    status character varying(64) NOT NULL,
    created_by uuid NOT NULL,
    is_archived boolean DEFAULT false NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    schedule_id uuid,
    CONSTRAINT reports_output_format_check CHECK (((output_format)::text = ANY ((ARRAY['PDF'::character varying, 'DOCX'::character varying])::text[]))),
    CONSTRAINT reports_status_check CHECK (((status)::text = ANY ((ARRAY['CREATED'::character varying, 'IN_PROGRESS'::character varying, 'COMPLETED'::character varying, 'FAILED'::character varying])::text[])))
);


ALTER TABLE public.reports OWNER TO report_user;

--
-- Name: user_notifications; Type: TABLE; Schema: public; Owner: report_user
--

CREATE TABLE public.user_notifications (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    user_id uuid NOT NULL,
    report_id uuid NOT NULL,
    kind character varying(32) NOT NULL,
    title character varying(512) NOT NULL,
    message text,
    read_at timestamp with time zone,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    CONSTRAINT user_notifications_kind_chk CHECK (((kind)::text = ANY ((ARRAY['REPORT_COMPLETED'::character varying, 'REPORT_FAILED'::character varying])::text[])))
);


ALTER TABLE public.user_notifications OWNER TO report_user;

--
-- Name: users; Type: TABLE; Schema: public; Owner: report_user
--

CREATE TABLE public.users (
    id uuid NOT NULL,
    display_name character varying(255) NOT NULL,
    external_id character varying(255) NOT NULL
);


ALTER TABLE public.users OWNER TO report_user;

--
-- Name: chart_templates chart_templates_pkey; Type: CONSTRAINT; Schema: public; Owner: report_user
--

ALTER TABLE ONLY public.chart_templates
    ADD CONSTRAINT chart_templates_pkey PRIMARY KEY (id);


--
-- Name: datasets datasets_pkey; Type: CONSTRAINT; Schema: public; Owner: report_user
--

ALTER TABLE ONLY public.datasets
    ADD CONSTRAINT datasets_pkey PRIMARY KEY (id);


--
-- Name: report_chart_template report_chart_template_pkey; Type: CONSTRAINT; Schema: public; Owner: report_user
--

ALTER TABLE ONLY public.report_chart_template
    ADD CONSTRAINT report_chart_template_pkey PRIMARY KEY (report_id, sort_order);


--
-- Name: report_charts report_charts_pkey; Type: CONSTRAINT; Schema: public; Owner: report_user
--

ALTER TABLE ONLY public.report_charts
    ADD CONSTRAINT report_charts_pkey PRIMARY KEY (id);


--
-- Name: report_files report_files_pkey; Type: CONSTRAINT; Schema: public; Owner: report_user
--

ALTER TABLE ONLY public.report_files
    ADD CONSTRAINT report_files_pkey PRIMARY KEY (id);


--
-- Name: report_schedule_chart_template report_schedule_chart_template_pkey; Type: CONSTRAINT; Schema: public; Owner: report_user
--

ALTER TABLE ONLY public.report_schedule_chart_template
    ADD CONSTRAINT report_schedule_chart_template_pkey PRIMARY KEY (schedule_id, chart_template_id);


--
-- Name: report_schedule_dataset report_schedule_dataset_pkey; Type: CONSTRAINT; Schema: public; Owner: report_user
--

ALTER TABLE ONLY public.report_schedule_dataset
    ADD CONSTRAINT report_schedule_dataset_pkey PRIMARY KEY (schedule_id, dataset_id);


--
-- Name: report_schedules report_schedules_pkey; Type: CONSTRAINT; Schema: public; Owner: report_user
--

ALTER TABLE ONLY public.report_schedules
    ADD CONSTRAINT report_schedules_pkey PRIMARY KEY (id);


--
-- Name: report_text_descriptions report_text_descriptions_pkey; Type: CONSTRAINT; Schema: public; Owner: report_user
--

ALTER TABLE ONLY public.report_text_descriptions
    ADD CONSTRAINT report_text_descriptions_pkey PRIMARY KEY (id);


--
-- Name: reports reports_pkey; Type: CONSTRAINT; Schema: public; Owner: report_user
--

ALTER TABLE ONLY public.reports
    ADD CONSTRAINT reports_pkey PRIMARY KEY (id);


--
-- Name: users ukcup9hom3h5cte4btcq935d0uu; Type: CONSTRAINT; Schema: public; Owner: report_user
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT ukcup9hom3h5cte4btcq935d0uu UNIQUE (external_id);


--
-- Name: user_notifications user_notifications_pkey; Type: CONSTRAINT; Schema: public; Owner: report_user
--

ALTER TABLE ONLY public.user_notifications
    ADD CONSTRAINT user_notifications_pkey PRIMARY KEY (id);


--
-- Name: users users_pkey; Type: CONSTRAINT; Schema: public; Owner: report_user
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_pkey PRIMARY KEY (id);


--
-- Name: idx_report_schedules_due; Type: INDEX; Schema: public; Owner: report_user
--

CREATE INDEX idx_report_schedules_due ON public.report_schedules USING btree (next_run_at) WHERE ((enabled = true) AND (archived = false) AND (next_run_at IS NOT NULL));


--
-- Name: idx_reports_schedule_id_created_at; Type: INDEX; Schema: public; Owner: report_user
--

CREATE INDEX idx_reports_schedule_id_created_at ON public.reports USING btree (schedule_id, created_at DESC) WHERE (schedule_id IS NOT NULL);


--
-- Name: idx_user_notifications_report; Type: INDEX; Schema: public; Owner: report_user
--

CREATE INDEX idx_user_notifications_report ON public.user_notifications USING btree (report_id);


--
-- Name: idx_user_notifications_user_unread; Type: INDEX; Schema: public; Owner: report_user
--

CREATE INDEX idx_user_notifications_user_unread ON public.user_notifications USING btree (user_id, created_at DESC) WHERE (read_at IS NULL);


--
-- Name: reports fk1rtk3jxoltr9pkb3bw0y20tvf; Type: FK CONSTRAINT; Schema: public; Owner: report_user
--

ALTER TABLE ONLY public.reports
    ADD CONSTRAINT fk1rtk3jxoltr9pkb3bw0y20tvf FOREIGN KEY (created_by) REFERENCES public.users(id);


--
-- Name: report_chart_template fk2g0wglwi28kvqr4o3yon2g5kp; Type: FK CONSTRAINT; Schema: public; Owner: report_user
--

ALTER TABLE ONLY public.report_chart_template
    ADD CONSTRAINT fk2g0wglwi28kvqr4o3yon2g5kp FOREIGN KEY (chart_template_id) REFERENCES public.chart_templates(id);


--
-- Name: report_files fk4dw3xknfdgv9hobmrrnsxs0ss; Type: FK CONSTRAINT; Schema: public; Owner: report_user
--

ALTER TABLE ONLY public.report_files
    ADD CONSTRAINT fk4dw3xknfdgv9hobmrrnsxs0ss FOREIGN KEY (report_id) REFERENCES public.reports(id);


--
-- Name: report_charts fk4turqijy13pry0sl92brsfbmo; Type: FK CONSTRAINT; Schema: public; Owner: report_user
--

ALTER TABLE ONLY public.report_charts
    ADD CONSTRAINT fk4turqijy13pry0sl92brsfbmo FOREIGN KEY (report_id) REFERENCES public.reports(id);


--
-- Name: report_text_descriptions fka6hejvkt327mn1arwh623ce90; Type: FK CONSTRAINT; Schema: public; Owner: report_user
--

ALTER TABLE ONLY public.report_text_descriptions
    ADD CONSTRAINT fka6hejvkt327mn1arwh623ce90 FOREIGN KEY (report_id) REFERENCES public.reports(id);


--
-- Name: report_charts fka7y2l4vb2xlpab25fx46h0jsg; Type: FK CONSTRAINT; Schema: public; Owner: report_user
--

ALTER TABLE ONLY public.report_charts
    ADD CONSTRAINT fka7y2l4vb2xlpab25fx46h0jsg FOREIGN KEY (chart_template_id) REFERENCES public.chart_templates(id);


--
-- Name: report_dataset fkgd4ywrd1tirpxoiba44xkppve; Type: FK CONSTRAINT; Schema: public; Owner: report_user
--

ALTER TABLE ONLY public.report_dataset
    ADD CONSTRAINT fkgd4ywrd1tirpxoiba44xkppve FOREIGN KEY (dataset_id) REFERENCES public.datasets(id);


--
-- Name: chart_templates fkqt3qj9og01t805gb6cko2cq5x; Type: FK CONSTRAINT; Schema: public; Owner: report_user
--

ALTER TABLE ONLY public.chart_templates
    ADD CONSTRAINT fkqt3qj9og01t805gb6cko2cq5x FOREIGN KEY (dataset_id) REFERENCES public.datasets(id);


--
-- Name: report_dataset fkrh1pgpdckhpw8n8hbp959sh06; Type: FK CONSTRAINT; Schema: public; Owner: report_user
--

ALTER TABLE ONLY public.report_dataset
    ADD CONSTRAINT fkrh1pgpdckhpw8n8hbp959sh06 FOREIGN KEY (report_id) REFERENCES public.reports(id);


--
-- Name: report_text_descriptions fksls3japnsn8fe5eot7656agxw; Type: FK CONSTRAINT; Schema: public; Owner: report_user
--

ALTER TABLE ONLY public.report_text_descriptions
    ADD CONSTRAINT fksls3japnsn8fe5eot7656agxw FOREIGN KEY (chart_template_id) REFERENCES public.chart_templates(id);


--
-- Name: report_chart_template fktjwdp328ebcccssq224kim98j; Type: FK CONSTRAINT; Schema: public; Owner: report_user
--

ALTER TABLE ONLY public.report_chart_template
    ADD CONSTRAINT fktjwdp328ebcccssq224kim98j FOREIGN KEY (report_id) REFERENCES public.reports(id);


--
-- Name: report_schedule_chart_template report_schedule_chart_template_chart_template_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: report_user
--

ALTER TABLE ONLY public.report_schedule_chart_template
    ADD CONSTRAINT report_schedule_chart_template_chart_template_id_fkey FOREIGN KEY (chart_template_id) REFERENCES public.chart_templates(id);


--
-- Name: report_schedule_chart_template report_schedule_chart_template_schedule_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: report_user
--

ALTER TABLE ONLY public.report_schedule_chart_template
    ADD CONSTRAINT report_schedule_chart_template_schedule_id_fkey FOREIGN KEY (schedule_id) REFERENCES public.report_schedules(id) ON DELETE CASCADE;


--
-- Name: report_schedule_dataset report_schedule_dataset_dataset_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: report_user
--

ALTER TABLE ONLY public.report_schedule_dataset
    ADD CONSTRAINT report_schedule_dataset_dataset_id_fkey FOREIGN KEY (dataset_id) REFERENCES public.datasets(id);


--
-- Name: report_schedule_dataset report_schedule_dataset_schedule_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: report_user
--

ALTER TABLE ONLY public.report_schedule_dataset
    ADD CONSTRAINT report_schedule_dataset_schedule_id_fkey FOREIGN KEY (schedule_id) REFERENCES public.report_schedules(id) ON DELETE CASCADE;


--
-- Name: report_schedules report_schedules_created_by_fkey; Type: FK CONSTRAINT; Schema: public; Owner: report_user
--

ALTER TABLE ONLY public.report_schedules
    ADD CONSTRAINT report_schedules_created_by_fkey FOREIGN KEY (created_by) REFERENCES public.users(id);


--
-- Name: reports reports_schedule_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: report_user
--

ALTER TABLE ONLY public.reports
    ADD CONSTRAINT reports_schedule_id_fkey FOREIGN KEY (schedule_id) REFERENCES public.report_schedules(id) ON DELETE SET NULL;


--
-- Name: user_notifications user_notifications_report_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: report_user
--

ALTER TABLE ONLY public.user_notifications
    ADD CONSTRAINT user_notifications_report_id_fkey FOREIGN KEY (report_id) REFERENCES public.reports(id) ON DELETE CASCADE;


--
-- Name: user_notifications user_notifications_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: report_user
--

ALTER TABLE ONLY public.user_notifications
    ADD CONSTRAINT user_notifications_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


--
-- PostgreSQL database dump complete
--


