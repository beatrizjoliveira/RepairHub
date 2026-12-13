CREATE DATABASE IF NOT EXISTS assistencia
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE assistencia;

DROP TABLE IF EXISTS peca;
DROP TABLE IF EXISTS servico;
DROP TABLE IF EXISTS cadastro_aparelho;
DROP TABLE IF EXISTS orcamento;
DROP TABLE IF EXISTS cliente;

-- CLIENTE
CREATE TABLE cliente (
    id_cliente INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    telefone VARCHAR(20),
    email VARCHAR(100)
);

-- ORCAMENTO
CREATE TABLE orcamento (
    id_orcamento INT AUTO_INCREMENT PRIMARY KEY,
    id_cliente INT NOT NULL,
    valor_orcamento DECIMAL(10,2) NOT NULL DEFAULT 0,

    CONSTRAINT fk_orcamento_cliente
    FOREIGN KEY (id_cliente)
    REFERENCES cliente(id_cliente)
    ON DELETE CASCADE
);

-- APARELHO
CREATE TABLE cadastro_aparelho (
    id_aparelho INT AUTO_INCREMENT PRIMARY KEY,
    sistema_operacional VARCHAR(50) NOT NULL,
    armazenamento VARCHAR(30) NOT NULL,
    descricao_do_problema VARCHAR(255)
);

-- SERVICO
CREATE TABLE servico (
    id_servico INT AUTO_INCREMENT PRIMARY KEY,
    id_orcamento INT NOT NULL,
    tipo_de_servico VARCHAR(100) NOT NULL,

    CONSTRAINT fk_servico_orcamento
    FOREIGN KEY (id_orcamento)
    REFERENCES orcamento(id_orcamento)
    ON DELETE CASCADE
);

-- PECA
CREATE TABLE peca (
    id_peca INT AUTO_INCREMENT PRIMARY KEY,
    id_orcamento INT NOT NULL,
    tipo VARCHAR(100) NOT NULL,
    quantidade DOUBLE NOT NULL DEFAULT 1,

    CONSTRAINT fk_peca_orcamento
    FOREIGN KEY (id_orcamento)
    REFERENCES orcamento(id_orcamento)
    ON DELETE CASCADE
);

-- DADOS INICIAIS

INSERT INTO cliente(nome, telefone, email)
VALUES
('Maria Souza','(13) 99999-1111','maria@email.com'),
('João Pereira','(13) 98888-2222','joao@email.com');

INSERT INTO orcamento(id_cliente, valor_orcamento)
VALUES
(1,250.00),
(2,180.00);

INSERT INTO cadastro_aparelho
(sistema_operacional, armazenamento, descricao_do_problema)
VALUES
('Android 13','128 GB','Tela quebrada'),
('iOS 17','256 GB','Nao liga');

INSERT INTO servico(id_orcamento, tipo_de_servico)
VALUES
(1,'Troca de tela'),
(2,'Troca de fonte');

INSERT INTO peca(id_orcamento, tipo, quantidade)
VALUES
(1,'Tela AMOLED',1),
(2,'Fonte 65W',1);

USE assistencia;
SELECT id_cliente, nome FROM cliente;
SELECT id_orcamento, id_cliente FROM orcamento;

SELECT * FROM orcamento;