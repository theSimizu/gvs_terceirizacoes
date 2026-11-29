-- ============================================================================
-- GVS Terceirizações — Script SQL de Criação das Tabelas e Carga Inicial
-- Banco de Dados Relacional (MySQL 8.0+)
-- Projeto Interdisciplinar — 3º Semestre (ADS · FATEC Indaiatuba · Grupo H)
--
-- Este script cria um banco isolado (`gvs_pi_demonstracao`) com as seis tabelas
-- do modelo relacional, suas chaves primárias, estrangeiras, restrições UNIQUE
-- e CHECK, e carrega 5 registros fictícios por tabela.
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
	client_id BINARY(16) NOT NULL,
	provider_id BINARY(16) NOT NULL,
	start_date DATE NOT NULL,
	end_date DATE,
	agreed_value DECIMAL(15,2),
	status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
	created_at DATETIME(6) NOT NULL,
	updated_at DATETIME(6) NOT NULL,
	CONSTRAINT pk_contracts PRIMARY KEY (id),
	CONSTRAINT fk_contracts_client FOREIGN KEY (client_id) REFERENCES clients (id),
	CONSTRAINT fk_contracts_provider FOREIGN KEY (provider_id) REFERENCES providers (id),
	CONSTRAINT chk_contracts_status CHECK (status IN ('ACTIVE', 'CLOSED'))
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
	(UNHEX(LPAD('0201', 32, '0')), 'Cliente Exemplo 1 Ltda', '00000000000001', 'cliente1@example.test', '19900000001', 'Rua Exemplo, 100 - Indaiatuba/SP', 'ACTIVE',   NOW(6), NOW(6)),
	(UNHEX(LPAD('0202', 32, '0')), 'Cliente Exemplo 2 Ltda', '00000000000002', 'cliente2@example.test', '19900000002', 'Av. Exemplo, 200 - Indaiatuba/SP', 'ACTIVE',   NOW(6), NOW(6)),
	(UNHEX(LPAD('0203', 32, '0')), 'Cliente Exemplo 3 Ltda', '00000000000003', 'cliente3@example.test', '19900000003', 'Rua Exemplo, 300 - Indaiatuba/SP', 'ACTIVE',   NOW(6), NOW(6)),
	(UNHEX(LPAD('0204', 32, '0')), 'Cliente Pessoa Física 4', '00000000004',   'cliente4@example.test', '19900000004', 'Rua Exemplo, 400 - Indaiatuba/SP', 'ACTIVE',   NOW(6), NOW(6)),
	(UNHEX(LPAD('0205', 32, '0')), 'Cliente Exemplo 5 Ltda', '00000000000005', 'cliente5@example.test', '19900000005', 'Av. Exemplo, 500 - Indaiatuba/SP', 'INACTIVE', NOW(6), NOW(6));

INSERT INTO providers (id, name, tax_id, specialty, email, phone, available) VALUES
	(UNHEX(LPAD('0301', 32, '0')), 'Prestador Exemplo 1', '00000000001', 'Limpeza',    'prestador1@example.test', '19900000011', TRUE),
	(UNHEX(LPAD('0302', 32, '0')), 'Prestador Exemplo 2', '00000000002', 'Elétrica',   'prestador2@example.test', '19900000012', TRUE),
	(UNHEX(LPAD('0303', 32, '0')), 'Prestador Exemplo 3', '00000000003', 'Portaria',   'prestador3@example.test', '19900000013', TRUE),
	(UNHEX(LPAD('0304', 32, '0')), 'Prestador Exemplo 4', '00000000004', 'Hidráulica', 'prestador4@example.test', '19900000014', TRUE),
	(UNHEX(LPAD('0305', 32, '0')), 'Prestador Exemplo 5', '00000000005', 'Manutenção', 'prestador5@example.test', '19900000015', FALSE);

