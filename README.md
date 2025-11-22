# Doar.app

> **Curso:** Análise e Desenvolvimento de Sistemas
> **Instituição:** Instituto Federal do Paraná – Campus Irati

## 🎬 Demonstração

![Demonstração 1](assets/demo1.gif)

![Demonstração 2](assets/demo2.gif)

## 📋 Resumo do Projeto

Este projeto é o Trabalho de Conclusão de Curso (TCC) desenvolvido para a obtenção do grau de Tecnólogo. O sistema consiste numa aplicação completa (Full Stack) que utiliza **Java (Spring Boot)** no backend e **Kotlin (Jetpack Compose)** no frontend mobile.

A solução integra funcionalidades avançadas de geolocalização com **OpenStreetMap (OSM)** e banco de dados **PostgreSQL (PostGIS)**, além de garantir alta performance e comunicação em tempo real utilizando **Docker**, **Redis**, **RabbitMQ** e **WebSockets (STOMP)**, com notificações push via **Firebase (FCM)**.

## 🛠 Tecnologias Utilizadas

O projeto foi construído utilizando uma arquitetura moderna dividida em Backend, Frontend e Serviços de Infraestrutura:

**Backend (API REST & WebSocket):**
* **Java 17/21** com **Spring Boot**
* **Spring Data JPA** (Persistência)
* **Spring Security** (Autenticação)
* **WebSocket** com **STOMP** (Comunicação Real-time)

**Frontend (Mobile/Desktop):**
* **Kotlin**
* **Jetpack Compose** (UI Declarativa)
* **Google Maps/OSM Droid** (Integração de Mapas)

**Infraestrutura & Dados:**
* **PostgreSQL** (Banco Relacional) com extensão **PostGIS** (Dados Geográficos/OSM)
* **Redis** (Cache e Gerenciamento de Sessão)
* **RabbitMQ** (Broker de Mensageria para processamento assíncrono)
* **Docker** & **Docker Compose** (Containerização)
* **Firebase Cloud Messaging (FCM)** (Notificações Push)

---

## ⚙️ Pré-requisitos

