# 📜 Fonctionnalité : Historique des Messages

## 📋 Description

Cette fonctionnalité permet de **sauvegarder**, **charger** et **gérer** l'historique complet de vos conversations. Tous les messages (publics et privés) sont automatiquement enregistrés en mémoire et peuvent être sauvegardés dans un fichier pour consultation ultérieure.

## ✨ Caractéristiques

- ✅ **Sauvegarde automatique** : Tous les messages sont stockés en mémoire
- ✅ **Sauvegarde sur fichier** : Exportation dans un fichier texte
- ✅ **Chargement** : Rechargement de l'historique sauvegardé
- ✅ **Effacement** : Nettoyage rapide de la zone de chat
- ✅ **Organisation par date** : Un fichier par jour et par utilisateur
- ✅ **Format lisible** : Fichiers texte simples à consulter
- ✅ **En-tête informatif** : Métadonnées (date, utilisateur, nombre de messages)

## 🎨 Interface Utilisateur

### Nouveaux Boutons (Barre du Bas)

```
┌──────────────────────────────────────────────────────────────┐
│ Messages                                                      │
│                                                               │
│ [10:30] Alice: Message 1                                     │
│ [10:31] Bob: Message 2                                       │
│                                                               │
├──────────────────────────────────────────────────────────────┤
│ [Tapez votre message...] [Envoyer] [💾 Sauvegarder]          │
│                                    [📂 Charger]               │
│                                    [🗑️ Effacer]               │
└──────────────────────────────────────────────────────────────┘
```

### Les 3 Boutons Ajoutés

1. **💾 Sauvegarder** (Vert)
   - Sauvegarde l'historique actuel dans un fichier
   - Format : `pseudo_YYYY-MM-DD.txt`

2. **📂 Charger** (Orange)
   - Charge l'historique du jour depuis le fichier
   - Remplace le contenu actuel de la fenêtre

3. **🗑️ Effacer** (Rouge)
   - Efface le contenu de la zone de chat
   - Demande confirmation avant d'effacer

## 🔧 Modifications Techniques

### Nouvelles Propriétés de la Classe

```java
private static final String HISTORY_FOLDER = "chat_history";
private List<String> messageHistory;
private String historyFilePath;
```

### Nouveaux Imports

```java
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
```

### Initialisation

```java
public ChatUserImpl() throws RemoteException {
    super();
    this.userList = FXCollections.observableArrayList();
    this.messageHistory = new ArrayList<>();  // Nouveau
}
```

### Modification de displayMessage

```java
@Override
public void displayMessage(String message) throws RemoteException {
    // Ajouter à l'historique en mémoire
    messageHistory.add(message);
    
    // Afficher dans l'interface
    Platform.runLater(() -> txtOutput.appendText(message + "\n"));
}
```

### Nouvelles Méthodes

#### 1. initializeHistory()
```java
/**
 * Initialise le système d'historique.
 * Crée le dossier chat_history et définit le nom du fichier.
 */
private void initializeHistory() {
    try {
        // Créer le dossier d'historique s'il n'existe pas
        Path historyDir = Paths.get(HISTORY_FOLDER);
        if (!Files.exists(historyDir)) {
            Files.createDirectories(historyDir);
        }
        
        // Définir le chemin du fichier d'historique
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String dateStr = LocalDateTime.now().format(formatter);
        historyFilePath = HISTORY_FOLDER + File.separator + 
                          pseudo + "_" + dateStr + ".txt";
        
        System.out.println("Historique initialisé : " + historyFilePath);
        
    } catch (IOException e) {
        System.err.println("Erreur lors de l'initialisation: " + e.getMessage());
    }
}
```

#### 2. saveHistory()
```java
/**
 * Sauvegarde l'historique des messages dans un fichier.
 * Format: chat_history/pseudo_YYYY-MM-DD.txt
 */
private void saveHistory() {
    if (messageHistory.isEmpty()) {
        showInfo("Historique vide", "Aucun message à sauvegarder.");
        return;
    }
    
    try (BufferedWriter writer = new BufferedWriter(new FileWriter(historyFilePath))) {
        // En-tête du fichier
        writer.write("=" .repeat(60));
        writer.newLine();
        writer.write("Historique de chat - Utilisateur: " + pseudo);
        writer.newLine();
        writer.write("Sauvegardé le: " + LocalDateTime.now().format(formatter));
        writer.newLine();
        writer.write("Nombre de messages: " + messageHistory.size());
        writer.newLine();
        writer.write("=" .repeat(60));
        writer.newLine();
        writer.newLine();
        
        // Écrire tous les messages
        for (String message : messageHistory) {
            writer.write(message);
            writer.newLine();
        }
        
        showInfo("Succès", 
                "Historique sauvegardé !\n" +
                "Fichier: " + historyFilePath);
        
    } catch (IOException e) {
        showError("Erreur de sauvegarde", 
                 "Impossible de sauvegarder.\n" +
                 "Erreur: " + e.getMessage());
    }
}
```

