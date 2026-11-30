-- 1. Modifica a coluna ID_USUARIO da tabela que já existia para o tipo correto numérico
ALTER TABLE TB_USUARIO MODIFY (ID_USUARIO NUMBER(19, 0));

-- 2. Modifica a coluna ID_GESTOR na tabela de projetos para o tipo numérico
ALTER TABLE TB_GAB_PROJETO MODIFY (id_gestor NUMBER(19, 0));

-- 3. Agora que os tipos são idênticos (NUMBER), temos o vínculo de chave estrangeira de forma segura
ALTER TABLE TB_GAB_PROJETO
ADD CONSTRAINT FK_PROJETO_GESTOR
FOREIGN KEY (id_gestor) REFERENCES TB_USUARIO(ID_USUARIO);