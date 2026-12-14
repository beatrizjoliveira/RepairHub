CREATE DATABASE IF NOT EXISTS assistencia
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE assistencia;

-- a ordem importa por causa das chaves estrangeiras:
-- orcamento depende de cliente e de cadastro_aparelho
DROP TABLE IF EXISTS peca;
DROP TABLE IF EXISTS servico;
DROP TABLE IF EXISTS orcamento;
DROP TABLE IF EXISTS cadastro_aparelho;
DROP TABLE IF EXISTS cliente;

-- CLIENTE (10 atributos)
CREATE TABLE cliente (
    id_cliente INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    telefone VARCHAR(20) NOT NULL,
    email VARCHAR(100),
    bairro VARCHAR(80) NOT NULL,
    endereco VARCHAR(150) NOT NULL,
    cidade VARCHAR(80) NOT NULL,
    estado CHAR(2) NOT NULL,
    cep CHAR(8) NOT NULL,
    data_cadastro DATE NOT NULL
);

-- APARELHO (10 atributos)
CREATE TABLE cadastro_aparelho (
    id_aparelho INT AUTO_INCREMENT PRIMARY KEY,
    sistema_operacional VARCHAR(50) NOT NULL,
    armazenamento VARCHAR(30) NOT NULL,
    descricao_do_problema VARCHAR(255),
    imei CHAR(15) NOT NULL,
    cor VARCHAR(30) NOT NULL,
    estado_conservacao VARCHAR(20) NOT NULL,
    acessorios VARCHAR(150),
    data_entrada DATE NOT NULL,
    numero_serie VARCHAR(50)
);

-- ORCAMENTO (10 atributos)
-- 1:n com cliente (um cliente tem vários orçamentos)
-- 1:1 com aparelho (UNIQUE em id_aparelho: cada aparelho tem no máximo 1 orçamento)
-- valor_bruto e valor_orcamento são CALCULADOS pelo sistema (serviços + peças - desconto)
CREATE TABLE orcamento (
    id_orcamento INT AUTO_INCREMENT PRIMARY KEY,
    id_cliente INT NOT NULL,
    id_aparelho INT NOT NULL,
    valor_bruto DECIMAL(10,2) NOT NULL DEFAULT 0,
    desconto DECIMAL(5,2) NOT NULL DEFAULT 0,
    valor_orcamento DECIMAL(10,2) NOT NULL DEFAULT 0,
    data_criacao DATE NOT NULL,
    data_validade DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'ABERTO',
    observacoes VARCHAR(255),
    CONSTRAINT uq_orcamento_aparelho UNIQUE (id_aparelho),
    CONSTRAINT ck_orcamento_desconto CHECK (desconto BETWEEN 0 AND 100),
    CONSTRAINT fk_orcamento_cliente
        FOREIGN KEY (id_cliente)
        REFERENCES cliente(id_cliente)
        ON DELETE CASCADE,
    CONSTRAINT fk_orcamento_aparelho
        FOREIGN KEY (id_aparelho)
        REFERENCES cadastro_aparelho(id_aparelho)
        ON DELETE CASCADE
);

-- SERVICO (10 atributos) - 1:n com orcamento
CREATE TABLE servico (
    id_servico INT AUTO_INCREMENT PRIMARY KEY,
    id_orcamento INT NOT NULL,
    tipo_de_servico VARCHAR(100) NOT NULL,
    descricao VARCHAR(255),
    preco DECIMAL(10,2) NOT NULL DEFAULT 0,
    tempo_estimado_horas DECIMAL(5,2) NOT NULL DEFAULT 0,
    garantia_dias INT NOT NULL DEFAULT 0,
    tecnico_responsavel VARCHAR(100) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDENTE',
    data_execucao DATE,
    CONSTRAINT fk_servico_orcamento
        FOREIGN KEY (id_orcamento)
        REFERENCES orcamento(id_orcamento)
        ON DELETE CASCADE
);

