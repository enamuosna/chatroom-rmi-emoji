# 📝 Historique des Versions

## Version 1.4 - Émojis et Formatage du Texte (30 janvier 2026)

### 🆕 Nouvelles Fonctionnalités

#### Barre d'Émojis Complète
- 😊 **32 émojis** répartis en 4 catégories
  - Smileys : 😀 😂 😊 😍 😎 😢 😡 🤔
  - Gestes : 👍 👎 👏 🙏 💪 ✌️ 👌 🤝
  - Cœurs : ❤️ 💙 💚 💛 🧡 💜 🖤 💖
  - Symboles : ✅ ❌ ⭐ 🔥 💯 💡 🎉 🎈
- ✨ **Effet hover** : Boutons changent de couleur au survol
- 🎯 **Insertion facile** : Un clic pour ajouter un émoji
- 📍 **Position du curseur** : L'émoji s'insère où vous tapez

#### Barre de Formatage de Texte
- **B** - **Gras** : `**texte**`
- **I** - *Italique* : `*texte*`
- **U** - __Souligné__ : `__texte__`
- **S** - ~~Barré~~ : `~~texte~~`
- **</>** - `Code` : `` `code` ``
- 💡 **Tooltips** : Aide pour chaque bouton
- 🎯 **Mode intelligent** :
  - Texte sélectionné → entoure de balises
  - Pas de sélection → insère à la position du curseur

### 🔧 Modifications Techniques

#### Nouvelles Méthodes (5)
1. **createEmojiBar()** : Crée la barre avec 32 émojis
2. **addEmojiButtons()** : Ajoute les boutons avec effets hover
3. **createFormatBar()** : Crée la barre de formatage
4. **insertEmoji()** : Insère un émoji à la position du curseur
5. **insertFormat()** : Insère des balises de formatage (intelligent)

#### Modification de l'Interface
```java
// Structure avant (v1.3)
root.setBottom(southPanel);  // 1 seule barre

// Structure après (v1.4)
VBox bottomPanel = new VBox(5);
bottomPanel.getChildren().addAll(
    createEmojiBar(),    // Barre 1 : Émojis
    createFormatBar(),   // Barre 2 : Formatage
    inputPanel           // Barre 3 : Input + boutons
);
root.setBottom(bottomPanel);  // 3 barres empilées
```

#### Gestion des Événements
```java
// Émojis : Effet hover
emojiBtn.setOnMouseEntered(e -> /* bleu clair */);
emojiBtn.setOnMouseExited(e -> /* blanc */);
emojiBtn.setOnAction(e -> insertEmoji(emoji));

// Formatage : Tooltips + action
btnBold.setTooltip(new Tooltip("Gras : **texte**"));
btnBold.setOnAction(e -> insertFormat("**", "**"));
```

#### Logique d'Insertion Intelligente
```java
// Si texte sélectionné
"Bonjour le monde" → sélectionner "monde" → clic [B]
Résultat : "Bonjour le **monde**"

// Si pas de sélection
"Bonjour |" → clic [B]
Résultat : "Bonjour **|**" (curseur entre les balises)
```

### 🎨 Interface Utilisateur

#### Layout Avant (v1.3)
```
[Messages                              ]
[Champ texte    ] [Envoyer] [💾][📂][🗑️]
```

#### Layout Après (v1.4)
```
[Messages                              ]
Émojis: [😀][😂][😊][😍]... (32 total)
Format: [B][I][U][S][</>]
[Champ texte    ] [Envoyer] [💾][📂][🗑️]
```

### 💡 Exemples d'Utilisation

#### Messages Enrichis
```
Simple :
"Bonjour à tous ! 😊"

Avec gras :
"C'est **très important** !"

Avec italique :
"Je pense que *peut-être* on devrait..."

Combiné :
"**Attention** : réunion à 10h ! 🕐 ✅"

Avec code :
"Utilisez `parseInt()` pour convertir"

Riche :
"**Super** travail ! 👏 🎉 C'est *parfait* !"
```

### 📚 Documentation
- 🆕 **FEATURE_EMOJI_FORMAT.md** : Guide complet (800+ lignes)
  - Description technique détaillée
  - 32 émojis documentés par catégorie
  - 5 options de formatage expliquées
  - Convention Markdown utilisée
  - Tests recommandés
  - 7 améliorations futures (rendu visuel, sélecteur étendu, etc.)
  - Comparaison avant/après

