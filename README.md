# LAB 13 — Création d'une Application de Localisation avec OpenStreetMap

<p align="center">
  <strong>Programmation Mobile — Android avec Java</strong><br>
  Application Android de géolocalisation connectée à un backend PHP/MySQL avec affichage sur carte OpenStreetMap.
</p>

---

## Présentation

Ce lab a pour objectif de développer une application Android capable de :

- Détecter la position géographique d'un smartphone via GPS
- Envoyer automatiquement les coordonnées vers un serveur distant via HTTP POST
- Enregistrer les positions dans une base de données MySQL
- Afficher les positions enregistrées sur une carte interactive OpenStreetMap

---

## Architecture du Projet

```text
LAB13/
│
├── app/                              → Application Android
│   └── src/main/
│       ├── java/ma/ensa/mapapplication/
│       │   ├── MainActivity.java         → Activité principale + suivi GPS
│       │   └── GoogleMapActivity.java    → Activité carte OSMDroid
│       ├── res/
│       │   ├── layout/
│       │   │   ├── activity_main.xml
│       │   │   └── activity_google_map.xml
│       │   ├── drawable/
│       │   │   ├── circle_bg.xml
│       │   │   └── circle_green.xml
│       │   └── xml/
│       │       └── network_security_config.xml
│       └── AndroidManifest.xml
│
├── map_project/                          → Backend PHP/MySQL
│   ├── createPosition.php            → Enregistrement d'une position
│   └── getPosition.php               → Récupération de toutes les positions
│
└── README.md
|── demo_lab13.mp4
```

---

## Technologies Utilisées

### Partie Mobile
- Java
- Android Studio
- OSMDroid (OpenStreetMap)
- Volley
- GPS / LocationManager

### Partie Backend
- PHP 8+
- MySQL
- PDO
- Apache (XAMPP)

---

## 📱 Fonctionnalités

- Récupération des coordonnées GPS en temps réel
- Affichage des informations de localisation
- Envoi HTTP POST vers le serveur PHP
- Insertion des données dans MySQL
- Affichage des positions sur carte OpenStreetMap
- Marqueurs interactifs sur la carte
- Gestion des permissions Android à l'exécution
- Identification unique de l'appareil via ANDROID_ID

---


## 🖥Backend PHP

```text
map_project/
│
├── createPosition.php    → Point d'entrée HTTP POST pour enregistrer une position
└── getPosition.php       → Point d'entrée HTTP POST pour récupérer toutes les positions
```

---

## Partie Android

### Permissions — `AndroidManifest.xml`

```xml
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION"/>
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION"/>
<uses-permission android:name="android.permission.INTERNET"/>
<uses-permission android:name="android.permission.READ_PHONE_STATE"/>
```

### Dépendances — `build.gradle.kts`

```kotlin
implementation(libs.volley)      // Requêtes HTTP
implementation(libs.osmdroid)    // Carte OpenStreetMap
implementation(libs.maps.core)   // Support de base pour les cartes
```

---

## Fonctionnement

1. L'utilisateur lance l'application et accorde les permissions GPS
2. Le smartphone détecte une nouvelle position GPS
3. Les coordonnées sont affichées à l'écran en temps réel
4. Une requête HTTP POST est envoyée automatiquement au serveur
5. Le serveur PHP reçoit et insère les données dans MySQL
6. L'utilisateur clique sur "Afficher la carte"
7. L'application récupère toutes les positions enregistrées
8. Les positions s'affichent sous forme de marqueurs sur la carte OSMDroid



## Concepts Utilisés

- Android GPS & Permissions
- OSMDroid / OpenStreetMap
- Volley HTTP
- PHP & PDO
- MySQL
- Architecture Client/Serveur
- JSON

---

## 👨‍💻 Auteur

**CHAIMAA ELGADAOUI**  
Filière : GCDSTE2
Année universitaire : 2025/2026