-- PECA (10 atributos) - 1:n com orcamento
CREATE TABLE peca (
    id_peca INT AUTO_INCREMENT PRIMARY KEY,
    id_orcamento INT NOT NULL,
    tipo VARCHAR(100) NOT NULL,
    quantidade DOUBLE NOT NULL DEFAULT 1,
    nome VARCHAR(100) NOT NULL,
    unidade_medida VARCHAR(20),
    preco_unitario DECIMAL(10,2) NOT NULL DEFAULT 0,
    garantia_meses INT NOT NULL DEFAULT 0,
    fornecedor VARCHAR(100),
    codigo VARCHAR(30),
    CONSTRAINT fk_peca_orcamento
        FOREIGN KEY (id_orcamento)
        REFERENCES orcamento(id_orcamento)
        ON DELETE CASCADE
);

-- DADOS INICIAIS
INSERT INTO cliente (nome, telefone, email, bairro, endereco, cidade, estado, cep, data_cadastro)
VALUES
    ('Maria Souza', '(13) 99999-1111', 'maria@email.com', 'Centro', 'Rua das Flores, 100', 'Santos', 'SP', '11010000', CURDATE()),
    ('João Pereira', '(13) 98888-2222', 'joao@email.com', 'Boa Vista', 'Av. Brasil, 250', 'São Vicente', 'SP', '11310000', CURDATE());

INSERT INTO cadastro_aparelho
    (sistema_operacional, armazenamento, descricao_do_problema, imei, cor, estado_conservacao, acessorios, data_entrada, numero_serie)
VALUES
    ('Android 13', '128 GB', 'Tela quebrada', '356938035643809', 'Preto', 'Regular', 'Carregador e capa', CURDATE(), 'R58M123ABC'),
    ('iOS 17', '256 GB', 'Nao liga', '490154203237518', 'Branco', 'Bom', 'Somente o aparelho', CURDATE(), NULL);

-- cada aparelho aparece em no máximo 1 orçamento (1:1)
-- orçamento 1: serviço 100,00 + peça 150,00 = 250,00 (sem desconto)
-- orçamento 2: serviço 60,00 + peça 120,00 = 180,00, com 10% de desconto = 162,00
INSERT INTO orcamento (id_cliente, id_aparelho, valor_bruto, desconto, valor_orcamento, data_criacao, data_validade, status, observacoes)
VALUES
    (1, 1, 250.00, 0, 250.00, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 15 DAY), 'ABERTO', 'Cliente aguarda aprovação'),
    (2, 2, 180.00, 10, 162.00, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 15 DAY), 'APROVADO', 'Desconto de fidelidade');

INSERT INTO servico (id_orcamento, tipo_de_servico, descricao, preco, tempo_estimado_horas, garantia_dias, tecnico_responsavel, status, data_execucao)
VALUES
    (1, 'Troca de tela', 'Substituição do display e teste de touch', 100.00, 1.50, 90, 'Carlos Lima', 'PENDENTE', NULL),
    (2, 'Troca de fonte', 'Substituição da fonte de alimentação', 60.00, 1.00, 90, 'Carlos Lima', 'EM_ANDAMENTO', NULL);

INSERT INTO peca (id_orcamento, tipo, quantidade, nome, unidade_medida, preco_unitario, garantia_meses, fornecedor, codigo)
VALUES
    (1, 'Tela', 1, 'Tela AMOLED', 'unidade', 150.00, 6, 'TechParts', 'TL-001'),
    (2, 'Fonte', 1, 'Fonte 65W', 'unidade', 120.00, 3, 'TechParts', 'FT-065');

USE assistencia;
SELECT id_cliente, nome FROM cliente;
SELECT id_orcamento, id_cliente, id_aparelho, valor_bruto, desconto, valor_orcamento FROM orcamento;
SELECT * FROM orcamento;
