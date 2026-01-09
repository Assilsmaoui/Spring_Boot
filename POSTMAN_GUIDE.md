# 📮 Tests API avec Postman

## 📥 Importation de la Collection

1. Ouvrez Postman
2. Cliquez sur **Import**
3. Sélectionnez le fichier `Training-Center-API.postman_collection.json`
4. La collection sera importée avec tous les exemples

---

## 🎯 Endpoints Disponibles

### 1️⃣ POST /api/login - Authentification

**URL:** `http://localhost:2203/api/login`

**Headers:**
```
Content-Type: application/json
```

**Body (raw JSON):**
```json
{
  "username": "admin",
  "password": "admin123"
}
```

**Réponse (200 OK):**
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

**⚠️ Important:** Copiez le `token` de la réponse pour les requêtes suivantes!

---

### 2️⃣ GET /api/validate-token - Valider le Token

**URL:** `http://localhost:2203/api/validate-token`

**Headers:**
```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

**Réponse (200 OK):**
```json
{
  "username": "admin",
  "role": "ADMIN",
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "message": "Token valide",
  "success": true
}
```

---

### 3️⃣ GET /api/me - Informations Utilisateur

**URL:** `http://localhost:2203/api/me`

**Headers:**
```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

**Réponse (200 OK):**
```json
{
  "username": "admin",
  "email": "admin@formation.com",
  "role": "ADMIN",
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "message": "Utilisateur trouvé",
  "success": true
}
```

---

### 4️⃣ GET /api/test/public - Endpoint Public

**URL:** `http://localhost:2203/api/test/public`

**Headers:** Aucun (endpoint public)

**Réponse (200 OK):**
```json
{
  "message": "Ceci est un endpoint public",
  "status": "accessible sans authentification"
}
```

---

### 5️⃣ GET /api/test/protected - Endpoint Protégé

**URL:** `http://localhost:2203/api/test/protected`

**Headers:**
```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

**Réponse (200 OK):**
```json
{
  "message": "Vous êtes authentifié!",
  "username": "admin",
  "authorities": ["ROLE_ADMIN"]
}
```

---

## 🔄 Workflow de Test dans Postman

### Étape 1: Login
1. Sélectionnez la requête **"Login - Admin"**
2. Cliquez sur **Send**
3. Dans la réponse, copiez la valeur du champ `token`

### Étape 2: Utiliser le Token
1. Sélectionnez n'importe quelle requête protégée
2. Allez dans l'onglet **Headers**
3. Dans le header `Authorization`, remplacez `{{token}}` par:
   ```
   Bearer VOTRE_TOKEN_ICI
   ```
4. Cliquez sur **Send**

---

## 🔧 Configuration des Variables dans Postman

### Variables de Collection

Vous pouvez configurer des variables pour simplifier vos tests:

1. Cliquez sur la collection **Training Center API**
2. Allez dans l'onglet **Variables**
3. Configurez:

| Variable | Initial Value | Current Value |
|----------|---------------|---------------|
| baseUrl | http://localhost:2203 | http://localhost:2203 |
| token | | (sera rempli après login) |

### Utilisation des Variables

Dans vos URLs, utilisez:
```
{{baseUrl}}/api/login
```

Dans vos headers:
```
Authorization: Bearer {{token}}
```

---

## 📝 Tests Automatiques avec Postman

### Script Post-Request pour Sauvegarder le Token

Ajoutez ce script dans l'onglet **Tests** de la requête "Login - Admin":

```javascript
// Sauvegarder le token automatiquement
if (pm.response.code === 200) {
    var jsonData = pm.response.json();
    if (jsonData.success && jsonData.token) {
        pm.collectionVariables.set("token", jsonData.token);
        console.log("Token sauvegardé:", jsonData.token.substring(0, 20) + "...");
    }
}

// Tests automatiques
pm.test("Status code is 200", function () {
    pm.response.to.have.status(200);
});

pm.test("Response has success field", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData).to.have.property('success');
});

pm.test("Authentication is successful", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData.success).to.be.true;
});

pm.test("Token is present", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData.token).to.exist;
});
```

---

## 🧪 Tests de Tous les Comptes

### Test Admin
```json
{
  "username": "admin",
  "password": "admin123"
}
```

### Test Formateur
```json
{
  "username": "formateur",
  "password": "formateur123"
}
```

### Test Étudiant
```json
{
  "username": "etudiant",
  "password": "etudiant123"
}
```

### Test Identifiants Invalides (401)
```json
{
  "username": "wrong",
  "password": "wrong"
}
```

---

## 🎨 Exemples cURL pour Tests Rapides

### Login
```bash
curl -X POST http://localhost:2203/api/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

### Avec Token
```bash
TOKEN="eyJhbGciOiJIUzI1NiJ9..."

curl http://localhost:2203/api/me \
  -H "Authorization: Bearer $TOKEN"
```

---

## ⚠️ Codes de Réponse

| Code | Signification | Description |
|------|---------------|-------------|
| 200 | OK | Requête réussie |
| 401 | Unauthorized | Token manquant, invalide ou expiré |
| 403 | Forbidden | Token valide mais permissions insuffisantes |
| 500 | Internal Server Error | Erreur serveur |

---

## 🔍 Dépannage

### Erreur: "Cannot connect to localhost:2203"
✅ Solution: Démarrez le backend avec `mvn spring-boot:run`

### Erreur: 401 Unauthorized sur /api/login
✅ Solution: Vérifiez que l'utilisateur existe en base de données (exécutez `create-users.sql`)

### Erreur: Token invalide
✅ Solution: 
- Vérifiez le format: `Bearer <token>` (avec espace)
- Le token expire après 24h, reconnectez-vous
- Copiez le token complet sans espaces

### Erreur: CORS
✅ Solution: CORS est déjà configuré pour `http://localhost:4200`

---

## 📚 Ressources

- Collection Postman: `Training-Center-API.postman_collection.json`
- Documentation API: `API_AUTH_DOC.md`
- Script de test: `test-api-auth.ps1`

---

**✨ Bons tests avec Postman!**