### 📊 Statistiques
- **Lignes de code ajoutées** : ~200 lignes
- **Fichiers modifiés** : 1 fichier (ChatUserImpl.java)
- **Nouveau document** : 1 fichier (FEATURE_EMOJI_FORMAT.md)
- **Nouveaux boutons** : 37 (32 émojis + 5 formatage)
- **Nouvelles barres** : 2 (émojis + formatage)

### ⚠️ Limitations Actuelles
- Les balises de formatage sont envoyées telles quelles (`**texte**`)
- Pas de rendu visuel des balises (nécessite TextFlow)
- Les émojis fonctionnent parfaitement
- Le formatage nécessite un parser Markdown pour le rendu (amélioration future)

---

## Version 1.3 - Historique des Messages (30 janvier 2026)

### 🆕 Nouvelles Fonctionnalités

#### Gestion Complète de l'Historique
- 💾 **Bouton "Sauvegarder"** (vert) : Enregistre tous les messages dans un fichier
- 📂 **Bouton "Charger"** (orange) : Recharge l'historique depuis le fichier
- 🗑️ **Bouton "Effacer"** (rouge) : Nettoie la zone de chat avec confirmation
- 📁 **Organisation automatique** : Un fichier par utilisateur et par jour
- 📝 **Format lisible** : Fichiers texte avec en-tête informatif
- 🔄 **Sauvegarde en mémoire** : Tous les messages conservés pendant la session

### 🔧 Modifications Techniques

#### Nouvelles Propriétés
```java
private static final String HISTORY_FOLDER = "chat_history";
private List<String> messageHistory;
private String historyFilePath;
```

#### Nouveaux Imports
- `java.io.*` : Gestion des fichiers
- `java.nio.file.*` : API moderne de fichiers
- `java.time.*` : Formatage de dates
- `java.util.ArrayList` : Stockage des messages

#### Méthodes Ajoutées
1. **initializeHistory()** : Initialise le système d'historique
   - Crée le dossier `chat_history/`
   - Définit le nom du fichier : `pseudo_YYYY-MM-DD.txt`

2. **saveHistory()** : Sauvegarde dans un fichier
   - En-tête avec métadonnées (date, utilisateur, nombre de messages)
   - Tous les messages de la session
   - Message de confirmation avec emplacement du fichier

3. **loadHistory()** : Charge depuis un fichier
   - Lit le fichier du jour actuel
   - Ignore l'en-tête
   - Affiche les messages dans la zone de chat
   - Compte et affiche le nombre de messages chargés

4. **clearChat()** : Efface la zone de chat
   - Demande confirmation à l'utilisateur
   - Efface `txtOutput` et `messageHistory`
   - Note : Ne supprime pas le fichier sauvegardé

5. **showInfo()** : Dialogue d'information
   - Complète `showError()` existant
   - Pour les notifications de succès

#### Modification de displayMessage()
```java
@Override
public void displayMessage(String message) throws RemoteException {
    // Nouveau : Ajouter à l'historique
    messageHistory.add(message);
    
    // Afficher dans l'interface
    Platform.runLater(() -> txtOutput.appendText(message + "\n"));
}
```

### 🎨 Interface Utilisateur

#### Barre de Boutons (Bas de Fenêtre)
```
Avant (v1.2):
[Champ message    ] [Envoyer]

Après (v1.3):
[Champ message    ] [Envoyer] [💾 Sauvegarder] [📂 Charger] [🗑️ Effacer]
```

### 📁 Structure des Fichiers

#### Nouveau Dossier Créé Automatiquement
```
chatroom-rmi/
├── chat_history/              ← Nouveau !
│   ├── Alice_2026-01-30.txt
│   ├── Bob_2026-01-30.txt
│   └── Charlie_2026-01-30.txt
├── src/
└── pom.xml
```

#### Format du Fichier d'Historique
```
============================================================
Historique de chat - Utilisateur: Alice
Sauvegardé le: 30/01/2026 10:45:32
Nombre de messages: 15
============================================================

[10:30:15] Alice: Message 1
[10:30:20] Bob: Message 2
[10:30:25] [PRIVÉ] Alice → Bob: Message privé
...
```

### 💡 Fonctionnalités Clés

#### Sauvegarde
- Tous les messages (publics ET privés) sauvegardés
- Format texte simple et universel
- En-tête avec métadonnées utiles
- Message de confirmation avec emplacement