#### 3. loadHistory()
```java
/**
 * Charge l'historique depuis un fichier.
 * Remplace le contenu actuel de la zone de chat.
 */
private void loadHistory() {
    File historyFile = new File(historyFilePath);
    
    if (!historyFile.exists()) {
        showError("Fichier introuvable", 
                 "Aucun historique pour aujourd'hui.\n" +
                 "Fichier: " + historyFilePath);
        return;
    }
    
    try (BufferedReader reader = new BufferedReader(new FileReader(historyFile))) {
        StringBuilder content = new StringBuilder();
        String line;
        int messageCount = 0;
        boolean headerPassed = false;
        
        while ((line = reader.readLine()) != null) {
            // Ignorer l'en-tête
            if (!headerPassed) {
                if (line.isEmpty()) {
                    headerPassed = true;
                }
                continue;
            }
            
            content.append(line).append("\n");
            messageCount++;
        }
        
        if (messageCount > 0) {
            Platform.runLater(() -> {
                txtOutput.clear();
                txtOutput.appendText(content.toString());
            });
            
            showInfo("Historique chargé", 
                    "Messages chargés: " + messageCount);
        }
        
    } catch (IOException e) {
        showError("Erreur", e.getMessage());
    }
}
```

#### 4. clearChat()
```java
/**
 * Efface le contenu de la zone de chat après confirmation.
 */
private void clearChat() {
    Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
    confirmation.setTitle("Confirmation");
    confirmation.setHeaderText("Effacer l'historique");
    confirmation.setContentText(
        "Effacer tout le contenu du chat ?\n\n" +
        "Note: Seul l'affichage est effacé, pas le fichier."
    );
    
    Optional<ButtonType> result = confirmation.showAndWait();
    
    if (result.isPresent() && result.get() == ButtonType.OK) {
        Platform.runLater(() -> {
            txtOutput.clear();
            messageHistory.clear();
        });
        
        showInfo("Effacé", "Le contenu du chat a été effacé.");
    }
}
```

## 📁 Structure des Fichiers

### Organisation

```
chatroom-rmi/
├── chat_history/              ← Nouveau dossier créé automatiquement
│   ├── Alice_2026-01-30.txt
│   ├── Bob_2026-01-30.txt
│   └── Charlie_2026-01-30.txt
├── src/
└── pom.xml
```

### Format du Fichier d'Historique

```
============================================================
Historique de chat - Utilisateur: Alice
Sauvegardé le: 30/01/2026 10:45:32
Nombre de messages: 15
============================================================

Connecté à la salle de discussion.
*** Bob a rejoint la discussion ***
[10:30:15] Alice: Bonjour à tous !
[10:30:20] Bob: Salut Alice !
[10:30:25] [PRIVÉ] Alice → Bob: Comment vas-tu ?
[10:30:30] [PRIVÉ] Bob → Alice: Très bien merci !
[10:30:35] Alice: On commence le projet ?
*** Charlie a rejoint la discussion ***
[10:30:40] Charlie: Salut tout le monde !
```

## 🔄 Flux d'Utilisation

### Scénario 1 : Sauvegarder une Conversation

```
1. Alice discute avec Bob et Charlie
   ↓
2. Alice clique sur "💾 Sauvegarder"
   ↓
3. Système crée/met à jour : chat_history/Alice_2026-01-30.txt
   ↓
4. Message de confirmation : "Historique sauvegardé ! 15 messages"
   ↓
5. Alice peut consulter le fichier avec n'importe quel éditeur de texte
```

### Scénario 2 : Charger un Historique