Antes de começar, você precisará ter instalado em sua máquina:
* [Git](https://git-scm.com)
* [Docker](https://www.docker.com/) & Docker Compose (Essencial)
* [JDK 17+](https://www.oracle.com/java/technologies/downloads/)
* [IntelliJ IDEA](https://www.jetbrains.com/idea/) ou [Android Studio](https://developer.android.com/studio)

---

## 🚀 Como Rodar o Projeto

### Passo 1: Clonar o repositório

```bash
git clone https://github.com/JoaoTrog1/doarapp.git
cd doarapp
```

---

## 🔧 Configuração do Backend

### Passo 2: Configurar Variáveis de Ambiente

Entre na pasta do backend e copie o arquivo de exemplo:

```bash
cd backend
cp .env.example .env
```

Abra o arquivo `.env` e configure as variáveis conforme necessário:

```bash
# --- Banco de Dados (PostgreSQL) ---
DB_NAME=doar_db
DB_USER=postgres
DB_PASSWORD=postgres

# --- Redis ---
REDIS_PASSWORD=root

# --- RabbitMQ ---
RABBITMQ_USER=guest
RABBITMQ_PASSWORD=guest

# --- PgAdmin (Interface do Banco) ---
PGADMIN_EMAIL=admin@admin.com
PGADMIN_PASSWORD=admin

# --- Configurações da Aplicação ---
APP_PORT=8080
APP_BASE_URL=http://localhost:8080/api/images/

# --- E-mail (SMTP) ---
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=seu-email@exemplo.com
MAIL_PASSWORD=sua-senha-de-app-aqui
MAIL_SMTP_AUTH=true
MAIL_STARTTLS=true
```

> **⚠️ Importante:** Para o Gmail, você precisa usar uma **Senha de App** se tiver a autenticação de 2 fatores ativada. [Saiba como criar](https://support.google.com/accounts/answer/185833).

### Passo 3: Configurar Firebase (FCM)

O projeto utiliza Firebase Cloud Messaging para notificações push. Siga os passos abaixo:

#### 3.1. Criar/Acessar Projeto no Firebase

1. Acesse o [Firebase Console](https://console.firebase.google.com/)
2. Clique em **"Adicionar projeto"** (ou selecione um existente)
3. Siga o assistente de configuração:
   * Nome do projeto: `doar-app` (ou nome de sua preferência)
   * Aceite os termos e conclua a criação

#### 3.2. Adicionar Aplicativo Android

1. No painel do projeto, clique no ícone **Android** para adicionar um app
2. Preencha os dados:
   * **Nome do pacote Android**: `doar.app` (ou conforme seu projeto)
   * **Apelido do app** (opcional): DoarApp
3. Baixe o arquivo `google-services.json` (será usado no app mobile)

#### 3.3. Obter Chave de Conta de Serviço (serviceAccountKey.json)

1. No Firebase Console, clique no ícone de **⚙️ Configurações** (canto superior esquerdo) → **Configurações do projeto**
2. Vá na aba **"Contas de serviço"**
3. Clique em **"Gerar nova chave privada"**
4. Confirme e baixe o arquivo JSON
5. **Renomeie** o arquivo para `serviceAccountKey.json`

#### 3.4. Adicionar o arquivo ao projeto

Coloque o arquivo `serviceAccountKey.json` na pasta de recursos do backend:

```bash
# Estando na pasta backend/
mv ~/Downloads/serviceAccountKey.json src/main/resources/
```

A estrutura deve ficar assim:

```text
backend/
├── src/
│   └── main/
│       └── resources/
│           ├── application.properties.example
│           ├── serviceAccountKey.json  ← Arquivo do Firebase aqui
│           ├── db/
│           └── templates/
```

### Passo 4: Iniciar o Backend com Docker

Agora basta rodar o Docker Compose para subir todos os serviços:

```bash
docker compose up -d
```

Este comando irá:

* ✅ Criar o banco PostgreSQL com extensão PostGIS
* ✅ Configurar o Redis para cache
* ✅ Iniciar o RabbitMQ para mensageria
* ✅ Subir a aplicação Spring Boot
* ✅ Disponibilizar interfaces de administração (PgAdmin, RabbitMQ Management, Redis Commander)

### Passo 5: Verificar se está funcionando

Aguarde alguns segundos e verifique os logs:

```bash
docker compose logs -f app
```

A aplicação estará disponível em: <http://localhost:8080>

#### 🌐 Interfaces de Administração

Após subir o Docker Compose, você terá acesso às seguintes interfaces:

| Serviço | URL | Credenciais |
|---------|-----|-------------|
| **API Backend** | <http://localhost:8080> | - |
| **Swagger/Docs** | <http://localhost:8080/swagger-ui.html> | - |
| **PgAdmin** (Banco) | <http://localhost:5050> | Email: `admin@admin.com` / Senha: `admin` |
| **RabbitMQ** (Mensageria) | <http://localhost:15672> | User: `guest` / Senha: `guest` |
| **Redis Commander** (Cache) | <http://localhost:8081> | - |

### 🛑 Parar os Serviços

Para parar todos os containers:

```bash
docker compose down
```

Para parar **e remover os volumes** (dados do banco serão perdidos):

```bash
docker compose down -v
```

---

## 📱 Configuração do Frontend (Android)

### Passo 1: Configurar URL da API

Entre na pasta do frontend e edite o arquivo de configurações:

```bash
cd frontend/app/src/main/res/values/
```

Abra o arquivo `settings.xml` e configure a URL da API:

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources translatable="false">
    <string name="app_name">Doar.App</string>
    <string name="api_base_url">http://SEU_IP_AQUI:8080</string>
</resources>
```

> **⚠️ Importante:** Use o **IP da sua máquina** (não localhost), pois o app rodará no celular/emulador.
>
> Para descobrir seu IP:
>
> * **Linux/Mac**: `ip addr show` ou `ifconfig`
> * **Windows**: `ipconfig`
>
> Exemplo: `http://192.168.1.100:8080`

### Passo 2: Adicionar arquivo do Firebase (FCM)

O app Android precisa do arquivo `google-services.json` para receber notificações push.

#### 2.1. Obter o arquivo google-services.json

1. Acesse o [Firebase Console](https://console.firebase.google.com/)
2. Selecione o projeto criado anteriormente (ou use o mesmo do backend)
3. Vá em **⚙️ Configurações do projeto** → **Seus aplicativos**
4. Se ainda não adicionou o app Android, clique em **Adicionar app** → **Android**
5. Preencha:
   * **Nome do pacote**: `doar.app` (deve ser o mesmo do projeto)
   * **Apelido do app**: DoarApp
6. Baixe o arquivo `google-services.json`

#### 2.2. Adicionar ao projeto

Coloque o arquivo `google-services.json` na pasta do app:

```bash
# Estando na pasta raiz do projeto (doarapp/)
mv ~/Downloads/google-services.json frontend/app/
```

A estrutura deve ficar assim:

```text
frontend/
├── app/
│   ├── google-services.json  ← Arquivo do Firebase aqui
│   ├── build.gradle.kts
│   └── src/
```

### Passo 3: Abrir e Compilar no Android Studio

1. Abra o **Android Studio**
2. Clique em **File** → **Open**
3. Navegue até a pasta `doarapp/frontend` e selecione
4. Aguarde o Android Studio sincronizar o projeto (Gradle Sync)
5. Conecte seu celular via USB (com depuração USB ativada) ou inicie um emulador
6. Clique no botão **▶ Run** (ou pressione `Shift + F10`)

O app será compilado e instalado automaticamente no dispositivo! 🚀

### 📝 Observações Importantes

* **Mesma rede**: Certifique-se de que o celular/emulador e o computador com o backend estão na **mesma rede Wi-Fi**.
* **Firewall**: Se não conseguir conectar, verifique se o firewall não está bloqueando a porta 8080.

---