INSERT INTO contracts (id, client_id, provider_id, start_date, end_date, agreed_value, status, created_at, updated_at) VALUES
	(UNHEX(LPAD('0401', 32, '0')), UNHEX(LPAD('0201', 32, '0')), UNHEX(LPAD('0301', 32, '0')), '2026-11-01', '2026-11-30',  500.00, 'ACTIVE', NOW(6), NOW(6)),
	(UNHEX(LPAD('0402', 32, '0')), UNHEX(LPAD('0202', 32, '0')), UNHEX(LPAD('0302', 32, '0')), '2026-11-01', '2026-11-30', 1000.00, 'ACTIVE', NOW(6), NOW(6)),
	(UNHEX(LPAD('0403', 32, '0')), UNHEX(LPAD('0203', 32, '0')), UNHEX(LPAD('0303', 32, '0')), '2026-11-01', '2026-11-30', 1500.00, 'ACTIVE', NOW(6), NOW(6)),
	(UNHEX(LPAD('0404', 32, '0')), UNHEX(LPAD('0204', 32, '0')), UNHEX(LPAD('0304', 32, '0')), '2026-11-01', '2026-11-30', 2000.00, 'ACTIVE', NOW(6), NOW(6)),
	(UNHEX(LPAD('0405', 32, '0')), UNHEX(LPAD('0205', 32, '0')), UNHEX(LPAD('0305', 32, '0')), '2026-11-01', '2026-11-30', 2500.00, 'CLOSED', NOW(6), NOW(6));

INSERT INTO service_orders (id, contract_id, description, execution_date, status, created_at, updated_at) VALUES
	(UNHEX(LPAD('0501', 32, '0')), UNHEX(LPAD('0401', 32, '0')), 'Serviço demonstrativo 1 - Limpeza pós-obra',          '2026-11-11', 'PENDING',     NOW(6), NOW(6)),
	(UNHEX(LPAD('0502', 32, '0')), UNHEX(LPAD('0402', 32, '0')), 'Serviço demonstrativo 2 - Manutenção elétrica',       '2026-11-12', 'IN_PROGRESS', NOW(6), NOW(6)),
	(UNHEX(LPAD('0503', 32, '0')), UNHEX(LPAD('0403', 32, '0')), 'Serviço demonstrativo 3 - Plantão de portaria',       '2026-11-13', 'COMPLETED',   NOW(6), NOW(6)),
	(UNHEX(LPAD('0504', 32, '0')), UNHEX(LPAD('0404', 32, '0')), 'Serviço demonstrativo 4 - Reparo hidráulico',         '2026-11-14', 'CANCELED',    NOW(6), NOW(6)),
	(UNHEX(LPAD('0505', 32, '0')), UNHEX(LPAD('0405', 32, '0')), 'Serviço demonstrativo 5 - Inspeção preventiva geral', '2026-11-15', 'PENDING',     NOW(6), NOW(6));

INSERT INTO histories (id, action, entity, document_id, details, date) VALUES
	(UNHEX(LPAD('0601', 32, '0')), 'CREATE', 'ServiceOrder', BIN_TO_UUID(UNHEX(LPAD('0501', 32, '0'))), JSON_OBJECT('source', 'demo'), NOW(6)),
	(UNHEX(LPAD('0602', 32, '0')), 'CREATE', 'ServiceOrder', BIN_TO_UUID(UNHEX(LPAD('0502', 32, '0'))), JSON_OBJECT('source', 'demo'), NOW(6)),
	(UNHEX(LPAD('0603', 32, '0')), 'CREATE', 'ServiceOrder', BIN_TO_UUID(UNHEX(LPAD('0503', 32, '0'))), JSON_OBJECT('source', 'demo'), NOW(6)),
	(UNHEX(LPAD('0604', 32, '0')), 'CREATE', 'ServiceOrder', BIN_TO_UUID(UNHEX(LPAD('0504', 32, '0'))), JSON_OBJECT('source', 'demo'), NOW(6)),
	(UNHEX(LPAD('0605', 32, '0')), 'CREATE', 'ServiceOrder', BIN_TO_UUID(UNHEX(LPAD('0505', 32, '0'))), JSON_OBJECT('source', 'demo'), NOW(6));