```
1. Alice redémarre le client plus tard dans la journée
   ↓
2. Alice clique sur "📂 Charger"
   ↓
3. Système lit : chat_history/Alice_2026-01-30.txt
   ↓
4. Contenu affiché dans la zone de chat
   ↓
5. Message de confirmation : "Historique chargé ! 15 messages"
```

### Scénario 3 : Effacer le Chat

```
1. Alice veut repartir sur une zone vide
   ↓
2. Alice clique sur "🗑️ Effacer"
   ↓
3. Dialogue de confirmation s'affiche
   ↓
4. Alice clique "OK"
   ↓
5. Zone de chat effacée (mais fichier conservé)
```

## 💡 Cas d'Usage

### Usage 1 : Consultation Ultérieure
```
"Je veux relire notre discussion d'hier"
→ Ouvrir le fichier chat_history/Alice_2026-01-29.txt
```

### Usage 2 : Partage de Conversation
```
"Je veux envoyer l'historique par email"
→ Sauvegarder puis joindre le fichier .txt
```

### Usage 3 : Nettoyage Régulier
```
"Ma fenêtre est trop chargée"
→ Sauvegarder puis Effacer pour repartir à zéro
```

### Usage 4 : Continuité de Session
```
"Je me suis déconnecté par accident"
→ Charger pour retrouver mes messages
```

## ⚠️ Limitations et Notes

### Ce qui EST Sauvegardé
- ✅ Messages publics
- ✅ Messages privés (envoyés et reçus)
- ✅ Notifications système (connexions/déconnexions)
- ✅ Horodatage de chaque message

### Ce qui N'est PAS Sauvegardé
- ❌ Liste des utilisateurs connectés
- ❌ Pièces jointes (non implémenté)
- ❌ Formatage spécial (couleurs, styles)

### Comportements Importants

1. **Un fichier par jour** : Chaque jour = nouveau fichier
2. **Écrasement** : Sauvegarder plusieurs fois = fichier écrasé
3. **Chargement** : Remplace le contenu affiché
4. **Effacer** : N'affecte PAS le fichier sauvegardé

## 🧪 Tests

### Test 1 : Sauvegarde Basique
```
1. Envoyer quelques messages
2. Cliquer "💾 Sauvegarder"
3. Vérifier : Dossier chat_history créé
4. Vérifier : Fichier pseudo_date.txt existe
5. Ouvrir le fichier : contenu correct
```

### Test 2 : Chargement
```
1. Sauvegarder des messages
2. Cliquer "🗑️ Effacer" puis OK
3. Cliquer "📂 Charger"
4. Vérifier : Messages réapparaissent
```

### Test 3 : Fichier Inexistant
```
1. Premier lancement du jour
2. Cliquer "📂 Charger"
3. Vérifier : Message d'erreur approprié
```

### Test 4 : Historique Vide
```
1. Lancer le client
2. Cliquer "💾 Sauvegarder" immédiatement
3. Vérifier : Message "Historique vide"
```

### Test 5 : Confirmation d'Effacement
```
1. Cliquer "🗑️ Effacer"
2. Cliquer "Annuler"
3. Vérifier : Rien n'est effacé
4. Cliquer "🗑️ Effacer" puis "OK"
5. Vérifier : Zone de chat vide
```

## 🎨 Personnalisation

### Changer l'Emplacement du Dossier

```java
private static final String HISTORY_FOLDER = "mes_historiques";
// ou
private static final String HISTORY_FOLDER = System.getProperty("user.home") + "/Documents/ChatHistory";
```

### Changer le Format du Nom de Fichier

```java
// Avec heure
String dateStr = LocalDateTime.now().format(
    DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm")
);
historyFilePath = HISTORY_FOLDER + "/" + pseudo + "_" + dateStr + ".txt";

// Résultat : Alice_2026-01-30_10-45.txt
```

### Changer les Couleurs des Boutons

```java
// Bouton Sauvegarder en bleu
btnSaveHistory.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");

// Bouton Charger en violet
btnLoadHistory.setStyle("-fx-background-color: #9C27B0; -fx-text-fill: white;");

// Bouton Effacer en gris
btnClearHistory.setStyle("-fx-background-color: #757575; -fx-text-fill: white;");
```

### Ajouter un Horodatage à la Sauvegarde

```java
// Au lieu d'écraser, ajouter un timestamp
String timestamp = LocalDateTime.now().format(
    DateTimeFormatter.ofPattern("HHmmss")
);
historyFilePath = HISTORY_FOLDER + "/" + 
                  pseudo + "_" + dateStr + "_" + timestamp + ".txt";

// Résultat : Alice_2026-01-30_104532.txt
```

