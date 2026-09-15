-- 1) Criar as tabelas tabuada e automóvel

DROP TABLE IF EXISTS tabuada;
DROP TABLE IF EXISTS automovel;

CREATE TABLE automovel (
    id INT AUTO_INCREMENT PRIMARY KEY,
    carro_moto VARCHAR(1) NOT NULL,
    placa VARCHAR(7) NOT NULL,
    marca VARCHAR(50) NOT NULL,
    modelo VARCHAR(50) NOT NULL,
    proprietario VARCHAR(100) NOT NULL
);

CREATE TABLE tabuada (
    id INT AUTO_INCREMENT PRIMARY KEY,
    n1 INT NOT NULL,
    n2 INT NOT NULL,
    resultado INT NOT NULL
);

-- 2) Criar uma stored procedure que não recebe nenhum parâmetro
-- e que vai preencher a tabela tabuada com a tabuada do 1 até o 10.

DELIMITER //

CREATE PROCEDURE sp_preencher_tabuada()
BEGIN
    DECLARE v_n1 INT DEFAULT 1;
    DECLARE v_n2 INT DEFAULT 1;

    WHILE v_n1 <= 10 DO
        SET v_n2 = 1;
        WHILE v_n2 <= 10 DO
            INSERT INTO tabuada (n1, n2, resultado)
            VALUES (v_n1, v_n2, v_n1 * v_n2);
            SET v_n2 = v_n2 + 1;
        END WHILE;
        SET v_n1 = v_n1 + 1;
    END WHILE;
END//

DELIMITER ;

-- 3) Chamar a stored procedure do item 2

CALL sp_preencher_tabuada();

-- 4) Criar uma stored procedure que recebe 2 parâmetros de entrada
-- para os valores de n1 e n2 e 1 parâmetro de saída para retornar
-- o id da tabela tabuada que tem essa conta.

DELIMITER //

CREATE PROCEDURE sp_buscar_id_conta(
    IN p_n1 INT,
    IN p_n2 INT,
    OUT p_id INT
)
BEGIN
    SELECT id
    INTO p_id
    FROM tabuada
    WHERE n1 = p_n1 AND n2 = p_n2
    LIMIT 1;
END//

DELIMITER ;

-- 5) Chamar a stored procedure do item 4 e como exibir o
-- resultado retornado.

CALL sp_buscar_id_conta(2, 3, @id_conta);
SELECT @id_conta AS id_conta;

-- 6) Criar uma stored procedure que recebe 1 parâmetro de entrada
-- e saída. Mostrar a chamada da stored procedure e como exibir o
-- resultado retornado.
-- Se o número recebido por parâmetro for primo, deve retornar o
-- próprio número
-- Se o número recebido por parâmetro não for primo, deve retornar
-- o próprio número multiplicado pela quantidade de vezes que o
-- número é o resultado de uma tabuada armazenada na tabela

DELIMITER //

CREATE PROCEDURE sp_calcular_numero(INOUT p_numero INT)
BEGIN
    DECLARE v_divisor INT DEFAULT 2;
    DECLARE v_primo INT DEFAULT 1;
    DECLARE v_qtd INT DEFAULT 0;

    IF p_numero < 2 THEN
        SET v_primo = 0;
    ELSE
        WHILE v_divisor <= p_numero DIV 2 DO
            IF p_numero MOD v_divisor = 0 THEN
                SET v_primo = 0;
            END IF;
            SET v_divisor = v_divisor + 1;
        END WHILE;
    END IF;

    IF v_primo = 1 THEN
        SET p_numero = p_numero;
    ELSE
        SELECT COUNT(*)
        INTO v_qtd
        FROM tabuada
        WHERE resultado = p_numero;

        SET p_numero = p_numero * v_qtd;
    END IF;
END//

DELIMITER ;

-- 7) Chamar 3x a stored procedure do item 6 e como exibir o
-- resultado retornado.
-- Número primo
-- Número que é resultado da tabuada
-- Número que não é resultado da tabuada

SET @numero = 7;
CALL sp_calcular_numero(@numero);
SELECT @numero AS numero_primo;

SET @numero = 6;
CALL sp_calcular_numero(@numero);
SELECT @numero AS numero_tabuada;

SET @numero = 22;
CALL sp_calcular_numero(@numero);
SELECT @numero AS numero_sem_tabuada;

DELIMITER ;
