# Gestão de Usuários

Sistema web para gerenciamento de usuários e endereços, desenvolvido com **Java e Spring Boot no backend** e **Angular no frontend**.

O projeto possui autenticação com JWT, controle de acesso por perfil e operações de cadastro, consulta, atualização e exclusão de usuários e endereços.

## Tecnologias utilizadas



\### Backend

\- Java

\- Spring Boot

\- Spring Security

\- Spring Data JPA

\- Hibernate

\- JWT (autenticação e autorização)

\- BCrypt (criptografia de senhas)

\- Maven

\- JUnit e Mockito



\### Frontend

\- Angular

\- TypeScript

\- Angular Material

\- HTML e CSS

\- Toastr



\## Funcionalidades



\- Cadastro de usuários.

\- Autenticação com e-mail e senha.

\- Geração e validação de tokens JWT.

\- Controle de acesso por perfil (`ADMIN` e `USER`).

\- Gerenciamento de usuários.

\- Gerenciamento de endereços.

\- Consulta de endereço por meio da integração com ViaCEP.

\- Proteção de rotas no frontend.

\- Tratamento global de exceções no backend.

\- Paginação na listagem de usuários.



\## Estrutura do projeto



```text

gestaousuarios/

│

├── gestaousuarios/              # Backend - Spring Boot

│   ├── src/

│   │   ├── main/

│   │   │   ├── java/

│   │   │   └── resources/

│   │   └── test/

│   ├── pom.xml

│   └── mvnw

│

├── gestaousuarios-frontend/     # Frontend - Angular

│   ├── src/

│   │   └── app/

│   │       ├── core/

│   │       ├── features/

│   │       └── shared/

│   ├── angular.json

│   └── package.json

│

└── README.md

```



\## Como executar o projeto



\### 1. Backend



Entre na pasta do backend:



```bash

cd gestaousuarios

```



Execute os testes:



```bash

.\\mvnw.cmd clean test

```



Inicie a aplicação:



```bash

.\\mvnw.cmd spring-boot:run

```



Configure previamente as propriedades de conexão com o banco de dados e as demais variáveis necessárias no ambiente local.



\### 2. Frontend



Em outro terminal, entre na pasta do frontend:



```bash

cd gestaousuarios-frontend

```



Instale as dependências:



```bash

npm install

```



Inicie a aplicação:



```bash

ng serve

```



Acesse pelo navegador:



```text

http://localhost:4200

```



\## Testes



\### Backend



```bash

.\\mvnw.cmd clean test

```



\### Frontend



```bash

ng test --watch=false

```



\## Principais endpoints da API



| Método | Endpoint | Descrição |

|---|---|---|

| POST | `/api/auth/login` | Autenticação |

| POST | `/api/usuarios` | Cadastro de usuário |

| GET | `/api/usuarios` | Listagem de usuários |

| GET | `/api/usuarios/me` | Consulta do usuário autenticado |

| GET | `/api/usuarios/{usuarioId}/enderecos` | Listagem de endereços |



A API utiliza autenticação JWT e autorização baseada nos perfis de acesso.



\## Segurança



\- Autenticação baseada em JWT.

\- Senhas armazenadas com BCrypt.

\- Controle de permissões por perfil.

\- Proteção de endpoints no backend.

\- Validação de acesso aos recursos de cada usuário.



\## Objetivo



Projeto desenvolvido para aplicar conhecimentos de desenvolvimento Full Stack, arquitetura de aplicações, construção de APIs REST, segurança, integração entre frontend e backend e testes automatizados.