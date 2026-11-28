# Gestão de Usuários

<p align="center">
  <img src="https://img.shields.io/badge/Java-25-orange?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 25">
  <img src="https://img.shields.io/badge/Spring%20Boot-4.0.10-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot">
  <img src="https://img.shields.io/badge/Angular-21-DD0031?style=for-the-badge&logo=angular&logoColor=white" alt="Angular 21">
  <img src="https://img.shields.io/badge/TypeScript-5.9-3178C6?style=for-the-badge&logo=typescript&logoColor=white" alt="TypeScript">
  <img src="https://img.shields.io/badge/PostgreSQL-Database-4169E1?style=for-the-badge&logo=postgresql&logoColor=white" alt="PostgreSQL">
</p>

<p align="center">
  <strong>Aplicação Full Stack para gerenciamento de usuários e endereços, com autenticação JWT, controle de acesso por perfil e gerenciamento do próprio perfil.</strong>
</p>

<p align="center">
  <a href="#sobre-o-projeto">Sobre</a> •
  <a href="#funcionalidades">Funcionalidades</a> •
  <a href="#tecnologias">Tecnologias</a> •
  <a href="#arquitetura">Arquitetura</a> •
  <a href="#executando-o-projeto">Instalação</a> •
  <a href="#testes">Testes</a> •
  <a href="#api-rest">API</a>
</p>

---

## Sobre o projeto

O **Gestão de Usuários** é uma aplicação web Full Stack desenvolvida para demonstrar a construção de um sistema de gerenciamento de usuários e endereços, utilizando tecnologias do ecossistema Java e Angular.

O projeto possui uma API REST desenvolvida com Spring Boot e um frontend desenvolvido com Angular, integrados a um banco de dados PostgreSQL.

A aplicação implementa autenticação baseada em JWT, controle de acesso por perfil e operações de gerenciamento de dados, considerando diferentes níveis de permissão.

Também permite que usuários autenticados consultem e atualizem seus próprios dados por meio da funcionalidade **Meu Perfil**, respeitando as regras de segurança da aplicação.

## Funcionalidades

### Autenticação e segurança

- Cadastro e autenticação de usuários.
- Autenticação baseada em JWT.
- Criptografia de senhas com BCrypt.
- Controle de acesso por perfil: `ADMIN` e `USER`.
- Proteção de rotas no frontend.
- Autorização de operações no backend.
- Validação de acesso aos recursos de cada usuário.

### Gerenciamento de usuários

- Cadastro de usuários.
- Consulta dos dados do usuário autenticado.
- Listagem de usuários com paginação.
- Filtro por perfil: todos, administradores ou usuários comuns.
- Atualização de nome e e-mail.
- Alteração de perfil de acesso por administrador.
- Exclusão de usuários.
- Restrições para preservar a existência de pelo menos um administrador.

### Meu Perfil

- Consulta dos dados da conta autenticada.
- Atualização do próprio nome e e-mail.
- Alteração de senha com armazenamento protegido por BCrypt.
- Validação de e-mail duplicado.
- Disponível para usuários com perfil `ADMIN` e `USER`.
- Restrição de alteração do próprio perfil de acesso.

### Gerenciamento de endereços

- Cadastro de endereços.
- Consulta de endereços vinculados à conta.
- Atualização de endereços.
- Exclusão de endereços.
- Consulta automática de CEP por meio da integração com a API ViaCEP.

### Experiência e interface

- Interface responsiva.
- Componentes Angular Material.
- Feedback visual das operações.
- Notificações de sucesso e erro.
- Paginação com navegação entre páginas.
- Formulários de cadastro e edição com validação.

## Tecnologias

### Backend

| Tecnologia | Utilização |
|---|---|
| Java 25 | Linguagem de programação |
| Spring Boot 4.0.10 | Estrutura principal da aplicação |
| Spring Security | Autenticação e autorização |
| Spring Data JPA | Persistência de dados |
| Hibernate | Mapeamento objeto-relacional |
| PostgreSQL | Banco de dados |
| JWT | Autenticação baseada em tokens |
| BCrypt | Criptografia de senhas |
| MapStruct | Mapeamento entre objetos |
| Bean Validation | Validação de dados |
| Maven | Gerenciamento de dependências |
| JUnit e Mockito | Testes automatizados |

