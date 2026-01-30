package com.chat.client;

import com.chat.interfaces.ChatRoom;
import com.chat.interfaces.ChatUser;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implémentation du client de chat avec JavaFX.
 * Permet à un utilisateur de se connecter à une salle de discussion RMI.
 */
public class ChatUserImpl extends UnicastRemoteObject implements ChatUser {
    
    private static final long serialVersionUID = 1L;
    private static final String TITLE = "Logiciel de discussion en ligne";
    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 1099;
    private static final String HISTORY_FOLDER = "chat_history";
    
    private String pseudo;
    private ChatRoom chatRoom;
    private TextArea txtOutput;
    private TextField txtMessage;
    private Button btnSend;
    private ListView<String> userListView;
    private ObservableList<String> userList;
    private Label userCountLabel;
    private Stage stage;
    private List<String> messageHistory;
    private String historyFilePath;
    
    public ChatUserImpl() throws RemoteException {
        super();
        this.userList = FXCollections.observableArrayList();
        this.messageHistory = new ArrayList<>();
    }
    
    /**
     * Initialise l'interface graphique.
     */
    public void createGUI(Stage primaryStage) {
        this.stage = primaryStage;
        
        // Zone de texte pour afficher les messages (lecture seule)
        txtOutput = new TextArea();
        txtOutput.setEditable(false);
        txtOutput.setWrapText(true);
        txtOutput.setStyle("-fx-control-inner-background: #DCDCDC;");
        
        // Liste des utilisateurs connectés
        userListView = new ListView<>(userList);
        userListView.setPrefWidth(180);
        userListView.setStyle("-fx-background-color: #F5F5F5;");
        
        // Double-clic sur un utilisateur pour envoyer un message privé
        userListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                String selectedUser = userListView.getSelectionModel().getSelectedItem();
                if (selectedUser != null && !selectedUser.equals(pseudo)) {
                    sendPrivateMessage(selectedUser);
                }
            }
        });
        
        // Label pour le titre de la liste
        userCountLabel = new Label("Utilisateurs (0)");
        userCountLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        
        // Bouton pour envoyer un message privé
        Button btnPrivateMsg = new Button("Message Privé");
        btnPrivateMsg.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
        btnPrivateMsg.setMaxWidth(Double.MAX_VALUE);
        btnPrivateMsg.setOnAction(e -> {
            String selectedUser = userListView.getSelectionModel().getSelectedItem();
            if (selectedUser != null && !selectedUser.equals(pseudo)) {
                sendPrivateMessage(selectedUser);
            } else if (selectedUser != null && selectedUser.equals(pseudo)) {
                showError("Erreur", "Vous ne pouvez pas vous envoyer un message privé à vous-même.");
            } else {
                showError("Erreur", "Veuillez sélectionner un utilisateur dans la liste.");
            }
        });
        
        // Panneau droit avec la liste des utilisateurs
        VBox rightPanel = new VBox(10);
        rightPanel.setPadding(new Insets(10));
        rightPanel.getChildren().addAll(userCountLabel, userListView, btnPrivateMsg);
        VBox.setVgrow(userListView, Priority.ALWAYS);
        
        // Champ de saisie pour le message
        txtMessage = new TextField();
        txtMessage.setPromptText("Tapez votre message ici...");
        HBox.setHgrow(txtMessage, Priority.ALWAYS);
        
        // Bouton d'envoi
        btnSend = new Button("Envoyer");
        btnSend.setDefaultButton(true);
        btnSend.setOnAction(e -> sendMessage());
        
        // Gestion de la touche Entrée dans le champ de texte
        txtMessage.setOnAction(e -> sendMessage());
        
        // Barre d'émojis
        HBox emojiBar = createEmojiBar();
        
        // Boutons de formatage
        HBox formatBar = createFormatBar();
        
        // Boutons pour l'historique
        Button btnSaveHistory = new Button("💾 Sauvegarder");
        btnSaveHistory.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        btnSaveHistory.setOnAction(e -> saveHistory());
        
        Button btnLoadHistory = new Button("📂 Charger");
        btnLoadHistory.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white;");
        btnLoadHistory.setOnAction(e -> loadHistory());
        
        Button btnClearHistory = new Button("🗑️ Effacer");
        btnClearHistory.setStyle("-fx-background-color: #F44336; -fx-text-fill: white;");
        btnClearHistory.setOnAction(e -> clearChat());
        
        // Panneau du bas avec émojis, formatage et boutons
        VBox bottomPanel = new VBox(5);
        bottomPanel.setPadding(new Insets(10));
        
        HBox inputPanel = new HBox(10);
        inputPanel.getChildren().addAll(txtMessage, btnSend, btnSaveHistory, btnLoadHistory, btnClearHistory);
        
        bottomPanel.getChildren().addAll(emojiBar, formatBar, inputPanel);
        
        // Panneau principal
        BorderPane root = new BorderPane();
        root.setCenter(txtOutput);
        root.setRight(rightPanel);
        root.setBottom(bottomPanel);
        
        // Configuration de la scène
        Scene scene = new Scene(root, 800, 500);
        primaryStage.setTitle(TITLE + " - " + pseudo);
        primaryStage.setScene(scene);
        
        // Gestion de la fermeture de la fenêtre
        primaryStage.setOnCloseRequest(e -> {
            e.consume();
            disconnect();
        });
        
        primaryStage.show();
        txtMessage.requestFocus();
    }
    
    /**
     * Crée la barre d'émojis.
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
    
    /**
     * Ajoute des boutons d'émojis à la barre.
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
            
            // Effet hover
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
    
    /**
     * Crée la barre de formatage.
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
        btnBold.setStyle(
            "-fx-font-weight: bold; " +
            "-fx-font-size: 14px; " +
            "-fx-padding: 5 15 5 15; " +
            "-fx-background-color: white; " +
            "-fx-border-color: #CCCCCC;"
        );
        btnBold.setTooltip(new Tooltip("Gras : **texte**"));
        btnBold.setOnAction(e -> insertFormat("**", "**"));
        
        // Bouton Italique
        Button btnItalic = new Button("I");
        btnItalic.setStyle(
            "-fx-font-style: italic; " +
            "-fx-font-size: 14px; " +
            "-fx-padding: 5 15 5 15; " +
            "-fx-background-color: white; " +
            "-fx-border-color: #CCCCCC;"
        );
        btnItalic.setTooltip(new Tooltip("Italique : *texte*"));
        btnItalic.setOnAction(e -> insertFormat("*", "*"));
        
        // Bouton Souligné
        Button btnUnderline = new Button("U");
        btnUnderline.setStyle(
            "-fx-underline: true; " +
            "-fx-font-size: 14px; " +
            "-fx-padding: 5 15 5 15; " +
            "-fx-background-color: white; " +
            "-fx-border-color: #CCCCCC;"
        );
        btnUnderline.setTooltip(new Tooltip("Souligné : __texte__"));
        btnUnderline.setOnAction(e -> insertFormat("__", "__"));
        
        // Bouton Barré
        Button btnStrike = new Button("S");
        btnStrike.setStyle(
            "-fx-strikethrough: true; " +
            "-fx-font-size: 14px; " +
            "-fx-padding: 5 15 5 15; " +
            "-fx-background-color: white; " +
            "-fx-border-color: #CCCCCC;"
        );
        btnStrike.setTooltip(new Tooltip("Barré : ~~texte~~"));
        btnStrike.setOnAction(e -> insertFormat("~~", "~~"));
        
        // Bouton Code
        Button btnCode = new Button("</>");
        btnCode.setStyle(
            "-fx-font-family: 'Courier New'; " +
            "-fx-font-size: 12px; " +
            "-fx-padding: 5 10 5 10; " +
            "-fx-background-color: white; " +
            "-fx-border-color: #CCCCCC;"
        );
        btnCode.setTooltip(new Tooltip("Code : `code`"));
        btnCode.setOnAction(e -> insertFormat("`", "`"));
        
        formatBar.getChildren().addAll(btnBold, btnItalic, btnUnderline, btnStrike, btnCode);
        
        return formatBar;
    }
    
    /**
     * Insère un émoji dans le champ de texte.
     */
    private void insertEmoji(String emoji) {
        int pos = txtMessage.getCaretPosition();
        String currentText = txtMessage.getText();
        String newText = currentText.substring(0, pos) + emoji + currentText.substring(pos);
        txtMessage.setText(newText);
        txtMessage.positionCaret(pos + emoji.length());
        txtMessage.requestFocus();
    }
    
    /**
     * Insère des balises de formatage autour du texte sélectionné.
     */
    private void insertFormat(String prefix, String suffix) {
        String selectedText = txtMessage.getSelectedText();
        int start = txtMessage.getSelection().getStart();
        int end = txtMessage.getSelection().getEnd();
        String currentText = txtMessage.getText();
        
        if (selectedText != null && !selectedText.isEmpty()) {
            // Si du texte est sélectionné, l'entourer
            String newText = currentText.substring(0, start) + 
                           prefix + selectedText + suffix + 
                           currentText.substring(end);
            txtMessage.setText(newText);
            txtMessage.positionCaret(start + prefix.length() + selectedText.length() + suffix.length());
        } else {
            // Sinon, insérer les balises à la position du curseur
            int pos = txtMessage.getCaretPosition();
            String newText = currentText.substring(0, pos) + 
                           prefix + suffix + 
                           currentText.substring(pos);
            txtMessage.setText(newText);
            txtMessage.positionCaret(pos + prefix.length());
        }
        
        txtMessage.requestFocus();
    }
    
    /**
     * Demande le pseudo à l'utilisateur.
     */
    public boolean requestPseudo() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle(TITLE);
        dialog.setHeaderText("Connexion à la salle de discussion");
        dialog.setContentText("Entrez votre pseudo :");
        
        Optional<String> result = dialog.showAndWait();
        
        if (result.isPresent() && !result.get().trim().isEmpty()) {
            this.pseudo = result.get().trim();
            return true;
        }
        
        return false;
    }
    
    /**
     * Se connecte à la salle de discussion RMI.
     */
    public boolean connectToChatRoom(String host, int port) {
        try {
            Registry registry = LocateRegistry.getRegistry(host, port);
            chatRoom = (ChatRoom) registry.lookup("ChatRoom");
            chatRoom.subscribe(this, pseudo);
            
            // Initialiser le fichier d'historique
            initializeHistory();
            
            Platform.runLater(() -> 
                txtOutput.appendText("Connecté à la salle de discussion.\n")
            );
            
            return true;
            
        } catch (Exception e) {
            showError("Erreur de connexion", 
                     "Impossible de se connecter à la salle de discussion.\n" +
                     "Vérifiez que le serveur est démarré.\n\n" +
                     "Erreur: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Envoie un message à la salle de discussion.
     */
    private void sendMessage() {
        String message = txtMessage.getText().trim();
        
        if (!message.isEmpty()) {
            try {
                chatRoom.postMessage(pseudo, message);
                txtMessage.clear();
                txtMessage.requestFocus();
                
            } catch (RemoteException e) {
                showError("Erreur d'envoi", 
                         "Impossible d'envoyer le message.\n\n" +
                         "Erreur: " + e.getMessage());
            }
        }
    }
    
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
    
    /**
     * Se déconnecte de la salle de discussion.
     */
    private void disconnect() {
        try {
            if (chatRoom != null) {
                chatRoom.unsubscribe(pseudo);
            }
            
            // Unexport l'objet RMI
            UnicastRemoteObject.unexportObject(this, true);
            
        } catch (Exception e) {
            System.err.println("Erreur lors de la déconnexion: " + e.getMessage());
        } finally {
            Platform.exit();
            System.exit(0);
        }
    }
    
    @Override
    public void displayMessage(String message) throws RemoteException {
        // Ajouter à l'historique
        messageHistory.add(message);
        
        // Afficher dans l'interface
        Platform.runLater(() -> txtOutput.appendText(message + "\n"));
    }
    
    @Override
    public void updateUserList(List<String> users) throws RemoteException {
        Platform.runLater(() -> {
            userList.clear();
            userList.addAll(users);
            userCountLabel.setText("Utilisateurs (" + users.size() + ")");
        });
    }
    
    /**
     * Affiche une boîte de dialogue d'erreur.
     */
    private void showError(String title, String content) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(content);
            alert.showAndWait();
        });
    }
    
    /**
     * Affiche une boîte de dialogue d'information.
     */
    private void showInfo(String title, String content) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(content);
            alert.showAndWait();
        });
    }
    
    /**
     * Initialise le système d'historique.
     */
    private void initializeHistory() {
        try {
            // Créer le dossier d'historique s'il n'existe pas
            Path historyDir = Paths.get(HISTORY_FOLDER);
            if (!Files.exists(historyDir)) {
                Files.createDirectories(historyDir);
            }
            
            // Définir le chemin du fichier d'historique pour cet utilisateur
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            String dateStr = LocalDateTime.now().format(formatter);
            historyFilePath = HISTORY_FOLDER + File.separator + 
                              pseudo + "_" + dateStr + ".txt";
            
            System.out.println("Historique initialisé : " + historyFilePath);
            
        } catch (IOException e) {
            System.err.println("Erreur lors de l'initialisation de l'historique: " + e.getMessage());
        }
    }
    
    /**
     * Sauvegarde l'historique des messages dans un fichier.
     */
    private void saveHistory() {
        if (messageHistory.isEmpty()) {
            showInfo("Historique vide", "Aucun message à sauvegarder.");
            return;
        }
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(historyFilePath))) {
            // En-tête du fichier
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
            writer.write("=".repeat(60));
            writer.newLine();
            writer.write("Historique de chat - Utilisateur: " + pseudo);
            writer.newLine();
            writer.write("Sauvegardé le: " + LocalDateTime.now().format(formatter));
            writer.newLine();
            writer.write("Nombre de messages: " + messageHistory.size());
            writer.newLine();
            writer.write("=".repeat(60));
            writer.newLine();
            writer.newLine();
            
            // Écrire tous les messages
            for (String message : messageHistory) {
                writer.write(message);
                writer.newLine();
            }
            
            showInfo("Succès", 
                    "Historique sauvegardé avec succès !\n\n" +
                    "Fichier: " + historyFilePath + "\n" +
                    "Messages: " + messageHistory.size());
            
        } catch (IOException e) {
            showError("Erreur de sauvegarde", 
                     "Impossible de sauvegarder l'historique.\n\n" +
                     "Erreur: " + e.getMessage());
        }
    }
    
    /**
     * Charge l'historique depuis un fichier.
     */
    private void loadHistory() {
        File historyFile = new File(historyFilePath);
        
        if (!historyFile.exists()) {
            showError("Fichier introuvable", 
                     "Aucun historique trouvé pour aujourd'hui.\n\n" +
                     "Fichier recherché: " + historyFilePath);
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
                        "Historique chargé avec succès !\n\n" +
                        "Messages chargés: " + messageCount);
            } else {
                showInfo("Historique vide", "Le fichier d'historique est vide.");
            }
            
        } catch (IOException e) {
            showError("Erreur de chargement", 
                     "Impossible de charger l'historique.\n\n" +
                     "Erreur: " + e.getMessage());
        }
    }
    
    /**
     * Efface le contenu de la zone de chat.
     */
    private void clearChat() {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmation");
        confirmation.setHeaderText("Effacer l'historique");
        confirmation.setContentText("Voulez-vous vraiment effacer tout le contenu du chat ?\n\n" +
                                   "Note: Cela n'efface que l'affichage, pas le fichier sauvegardé.");
        
        Optional<ButtonType> result = confirmation.showAndWait();
        
        if (result.isPresent() && result.get() == ButtonType.OK) {
            Platform.runLater(() -> {
                txtOutput.clear();
                messageHistory.clear();
            });
            
            showInfo("Effacé", "Le contenu du chat a été effacé.");
        }
    }
    
    /**
     * Classe principale pour lancer l'application JavaFX.
     */
    public static class ChatApplication extends Application {
        
        @Override
        public void start(Stage primaryStage) {
            try {
                ChatUserImpl client = new ChatUserImpl();
                
                // Demander le pseudo
                if (!client.requestPseudo()) {
                    Platform.exit();
                    return;
                }
                
                // Créer l'interface graphique
                client.createGUI(primaryStage);
                
                // Se connecter à la salle de discussion
                if (!client.connectToChatRoom(DEFAULT_HOST, DEFAULT_PORT)) {
                    Platform.exit();
                }
                
            } catch (RemoteException e) {
                System.err.println("Erreur lors de la création du client: " + e.getMessage());
                e.printStackTrace();
                Platform.exit();
            }
        }
        
        public static void main(String[] args) {
            launch(args);
        }
    }
}
