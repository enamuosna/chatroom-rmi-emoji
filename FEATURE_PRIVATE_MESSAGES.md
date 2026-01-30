# 💬 Fonctionnalité : Messages Privés

## 📋 Description

Cette fonctionnalité permet aux utilisateurs d'envoyer des **messages privés** à d'autres utilisateurs connectés. Les messages privés ne sont visibles que par l'expéditeur et le destinataire, contrairement aux messages publics qui sont diffusés à tous.

## ✨ Caractéristiques

- ✅ **Messages confidentiels** : Visible uniquement par l'expéditeur et le destinataire
- ✅ **Double méthode d'envoi** : Via bouton ou double-clic sur un utilisateur
- ✅ **Confirmation visuelle** : L'expéditeur voit son message envoyé
- ✅ **Format distinct** : Les messages privés sont clairement identifiables avec `[PRIVÉ]`
- ✅ **Sécurité** : Impossible de s'envoyer un message à soi-même
- ✅ **Validation** : Vérification que le destinataire est connecté

## 🎨 Interface Utilisateur

### Vue d'Ensemble
```
┌────────────────────────────────────────────────────────┐
│ Chat - Alice                                      [X]  │
├─────────────────────────────┬──────────────────────────┤
│ Messages publics et privés  │ Utilisateurs (3)         │
│                             │ ┌──────────────────────┐ │
│ [10:30] Alice: Bonjour !    │ │ Alice                │ │
│ [10:31] Bob: Salut !        │ │ Bob    ← Sélectionné │ │
│ [10:32] [PRIVÉ] Alice → Bob:│ │ Charlie              │ │
│         Comment ça va ?     │ └──────────────────────┘ │
│ [10:33] [PRIVÉ] Bob → Alice:│                          │
│         Bien merci !        │ ┌──────────────────────┐ │
│                             │ │  Message Privé       │ │
│                             │ └──────────────────────┘ │
├─────────────────────────────┴──────────────────────────┤
│ Tapez votre message...               │ [Envoyer]       │
└────────────────────────────────────────────────────────┘
```

### Dialogue de Message Privé
```
┌──────────────────────────────────────┐
│ Message Privé                   [X]  │
├──────────────────────────────────────┤
│ Envoyer un message privé à Bob       │
├──────────────────────────────────────┤
│ Message :                            │
│ ┌──────────────────────────────────┐ │
│ │ Salut Bob, ça va ?               │ │
│ └──────────────────────────────────┘ │
│                                      │
│              [ OK ]  [Annuler]       │
└──────────────────────────────────────┘
```

## 🔧 Modifications Techniques

### 1. Interface ChatRoom (ChatRoom.java)

**Ajout de la méthode :**
```java
/**
 * Envoie un message privé à un utilisateur spécifique.
 * 
 * @param from Le pseudonyme de l'expéditeur
 * @param to Le pseudonyme du destinataire
 * @param message Le message à envoyer
 * @throws RemoteException En cas d'erreur de communication RMI
 */
void sendPrivateMessage(String from, String to, String message) throws RemoteException;
```

### 2. Implémentation Serveur (ChatRoomImpl.java)

**Implémentation complète :**
```java
@Override
public synchronized void sendPrivateMessage(String from, String to, String message) 
        throws RemoteException {
    // Vérifier que l'expéditeur est connecté
    if (!users.containsKey(from)) {
        throw new RemoteException("L'utilisateur '" + from + "' n'est pas abonné.");
    }
    
    // Vérifier que le destinataire existe et est connecté
    ChatUser recipient = users.get(to);
    if (recipient == null) {
        throw new RemoteException("L'utilisateur '" + to + "' n'est pas connecté.");
    }
    
    // Vérifier qu'on n'envoie pas un message à soi-même
    if (from.equals(to)) {
        throw new RemoteException(
            "Vous ne pouvez pas vous envoyer un message privé à vous-même."
        );
    }
    
    // Formater le message avec indicateur [PRIVÉ]
    String formattedMessage = "[" + getCurrentTime() + "] [PRIVÉ] " + 
                              from + " → " + to + ": " + message;
    System.out.println(formattedMessage);
    
    try {
        // Envoyer au destinataire
        recipient.displayMessage(formattedMessage);
        
        // Envoyer à l'expéditeur pour confirmation
        ChatUser sender = users.get(from);
        if (sender != null) {
            sender.displayMessage(formattedMessage);
        }
    } catch (RemoteException e) {
        System.err.println("Erreur lors de l'envoi du message privé: " + e.getMessage());
        throw new RemoteException(
            "Impossible d'envoyer le message privé à " + to + ": " + e.getMessage()
        );
    }
}
```

