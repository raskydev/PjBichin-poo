# PjBichin - Sistema de Gestão para Pet Shop (POO)

Aplicação Java desenvolvida para a disciplina de Programação Orientada a Objetos (POO) com foco no gerenciamento de um pet shop utilizando persistência de dados em MySQL.

---

## Pré-requisitos

Antes de começar, certifique-se de ter instalado em sua máquina:

- Java JDK: Versão 21 ou superior
- Apache Maven: Versão 3.8 ou superior
- MySQL Server: Versão 8.0.16 ou superior

---

## Configuração do Banco de Dados

A aplicação utiliza o MySQL para persistência. Por padrão, o sistema espera as seguintes credenciais de conexão:

| Parâmetro | Valor Padrão |
| :--- | :--- |
| Banco de dados | `petshop` |
| URL JDBC | `jdbc:mysql://localhost:3306/petshop` |
| Usuário | `root` |
| Senha | `root` |

> Nota: Caso a sua instância local do MySQL utilize outra porta, usuário ou senha, atualize os dados na classe ou arquivo de configuração de conexão do projeto antes de executá-lo.

### Inicializando o Schema e Dados de Exemplo

1. Certifique-se de que o serviço do MySQL está em execução.
2. Execute o script localizado em `src/main/resources/petshop_criacao.sql` no seu cliente MySQL (Workbench, DBeaver ou terminal):

   mysql -u root -p < src/main/resources/petshop_criacao.sql

3. O que o script faz:
    - Cria o banco de dados `petshop` e suas tabelas utilizando `IF NOT EXISTS` (ele não apaga nem sobrescreve tabelas ou registros já existentes).
    - Popula as tabelas com dados iniciais de exemplo para testes imediatos.

> Atenção: Se você já possui um banco chamado `petshop` com estrutura diferente, faça um backup e ajuste as tabelas manualmente antes de rodar o sistema.

---

## Como Executar

### Via IDE (IntelliJ, Eclipse, VS Code, NetBeans)
1. Importe o projeto como um Projeto Maven existente.
2. Aguarde o Maven baixar as dependências definidas no `pom.xml`.
3. Localize e execute a classe principal:

   br.edu.ifmg.bichin.Main

### Via Terminal (Maven)
Na raiz do projeto, compile e execute a aplicação com o comando:

    mvn clean compile exec:java -Dexec.mainClass="br.edu.ifmg.bichin.Main"