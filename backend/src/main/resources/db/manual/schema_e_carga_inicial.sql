-- ============================================================================
-- GVS Terceirizações — Script SQL de Criação das Tabelas e Carga Inicial
-- Banco de Dados Relacional (MySQL 8.0+)
-- Projeto Interdisciplinar — 3º Semestre (ADS · FATEC Indaiatuba · Grupo H)
--
-- Este script cria um banco isolado (`gvs_pi_demonstracao`) com as seis tabelas
-- do modelo relacional e o contador interno de contratos, com suas chaves e restrições UNIQUE
-- e CHECK. Cada tabela de domínio recebe 5 registros; o contador tem uma linha.
--
-- Nota: o backend Spring Boot cria/atualiza o banco operacional (`gvs_terceirizacoes`)
-- via Hibernate. Para login real, utilize o cadastro do aplicativo e o procedimento
-- do primeiro administrador descrito em backend/PERFIS_DE_ACESSO.md.
-- ============================================================================

CREATE DATABASE IF NOT EXISTS gvs_pi_demonstracao
	CHARACTER SET utf8mb4
	COLLATE utf8mb4_unicode_ci;

USE gvs_pi_demonstracao;

-- ----------------------------------------------------------------------------
-- 1. Estrutura das tabelas (DDL)
-- ----------------------------------------------------------------------------

CREATE TABLE users (
	id BINARY(16) NOT NULL,
	name VARCHAR(255) NOT NULL,
	email VARCHAR(255) NOT NULL,
	password VARCHAR(255) NOT NULL,
	role VARCHAR(16) NOT NULL DEFAULT 'USER',
	created_at DATETIME(6) NOT NULL,
	updated_at DATETIME(6) NOT NULL,
	CONSTRAINT pk_users PRIMARY KEY (id),
	CONSTRAINT uk_users_email UNIQUE (email),
	CONSTRAINT chk_users_role CHECK (role IN ('ADM', 'USER'))
) ENGINE=InnoDB;

CREATE TABLE clients (
	id BINARY(16) NOT NULL,
	legal_name VARCHAR(255) NOT NULL,
	cnpj VARCHAR(18) NOT NULL,
	email VARCHAR(255) NOT NULL,
	phone VARCHAR(20) NOT NULL,
	address VARCHAR(255),
	status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
	created_at DATETIME(6) NOT NULL,
	updated_at DATETIME(6) NOT NULL,
	CONSTRAINT pk_clients PRIMARY KEY (id),
	CONSTRAINT uk_clients_cnpj UNIQUE (cnpj),
	CONSTRAINT chk_clients_status CHECK (status IN ('ACTIVE', 'INACTIVE'))
) ENGINE=InnoDB;

CREATE TABLE providers (
	id BINARY(16) NOT NULL,
	name VARCHAR(255) NOT NULL,
	tax_id VARCHAR(18) NOT NULL,
	specialty VARCHAR(255) NOT NULL,
	email VARCHAR(255) NOT NULL,
	phone VARCHAR(20) NOT NULL,
	available BOOLEAN NOT NULL DEFAULT TRUE,
	CONSTRAINT pk_providers PRIMARY KEY (id),
	CONSTRAINT uk_providers_tax_id UNIQUE (tax_id)
) ENGINE=InnoDB;

CREATE TABLE contracts (
	id BINARY(16) NOT NULL,
	number VARCHAR(32),
	client_id BINARY(16) NOT NULL,
	provider_id BINARY(16) NOT NULL,
	start_date DATE NOT NULL,
	end_date DATE,
	agreed_value DECIMAL(15,2),
	status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
	created_at DATETIME(6) NOT NULL,
	updated_at DATETIME(6) NOT NULL,
	CONSTRAINT pk_contracts PRIMARY KEY (id),
	CONSTRAINT uk_contracts_number UNIQUE (number),
	CONSTRAINT fk_contracts_client FOREIGN KEY (client_id) REFERENCES clients (id),
	CONSTRAINT fk_contracts_provider FOREIGN KEY (provider_id) REFERENCES providers (id),
	CONSTRAINT chk_contracts_status CHECK (status IN ('ACTIVE', 'CLOSED'))
) ENGINE=InnoDB;

CREATE TABLE contract_counter (
	id INT NOT NULL,
	next_value BIGINT NOT NULL,
	CONSTRAINT pk_contract_counter PRIMARY KEY (id),
	CONSTRAINT chk_contract_counter CHECK (id = 1 AND next_value > 0)
) ENGINE=InnoDB;

