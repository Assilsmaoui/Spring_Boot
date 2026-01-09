# =============================================
# Documentation API d'Authentification
# Training Center - Backend pour Angular
# =============================================

## 📋 Endpoint Principal

### POST /api/login

**URL complète:** `http://localhost:2203/api/login`

**Description:** Authentifie un utilisateur et retourne un token JWT

**Méthode:** POST

**Headers:**
```
Content-Type: application/json
```

**Body (JSON):**
```json
{
  "username": "admin",
  "password": "admin123"
}
```

**Réponse Succès (200 OK):**
```json
{
  "username": "admin",
  "email": "admin@formation.com",
  "role": "ADMIN",
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIsInJvbGVzIjoiQURNSU4i...",
  "message": "Authentification réussie",
  "success": true
}
```

**Réponse Erreur (401 Unauthorized):**
```json
{
  "username": null,
  "email": null,
  "role": null,
  "token": null,
  "message": "Nom d'utilisateur ou mot de passe incorrect",
  "success": false
}
```

---

## 🔐 Autres Endpoints

### GET /api/validate-token
Vérifie si un token JWT est valide

**Headers:**
```
Authorization: Bearer <votre-token>
```

### GET /api/me
Récupère les informations de l'utilisateur connecté

**Headers:**
```
Authorization: Bearer <votre-token>
```

### GET /api/test/public
Endpoint public de test (pas d'authentification requise)

### GET /api/test/protected
Endpoint protégé de test (authentification requise)

**Headers:**
```
Authorization: Bearer <votre-token>
```

---

## 🧪 Tests avec cURL

### Test Login:
```bash
curl -X POST http://localhost:2203/api/login \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"admin\",\"password\":\"admin123\"}"
```

### Test avec Token:
```bash
curl http://localhost:2203/api/me \
  -H "Authorization: Bearer <VOTRE_TOKEN>"
```

---

## 🧪 Tests avec PowerShell

### Login:
```powershell
$body = @{
    username = "admin"
    password = "admin123"
} | ConvertTo-Json

$response = Invoke-RestMethod -Uri "http://localhost:2203/api/login" `
    -Method POST `
    -ContentType "application/json" `
    -Body $body

$token = $response.token
```

### Appel avec Token:
```powershell
$headers = @{
    Authorization = "Bearer $token"
}

Invoke-RestMethod -Uri "http://localhost:2203/api/me" `
    -Method GET `
    -Headers $headers
```

---

## 🎨 Intégration Angular

### Service TypeScript:

```typescript
import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private apiUrl = 'http://localhost:2203/api';
  
  constructor(private http: HttpClient) {}
  
  login(username: string, password: string): Observable<any> {
    return this.http.post(`${this.apiUrl}/login`, { username, password });
  }
  
  validateToken(token: string): Observable<any> {
    const headers = new HttpHeaders({
      'Authorization': `Bearer ${token}`
    });
    return this.http.get(`${this.apiUrl}/validate-token`, { headers });
  }
  
  getCurrentUser(token: string): Observable<any> {
    const headers = new HttpHeaders({
      'Authorization': `Bearer ${token}`
    });
    return this.http.get(`${this.apiUrl}/me`, { headers });
  }
}
```

### Exemple d'utilisation:

```typescript
this.authService.login('admin', 'admin123').subscribe({
  next: (response) => {
    if (response.success) {
      localStorage.setItem('token', response.token);
      console.log('Connecté:', response.username);
    }
  },
  error: (error) => {
    console.error('Erreur:', error);
  }
});
```

---

## 🔧 Configuration

### application.properties (déjà configuré):
```properties
# JWT
jwt.secret=trainingcenter2024secretkeyveryverylongsecurekeyforjwttoken123456789
jwt.expiration-ms=86400000

# Port
server.port=2203
```

### Token JWT:
- **Durée:** 24 heures (86400000 ms)
- **Format:** Bearer Token
- **Algorithme:** HS256
- **Header:** `Authorization: Bearer <token>`

---

## 👥 Utilisateurs de Test

Créer ces utilisateurs en base de données:

```sql
-- Admin
INSERT INTO utilisateurs (username, password, email, role, enabled) 
VALUES ('admin', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a', 
        'admin@formation.com', 'ADMIN', true);

-- Formateur
INSERT INTO utilisateurs (username, password, email, role, enabled) 
VALUES ('formateur', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a', 
        'formateur@formation.com', 'FORMATEUR', true);

-- Étudiant
INSERT INTO utilisateurs (username, password, email, role, enabled) 
VALUES ('etudiant', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a', 
        'etudiant@formation.com', 'ETUDIANT', true);
```

**Note:** Tous les mots de passe sont `admin123`, `formateur123`, `etudiant123`

---

## ✅ Points Clés

1. **CORS configuré** pour `http://localhost:4200` et `http://localhost:4201`
2. **Endpoint `/api/login`** pour l'authentification
3. **Token JWT** valide 24 heures
4. **Endpoints protégés** nécessitent le header `Authorization: Bearer <token>`
5. **Endpoints publics:** `/api/login` et `/api/test/public`

---

## 🚀 Démarrage

```bash
# Démarrer le backend
mvn spring-boot:run

# Le serveur démarre sur http://localhost:2203
```

---

## 🔍 Dépannage

### Erreur CORS:
- Vérifiez que Angular tourne sur le port 4200
- CORS est configuré dans `SecurityConfig.java`

### 401 Unauthorized:
- Vérifiez que l'utilisateur existe en base
- Vérifiez le mot de passe
- Vérifiez que le token est correct et pas expiré

### Token invalide:
- Vérifiez le format: `Bearer <token>` (avec espace)
- Vérifiez que le token n'est pas expiré (24h max)

---

**Backend prêt pour Angular! ✓**