### Frontend

| Tecnologia | Utilização |
|---|---|
| Angular 21 | Framework frontend |
| TypeScript | Linguagem de programação |
| Angular Material | Componentes de interface |
| RxJS | Programação reativa |
| HTML5 | Estrutura das páginas |
| CSS3 | Estilização |
| ngx-toastr | Notificações |
| Vitest | Testes automatizados |
| npm | Gerenciamento de dependências |

## Arquitetura

O projeto está dividido em duas aplicações independentes, integradas por meio de uma API REST.

```text
gestao-usuarios/
│
├── gestaousuarios/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── br/com/gestaousuarios/
│   │   │   │       ├── dominio/
│   │   │   │       │   ├── auth/
│   │   │   │       │   ├── endereco/
│   │   │   │       │   └── usuario/
│   │   │   │       └── infra/
│   │   │   │           ├── config/
│   │   │   │           ├── handlers/
│   │   │   │           ├── security/
│   │   │   │           └── viacep/
│   │   │   └── resources/
│   │   └── test/
│   ├── pom.xml
│   ├── mvnw
│   └── mvnw.cmd
│
├── gestaousuarios-frontend/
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

### Organização do backend

A aplicação segue uma organização por domínio, separando responsabilidades:

- **Controller:** recebe as requisições HTTP e retorna as respostas.
- **Service:** concentra as regras de negócio.
- **Repository:** realiza o acesso aos dados.
- **DTO:** define os objetos utilizados na comunicação da API.
- **Entity:** representa as entidades persistidas no banco.
- **Mapper:** realiza a conversão entre entidades e DTOs.
- **Security:** concentra os mecanismos de autenticação e autorização.
- **Handlers:** centraliza o tratamento de exceções.

### Organização do frontend

A aplicação utiliza uma estrutura organizada por responsabilidades:

- **Core:** serviços e recursos compartilhados pela aplicação, incluindo autenticação e comunicação com a API.
- **Features:** funcionalidades organizadas por domínio, como autenticação, usuários, endereços e dashboard.
- **Shared:** modelos e recursos reutilizáveis entre diferentes funcionalidades.

## Executando o projeto

As instruções abaixo consideram um ambiente Windows com PowerShell.

### 1. Pré-requisitos

Instale e configure:

- Java JDK 25.
- Node.js compatível com Angular 21.
- npm 11.6.2 ou compatível.
- PostgreSQL.
- Git.

O Maven não precisa ser instalado separadamente, pois o backend possui Maven Wrapper.

Verifique as instalações:

```powershell
java -version
node -v
npm -v
git --version
```

### 2. Clonar o repositório

```powershell
git clone https://github.com/lluccas/gestao-usuarios.git

cd gestao-usuarios
```

### 3. Configurar o banco de dados

Inicie o PostgreSQL e crie o banco:

```sql
CREATE DATABASE gestao_usuarios;
```

Configuração utilizada:

| Propriedade | Valor |
|---|---|
| Banco | gestao_usuarios |
| Host | localhost |
| Porta | 5432 |
| Usuário padrão | postgres |

Caso necessário, ajuste as configurações conforme seu ambiente.

### 4. Configurar as variáveis de ambiente

O backend utiliza variáveis de ambiente para configurar a conexão com o banco de dados e a chave de assinatura dos tokens JWT.

No PowerShell:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/gestao_usuarios"

$env:DB_USERNAME="postgres"

$env:DB_PASSWORD="sua_senha_do_postgresql"

$env:JWT_SECRET="sua_chave_secreta_com_pelo_menos_32_caracteres"
```

Substitua os valores de exemplo pelos dados do seu ambiente.

**Importante:** as variáveis configuradas dessa forma ficam disponíveis somente na sessão atual do PowerShell. Ao abrir outro terminal, será necessário configurá-las novamente.

