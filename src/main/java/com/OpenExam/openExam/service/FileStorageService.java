package com.OpenExam.openExam.service;

import org.springframework.beans.factory.annotation.Value; // Importe l'annotation @Value pour injecter des valeurs de propriétés.
import org.springframework.core.io.Resource; // Importe l'interface générique pour les ressources de bas niveau (fichiers, URL, etc.).
import org.springframework.core.io.UrlResource; // Importe l'implémentation de Resource pour les ressources basées sur une URL (utilisée pour servir les fichiers).
import org.springframework.stereotype.Service; // Marque cette classe comme un composant de service Spring, géré par le conteneur Spring.
import org.springframework.util.StringUtils; // Importe des utilitaires pour les opérations sur les chaînes de caractères (comme le nettoyage des noms de fichiers).
import org.springframework.web.multipart.MultipartFile; // Importe la classe représentant un fichier téléchargé dans une requête HTTP multipart.
import org.springframework.http.MediaType; // Importe MediaType pour les types MIME (utilisé pour déterminer le type de fichier).

import java.io.IOException; // Importe l'exception pour les erreurs d'entrée/sortie.
import java.net.MalformedURLException; // Importe l'exception si une URL est mal formée.
import java.nio.file.Files; // Importe la classe utilitaire pour les opérations sur les fichiers et répertoires (Java NIO).
import java.nio.file.Path; // Importe l'interface Path qui représente un chemin dans le système de fichiers.
import java.nio.file.Paths; // Importe la classe utilitaire pour obtenir des objets Path.
import java.nio.file.StandardCopyOption; // Importe les options pour l'opération de copie de fichiers (ex: remplacer un fichier existant).
import java.util.Objects; // Importe la classe utilitaire pour les opérations sur les objets (ex: vérification de nullité).
// import java.io.File; // Pas strictement nécessaire pour le probeContentType car Path suffit, mais utile pour d'autres opérations.

/**
 * Service Spring Boot pour la gestion du stockage des fichiers sur le système de fichiers.
 * Il gère le stockage, le chargement, la suppression et la détermination du type MIME des fichiers.
 */
@Service
public class FileStorageService {

    // Ce champ stockera le chemin absolu et normalisé vers le répertoire où les fichiers seront stockés.
    private final Path fileStorageLocation;

    /**
     * Constructeur du service FileStorageService.
     * Il est automatiquement injecté par Spring grâce à @Value qui lit la propriété 'file.upload.dir'.
     *
     * @param uploadDir Le chemin du répertoire d'upload (défini par exemple dans application.properties).
     */
    public FileStorageService(@Value("${file.upload.dir}") String uploadDir) {
        // 1. Convertit la chaîne de chemin en un objet Path.
        // 2. Convertit le chemin en un chemin absolu (ex: de "./uploads" à "/home/user/myproject/uploads").
        // 3. Normalise le chemin (enlève les redondances comme "../").
        this.fileStorageLocation = Paths.get(uploadDir).toAbsolutePath().normalize();

        try {
            // Tente de créer le répertoire de stockage si celui-ci n'existe pas.
            // Si le répertoire existe déjà, cette méthode ne fait rien.
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            // En cas d'échec de la création des répertoires (ex: permissions insuffisantes),
            // une RuntimeException est levée car le service ne peut pas fonctionner sans un répertoire d'upload valide.
            throw new RuntimeException("Impossible de créer le répertoire de stockage des fichiers téléchargés.", ex);
        }
    }

