INSERT IGNORE INTO usuarios (matricula, nome, senha, tipo, multa_acumulada)
VALUES ('admin', 'Administrador', '$2a$12$16Vi4vbyzsc3qMOgn14lAeps2pYlEeerU7XzU6MWvNO5IakPHkbtS', 'ADMINISTRADOR', 0.0);

INSERT IGNORE INTO usuarios (matricula, nome, senha, tipo, multa_acumulada)
VALUES ('2024001', 'Ana Silva', '$2a$12$9igfRwOc85EObxKcKTlMOOEbN3veVpqwW7hD3KUv/WrPALUiVAj7W', 'ALUNO', 0.0);

INSERT IGNORE INTO usuarios (matricula, nome, senha, tipo, multa_acumulada)
VALUES ('PROF01', 'Carlos Mendes', '$2a$12$YnRIeX2xA1scV0DtsUdhFuyhJHCXUUMrnCtIvepg/L/rta23foMo2', 'PROFESSOR', 0.0);

UPDATE usuarios
SET senha = '$2a$12$16Vi4vbyzsc3qMOgn14lAeps2pYlEeerU7XzU6MWvNO5IakPHkbtS'
WHERE matricula = 'admin' AND senha = '123';

UPDATE usuarios
SET senha = '$2a$12$9igfRwOc85EObxKcKTlMOOEbN3veVpqwW7hD3KUv/WrPALUiVAj7W'
WHERE matricula = '2024001' AND senha = '1234';

UPDATE usuarios
SET senha = '$2a$12$YnRIeX2xA1scV0DtsUdhFuyhJHCXUUMrnCtIvepg/L/rta23foMo2'
WHERE matricula = 'PROF01' AND senha = '1234';

INSERT IGNORE INTO livros (codigo, titulo, autor, disponivel)
VALUES (101, 'Clean Code', 'Robert C. Martin', TRUE);

INSERT IGNORE INTO livros (codigo, titulo, autor, disponivel)
VALUES (102, 'Arquitetura Limpa', 'Robert C. Martin', TRUE);

INSERT IGNORE INTO livros (codigo, titulo, autor, disponivel)
VALUES (103, 'Java Efetivo', 'Joshua Bloch', TRUE);