#### Chargement
- Restaure l'historique du jour
- Efface d'abord la zone de chat
- Compte les messages chargés
- Message d'erreur si aucun fichier

#### Effacement
- Dialogue de confirmation
- Efface zone de chat ET liste en mémoire
- Ne touche PAS au fichier sauvegardé
- Permet de repartir sur une zone propre

### 📚 Documentation
- 🆕 **FEATURE_MESSAGE_HISTORY.md** : Guide complet (700+ lignes)
  - Description technique détaillée
  - Format des fichiers
  - Flux d'utilisation
  - Tests recommandés
  - 7 améliorations futures avec code
  - Considérations de sécurité

### 📊 Statistiques
- **Lignes de code ajoutées** : ~180 lignes
- **Fichiers modifiés** : 1 fichier (ChatUserImpl.java)
- **Nouveau document** : 1 fichier (FEATURE_MESSAGE_HISTORY.md)
- **Nouveaux boutons** : 3 (Sauvegarder, Charger, Effacer)

---

## Version 1.2 - Messages Privés (29 janvier 2026)

### 🆕 Nouvelles Fonctionnalités

#### Messages Privés Entre Utilisateurs
- ✨ **Bouton "Message Privé"** dans le panneau utilisateurs (bleu)
- 🖱️ **Double-clic sur utilisateur** pour envoi rapide de message privé
- 💬 **Dialogue de saisie** pour taper le message privé
- 🔒 **Confidentialité** : Messages visibles uniquement par expéditeur et destinataire
- ✅ **Confirmation d'envoi** : L'expéditeur voit son message dans sa fenêtre
- 🏷️ **Format distinct** : Messages privés affichés avec `[PRIVÉ]` et flèche `→`

### 🔧 Modifications Techniques

#### Interface RMI
- **ChatRoom.java** : Ajout de `sendPrivateMessage(String from, String to, String message)`

#### Implémentation Serveur
- **ChatRoomImpl.java** :
  - Implémentation complète de `sendPrivateMessage()`
  - Validation de l'expéditeur (connecté)
  - Validation du destinataire (existe et connecté)
  - Vérification anti-auto-message (from ≠ to)
  - Format spécial : `[HH:mm:ss] [PRIVÉ] From → To: Message`
  - Envoi au destinataire ET à l'expéditeur (confirmation)
  - Gestion d'erreurs avec messages clairs

#### Implémentation Client
- **ChatUserImpl.java** :
  - Ajout du bouton "Message Privé" (bleu, pleine largeur)
  - Gestion du double-clic sur ListView
  - Nouvelle méthode `sendPrivateMessage(String recipient)`
  - Utilisation de `TextInputDialog` pour saisie
  - Validation de la sélection utilisateur
  - Messages d'erreur contextuels

### 💡 Fonctionnalités UX

#### Méthodes d'Envoi
1. **Via bouton** : Sélectionner utilisateur → Clic "Message Privé" → Taper message
2. **Via double-clic** : Double-clic sur utilisateur → Taper message

#### Protections
- ❌ Impossible de s'envoyer un message à soi-même
- ❌ Impossible d'envoyer sans sélectionner un utilisateur
- ❌ Message d'erreur si destinataire déconnecté

### 📚 Documentation
- 🆕 **FEATURE_PRIVATE_MESSAGES.md** : Guide complet (500+ lignes)
  - Description technique détaillée
  - Schémas de l'interface
  - Flux complet de message privé
  - Ce que voit chaque utilisateur
  - Comparaison messages publics vs privés
  - Tests recommandés
  - 7 améliorations futures avec code
  - Considérations de sécurité

### 🎨 Interface Utilisateur

#### Panneau Droit
```
Avant (v1.1):                Après (v1.2):
┌──────────────┐            ┌──────────────┐
│Utilisateurs  │            │Utilisateurs  │
│┌───────────┐ │            │┌───────────┐ │
││ Alice     │ │            ││ Alice     │ │
││ Bob       │ │            ││ Bob       │ │
│└───────────┘ │            │└───────────┘ │
│              │            │┌───────────┐ │
│              │            ││ Message   │ │
│              │            ││  Privé    │ │
│              │            │└───────────┘ │
└──────────────┘            └──────────────┘
```

### 📊 Statistiques
- **Lignes de code ajoutées** : ~120 lignes
- **Fichiers modifiés** : 2 fichiers Java (ChatRoom, ChatRoomImpl, ChatUserImpl)
- **Nouveau document** : 1 fichier (FEATURE_PRIVATE_MESSAGES.md)