Nunca publique senhas ou chaves JWT reais no repositório.

### 5. Executar o backend

Em um terminal com as variáveis de ambiente configuradas:

```powershell
cd gestaousuarios
```

Para executar os testes:

```powershell
.\mvnw.cmd clean test
```

Para iniciar a API:

```powershell
.\mvnw.cmd spring-boot:run
```

A API estará disponível em:

```text
http://localhost:8080
```

### 6. Executar o frontend

Abra outro terminal:

```powershell
cd gestaousuarios-frontend
```

Instale as dependências:

```powershell
npm install
```

Inicie a aplicação:

```powershell
npm start
```

Acesse:

```text
http://localhost:4200
```

Mantenha o PostgreSQL e o backend em execução enquanto utilizar o frontend.

## Testes

O projeto possui testes automatizados para validar o comportamento das aplicações.

### Backend

Na pasta `gestaousuarios`:

```powershell
.\mvnw.cmd clean test
```

Tecnologias utilizadas: JUnit e Mockito.

### Frontend

Na pasta `gestaousuarios-frontend`:

```powershell
npm test -- --watch=false
```

Tecnologia utilizada: Vitest, por meio da configuração de testes do Angular.

### Build de produção

Para verificar a compilação do frontend:

```powershell
npm run build
```

## API REST

A comunicação entre frontend e backend é realizada por meio de endpoints REST.

### Autenticação

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/api/auth/login` | Autenticação do usuário |

### Usuários

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/api/usuarios` | Cadastro de usuário |
| GET | `/api/usuarios/me` | Consulta do usuário autenticado |
| PUT | `/api/usuarios/me` | Atualização do próprio perfil |
| GET | `/api/usuarios` | Listagem paginada de usuários |
| GET | `/api/usuarios/{id}` | Consulta de usuário por identificador |
| PUT | `/api/usuarios/{id}` | Atualização de usuário |
| DELETE | `/api/usuarios/{id}` | Exclusão de usuário |

A listagem permite paginação e filtro por perfil.

Exemplo:

```http
GET /api/usuarios?page=0&size=10&perfil=ADMIN
```

### Endereços

Os endereços são vinculados aos usuários e gerenciados por meio dos endpoints do domínio de endereços.

A aplicação também utiliza a API ViaCEP para consulta de informações a partir do CEP informado.

**Autorização:** os endpoints protegidos exigem autenticação por token JWT e respeitam as permissões de cada perfil.

## Segurança

A aplicação implementa mecanismos para proteger os dados e controlar o acesso às funcionalidades:

- Autenticação com JWT.
- Senhas armazenadas utilizando BCrypt.
- Autorização baseada em perfis.
- Proteção de endpoints com Spring Security.
- Validação de acesso aos recursos dos usuários.
- Validação dos dados recebidos pela API.
- Tratamento centralizado de exceções.
- Configuração de credenciais por variáveis de ambiente.

## Objetivo e conhecimentos demonstrados

Este projeto foi desenvolvido com o objetivo de praticar e demonstrar conhecimentos em desenvolvimento Full Stack, principalmente no ecossistema Java e Angular.

Entre os principais conceitos aplicados estão:

- Desenvolvimento de APIs REST.
- Arquitetura em camadas e organização por domínio.
- Programação orientada a objetos.
- Injeção de dependências.
- Persistência de dados com JPA e Hibernate.
- Autenticação e autorização com Spring Security e JWT.
- Controle de acesso baseado em perfis.
- Integração entre aplicações frontend e backend.
- Consumo de serviços externos.
- Paginação e filtros no backend.
- Validação e tratamento de exceções.
- Testes automatizados.

## Autor

**Luccas Torres**

Desenvolvedor de Software | Java | Spring Boot | Angular

[![GitHub](https://img.shields.io/badge/GitHub-lluccas-181717?style=for-the-badge&logo=github)](https://github.com/lluccas)

[Repositório do projeto](https://github.com/lluccas/gestao-usuarios)

---

<p align="center">
  Desenvolvido com Java, Spring Boot, Angular e PostgreSQL.
</p>