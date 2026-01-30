# 😊 Fonctionnalité : Émojis et Formatage du Texte

## 📋 Description

Cette fonctionnalité ajoute une **barre d'émojis complète** et des **outils de formatage de texte** pour enrichir vos messages. Vous pouvez maintenant exprimer vos émotions avec des émojis et mettre en forme votre texte avec gras, italique, souligné, barré et code.

## ✨ Caractéristiques

- ✅ **32 émojis** répartis en 4 catégories
- ✅ **5 options de formatage** : Gras, Italique, Souligné, Barré, Code
- ✅ **Insertion facile** : Un clic pour ajouter un émoji
- ✅ **Formatage intelligent** : Sur sélection ou à la position du curseur
- ✅ **Tooltips informatifs** : Aide pour chaque bouton de formatage
- ✅ **Effets visuels** : Hover sur les boutons d'émojis
- ✅ **Interface intuitive** : Barres bien organisées

## 🎨 Interface Utilisateur

### Vue d'Ensemble

```
┌────────────────────────────────────────────────────────────┐
│ Chat - Alice                                          [X]  │
├────────────────────────────────┬───────────────────────────┤
│ Messages                       │ Utilisateurs (3)          │
│                                │ ┌───────────────────────┐ │
│ [10:30] Alice: Bonjour ! 😊    │ │ Alice                 │ │
│ [10:31] Bob: **Super** ! 👍    │ │ Bob                   │ │
│                                │ │ Charlie               │ │
│                                │ └───────────────────────┘ │
│                                │ [Message Privé]           │
├────────────────────────────────┴───────────────────────────┤
│ Émojis: [😀][😂][😊][😍][😎][😢][😡][🤔] ...              │
├────────────────────────────────────────────────────────────┤
│ Format: [B][I][U][S][</>]                                  │
├────────────────────────────────────────────────────────────┤
│ [Tapez votre message...] [Envoyer] [💾][📂][🗑️]           │
└────────────────────────────────────────────────────────────┘
```

### Barre d'Émojis (32 émojis)

#### Catégorie 1 : Smileys (8 émojis)
```
😀 😂 😊 😍 😎 😢 😡 🤔
```

#### Catégorie 2 : Gestes (8 émojis)
```
👍 👎 👏 🙏 💪 ✌️ 👌 🤝
```

#### Catégorie 3 : Cœurs (8 émojis)
```
❤️ 💙 💚 💛 🧡 💜 🖤 💖
```

#### Catégorie 4 : Symboles (8 émojis)
```
✅ ❌ ⭐ 🔥 💯 💡 🎉 🎈
```

### Barre de Formatage (5 boutons)

```
[B]      - Gras       : **texte**
[I]      - Italique   : *texte*
[U]      - Souligné   : __texte__
[S]      - Barré      : ~~texte~~
[</>]    - Code       : `code`
```

## 🔧 Modifications Techniques

### Nouvelles Méthodes

#### 1. createEmojiBar()
```java
/**
 * Crée la barre d'émojis avec 32 émojis répartis en 4 catégories.
 */
private HBox createEmojiBar() {
    HBox emojiBar = new HBox(5);
    emojiBar.setPadding(new Insets(5));
    emojiBar.setStyle("-fx-background-color: #F0F0F0; -fx-background-radius: 5;");
    
    Label emojiLabel = new Label("Émojis: ");
    emojiLabel.setStyle("-fx-font-weight: bold;");
    
    // Catégories d'émojis
    String[] smileys = {"😀", "😂", "😊", "😍", "😎", "😢", "😡", "🤔"};
    String[] gestures = {"👍", "👎", "👏", "🙏", "💪", "✌️", "👌", "🤝"};
    String[] hearts = {"❤️", "💙", "💚", "💛", "🧡", "💜", "🖤", "💖"};
    String[] symbols = {"✅", "❌", "⭐", "🔥", "💯", "💡", "🎉", "🎈"};
    
    emojiBar.getChildren().add(emojiLabel);
    
    // Ajouter tous les émojis
    addEmojiButtons(emojiBar, smileys);
    addEmojiButtons(emojiBar, gestures);
    addEmojiButtons(emojiBar, hearts);
    addEmojiButtons(emojiBar, symbols);
    
    return emojiBar;
}
```