    /**
     * Stocke un fichier téléchargé (MultipartFile) sur le système de fichiers.
     * Le fichier est renommé avec un préfixe de timestamp pour garantir un nom unique et éviter les collisions.
     *
     * @param file Le fichier MultipartFile reçu de la requête HTTP.
     * @return Le nom unique du fichier tel qu'il a été stocké sur le disque. C'est ce nom qui doit être enregistré en base de données.
     * @throws IOException Si une erreur d'entrée/sortie se produit lors du traitement ou du stockage du fichier.
     */
    public String storeFile(MultipartFile file) throws IOException {
        // 1. Nettoie le nom de fichier original pour éliminer les caractères ou séquences de chemin potentiellement dangereux (ex: "..").
        //    Objects.requireNonNull() assure que le nom de fichier n'est pas nul.
        String fileName = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));

        try {
            // 2. Vérifie si le nom de fichier, après nettoyage, contient toujours des séquences de chemin invalides.
            //    C'est une mesure de sécurité pour prévenir les attaques de "directory traversal".
            if (fileName.contains("..")) {
                throw new IOException("Nom de fichier invalide contenant une séquence de chemin non autorisée " + fileName);
            }

            // 3. Génère un nom de fichier unique en préfixant le nom original avec le timestamp actuel en millisecondes.
            //    Ceci est crucial pour éviter que des fichiers ayant le même nom original ne s'écrasent.
            String uniqueFileName = System.currentTimeMillis() + "_" + fileName;

            // 4. Construit le chemin complet où le fichier sera enregistré sur le disque.
            //    fileStorageLocation est le répertoire de base, et uniqueFileName est le nom du fichier à l'intérieur.
            Path targetLocation = this.fileStorageLocation.resolve(uniqueFileName);

            // 5. Copie les octets du fichier téléchargé (via son InputStream) vers l'emplacement cible.
            //    StandardCopyOption.REPLACE_EXISTING: Si un fichier avec le même nom unique existe déjà, il sera remplacé.
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            return uniqueFileName; // Retourne le nom de fichier unique qui a été utilisé pour le stockage.
        } catch (IOException ex) {
            // En cas d'erreur de copie, une nouvelle IOException est levée avec un message plus informatif.
            throw new IOException("Impossible de stocker le fichier " + fileName + ". Veuillez réessayer !", ex);
        }
    }

    /**
     * Charge un fichier stocké depuis le système de fichiers en tant que ressource Spring.
     * Une {@link Resource} peut être facilement servie via une réponse HTTP par un contrôleur.
     *
     * @param fileName Le nom unique du fichier tel qu'il est stocké dans la base de données (et sur le disque).
     * @return Une instance de {@link Resource} représentant le fichier demandé.
     * @throws MalformedURLException Si le chemin interne du fichier ne peut pas être converti en une URL valide.
     * @throws RuntimeException Si le fichier n'est pas trouvé à l'emplacement attendu sur le disque.
     */
    public Resource loadFileAsResource(String fileName) throws MalformedURLException {
        try {
            // 1. Construit le chemin complet vers le fichier en combinant le répertoire de stockage et le nom du fichier.
            // 2. Normalise le chemin résultant.
            Path filePath = this.fileStorageLocation.resolve(fileName).normalize();

            // 3. Crée une instance de UrlResource à partir de l'URI du chemin du fichier.
            //    UrlResource est une implémentation de Resource qui permet de lire les données du fichier.
            Resource resource = new UrlResource(filePath.toUri());

            // 4. Vérifie si la ressource (le fichier sur le disque) existe réellement.
            if (resource.exists()) {
                return resource; // Retourne la ressource si le fichier est trouvé.
            } else {
                // Si le fichier n'existe pas, une RuntimeException est levée.
                throw new RuntimeException("Fichier non trouvé " + fileName);
            }
        } catch (MalformedURLException ex) {
            // Si l'URI du fichier est mal formée, une MalformedURLException est propagée.
            throw new MalformedURLException("Fichier non trouvé (URL mal formée) " + fileName + ex.getMessage());
        }
    }

    /**
     * Supprime un fichier spécifique du système de stockage.
     *
     * @param fileName Le nom unique du fichier à supprimer (tel qu'il est stocké sur le disque).
     * @return {@code true} si le fichier a été supprimé avec succès, {@code false} sinon (par exemple, fichier non trouvé ou erreur de permission).
     */
    public boolean deleteFile(String fileName) {
        try {
            // 1. Construit le chemin complet vers le fichier à supprimer.
            // 2. Normalise ce chemin.
            Path filePath = this.fileStorageLocation.resolve(fileName).normalize();

            // 3. Tente de supprimer le fichier.
            //    Files.deleteIfExists() retourne true si le fichier a été supprimé, false s'il n'existait pas.
            return Files.deleteIfExists(filePath);
        } catch (IOException ex) {
            // En cas d'erreur lors de la suppression (ex: permissions, fichier verrouillé par un autre processus),
            // un message d'erreur est affiché dans la console et la méthode retourne false.
            System.err.println("Impossible de supprimer le fichier " + fileName + ": " + ex.getMessage());
            return false;
        }
    }

    /**
     * Tente de déterminer le type de contenu (MIME type) d'un fichier en utilisant plusieurs stratégies.
     * C'est essentiel pour que le navigateur sache comment interpréter le fichier lors du téléchargement.
     *
     * @param fileName Le nom unique du fichier stocké (ex: "1678912345_document.pdf").
     * @return Le type de contenu (ex: "application/pdf", "image/jpeg"), ou {@code null} si le type ne peut pas être déterminé.
     */
    public String getFileContentType(String fileName) {
        // 1. Construit le chemin complet vers le fichier sur le disque.
        Path filePath = this.fileStorageLocation.resolve(fileName).normalize();

        try {
            // 2. Tente de déterminer le type MIME en utilisant la méthode native de Java NIO.
            //    Cette méthode est souvent basée sur le système d'exploitation et/ou les types MIME configurés.
            String contentType = Files.probeContentType(filePath);
            if (contentType != null) {
                return contentType; // Si un type est détecté, on le retourne.
            }
        } catch (IOException ex) {
            // Log l'erreur si le probeContentType échoue, mais ne lève pas d'exception pour permettre les stratégies de fallback.
            System.err.println("Impossible de déterminer le type de contenu pour le fichier " + fileName + " via probeContentType: " + ex.getMessage());
        }

        // 3. Stratégie de fallback: Déduire le type MIME basé sur l'extension du fichier.
        //    Ceci est utile si Files.probeContentType() ne retourne rien (par exemple, sur certains OS ou pour certains types de fichiers).
        String fileExtension = "";
        int dotIndex = fileName.lastIndexOf('.'); // Trouve le dernier point dans le nom de fichier.
        if (dotIndex > 0 && dotIndex < fileName.length() - 1) { // S'assure qu'il y a une extension après le point.
            fileExtension = fileName.substring(dotIndex + 1).toLowerCase(); // Extrait l'extension et la convertit en minuscules.
        }

        // 4. Utilise une instruction switch pour mapper les extensions courantes à leurs types MIME.
        return switch (fileExtension) {
            case "pdf" -> "application/pdf";
            case "doc", "docx" -> "application/msword"; // MIME type général pour Word
            case "xls", "xlsx" -> "application/vnd.ms-excel"; // MIME type général pour Excel
            case "ppt", "pptx" -> "application/vnd.ms-powerpoint"; // MIME type général pour PowerPoint
            case "jpg", "jpeg" -> "image/jpeg";
            case "png" -> "image/png";
            case "gif" -> "image/gif";
            case "txt" -> "text/plain";
            case "zip" -> "application/zip";
            case "rar" -> "application/x-rar-compressed";
            // TODO: Ajoutez d'autres types MIME courants si votre application gère d'autres types de fichiers spécifiques.
            default -> null; // Si l'extension n'est pas reconnue, retourne null. Le contrôleur utilisera alors "application/octet-stream".
        };
    }
}