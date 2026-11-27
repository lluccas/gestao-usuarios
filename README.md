# Gestão de Usuários

Sistema web full stack para gerenciamento de usuários e endereços, desenvolvido com **Java, Spring Boot e Angular**.

A aplicação conta com autenticação baseada em JWT, controle de acesso por perfil e integração com o serviço ViaCEP para consulta de endereços.

## Funcionalidades

- Cadastro e autenticação de usuários.
- Autenticação e autorização com JWT.
- Criptografia de senhas utilizando BCrypt.
- Controle de acesso por perfil: `ADMIN` e `USER`.
- Cadastro, consulta, atualização e gerenciamento de usuários.
- Gerenciamento de endereços vinculados aos usuários.
- Consulta de CEP por meio da integração com a API ViaCEP.
- Proteção de rotas no frontend.
- Paginação na listagem de usuários.
- Tratamento global de exceções na API.
- Testes automatizados no backend e frontend.

## Tecnologias utilizadas

### Backend

- Java 25
- Spring Boot 4.0.10
- Spring Security
- Spring Data JPA
- Hibernate
- PostgreSQL
- JWT
- BCrypt
- Maven
- JUnit e Mockito
- MapStruct

### Frontend

- Angular 21
- TypeScript
- Angular Material
- RxJS
- HTML5 e CSS3
- ngx-toastr
- npm

## Estrutura do projeto

```text
gestao-usuarios/
├── gestaousuarios/                 # Backend - Spring Boot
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
├── gestaousuarios-frontend/        # Frontend - Angular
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

## Instalação e execução

As instruções abaixo consideram um ambiente Windows com PowerShell.

### 1. Pré-requisitos

Instale e configure:

- **Java JDK 25** ou compatível com a versão definida no projeto.
- **Node.js** em versão compatível com Angular 21.
- **npm 11.6.2** ou versão compatível.
- **PostgreSQL**.
- **Git**.

O Maven não precisa ser instalado separadamente, pois o backend possui Maven Wrapper (`mvnw`).

Confira as instalações:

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

Inicie o PostgreSQL e crie o banco utilizado pela aplicação:

```sql
CREATE DATABASE gestao_usuarios;
```

A configuração padrão da aplicação utiliza:

| Propriedade | Valor padrão |
|---|---|
| Banco de dados | `gestao_usuarios` |
| Host | `localhost` |
| Porta | `5432` |
| Usuário | `postgres` |

Se necessário, ajuste os valores conforme a configuração local do PostgreSQL.

### 4. Configurar as variáveis de ambiente do backend

O backend utiliza variáveis de ambiente para proteger as credenciais do banco de dados e a chave de assinatura dos tokens JWT.

No PowerShell, configure as variáveis no terminal em que o backend será executado:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/gestao_usuarios"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="sua_senha_do_postgresql"
$env:JWT_SECRET="substitua_por_uma_chave_aleatoria_com_pelo_menos_32_caracteres"
```

Substitua os valores de exemplo pelos dados do seu ambiente.

**Importante:** essas variáveis ficam disponíveis apenas na sessão atual do PowerShell. Se abrir outro terminal para iniciar o backend, configure-as novamente.

Não compartilhe credenciais reais nem publique chaves JWT no repositório.

### 5. Executar o backend

No terminal configurado com as variáveis de ambiente:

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

Por padrão, a API Spring Boot ficará disponível em:

```text
http://localhost:8080
```

O Hibernate está configurado para atualizar a estrutura do banco de dados automaticamente durante a execução (`ddl-auto=update`).

### 6. Executar o frontend

Abra outro terminal na pasta raiz do projeto e execute:

```powershell
cd gestaousuarios-frontend
```

Instale as dependências:

```powershell
npm install
```

Inicie a aplicação Angular:

```powershell
npm start
```

Acesse pelo navegador:

```text
http://localhost:4200
```

Mantenha o backend e o PostgreSQL em execução enquanto utilizar o frontend.

## Testes

### Backend

Na pasta `gestaousuarios`:

```powershell
.\mvnw.cmd clean test
```

### Frontend

Na pasta `gestaousuarios-frontend`:

```powershell
npm test -- --watch=false
```

Para gerar a versão de produção do frontend:

```powershell
npm run build
```

## Principais endpoints da API

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/api/auth/login` | Autenticação |
| POST | `/api/usuarios` | Cadastro de usuário |
| GET | `/api/usuarios` | Listagem de usuários |
| GET | `/api/usuarios/me` | Consulta do usuário autenticado |
| GET | `/api/usuarios/{usuarioId}/enderecos` | Listagem de endereços de um usuário |

Os endpoints protegidos exigem autenticação por token JWT e respeitam as permissões definidas para cada perfil.

## Segurança

- Autenticação baseada em JWT.
- Senhas armazenadas com BCrypt.
- Controle de acesso por perfil de usuário.
- Proteção de endpoints com Spring Security.
- Validação de acesso aos recursos de cada usuário.
- Credenciais e chave JWT configuradas por variáveis de ambiente.

## Objetivo do projeto

Projeto desenvolvido para praticar e demonstrar conhecimentos em desenvolvimento Full Stack, construção de APIs REST, arquitetura em camadas, autenticação e autorização, integração com banco de dados, consumo de serviços externos e testes automatizados.

## Autor

**Luccas Torres**

[GitHub](https://github.com/lluccas)