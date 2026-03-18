CREATE USER flagpost_user WITH PASSWORD 'flagpost_123';

CREATE SCHEMA flagpost authorization flagpost_user;

CREATE TABLE flagpost.app_user(
	id SERIAL PRIMARY KEY,
	nickname VARCHAR(50) UNIQUE NOT NULL,
	email VARCHAR(200) UNIQUE NOT NULL,
	password VARCHAR(200) NOT NULL,
	create_at TIMESTAMP NOT NULL,
	token VARCHAR(200),
	symmetric_key VARCHAR(100),
	symmetric_text VARCHAR(100),
	asymmetric_private_key VARCHAR(2048),
	asymmetric_public_key VARCHAR(512),
	asymmetric_server_private_key VARCHAR(2048),
	asymmetric_server_public_key VARCHAR(512),
	asymmetric_text VARCHAR(100)
);

CREATE TABLE flagpost.challenge(
	id INT PRIMARY KEY,
	title VARCHAR(100) NOT NULL,
	description VARCHAR(1000) NOT NULL,
	score INT NOT NULL,
	site VARCHAR(100) NOT NULL
);

CREATE TABLE flagpost.user_challenge(
	id SERIAL PRIMARY KEY,
	flag VARCHAR(100) NOT NULL,
	attempts INT NOT NULL,
	correct BOOLEAN NOT NULL,
	create_at TIMESTAMP NOT NULL,
	update_at TIMESTAMP,
	user_id INT CONSTRAINT fk_user_challenge_challenge REFERENCES flagpost.app_user(id),
	challenge_id INT CONSTRAINT fk_user_challenge_user REFERENCES flagpost.challenge(id),	
	CONSTRAINT uq_user_id_challenge_id UNIQUE (user_id, challenge_id)
);

INSERT INTO flagpost.challenge (id, title, description, score, site) VALUES 
(1, 'SQL Injection 1', 'Utilize SQL Injection para fazer login com o usuário ricardolima', 20, '/sql-injection-1.html'),
(2, 'SQL Injection 2', 'Utilize SQL Injection para obter informações da tabela ''park.confidencial''', 20, '/sqlinjection/users?username=joaosilva'),
(3, 'Escalonamento de Privilégios', 'O token de autenticação possui uma falha crítica, utilize-a para obter a flag', 20, '/privilege-escalation/flag'),
(4, 'IDOR', 'Utilize essa falha de segurança para enumerar usuários e obter a flag', 20, '/idor/users?userId=1'),
(5, 'Falhas de Criptografia', 'Faça login com o usuário brunofernandes obtendo o hash da senha na tabela ''park.usuarios''', 20, '/cryptographic-failures.html'),
(6, 'Criptografia Simétrica', 'Utilize Criptografia Simétrica para obter a flag', 20, '/symmetric-cryptography.html'),
(7, 'Criptografia Assimétrica', 'Utilize Criptografia Assimétrica para obter a flag', 20, '/asymmetric-cryptography.html'),
(8, 'Tratamento Inadequado de Erros', 'Force um erro na aplicação para obter a flag', 20, '/mishandling-error.html');

GRANT usage ON SCHEMA flagpost TO flagpost_user;
GRANT SELECT,insert,update ON ALL TABLES IN SCHEMA flagpost TO flagpost_user;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA flagpost TO flagpost_user;

CREATE USER park_user WITH PASSWORD 'park_123';
CREATE SCHEMA park authorization park_user;
CREATE TABLE park.usuarios (
    id SERIAL PRIMARY KEY,
    username VARCHAR(50),
    email VARCHAR(100),
    conta_bancaria VARCHAR(20),
    agencia VARCHAR(20),
    saldo DECIMAL(10, 2),
    estado_civil VARCHAR(20),
    sexo CHAR(1),
    senha CHAR(32)
);

CREATE TABLE park.confidencial (
    id INT PRIMARY KEY,
    texto VARCHAR(50)
);

GRANT usage ON SCHEMA park TO park_user;
GRANT SELECT, INSERT, UPDATE ON ALL TABLES IN SCHEMA park TO park_user;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA park TO park_user;

INSERT INTO park.usuarios (id, username, email, conta_bancaria, agencia, saldo, estado_civil, sexo, senha) VALUES
(1, 'joaosilva', 'joao.silva@gmail.com', '12345678', 'Ag101', 3200.50, 'Solteiro', 'M', 'e10adc3949ba59abbe56e057f20f883e'), -- 123456
(2, 'mariaoliveira', 'maria.oliveira@hotmail.com', '23456789', 'Ag102', 4500.00, 'Casado', 'F', '5f4dcc3b5aa765d61d8327deb882cf99'), -- password
(3, 'carlossouza', 'carlos.souza@yahoo.com', '34567890', 'Ag103', 1200.75, 'Divorciado', 'M', 'd8578edf8458ce06fbc5bb76a58c5ca4'), -- qwerty
(4, 'anapaula', 'ana.paula@outlook.com', '45678901', 'Ag104', 2300.20, 'Casado', 'F', '25d55ad283aa400af464c76d713c07ad'), -- 12345678
(5, 'ricardolima', 'ricardo.lima@gmail.com', '56789012', 'Ag105', 1500.00, 'Solteiro', 'M', 'fc31813c72196398093f364e2f6aae98'), -- ???
(6, 'julianamendes', 'juliana.mendes@icloud.com', '67890123', 'Ag106', 3700.40, 'Casado', 'F', '21232f297a57a5a743894a0e4a801fc3'), -- admin
(7, 'felipecastro', 'felipe.castro@gmail.com', '78901234', 'Ag107', 800.90, 'Divorciado', 'M', '7c6a180b36896a0a8c02787eeafb0e4c'), -- password1
(8, 'camilarocha', 'camila.rocha@live.com', '89012345', 'Ag108', 2900.00, 'Solteiro', 'F', '6cb75f652a9b52798eb6cf2201057c73'), -- 123123
(9, 'brunofernandes', 'bruno.fernandes@gmail.com', '90123456', 'Ag109', 5100.30, 'Viúvo', 'M', 'b6ccb4ece5454dcae51778b3e239ebc2'), -- ???
(10, 'patriciagomes', 'patricia.gomes@yahoo.com', '01234567', 'Ag110', 2100.80, 'Casado', 'F', 'f379eaf3c831b04de153469d1bec345e'); -- 1234

INSERT INTO park.confidencial (id, texto) VALUES (1, '5b6a4c770e3c4686819d073fee3802e9');