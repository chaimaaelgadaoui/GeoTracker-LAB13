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
    echo "Erreur de connexion: " . $e->getMessage();
    die();
}

// Récupération des données POST
$latitude = isset($_POST['latitude']) ? $_POST['latitude'] : null;
$longitude = isset($_POST['longitude']) ? $_POST['longitude'] : null;
$date = isset($_POST['date']) ? $_POST['date'] : null;
$imei = isset($_POST['imei']) ? $_POST['imei'] : null;

// Vérification des données
if($latitude === null || $longitude === null || $date === null || $imei === null) {
    echo json_encode(["success" => false, "message" => "Données manquantes"]);
    exit;
}

// Insertion dans la base de données
try {
    // Préparation de la requête SQL avec des paramètres nommés pour éviter les injections SQL
    $stmt = $conn->prepare("INSERT INTO position 
    (latitude, longitude, date, imei) 
    VALUES (:latitude, :longitude, :date, :imei)");
    
    // Liaison des paramètres avec les valeurs
    $stmt->bindParam(':latitude', $latitude);
    $stmt->bindParam(':longitude', $longitude);
    $stmt->bindParam(':date', $date);
    $stmt->bindParam(':imei', $imei);
    
    // Exécution de la requête
    $stmt->execute();
    
    // Réponse en cas de succès
    echo json_encode(["success" => true, "message" => "Position enregistrée avec succès"]);
} catch(PDOException $e) {
    // Réponse en cas d'erreur
    echo json_encode(["success" => false, "message" => "Erreur: " . $e->getMessage()]);
}
?>