---

## Version 1.1 - Liste des Utilisateurs Connectés (29 janvier 2026)

### 🆕 Nouvelles Fonctionnalités

#### Liste des Utilisateurs en Temps Réel
- ✨ **Panneau latéral droit** affichant tous les utilisateurs connectés
- 📊 **Compteur d'utilisateurs** en haut de la liste
- 🔄 **Mise à jour automatique** lors des connexions/déconnexions
- 🎨 **Interface agrandie** : Fenêtre passée de 600x400 à 800x500 pixels

### 🔧 Modifications Techniques

#### Interfaces RMI
- **ChatRoom.java** : Ajout de `getConnectedUsers()` → retourne `List<String>`
- **ChatUser.java** : Ajout de `updateUserList(List<String> users)` → callback pour mise à jour

#### Implémentation Serveur
- **ChatRoomImpl.java** :
  - Implémentation de `getConnectedUsers()`
  - Nouvelle méthode `notifyUserListUpdate()` pour notifier tous les clients
  - Appels automatiques dans `subscribe()` et `unsubscribe()`

#### Implémentation Client
- **ChatUserImpl.java** :
  - Ajout de `ListView<String> userListView` pour afficher la liste
  - Ajout de `ObservableList<String> userList` pour les données
  - Ajout de `Label userCountLabel` pour le compteur
  - Implémentation de `updateUserList()` avec `Platform.runLater()`
  - Panneau droit (`VBox`) avec titre et liste
  - Fenêtre redimensionnée à 800x500

### 📚 Documentation
- 🆕 **FEATURE_USER_LIST.md** : Guide complet de la fonctionnalité
  - Description technique détaillée
  - Schémas de l'interface avant/après
  - Flux de mise à jour
  - Exemples de personnalisation
  - Tests recommandés
  - Idées d'amélioration futures

### 🎨 Interface Utilisateur

#### Avant (v1.0)
```
[Zone de messages              ]
[Champ message   ] [Envoyer   ]
```

#### Après (v1.1)
```
[Zone de messages   ] [Utilisateurs (3)]
                      [Alice           ]
                      [Bob             ]
                      [Charlie         ]
[Champ message      ] [Envoyer        ]
```

### 📊 Statistiques
- **Lignes de code ajoutées** : ~150 lignes
- **Fichiers modifiés** : 4 fichiers Java
- **Nouveau document** : 1 fichier (FEATURE_USER_LIST.md)
- **Taille du package** : 42 KB (vs 34 KB en v1.0)

---

## Version 1.0 - Version Initiale (29 janvier 2026)

### ✨ Fonctionnalités Principales

#### Communication RMI
- 🔄 **Architecture client-serveur** avec Java RMI
- 📡 **Communication bidirectionnelle** entre clients et serveur
- 🔒 **Thread-safe** avec méthodes synchronized

#### Interface JavaFX
- 🎨 **Interface moderne** avec JavaFX
- 💬 **Zone de messages** en lecture seule avec défilement
- ⌨️ **Champ de saisie** avec support de la touche Entrée
- 🖱️ **Bouton Envoyer** avec style personnalisé

#### Gestion des Utilisateurs
- 👤 **Connexion** avec pseudo unique
- 🚪 **Déconnexion propre** avec notification
- 🔔 **Notifications** d'arrivée et de départ
- ⏰ **Horodatage** des messages (HH:mm:ss)

### 🏗️ Architecture

#### Interfaces RMI
- **ChatRoom.java** : Interface de la salle de discussion
  - `subscribe(ChatUser, String)` : Inscription
  - `unsubscribe(String)` : Désinscription
  - `postMessage(String, String)` : Envoi de message

- **ChatUser.java** : Interface du client
  - `displayMessage(String)` : Réception de message

#### Implémentations
- **ChatRoomImpl.java** : Serveur de chat
  - Gestion de la Map des utilisateurs
  - Diffusion des messages
  - Gestion des connexions/déconnexions

- **ChatUserImpl.java** : Client JavaFX
  - Interface graphique complète
  - Connexion RMI
  - Gestion des événements

- **ChatServer.java** : Serveur RMI
  - Création du registre RMI
  - Port 1099
  - Hébergement de ChatRoomImpl

### 📚 Documentation (9 fichiers)

