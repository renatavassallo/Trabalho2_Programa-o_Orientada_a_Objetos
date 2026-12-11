CREATE TABLE IF NOT EXISTS usuarios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    matricula VARCHAR(30) NOT NULL UNIQUE,
    nome VARCHAR(120) NOT NULL,
    senha VARCHAR(255) NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    multa_acumulada DOUBLE NOT NULL DEFAULT 0.0
);

CREATE TABLE IF NOT EXISTS livros (
    id INT AUTO_INCREMENT PRIMARY KEY,
    codigo INT NOT NULL UNIQUE,
    titulo VARCHAR(180) NOT NULL,
    autor VARCHAR(120) NOT NULL,
    disponivel BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS emprestimos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    usuario_matricula VARCHAR(30) NOT NULL,
    livro_codigo INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'SOLICITADO',
    data_solicitacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_devolucao DATETIME NULL,
    CONSTRAINT fk_emp_usuario FOREIGN KEY (usuario_matricula) REFERENCES usuarios(matricula),
    CONSTRAINT fk_emp_livro FOREIGN KEY (livro_codigo) REFERENCES livros(codigo)
);

CREATE TABLE IF NOT EXISTS multas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    emprestimo_id INT NOT NULL,
    usuario_matricula VARCHAR(30) NOT NULL,
    dias_atraso INT NOT NULL,
    valor DECIMAL(12,2) NOT NULL,
    paga BOOLEAN NOT NULL DEFAULT FALSE,
    data_geracao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_multa_emp FOREIGN KEY (emprestimo_id) REFERENCES emprestimos(id),
    CONSTRAINT fk_multa_user FOREIGN KEY (usuario_matricula) REFERENCES usuarios(matricula)
);

CREATE TABLE IF NOT EXISTS auditoria (
    id INT AUTO_INCREMENT PRIMARY KEY,
    usuario_matricula VARCHAR(30) NULL,
    acao VARCHAR(100) NOT NULL,
    detalhes TEXT NULL,
    data_hora DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Adequacao do banco para a nova arquitetura.

ALTER TABLE emprestimos
    ADD COLUMN IF NOT EXISTS data_prevista_devolucao DATE;

ALTER TABLE emprestimos
    ALTER COLUMN status SET DEFAULT 'SOLICITADO';

UPDATE emprestimos
    SET status = 'SOLICITADO'
    WHERE status = 'PENDENTE';

ALTER TABLE multas
    ALTER COLUMN valor DECIMAL(12,2);
