# 🔐 Configuration Authentification JWT - Backend Angular

## ✅ Configuration Terminée

Le système d'authentification JWT est maintenant configuré et prêt pour être utilisé par votre frontend Angular.

---

## 📁 Fichiers Créés/Modifiés

### Nouveaux Fichiers:
1. **AuthController.java** - Contrôleur REST avec endpoint `/api/login`
2. **test-api-auth.ps1** - Script PowerShell pour tester l'API
3. **create-users.sql** - Script SQL pour créer les utilisateurs de test
4. **API_AUTH_DOC.md** - Documentation complète de l'API

### Fichiers Modifiés:
1. **SecurityConfig.java** - Ajout configuration CORS et permission `/api/login`
2. **application.properties** - Ajout clé secrète JWT

---

## 🚀 Démarrage Rapide

### 1. Créer les utilisateurs de test
Exécutez le script SQL:
```bash
mysql -u root -p trainingcenter < create-users.sql
```

Ou directement dans MySQL:
```sql
USE trainingcenter;
INSERT INTO utilisateurs (username, password, email, role, enabled, created_at) 
VALUES ('admin', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a', 
        'admin@formation.com', 'ADMIN', true, NOW());
```

### 2. Démarrer le backend
```bash
mvn spring-boot:run
```

### 3. Tester l'API
```powershell
.\test-api-auth.ps1
```

---

## 🎯 Endpoint Principal

### POST /api/login

```bash
curl -X POST http://localhost:2203/api/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

**Réponse:**
```json
{
  "username": "admin",
  "email": "admin@formation.com",
  "role": "ADMIN",
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "message": "Authentification réussie",
  "success": true
}
```

---

## 🔗 Endpoints Disponibles

| Endpoint | Méthode | Auth | Description |
|----------|---------|------|-------------|
| `/api/login` | POST | Non | Authentification et obtention du token |
| `/api/validate-token` | GET | Oui | Validation du token JWT |
| `/api/me` | GET | Oui | Informations utilisateur connecté |
| `/api/test/public` | GET | Non | Endpoint public de test |
| `/api/test/protected` | GET | Oui | Endpoint protégé de test |

---

## 🔑 Utilisateurs de Test

| Username | Password | Role | Email |
|----------|----------|------|-------|
| admin | admin123 | ADMIN | admin@formation.com |
| formateur | formateur123 | FORMATEUR | formateur@formation.com |
| etudiant | etudiant123 | ETUDIANT | etudiant@formation.com |

---

## 🎨 Intégration Angular

### Service d'Authentification

```typescript
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private apiUrl = 'http://localhost:2203/api';
  
  constructor(private http: HttpClient) {}
  
  login(username: string, password: string): Observable<any> {
    return this.http.post(`${this.apiUrl}/login`, { 
      username, 
      password 
    });
  }
}
```

### Composant Login

```typescript
onSubmit() {
  this.authService.login(this.username, this.password)
    .subscribe({
      next: (response) => {
        if (response.success) {
          localStorage.setItem('token', response.token);
          localStorage.setItem('user', JSON.stringify({
            username: response.username,
            role: response.role,
            email: response.email
          }));
          // Redirection
          this.router.navigate(['/dashboard']);
        }
      },
      error: (error) => {
        console.error('Erreur de connexion:', error);
      }
    });
}
```

### HTTP Interceptor

```typescript
import { HttpInterceptorFn } from '@angular/common/http';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const token = localStorage.getItem('token');
  
  if (token) {
    req = req.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`
      }
    });
  }
  
  return next(req);
};
```

### Configuration app.config.ts

```typescript
import { ApplicationConfig } from '@angular/core';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { authInterceptor } from './interceptors/auth.interceptor';

export const appConfig: ApplicationConfig = {
  providers: [
    provideHttpClient(withInterceptors([authInterceptor]))
  ]
};
```

---

## ⚙️ Configuration Backend

### JWT Configuration (application.properties)
```properties
jwt.secret=trainingcenter2024secretkeyveryverylongsecurekeyforjwttoken123456789
jwt.expiration-ms=86400000
server.port=2203
```

### CORS Configuration
Autorisé pour:
- `http://localhost:4200` (Angular dev server)
- `http://localhost:4201` (port alternatif)

---

## 🧪 Tests Manuels

### Test 1: Login
```powershell
$body = @{
    username = "admin"
    password = "admin123"
} | ConvertTo-Json

$response = Invoke-RestMethod `
    -Uri "http://localhost:2203/api/login" `
    -Method POST `
    -ContentType "application/json" `
    -Body $body

$token = $response.token
Write-Host "Token: $token"
```

### Test 2: Appel avec Token
```powershell
$headers = @{
    Authorization = "Bearer $token"
}

Invoke-RestMethod `
    -Uri "http://localhost:2203/api/me" `
    -Method GET `
    -Headers $headers
```

---

## 🔍 Dépannage

### Problème: "Cannot authenticate"
- Vérifiez que l'utilisateur existe en base de données
- Vérifiez que le mot de passe est correct
- Exécutez `create-users.sql`

### Problème: CORS Error
- Vérifiez que Angular tourne sur le port 4200
- Vérifiez la configuration CORS dans SecurityConfig.java

### Problème: Token Invalid
- Le token expire après 24 heures
- Vérifiez le format: `Bearer <token>` (avec espace)
- Vérifiez que jwt.secret est configuré

---

## 📊 Architecture

```
Frontend Angular (Port 4200)
          ↓
    POST /api/login
    {username, password}
          ↓
Backend Spring Boot (Port 2203)
          ↓
  AuthController.login()
          ↓
  AuthenticationManager
          ↓
  UserDetailsService
          ↓
    Base de données
          ↓
   JWT Token généré
          ↓
Frontend reçoit le token
          ↓
Stockage dans localStorage
          ↓
Envoi du token dans header
Authorization: Bearer <token>
```

---

## ✅ Checklist de Vérification

- [x] JWT configuré dans application.properties
- [x] CORS configuré pour Angular
- [x] AuthController créé avec `/api/login`
- [x] SecurityConfig mis à jour
- [x] Endpoint `/api/login` public
- [x] Token JWT généré avec rôles
- [x] Scripts de test créés
- [x] Documentation complète

---

## 📚 Fichiers de Référence

1. **API_AUTH_DOC.md** - Documentation complète de l'API
2. **test-api-auth.ps1** - Script de test PowerShell
3. **create-users.sql** - Script SQL pour les utilisateurs

---

**✨ Backend prêt pour Angular! Vous pouvez maintenant développer votre frontend.**
