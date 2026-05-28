<?php
// Connexion à la base de données
$host = "localhost";
$db_name = "localisation";
$username = "root";
$password = ""; // Laissez vide pour XAMPP par défaut

try {
    // Création d'une nouvelle connexion PDO
    $conn = new PDO("mysql:host=$host;dbname=$db_name", $username, $password);
    // Configuration du mode d'erreur PDO pour lancer des exceptions
    $conn->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
} catch(PDOException $e) {
    // Gestion des erreurs de connexion
    echo json_encode(["success" => false, "message" => "Erreur de connexion: " . $e->getMessage()]);
    die();
}

// Récupération des positions
try {
    // Préparation de la requête SQL pour récupérer toutes les positions, triées par date décroissante
    $stmt = $conn->prepare("SELECT * FROM position ORDER BY date DESC");
    
    // Exécution de la requête
    $stmt->execute();
    
    // Récupération de tous les résultats sous forme de tableau associatif
    $positions = $stmt->fetchAll(PDO::FETCH_ASSOC);
    
    // Réponse en cas de succès
    echo json_encode(["success" => true, "positions" => $positions]);
} catch(PDOException $e) {
    // Réponse en cas d'erreur
    echo json_encode(["success" => false, "message" => "Erreur: " . $e->getMessage()]);
}
?>