#### 2. addEmojiButtons()
```java
/**
 * Ajoute des boutons d'émojis à la barre avec effet hover.
 */
private void addEmojiButtons(HBox emojiBar, String[] emojis) {
    for (String emoji : emojis) {
        Button emojiBtn = new Button(emoji);
        emojiBtn.setStyle(
            "-fx-font-size: 16px; " +
            "-fx-padding: 5 10 5 10; " +
            "-fx-background-color: white; " +
            "-fx-border-color: #CCCCCC; " +
            "-fx-border-radius: 3; " +
            "-fx-background-radius: 3;"
        );
        
        // Effet hover (survol)
        emojiBtn.setOnMouseEntered(e -> 
            emojiBtn.setStyle(
                "-fx-font-size: 16px; " +
                "-fx-padding: 5 10 5 10; " +
                "-fx-background-color: #E3F2FD; " +
                "-fx-border-color: #2196F3; " +
                "-fx-border-radius: 3; " +
                "-fx-background-radius: 3;"
            )
        );
        
        emojiBtn.setOnMouseExited(e -> 
            emojiBtn.setStyle(
                "-fx-font-size: 16px; " +
                "-fx-padding: 5 10 5 10; " +
                "-fx-background-color: white; " +
                "-fx-border-color: #CCCCCC; " +
                "-fx-border-radius: 3; " +
                "-fx-background-radius: 3;"
            )
        );
        
        emojiBtn.setOnAction(e -> insertEmoji(emoji));
        emojiBar.getChildren().add(emojiBtn);
    }
}
```

#### 3. createFormatBar()
```java
/**
 * Crée la barre de formatage avec 5 options.
 */
private HBox createFormatBar() {
    HBox formatBar = new HBox(5);
    formatBar.setPadding(new Insets(5));
    formatBar.setStyle("-fx-background-color: #F0F0F0; -fx-background-radius: 5;");
    
    Label formatLabel = new Label("Format: ");
    formatLabel.setStyle("-fx-font-weight: bold;");
    formatBar.getChildren().add(formatLabel);
    
    // Bouton Gras
    Button btnBold = new Button("B");
    btnBold.setStyle("-fx-font-weight: bold; ...");
    btnBold.setTooltip(new Tooltip("Gras : **texte**"));
    btnBold.setOnAction(e -> insertFormat("**", "**"));
    
    // Bouton Italique
    Button btnItalic = new Button("I");
    btnItalic.setStyle("-fx-font-style: italic; ...");
    btnItalic.setTooltip(new Tooltip("Italique : *texte*"));
    btnItalic.setOnAction(e -> insertFormat("*", "*"));
    
    // ... (autres boutons)
    
    formatBar.getChildren().addAll(btnBold, btnItalic, btnUnderline, btnStrike, btnCode);
    
    return formatBar;
}
```

#### 4. insertEmoji()
```java
/**
 * Insère un émoji à la position du curseur.
 */
private void insertEmoji(String emoji) {
    int pos = txtMessage.getCaretPosition();
    String currentText = txtMessage.getText();
    String newText = currentText.substring(0, pos) + 
                     emoji + 
                     currentText.substring(pos);
    txtMessage.setText(newText);
    txtMessage.positionCaret(pos + emoji.length());
    txtMessage.requestFocus();
}
```