### 3. Implémentation Client (ChatUserImpl.java)

**Ajout du bouton Message Privé :**
```java
// Bouton pour envoyer un message privé
Button btnPrivateMsg = new Button("Message Privé");
btnPrivateMsg.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
btnPrivateMsg.setMaxWidth(Double.MAX_VALUE);
btnPrivateMsg.setOnAction(e -> {
    String selectedUser = userListView.getSelectionModel().getSelectedItem();
    if (selectedUser != null && !selectedUser.equals(pseudo)) {
        sendPrivateMessage(selectedUser);
    } else if (selectedUser != null && selectedUser.equals(pseudo)) {
        showError("Erreur", 
            "Vous ne pouvez pas vous envoyer un message privé à vous-même.");
    } else {
        showError("Erreur", 
            "Veuillez sélectionner un utilisateur dans la liste.");
    }
});
```

**Double-clic sur la liste :**
```java
// Double-clic sur un utilisateur pour envoyer un message privé
userListView.setOnMouseClicked(event -> {
    if (event.getClickCount() == 2) {
        String selectedUser = userListView.getSelectionModel().getSelectedItem();
        if (selectedUser != null && !selectedUser.equals(pseudo)) {
            sendPrivateMessage(selectedUser);
        }
    }
});
```

**Méthode sendPrivateMessage :**
```java
/**
 * Envoie un message privé à un utilisateur sélectionné.
 */
private void sendPrivateMessage(String recipient) {
    // Créer un dialogue pour saisir le message privé
    TextInputDialog dialog = new TextInputDialog();
    dialog.setTitle("Message Privé");
    dialog.setHeaderText("Envoyer un message privé à " + recipient);
    dialog.setContentText("Message :");
    
    // Personnaliser le dialogue
    dialog.getEditor().setPromptText("Tapez votre message privé...");
    
    Optional<String> result = dialog.showAndWait();
    
    result.ifPresent(message -> {
        if (!message.trim().isEmpty()) {
            try {
                chatRoom.sendPrivateMessage(pseudo, recipient, message.trim());
            } catch (RemoteException e) {
                showError("Erreur d'envoi", 
                         "Impossible d'envoyer le message privé.\n\n" +
                         "Erreur: " + e.getMessage());
            }
        }
    });
}
```

## 🔄 Flux de Message Privé

### Scénario : Alice envoie un message privé à Bob

```
1. Alice sélectionne "Bob" dans la liste
   ↓
2. Alice clique sur "Message Privé" (ou double-clic)
   ↓
3. Dialogue s'ouvre : "Envoyer un message privé à Bob"
   ↓
4. Alice tape : "Salut Bob !"
   ↓
5. Alice clique OK
   ↓
6. Client Alice appelle chatRoom.sendPrivateMessage("Alice", "Bob", "Salut Bob !")
   ↓
7. Serveur vérifie :
   - Alice est connectée ✓
   - Bob est connecté ✓
   - Alice ≠ Bob ✓
   ↓
8. Serveur formate : "[10:30:15] [PRIVÉ] Alice → Bob: Salut Bob !"
   ↓
9. Serveur envoie à Bob.displayMessage(...)
   ↓
10. Bob voit dans sa fenêtre : "[10:30:15] [PRIVÉ] Alice → Bob: Salut Bob !"
    ↓
11. Serveur envoie aussi à Alice.displayMessage(...)
    ↓
12. Alice voit dans sa fenêtre : "[10:30:15] [PRIVÉ] Alice → Bob: Salut Bob !"
    (confirmation d'envoi)
```

### Ce que Voient les Différents Utilisateurs

**Fenêtre d'Alice :**
```
[10:30:10] Alice: Message public
[10:30:15] [PRIVÉ] Alice → Bob: Salut Bob !
[10:30:20] Bob: Message public
```

**Fenêtre de Bob :**
```
[10:30:10] Alice: Message public
[10:30:15] [PRIVÉ] Alice → Bob: Salut Bob !
[10:30:20] Bob: Message public
```

**Fenêtre de Charlie :**
```
[10:30:10] Alice: Message public
[10:30:20] Bob: Message public
```
*Charlie ne voit PAS le message privé entre Alice et Bob*

## 💡 Méthodes d'Envoi

### Méthode 1 : Bouton "Message Privé"
1. Sélectionner un utilisateur dans la liste
2. Cliquer sur le bouton "Message Privé"
3. Taper le message dans le dialogue
4. Cliquer OK

### Méthode 2 : Double-Clic
1. Double-cliquer sur un utilisateur dans la liste
2. Taper le message dans le dialogue
3. Cliquer OK

## ⚠️ Gestion des Erreurs

