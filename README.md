# PjBichin-poo

## Requisitos

- Java 21
- Maven 3.8 ou superior
- MySQL 8.0.16 ou superior

## Preparar o banco de dados

Execute `src/main/resources/schema.sql` em uma instância MySQL. O script cria o banco `petshop` e as tabelas necessárias usando `IF NOT EXISTS`; ele não apaga nem substitui tabelas ou registros existentes. Se já houver tabelas com outra estrutura, faça backup e ajuste-as manualmente antes de executar a aplicação.

Configure as credenciais sem gravá-las no código. A aplicação aceita estas variáveis de ambiente:

| Variável | Uso |
| --- | --- |
| `BICHIN_DB_URL` | URL JDBC; padrão: `jdbc:mysql://localhost:3306/petshop` |
| `BICHIN_DB_USER` | Usuário do MySQL (obrigatório) |
| `BICHIN_DB_PASSWORD` | Senha do MySQL (obrigatória; pode ser vazia) |

Também é possível usar as propriedades Java `bichin.db.url`, `bichin.db.user` e `bichin.db.password`, que têm precedência sobre as variáveis de ambiente.

## Executar

Abra o projeto Maven na IDE, configure as variáveis de ambiente acima para a execução e execute `br.edu.ifmg.bichin.Main`. A aplicação usa persistência MySQL e não importa automaticamente os arquivos de exemplo em `src/main/resources/dados/`.