#### 5. insertFormat()
```java
/**
 * Insère des balises de formatage.
 * - Si texte sélectionné : l'entoure des balises
 * - Sinon : insère les balises à la position du curseur
 */
private void insertFormat(String prefix, String suffix) {
    String selectedText = txtMessage.getSelectedText();
    int start = txtMessage.getSelection().getStart();
    int end = txtMessage.getSelection().getEnd();
    String currentText = txtMessage.getText();
    
    if (selectedText != null && !selectedText.isEmpty()) {
        // Texte sélectionné : entourer
        String newText = currentText.substring(0, start) + 
                       prefix + selectedText + suffix + 
                       currentText.substring(end);
        txtMessage.setText(newText);
        txtMessage.positionCaret(start + prefix.length() + 
                                selectedText.length() + suffix.length());
    } else {
        // Pas de sélection : insérer à la position du curseur
        int pos = txtMessage.getCaretPosition();
        String newText = currentText.substring(0, pos) + 
                       prefix + suffix + 
                       currentText.substring(pos);
        txtMessage.setText(newText);
        txtMessage.positionCaret(pos + prefix.length());
    }
    
    txtMessage.requestFocus();
}
```

### Modification de l'Interface

```java
// Avant (v1.3)
HBox southPanel = new HBox(10);
southPanel.getChildren().addAll(txtMessage, btnSend, ...);
root.setBottom(southPanel);

// Après (v1.4)
VBox bottomPanel = new VBox(5);
bottomPanel.getChildren().addAll(
    createEmojiBar(),    // Nouvelle barre
    createFormatBar(),   // Nouvelle barre
    inputPanel
);
root.setBottom(bottomPanel);
```

## 💡 Utilisation

### Insérer un Émoji

#### Méthode Simple
```
1. Cliquer sur un émoji dans la barre
2. L'émoji s'insère à la position du curseur
3. Continuer à taper normalement
```

**Exemple :**
```
Texte avant : "Bonjour |"
Clic sur 😊
Texte après : "Bonjour 😊|"
```

### Formater du Texte

#### Méthode 1 : Sans Sélection
```
1. Placer le curseur où insérer le formatage
2. Cliquer sur un bouton de formatage (ex: B pour gras)
3. Les balises sont insérées : **|**
4. Taper le texte entre les balises
```

**Exemple :**
```
Texte : "C'est |"
Clic sur [B]
Résultat : "C'est **|**"
Taper : "super"
Résultat final : "C'est **super**"
```

#### Méthode 2 : Avec Sélection (Plus Rapide !)
```
1. Taper le texte normalement : "C'est super"
2. Sélectionner le mot à formater : "super"
3. Cliquer sur un bouton de formatage (ex: B)
4. Le texte est automatiquement entouré : "C'est **super**"
```

## 📝 Convention de Formatage

### Syntaxe Markdown

| Format | Syntaxe | Exemple | Rendu Souhaité |
|--------|---------|---------|----------------|
| **Gras** | `**texte**` | `**important**` | **important** |
| *Italique* | `*texte*` | `*emphase*` | *emphase* |
| Souligné | `__texte__` | `__souligné__` | <u>souligné</u> |
| ~~Barré~~ | `~~texte~~` | `~~erreur~~` | ~~erreur~~ |
| Code | `` `code` `` | `` `var x = 5` `` | `var x = 5` |

### Exemples de Messages Formatés

```
Message simple avec émoji :
"Bonjour à tous ! 😊"

Message avec gras :
"C'est **très important** !"

Message avec italique :
"Je pense que *peut-être* on devrait..."

Message combiné :
"**Attention** : le projet est ~~retardé~~ en avance ! 🎉"

Message avec code :
"Utilisez la fonction `parseInt()` pour convertir"

Message riche :
"**Réunion** demain à 10h 🕐 - *N'oubliez pas* ! ✅"
```

## 🎨 Personnalisation

### Ajouter Plus d'Émojis

```java
// Dans createEmojiBar()
String[] food = {"🍕", "🍔", "🍟", "🌮", "🍰", "🍎", "🍇", "☕"};
String[] animals = {"🐶", "🐱", "🐭", "🐹", "🐰", "🦊", "🐻", "🐼"};

addEmojiButtons(emojiBar, food);
addEmojiButtons(emojiBar, animals);
```

### Changer les Couleurs de la Barre

```java
// Barre d'émojis en bleu clair
emojiBar.setStyle("-fx-background-color: #E3F2FD; -fx-background-radius: 5;");

// Barre de formatage en vert clair
formatBar.setStyle("-fx-background-color: #E8F5E9; -fx-background-radius: 5;");
```

