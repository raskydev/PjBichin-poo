-- MySQL Workbench Forward Engineering

SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- -----------------------------------------------------
-- Schema petshop
-- -----------------------------------------------------

-- -----------------------------------------------------
-- Schema petshop
-- -----------------------------------------------------
CREATE SCHEMA IF NOT EXISTS `petshop` DEFAULT CHARACTER SET utf8 ;
USE `petshop` ;

-- -----------------------------------------------------
-- Table `petshop`.`cliente`
-- -----------------------------------------------------
DROP TABLE IF EXISTS `petshop`.`cliente` ;

CREATE TABLE IF NOT EXISTS `petshop`.`cliente` (
  `id` INT NOT NULL,
  `nome` VARCHAR(100) NOT NULL,
  `telefone` VARCHAR(30) NOT NULL,
  PRIMARY KEY (`id`))
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `petshop`.`pet`
-- -----------------------------------------------------
DROP TABLE IF EXISTS `petshop`.`pet` ;

CREATE TABLE IF NOT EXISTS `petshop`.`pet` (
  `id` INT NOT NULL,
  `nome` VARCHAR(100) NOT NULL,
  `especie` ENUM("CAO", "GATO", "PASSARO", "PEIXE", "COELHO") NOT NULL,
  `raca` VARCHAR(45) NOT NULL,
  `nascimento` DATE NOT NULL,
  `cliente_id` INT NOT NULL,
  PRIMARY KEY (`id`),
  INDEX `fk_pet_cliente_idx` (`cliente_id` ASC) VISIBLE,
  CONSTRAINT `fk_pet_cliente`
    FOREIGN KEY (`cliente_id`)
    REFERENCES `petshop`.`cliente` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `petshop`.`servico`
-- -----------------------------------------------------
DROP TABLE IF EXISTS `petshop`.`servico` ;

CREATE TABLE IF NOT EXISTS `petshop`.`servico` (
  `id` INT NOT NULL,
  `valor` DOUBLE NOT NULL,
  `descricao` TEXT NOT NULL,
  `tipo` ENUM('Externo', 'Interno') NOT NULL,
  `crmv` VARCHAR(30) NULL,
  `valorTerceirizado` DOUBLE NULL,
  PRIMARY KEY (`id`))
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `petshop`.`servico_prestado`
-- -----------------------------------------------------
DROP TABLE IF EXISTS `petshop`.`servico_prestado` ;

CREATE TABLE IF NOT EXISTS `petshop`.`servico_prestado` (
  `id` INT NOT NULL,
  `data` DATE NOT NULL,
  `valorCobrado` DOUBLE NOT NULL,
  `pet_id` INT NOT NULL,
  `servico_id` INT NOT NULL,
  PRIMARY KEY (`id`),
  INDEX `fk_servico_prestado_pet1_idx` (`pet_id` ASC) VISIBLE,
  INDEX `fk_servico_prestado_servico1_idx` (`servico_id` ASC) VISIBLE,
  CONSTRAINT `fk_servico_prestado_pet1`
    FOREIGN KEY (`pet_id`)
    REFERENCES `petshop`.`pet` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_servico_prestado_servico1`
    FOREIGN KEY (`servico_id`)
    REFERENCES `petshop`.`servico` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB;


SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;

-- -----------------------------------------------------
-- Data for table `petshop`.`cliente`
-- -----------------------------------------------------
START TRANSACTION;
USE `petshop`;
INSERT INTO `petshop`.`cliente` (`id`, `nome`, `telefone`) VALUES (1, 'João da Silva', '(31) 99999-1111');
INSERT INTO `petshop`.`cliente` (`id`, `nome`, `telefone`) VALUES (2, 'Maria Souza', '(37) 98888-2222');
INSERT INTO `petshop`.`cliente` (`id`, `nome`, `telefone`) VALUES (3, 'Carlos Lima', '(37) 97777-3333');

COMMIT;


-- -----------------------------------------------------
-- Data for table `petshop`.`pet`
-- -----------------------------------------------------
START TRANSACTION;
USE `petshop`;
INSERT INTO `petshop`.`pet` (`id`, `nome`, `especie`, `raca`, `nascimento`, `cliente_id`) VALUES (1, 'Rex', 'CAO', 'Labrador', '2020-05-10', 1);
INSERT INTO `petshop`.`pet` (`id`, `nome`, `especie`, `raca`, `nascimento`, `cliente_id`) VALUES (2, 'Mia', 'GATO', 'Siamês', '2021-08-22', 2);
INSERT INTO `petshop`.`pet` (`id`, `nome`, `especie`, `raca`, `nascimento`, `cliente_id`) VALUES (3, 'Piu', 'PASSARO', 'Calopsita', '2023-01-15', 1);
INSERT INTO `petshop`.`pet` (`id`, `nome`, `especie`, `raca`, `nascimento`, `cliente_id`) VALUES (4, 'Bidu', 'COELHO', 'Anão', '2022-03-03', 2);
INSERT INTO `petshop`.`pet` (`id`, `nome`, `especie`, `raca`, `nascimento`, `cliente_id`) VALUES (5, 'Peixonauta', 'PEIXE', 'Beta', '2026-03-12', 3);

COMMIT;


-- -----------------------------------------------------
-- Data for table `petshop`.`servico`
-- -----------------------------------------------------
START TRANSACTION;
USE `petshop`;
INSERT INTO `petshop`.`servico` (`id`, `valor`, `descricao`, `tipo`, `crmv`, `valorTerceirizado`) VALUES (1, 50.00, 'Banho', 'Interno', 'CRMV-MG 12345', NULL);
INSERT INTO `petshop`.`servico` (`id`, `valor`, `descricao`, `tipo`, `crmv`, `valorTerceirizado`) VALUES (2, 70.00, 'Tosa', 'Interno', 'CRMV-MG 12345', NULL);
INSERT INTO `petshop`.`servico` (`id`, `valor`, `descricao`, `tipo`, `crmv`, `valorTerceirizado`) VALUES (3, 120.00, 'Consulta veterinária', 'Interno', 'CRMV-MG 67890', NULL);
INSERT INTO `petshop`.`servico` (`id`, `valor`, `descricao`, `tipo`, `crmv`, `valorTerceirizado`) VALUES (4, 80.00, 'Acupuntura', 'Externo', NULL, 40.00);

COMMIT;


-- -----------------------------------------------------
-- Data for table `petshop`.`servico_prestado`
-- -----------------------------------------------------
START TRANSACTION;
USE `petshop`;
INSERT INTO `petshop`.`servico_prestado` (`id`, `data`, `valorCobrado`, `pet_id`, `servico_id`) VALUES (1, '2026-11-01', 50.00, 1, 1);
INSERT INTO `petshop`.`servico_prestado` (`id`, `data`, `valorCobrado`, `pet_id`, `servico_id`) VALUES (2, '2026-11-05', 70.00, 2, 2);
INSERT INTO `petshop`.`servico_prestado` (`id`, `data`, `valorCobrado`, `pet_id`, `servico_id`) VALUES (3, '2026-11-10', 120.00, 1, 3);

COMMIT;