#### Guides Principaux
- **START_HERE.md** : Point de départ du projet
- **README.md** : Documentation principale
- **QUICKSTART.md** : Démarrage rapide en 3 minutes

#### Configuration
- **INTELLIJ_SETUP.md** : Configuration IntelliJ IDEA
- **pom.xml** : Configuration Maven

#### Architecture
- **ARCHITECTURE.md** : Diagrammes et explications
- **INTERFACE_GUIDE.md** : Guide visuel de l'interface

#### Développement
- **IMPROVEMENTS.md** : Idées d'améliorations
- **VERIFICATION.md** : Checklist de vérification
- **INDEX.md** : Table des matières

### ⚙️ Configuration

#### Maven (pom.xml)
- **Java** : JDK 17
- **JavaFX** : 21.0.1
- **Maven Compiler** : 3.11.0
- **JavaFX Plugin** : 0.0.8
- **Maven Shade** : 3.5.1 (pour JARs exécutables)

#### Scripts
- `start-server.bat` / `.sh` : Lancer le serveur
- `start-client.bat` / `.sh` : Lancer le client

### 📊 Statistiques
- **Fichiers Java** : 5
- **Lignes de code** : ~640
- **Documentation** : 9 fichiers
- **Scripts** : 4 fichiers
- **Taille du package** : 34 KB

### 🎯 Objectifs Pédagogiques
- ✅ Comprendre Java RMI
- ✅ Créer une interface JavaFX
- ✅ Implémenter un système distribué
- ✅ Gérer la concurrence
- ✅ Documenter un projet

---

## 🔮 Versions Futures (Planifiées)

### Version 1.5 (À venir)
- [ ] Sons de notification
- [ ] Fenêtres de conversation privée dédiées
- [ ] Rendu visuel du formatage Markdown

### Version 1.6 (À venir)
- [ ] Salles de discussion multiples
- [ ] Avatars des utilisateurs
- [ ] Recherche dans l'historique

### Version 2.0 (À venir)
- [ ] Authentification sécurisée
- [ ] Chiffrement des messages
- [ ] Partage de fichiers

---

## 📋 Notes de Migration

### De v1.1 à v1.2

#### Changements Obligatoires
1. **Interface ChatRoom** : Ajouter `sendPrivateMessage(String from, String to, String message)`
2. **Serveur** : Implémenter la logique de messages privés
3. **Client** : Ajouter le bouton et la logique d'envoi (optionnel mais recommandé)

#### Rétrocompatibilité
- ✅ **Partielle** : Les clients v1.1 peuvent se connecter à un serveur v1.2
- ❌ **Messages privés** : Non disponibles pour les clients v1.1
- ⚠️ **Recommandation** : Mettre à jour tous les clients pour profiter des messages privés

#### Procédure de Mise à Jour
```bash
1. Mettre à jour le serveur uniquement (les anciens clients continuent de fonctionner)
2. Mettre à jour progressivement les clients
3. Tester les messages privés entre nouveaux clients
```

### De v1.0 à v1.1

#### Changements Obligatoires
1. **Interfaces** : Toutes les implémentations doivent être mises à jour
   - `ChatRoom` : Ajouter `getConnectedUsers()`
   - `ChatUser` : Ajouter `updateUserList(List<String>)`

2. **Client** : L'interface est plus large (800x500 au lieu de 600x400)

#### Rétrocompatibilité
- ⚠️ **Pas de rétrocompatibilité** : Les clients v1.0 ne peuvent pas se connecter à un serveur v1.1
- 🔄 **Migration nécessaire** : Tous les composants doivent être mis à jour ensemble

#### Procédure de Mise à Jour
```bash
1. Arrêter tous les clients
2. Arrêter le serveur
3. Mettre à jour le code
4. Recompiler : mvn clean compile
5. Redémarrer le serveur
6. Lancer les nouveaux clients
```

---

## 🐛 Corrections de Bugs

### Version 1.1
- Aucun bug connu pour le moment

### Version 1.0
- Aucun bug connu pour le moment

---

## 🙏 Contributions

### Développeurs
- Projet développé pour le cours Web Services
- DIC3-M2GL&SI/DGI/ESP/UCAD/SN

### Remerciements
- Java RMI Documentation
- JavaFX Community
- Maven Project

---

**Dernière mise à jour** : 29 janvier 2026  
**Version actuelle** : 1.1  
**Status** : ✅ Stable et Testé