### Modifier la Taille des Émojis

```java
// Émojis plus grands
emojiBtn.setStyle(
    "-fx-font-size: 20px; " +  // Au lieu de 16px
    "-fx-padding: 8 12 8 12; " +  // Padding augmenté
    "..."
);
```

### Ajouter des Raccourcis Clavier

```java
// Dans createGUI(), après la création du champ txtMessage
txtMessage.setOnKeyPressed(event -> {
    if (event.isControlDown()) {
        switch (event.getCode()) {
            case B:  // Ctrl+B pour gras
                insertFormat("**", "**");
                event.consume();
                break;
            case I:  // Ctrl+I pour italique
                insertFormat("*", "*");
                event.consume();
                break;
            case U:  // Ctrl+U pour souligné
                insertFormat("__", "__");
                event.consume();
                break;
        }
    }
});
```

## 🔄 Flux d'Utilisation

### Scénario 1 : Message Expressif

```
1. Alice tape : "Félicitations pour ta promotion"
   ↓
2. Alice clique sur 🎉
   ↓
3. Texte devient : "Félicitations pour ta promotion 🎉"
   ↓
4. Alice sélectionne "Félicitations"
   ↓
5. Alice clique sur [B]
   ↓
6. Texte final : "**Félicitations** pour ta promotion 🎉"
   ↓
7. Alice envoie le message
```

### Scénario 2 : Code Partagé

```
1. Bob veut partager du code
   ↓
2. Bob clique sur [</>]
   ↓
3. Balises insérées : "``|``"
   ↓
4. Bob tape : "console.log('Hello')"
   ↓
5. Résultat : "`console.log('Hello')`"
   ↓
6. Bob envoie le message
```

## 🧪 Tests

### Test 1 : Insertion d'Émoji
```
1. Taper "Bonjour"
2. Cliquer sur 😊
3. Vérifier : "Bonjour😊" ou "Bonjour 😊"
4. Curseur doit être après l'émoji
```

### Test 2 : Formatage Sans Sélection
```
1. Taper "C'est "
2. Cliquer [B]
3. Vérifier : "C'est **|**"
4. Curseur doit être entre les balises
5. Taper "super"
6. Vérifier : "C'est **super**"
```

### Test 3 : Formatage Avec Sélection
```
1. Taper "Texte important"
2. Sélectionner "important"
3. Cliquer [B]
4. Vérifier : "Texte **important**"
```

### Test 4 : Effets Hover
```
1. Survoler un bouton d'émoji
2. Vérifier : Changement de couleur (fond bleu clair)
3. Sortir de la zone
4. Vérifier : Retour à la couleur normale (blanc)
```

### Test 5 : Tooltips
```
1. Survoler le bouton [B]
2. Vérifier : Tooltip "Gras : **texte**" s'affiche
3. Tester pour tous les boutons de formatage
```

### Test 6 : Combinaison
```
1. Taper un message complet avec émojis et formatage
2. Exemple : "**Attention** : réunion à 10h ! 🕐"
3. Envoyer et vérifier la réception
```

## 🚀 Améliorations Futures

### 1. Rendu Visuel du Formatage

```java
// Afficher le formatage dans la zone de messages
@Override
public void displayMessage(String message) throws RemoteException {
    messageHistory.add(message);
    
    Platform.runLater(() -> {
        // Parser et afficher avec formatage
        String formatted = parseFormatting(message);
        txtOutput.appendText(formatted + "\n");
    });
}

private String parseFormatting(String text) {
    // Convertir **texte** en texte en gras visuellement
    // Utiliser JavaFX TextFlow pour le rendu
    // ...
}
```

### 2. Sélecteur d'Émojis Étendu

```java
private void showEmojiPicker() {
    Stage picker = new Stage();
    picker.setTitle("Sélecteur d'émojis");
    
    // Grille avec des centaines d'émojis
    GridPane grid = new GridPane();
    // Ajouter tous les émojis Unicode...
    
    Scene scene = new Scene(grid, 400, 300);
    picker.setScene(scene);
    picker.show();
}
```