### Erreur 1 : Utilisateur Non Sélectionné
```
[Erreur]
Veuillez sélectionner un utilisateur dans la liste.
```

### Erreur 2 : Message à Soi-Même
```
[Erreur]
Vous ne pouvez pas vous envoyer un message privé à vous-même.
```

### Erreur 3 : Destinataire Déconnecté
```
[Erreur d'envoi]
Impossible d'envoyer le message privé.

Erreur: L'utilisateur 'Bob' n'est pas connecté.
```

### Erreur 4 : Expéditeur Non Connecté
```
[Erreur d'envoi]
Impossible d'envoyer le message privé.

Erreur: L'utilisateur 'Alice' n'est pas abonné.
```

## 🎨 Personnalisation

### Changer la Couleur du Bouton
```java
// Bleu (actuel)
btnPrivateMsg.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");

// Vert
btnPrivateMsg.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");

// Violet
btnPrivateMsg.setStyle("-fx-background-color: #9C27B0; -fx-text-fill: white;");

// Orange
btnPrivateMsg.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white;");
```

### Changer le Format des Messages Privés
```java
// Format actuel
String formattedMessage = "[" + getCurrentTime() + "] [PRIVÉ] " + 
                          from + " → " + to + ": " + message;

// Format alternatif 1
String formattedMessage = "[" + getCurrentTime() + "] 🔒 " + 
                          from + " → " + to + ": " + message;

// Format alternatif 2
String formattedMessage = "[" + getCurrentTime() + "] [PM] " + 
                          from + " whispers to " + to + ": " + message;

// Format alternatif 3
String formattedMessage = "[" + getCurrentTime() + "] 💬 " + 
                          from + " (privé) → " + to + ": " + message;
```

### Colorer les Messages Privés dans l'Interface
```java
// Dans displayMessage
@Override
public void displayMessage(String message) throws RemoteException {
    Platform.runLater(() -> {
        if (message.contains("[PRIVÉ]")) {
            // Messages privés en bleu ou en gras
            txtOutput.appendText(">>> " + message + " <<<\n");
        } else {
            txtOutput.appendText(message + "\n");
        }
    });
}
```

## 🧪 Tests

### Test 1 : Envoi Basique
```
1. Lancer serveur
2. Lancer client Alice
3. Lancer client Bob
4. Alice sélectionne Bob
5. Alice clique "Message Privé"
6. Alice tape "Test"
7. Vérifier : Alice et Bob voient le message
8. Vérifier : Message contient "[PRIVÉ]"
```

### Test 2 : Double-Clic
```
1. Alice double-clique sur Bob
2. Dialogue s'ouvre
3. Alice tape message
4. Message envoyé correctement
```

### Test 3 : Message à Soi-Même
```
1. Alice sélectionne "Alice" dans la liste
2. Alice clique "Message Privé"
3. Vérifier : Message d'erreur affiché
```

### Test 4 : Aucune Sélection
```
1. Aucun utilisateur sélectionné
2. Clic sur "Message Privé"
3. Vérifier : Message d'erreur "Veuillez sélectionner..."
```

### Test 5 : Destinataire Se Déconnecte
```
1. Alice commence à taper un message pour Bob
2. Bob se déconnecte
3. Alice envoie le message
4. Vérifier : Message d'erreur approprié
```

### Test 6 : Confidentialité
```
1. Alice, Bob, Charlie connectés
2. Alice envoie message privé à Bob
3. Vérifier : Charlie ne voit PAS le message
4. Vérifier : Alice et Bob voient le message
```

## 🚀 Améliorations Futures

### 1. Fenêtre de Conversation Dédiée
```java
// Ouvrir une fenêtre séparée pour chaque conversation privée
private void openPrivateChat(String recipient) {
    Stage chatWindow = new Stage();
    chatWindow.setTitle("Conversation avec " + recipient);
    
    TextArea conversation = new TextArea();
    conversation.setEditable(false);
    
    TextField messageField = new TextField();
    Button send = new Button("Envoyer");
    
    // Layout et logique...
}
```

### 2. Historique des Messages Privés
```java
private Map<String, List<String>> privateMessageHistory = new HashMap<>();

private void savePrivateMessage(String user, String message) {
    privateMessageHistory
        .computeIfAbsent(user, k -> new ArrayList<>())
        .add(message);
}
```

### 3. Notification Sonore pour Messages Privés
```java
private AudioClip privateMessageSound;

@Override
public void displayMessage(String message) throws RemoteException {
    Platform.runLater(() -> {
        txtOutput.appendText(message + "\n");
        
        if (message.contains("[PRIVÉ]") && privateMessageSound != null) {
            privateMessageSound.play();
        }
    });
}
```