CREATE TABLE service_orders (
	id BINARY(16) NOT NULL,
	contract_id BINARY(16) NOT NULL,
	description VARCHAR(1000) NOT NULL,
	execution_date DATE NOT NULL,
	status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
	created_at DATETIME(6) NOT NULL,
	updated_at DATETIME(6) NOT NULL,
	CONSTRAINT pk_service_orders PRIMARY KEY (id),
	CONSTRAINT fk_so_contract FOREIGN KEY (contract_id) REFERENCES contracts (id),
	CONSTRAINT chk_so_status CHECK (status IN ('PENDING', 'IN_PROGRESS', 'COMPLETED', 'CANCELED'))
) ENGINE=InnoDB;

CREATE TABLE histories (
	id BINARY(16) NOT NULL,
	action VARCHAR(255) NOT NULL,
	entity VARCHAR(255) NOT NULL,
	document_id VARCHAR(255),
	details JSON,
	date DATETIME(6) NOT NULL,
	CONSTRAINT pk_histories PRIMARY KEY (id)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 2. Carga inicial fictícia (DML — mínimo de 5 linhas por tabela)
-- ----------------------------------------------------------------------------

-- Hash sintético de 60 caracteres para contas demonstrativas (sem uso para login real).
SET @hash_demo = CONCAT('$2a$10$', REPEAT('.', 53));

INSERT INTO users (id, name, email, password, role, created_at, updated_at) VALUES
	(UNHEX(LPAD('0101', 32, '0')), 'Administrador Demo', 'admin@example.test',     @hash_demo, 'ADM',  NOW(6), NOW(6)),
	(UNHEX(LPAD('0102', 32, '0')), 'Operador 1',         'operador1@example.test', @hash_demo, 'USER', NOW(6), NOW(6)),
	(UNHEX(LPAD('0103', 32, '0')), 'Operador 2',         'operador2@example.test', @hash_demo, 'USER', NOW(6), NOW(6)),
	(UNHEX(LPAD('0104', 32, '0')), 'Operador 3',         'operador3@example.test', @hash_demo, 'USER', NOW(6), NOW(6)),
	(UNHEX(LPAD('0105', 32, '0')), 'Operador 4',         'operador4@example.test', @hash_demo, 'USER', NOW(6), NOW(6));

INSERT INTO clients (id, legal_name, cnpj, email, phone, address, status, created_at, updated_at) VALUES
	(UNHEX(LPAD('0201', 32, '0')), 'Vila Serena Condomínios', '72600001000188', 'contato@vilaserena.example', '19900000101', 'Rua das Magnólias, 248 — Jardim Primavera, Indaiatuba/SP — CEP 13340-120', 'ACTIVE', NOW(6), NOW(6)),
	(UNHEX(LPAD('0202', 32, '0')), 'Horizonte Centro Empresarial', '72600002000122', 'contato@horizonteempresarial.example', '19900000102', 'Av. das Palmeiras, 920, bloco B — Parque Empresarial, Indaiatuba/SP — CEP 13347-310', 'ACTIVE', NOW(6), NOW(6)),
	(UNHEX(LPAD('0203', 32, '0')), 'Jardins do Sol Residencial', '72600003000177', 'contato@jardinsdosol.example', '19900000103', 'Rua dos Ipês, 135 — Jardim Bela Vista, Salto/SP — CEP 13320-180', 'ACTIVE', NOW(6), NOW(6)),
	(UNHEX(LPAD('0204', 32, '0')), 'Clínica Vale Sereno', '72600004000111', 'contato@valesereno.example', '19900000104', 'Av. Lago Sereno, 560, sala 12 — Centro, Indaiatuba/SP — CEP 13330-240', 'ACTIVE', NOW(6), NOW(6)),
	(UNHEX(LPAD('0205', 32, '0')), 'Pátio das Acácias Comércio', '72600005000166', 'contato@patiodasacacias.example', '19900000105', 'Rua das Acácias, 780 — Vila Nova, Itu/SP — CEP 13300-450', 'ACTIVE', NOW(6), NOW(6));

INSERT INTO providers (id, name, tax_id, specialty, email, phone, available) VALUES
	(UNHEX(LPAD('0301', 32, '0')), 'Marina Duarte', '85240370168', 'Limpeza e conservação', 'marina.duarte@profissionais.example', '19900000201', TRUE),
	(UNHEX(LPAD('0302', 32, '0')), 'Rafael Monteiro', '85240370249', 'Portaria e controle de acesso', 'rafael.monteiro@profissionais.example', '19900000202', FALSE),
	(UNHEX(LPAD('0303', 32, '0')), 'Camila Nogueira', '85240370320', 'Jardinagem', 'camila.nogueira@profissionais.example', '19900000203', TRUE),
	(UNHEX(LPAD('0304', 32, '0')), 'Bruno Azevedo', '85240370400', 'Manutenção predial', 'bruno.azevedo@profissionais.example', '19900000204', TRUE),
	(UNHEX(LPAD('0305', 32, '0')), 'Larissa Peixoto', '85240370591', 'Recepção e atendimento', 'larissa.peixoto@profissionais.example', '19900000205', TRUE);

INSERT INTO contracts (id, number, client_id, provider_id, start_date, end_date, agreed_value, status, created_at, updated_at) VALUES
	(UNHEX(LPAD('0401', 32, '0')), '00001/2026', UNHEX(LPAD('0201', 32, '0')), UNHEX(LPAD('0301', 32, '0')), '2026-09-01', '2026-12-15', 6850.00, 'ACTIVE', NOW(6), NOW(6)),
	(UNHEX(LPAD('0402', 32, '0')), '00002/2026', UNHEX(LPAD('0202', 32, '0')), UNHEX(LPAD('0302', 32, '0')), '2026-06-01', '2027-05-31', 12400.00, 'ACTIVE', NOW(6), NOW(6)),
	(UNHEX(LPAD('0403', 32, '0')), '00003/2026', UNHEX(LPAD('0203', 32, '0')), UNHEX(LPAD('0303', 32, '0')), '2026-10-01', '2026-12-20', 2800.00, 'ACTIVE', NOW(6), NOW(6)),
	(UNHEX(LPAD('0404', 32, '0')), '00004/2026', UNHEX(LPAD('0204', 32, '0')), UNHEX(LPAD('0304', 32, '0')), '2026-11-01', '2027-10-31', 9200.00, 'ACTIVE', NOW(6), NOW(6)),
	(UNHEX(LPAD('0405', 32, '0')), '00005/2026', UNHEX(LPAD('0205', 32, '0')), UNHEX(LPAD('0305', 32, '0')), '2026-08-15', '2026-12-29', 5600.00, 'ACTIVE', NOW(6), NOW(6));

INSERT INTO contract_counter (id, next_value) VALUES (1, 6);

INSERT INTO service_orders (id, contract_id, description, execution_date, status, created_at, updated_at) VALUES
	(UNHEX(LPAD('0501', 32, '0')), UNHEX(LPAD('0401', 32, '0')), 'Higienização das áreas comuns e vidros do bloco administrativo', '2026-11-30', 'PENDING', NOW(6), NOW(6)),
	(UNHEX(LPAD('0502', 32, '0')), UNHEX(LPAD('0402', 32, '0')), 'Controle de acesso de visitantes e conferência de entregas na portaria', '2026-12-01', 'IN_PROGRESS', NOW(6), NOW(6)),
	(UNHEX(LPAD('0503', 32, '0')), UNHEX(LPAD('0403', 32, '0')), 'Poda de arbustos e manutenção dos canteiros da entrada principal', '2026-11-27', 'COMPLETED', NOW(6), NOW(6)),
	(UNHEX(LPAD('0504', 32, '0')), UNHEX(LPAD('0404', 32, '0')), 'Inspeção dos quadros elétricos e manutenção preventiva da iluminação', '2026-12-02', 'CANCELED', NOW(6), NOW(6)),
	(UNHEX(LPAD('0505', 32, '0')), UNHEX(LPAD('0405', 32, '0')), 'Recepção dos lojistas e organização do atendimento do estacionamento', '2026-12-05', 'PENDING', NOW(6), NOW(6));

INSERT INTO histories (id, action, entity, document_id, details, date) VALUES
	(UNHEX(LPAD('0601', 32, '0')), 'CREATE', 'ServiceOrder', BIN_TO_UUID(UNHEX(LPAD('0501', 32, '0'))), JSON_OBJECT('source', 'demo'), NOW(6)),
	(UNHEX(LPAD('0602', 32, '0')), 'CREATE', 'ServiceOrder', BIN_TO_UUID(UNHEX(LPAD('0502', 32, '0'))), JSON_OBJECT('source', 'demo'), NOW(6)),
	(UNHEX(LPAD('0603', 32, '0')), 'CREATE', 'ServiceOrder', BIN_TO_UUID(UNHEX(LPAD('0503', 32, '0'))), JSON_OBJECT('source', 'demo'), NOW(6)),
	(UNHEX(LPAD('0604', 32, '0')), 'CREATE', 'ServiceOrder', BIN_TO_UUID(UNHEX(LPAD('0504', 32, '0'))), JSON_OBJECT('source', 'demo'), NOW(6)),
	(UNHEX(LPAD('0605', 32, '0')), 'CREATE', 'ServiceOrder', BIN_TO_UUID(UNHEX(LPAD('0505', 32, '0'))), JSON_OBJECT('source', 'demo'), NOW(6));
