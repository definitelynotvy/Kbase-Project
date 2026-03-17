# Kbase - Knowledge Management System

A full-stack web application for project and document management with AWS integration.

## 🚀 Quick Start

### Prerequisites
- **Java 11+** & **Maven 3.6+** (Backend)
- **Node.js 14+** & **npm/yarn** (Frontend)  
- **PostgreSQL 12+** (Database)

### 1. Database Setup
```sql
-- Create database and user
CREATE DATABASE kbase;
CREATE USER kbase_user WITH ENCRYPTED PASSWORD 'your_password';
GRANT ALL PRIVILEGES ON DATABASE kbase TO kbase_user;
```

### 2. Backend Setup
```bash
cd Kbase
./mvnw spring-boot:run
```
API runs at: `http://localhost:8080`

### 3. Frontend Setup
```bash
cd Kbase-Frontend
npm install
npm start
```
App runs at: `http://localhost:3000`

## 🏗️ Project Structure

```
Kbase-Project/
├── Kbase/                  # Spring Boot Backend
│   ├── src/main/java/com/ecommerce/spring/kbase/
│   │   ├── controller/     # REST APIs
│   │   ├── service/        # Business logic
│   │   ├── model/          # JPA entities
│   │   ├── repository/     # Data access
│   │   └── security/       # JWT authentication
│   └── pom.xml
├── Kbase-Frontend/         # React Frontend
│   ├── src/
│   │   ├── components/     # UI components
│   │   ├── pages/          # Page components
│   │   ├── services/       # API calls
│   │   ├── store/          # Redux store
│   │   └── types/          # TypeScript types
│   └── package.json
└── .gitignore
```

## 🔧 Technology Stack

### Backend
- **Spring Boot 2.x** - Framework
- **PostgreSQL** - Database
- **JWT** - Authentication
- **Maven** - Build tool

### Frontend
- **React 18** - UI framework
- **TypeScript** - Type safety
- **Redux Toolkit** - State management
- **Axios** - HTTP client

### AWS Integration (Optional)
- **S3** - Document storage
- **SQS** - Message queue
- **Lambda** - PDF processing

## ✨ Features

- ✅ User authentication (JWT)
- ✅ Project management (CRUD)
- ✅ Document upload & storage
- ✅ User search functionality
- ✅ Team member management
- ✅ Responsive UI design

## 🔌 API Endpoints

### Authentication
- `POST /api/auth/login` - Login
- `POST /api/auth/register` - Register

### Projects
- `GET /api/projects` - Get projects
- `POST /api/projects` - Create project
- `PUT /api/projects/{id}` - Update project
- `DELETE /api/projects/{id}` - Delete project

### Users
- `GET /api/users/search` - Search users

### Documents
- `POST /api/documents/upload` - Upload document
- `GET /api/documents` - Get documents

## ⚙️ Configuration

### Environment Variables
Create `.env` files from the examples:
```bash
# Backend
cp Kbase/.env.example Kbase/.env
# Edit Kbase/.env with your actual credentials

# Frontend (optional)
cp Kbase-Frontend/.env.example Kbase-Frontend/.env
```

### Database (application.properties)
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/kbase
spring.datasource.username=kbase_user
spring.datasource.password=your_password
```

### AWS (environment variables)
```bash
export AWS_ACCESS_KEY_ID=your_access_key
export AWS_SECRET_ACCESS_KEY=your_secret_key
export S3_BUCKET_NAME=your-s3-bucket
```


## 🧪 Testing

### Backend
```bash
cd Kbase
./mvnw test
```

### Frontend  
```bash
cd Kbase-Frontend
npm test
```

### API Documentation
Access Swagger UI: `http://localhost:8080/swagger-ui.html`

## 🚀 Deployment

### Development
Follow Quick Start section above.

### Production
```bash
# Backend
cd Kbase
./mvnw package
java -jar target/kbase-0.0.1-SNAPSHOT.jar

# Frontend
cd Kbase-Frontend
npm run build
# Serve build/ folder with web server
```

## 🚀 Features

- ✅ User authentication and authorization
- ✅ Project creation and management
- ✅ Document upload and storage (AWS S3)
- ✅ User search functionality
- ✅ PDF processing automation (AWS Lambda)
- ✅ Real-time notifications (AWS SQS)
- ✅ Responsive UI design
- ✅ RESTful API architecture