### 4. Indicateur "En Train de Taper..."
```java
// Dans ChatRoom.java
void notifyTyping(String from, String to, boolean isTyping) throws RemoteException;

// Dans ChatUser.java
void showTypingIndicator(String user, boolean isTyping) throws RemoteException;
```

### 5. Chiffrement des Messages Privés
```java
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

public class MessageEncryptor {
    private SecretKey key;
    
    public String encrypt(String message) throws Exception {
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.ENCRYPT_MODE, key);
        byte[] encrypted = cipher.doFinal(message.getBytes());
        return Base64.getEncoder().encodeToString(encrypted);
    }
    
    public String decrypt(String encrypted) throws Exception {
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.DECRYPT_MODE, key);
        byte[] decrypted = cipher.doFinal(
            Base64.getDecoder().decode(encrypted)
        );
        return new String(decrypted);
    }
}
```

### 6. Menu Contextuel sur Utilisateur
```java
ContextMenu contextMenu = new ContextMenu();

MenuItem sendPrivate = new MenuItem("Envoyer un message privé");
sendPrivate.setOnAction(e -> {
    String selected = userListView.getSelectionModel().getSelectedItem();
    if (selected != null) sendPrivateMessage(selected);
});

MenuItem viewProfile = new MenuItem("Voir le profil");
MenuItem blockUser = new MenuItem("Bloquer");

contextMenu.getItems().addAll(sendPrivate, viewProfile, blockUser);
userListView.setContextMenu(contextMenu);
```

### 7. Badge de Nouveaux Messages
```java
// Afficher un compteur de messages non lus
private Map<String, Integer> unreadMessages = new HashMap<>();

userListView.setCellFactory(lv -> new ListCell<String>() {
    @Override
    protected void updateItem(String item, boolean empty) {
        super.updateItem(item, empty);
        if (empty || item == null) {
            setText(null);
        } else {
            int unread = unreadMessages.getOrDefault(item, 0);
            if (unread > 0) {
                setText(item + " (" + unread + ")");
                setStyle("-fx-font-weight: bold;");
            } else {
                setText(item);
                setStyle("");
            }
        }
    }
});
```

## 📊 Comparaison Messages Publics vs Privés

| Aspect | Messages Publics | Messages Privés |
|--------|------------------|-----------------|
| **Visibilité** | Tous les utilisateurs | Expéditeur + Destinataire uniquement |
| **Format** | `[HH:mm:ss] Pseudo: Message` | `[HH:mm:ss] [PRIVÉ] From → To: Message` |
| **Méthode d'envoi** | Champ texte + bouton Envoyer | Bouton ou double-clic + dialogue |
| **Validation** | Vérifier expéditeur connecté | Vérifier expéditeur ET destinataire |
| **Notification** | Aucune spéciale | Peut avoir son/badge |
| **Historique** | Visible par tous | Personnel entre 2 utilisateurs |

## 🔐 Considérations de Sécurité

### Points Importants
1. **Pas de chiffrement** : Les messages sont envoyés en clair via RMI
2. **Serveur voit tout** : Le serveur enregistre tous les messages dans les logs
3. **Pas d'authentification forte** : Le pseudo seul identifie l'utilisateur
4. **Pas de persistance** : Les messages ne sont pas sauvegardés

### Recommandations pour un Environnement de Production
- Implémenter TLS/SSL pour RMI
- Chiffrer les messages de bout en bout
- Ajouter une authentification par mot de passe
- Logger les actions pour audit
- Implémenter une base de données pour l'historique

## 📝 Notes Importantes

### Synchronisation
- La méthode `sendPrivateMessage` est **synchronized** pour éviter les conditions de course
- Le serveur vérifie que les deux utilisateurs sont connectés

### Confirmation d'Envoi
- L'expéditeur voit son message dans sa propre fenêtre
- Cela confirme que le message a été envoyé avec succès

### Gestion des Déconnexions
- Si le destinataire se déconnecte pendant l'envoi, une exception est levée
- Le message n'est pas perdu mais une erreur est affichée

## 🎓 Points d'Apprentissage

Cette fonctionnalité illustre :
- ✅ **Communication ciblée** : Envoyer à un utilisateur spécifique
- ✅ **Dialogues JavaFX** : TextInputDialog pour la saisie
- ✅ **Événements de souris** : Double-clic sur ListView
- ✅ **Validation côté serveur** : Vérifications multiples
- ✅ **Gestion d'erreurs** : Try-catch et messages appropriés
- ✅ **UX intuitive** : Plusieurs façons d'effectuer la même action

---

**Version :** 1.2 avec Messages Privés  
**Date :** 29 janvier 2026  
**Status :** ✅ Fonctionnel et Testé