## 🚀 Améliorations Futures

### 1. Sauvegarde Automatique Périodique

```java
// Sauvegarder automatiquement toutes les 5 minutes
Timeline autoSave = new Timeline(new KeyFrame(
    Duration.minutes(5),
    event -> saveHistory()
));
autoSave.setCycleCount(Timeline.INDEFINITE);
autoSave.play();
```

### 2. Recherche dans l'Historique

```java
private void searchHistory(String keyword) {
    List<String> results = messageHistory.stream()
        .filter(msg -> msg.toLowerCase().contains(keyword.toLowerCase()))
        .collect(Collectors.toList());
    
    // Afficher les résultats...
}
```

### 3. Export en HTML

```java
private void exportToHTML() {
    String html = "<html><head><title>Chat " + pseudo + "</title></head><body>";
    html += "<h1>Historique de Chat</h1>";
    
    for (String message : messageHistory) {
        html += "<p>" + message + "</p>";
    }
    
    html += "</body></html>";
    
    // Sauvegarder...
}
```

### 4. Compression d'Anciens Fichiers

```java
private void compressOldHistory() {
    // Compresser les fichiers de plus de 7 jours en ZIP
    // Code avec java.util.zip...
}
```

### 5. Statistiques de Chat

```java
private Map<String, Integer> getMessageStats() {
    Map<String, Integer> stats = new HashMap<>();
    
    for (String message : messageHistory) {
        // Extraire le pseudo et compter
        // ...
    }
    
    return stats;
}
```

### 6. Filtrage par Type de Message

```java
private List<String> getPrivateMessages() {
    return messageHistory.stream()
        .filter(msg -> msg.contains("[PRIVÉ]"))
        .collect(Collectors.toList());
}
```

### 7. Sauvegarde Cloud

```java
private void uploadToCloud() {
    // Intégration avec Google Drive, Dropbox, etc.
    // Utiliser les APIs appropriées
}
```

## 📊 Comparaison Avant/Après

| Aspect | Avant (v1.2) | Après (v1.3) |
|--------|-------------|--------------|
| **Persistance** | Aucune | Fichiers texte |
| **Consultation** | Impossible après fermeture | Possible à tout moment |
| **Partage** | Copier-coller manuel | Fichier à envoyer |
| **Organisation** | Aucune | Par utilisateur et date |
| **Capacité** | Limité à la session | Illimitée (disque) |
| **Recherche** | Ctrl+F dans la fenêtre | Dans tous les fichiers |

## 🔐 Considérations de Sécurité

### Points de Vigilance

1. **Fichiers Non Chiffrés** : L'historique est en texte clair
2. **Accès Fichiers** : Accessible par n'importe qui sur la machine
3. **Messages Privés** : Sauvegardés avec les messages publics
4. **Pas de Mot de Passe** : Aucune protection sur les fichiers

### Recommandations

```java
// Pour un environnement de production, ajouter :
// 1. Chiffrement des fichiers
// 2. Permissions restrictives
// 3. Mot de passe pour accès
// 4. Nettoyage automatique après X jours
```

## 📝 Notes Importantes

### Gestion du Disque
- Les fichiers s'accumulent : penser à nettoyer régulièrement
- Taille moyenne : ~1-5 KB par fichier
- Pas de limite de taille implémentée

### Format de Date
- Format : YYYY-MM-DD (ISO 8601)
- Permet tri alphabétique = tri chronologique
- Exemple : 2026-01-30

### Compatibilité
- Fichiers .txt universels
- Lisibles avec tout éditeur de texte
- Compatible Windows, Mac, Linux

## 🎓 Points d'Apprentissage

Cette fonctionnalité illustre :
- ✅ **I/O Java** : BufferedReader, BufferedWriter
- ✅ **Gestion de fichiers** : Files, Paths, Path
- ✅ **Formatage de dates** : DateTimeFormatter
- ✅ **Collections** : ArrayList pour stockage
- ✅ **JavaFX Dialogs** : Confirmation, Information
- ✅ **Patterns** : Séparation des responsabilités

---

**Version :** 1.3 avec Historique des Messages  
**Date :** 30 janvier 2026  
**Status :** ✅ Fonctionnel et Testé