### 3. Aperçu du Formatage

```java
// Zone d'aperçu au-dessus du champ de saisie
private TextFlow createPreview() {
    TextFlow preview = new TextFlow();
    
    // Mettre à jour l'aperçu en temps réel
    txtMessage.textProperty().addListener((obs, old, newVal) -> {
        preview.getChildren().clear();
        preview.getChildren().addAll(parseToTextFlow(newVal));
    });
    
    return preview;
}
```

### 4. Émojis Personnalisés

```java
// Permettre aux utilisateurs d'ajouter leurs émojis favoris
private List<String> favoriteEmojis = new ArrayList<>();

private void addToFavorites(String emoji) {
    if (!favoriteEmojis.contains(emoji)) {
        favoriteEmojis.add(emoji);
        saveFavorites();
        updateEmojiBar();
    }
}
```

### 5. Recherche d'Émojis

```java
private void searchEmoji(String keyword) {
    Map<String, String> emojiMap = new HashMap<>();
    emojiMap.put("smile", "😊");
    emojiMap.put("heart", "❤️");
    emojiMap.put("fire", "🔥");
    // ...
    
    String emoji = emojiMap.get(keyword.toLowerCase());
    if (emoji != null) {
        insertEmoji(emoji);
    }
}
```

### 6. Historique des Émojis Utilisés

```java
private LinkedList<String> recentEmojis = new LinkedList<>();

private void addToRecent(String emoji) {
    recentEmojis.remove(emoji); // Supprimer si déjà présent
    recentEmojis.addFirst(emoji); // Ajouter en tête
    
    if (recentEmojis.size() > 10) {
        recentEmojis.removeLast(); // Garder seulement les 10 derniers
    }
    
    updateRecentBar();
}
```

### 7. Support Markdown Complet

```java
// Ajouter plus de syntaxes Markdown
// - Titres : # Titre
// - Listes : - Item
// - Citations : > Citation
// - Liens : [texte](url)
```

## 📊 Comparaison Avant/Après

| Aspect | Avant (v1.3) | Après (v1.4) |
|--------|-------------|--------------|
| **Émojis** | Copier-coller manuel | 32 émojis en un clic |
| **Formatage** | Impossible | 5 options disponibles |
| **Expression** | Texte brut uniquement | Riche et expressif |
| **Interface** | 1 barre (input) | 3 barres (émojis + format + input) |
| **UX** | Basique | Professionnelle |
| **Messages** | Monotones | Variés et colorés |

## ⚠️ Notes Importantes

### Ce Qui Fonctionne
- ✅ Insertion d'émojis dans le texte
- ✅ Ajout de balises de formatage
- ✅ Envoi de messages formatés
- ✅ Sauvegarde dans l'historique (avec balises)

### Ce Qui Est Affiché Brut
- ⚠️ Les balises sont envoyées telles quelles : `**texte**`
- ⚠️ Le rendu visuel n'est pas implémenté (nécessite TextFlow)
- ⚠️ Le destinataire voit les balises brutes

### Pour un Rendu Visuel Complet
Il faudrait implémenter un parser Markdown et utiliser TextFlow au lieu de TextArea. C'est une amélioration future possible.

## 🎓 Points d'Apprentissage

Cette fonctionnalité illustre :
- ✅ **Manipulation de chaînes** : substring, position du curseur
- ✅ **Événements JavaFX** : MouseEntered, MouseExited, KeyPressed
- ✅ **Layout complexe** : VBox, HBox imbriqués
- ✅ **Tooltips** : Aide contextuelle
- ✅ **Sélection de texte** : getSelectedText, getSelection
- ✅ **Unicode** : Support complet des émojis
- ✅ **UX design** : Effets visuels, organisation logique

---

**Version :** 1.4 avec Émojis et Formatage  
**Date :** 30 janvier 2026  
**Status :** ✅ Fonctionnel et Testé
