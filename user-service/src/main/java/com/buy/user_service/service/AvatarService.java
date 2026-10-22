package com.buy.user_service.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.UUID;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.unit.DataSize;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;

import com.buy.user_service.exception.AvatarNotFoundException;
import com.buy.user_service.exception.InvalidFileException;

@Service 
public class AvatarService {
   @Value ("${spring.servlet.multipart.max-file-size}")
    private DataSize maxSize;

    @Value("${avatar.storage-dir}")
    private Path storagePath;

    public void loadAvatar() {

    }

    private Path getFilePath(String filename) {
    Path folder = storagePath.toAbsolutePath().normalize();
    Path file = folder.resolve(filename).normalize();

    if (!file.startsWith(folder)) {
        throw new IllegalArgumentException("Chemin invalide");
    }
    return file;
    }

    public void deleteAvatar(String filename) {
        if (filename == null || filename.isBlank()) {
            return;
        }
        try {
            Files.deleteIfExists(getFilePath(filename));
        } catch (IOException e) {
           throw new IllegalStateException("Impossible de supprimer l'avatar", e);
        }
    }

    public byte[] loadAvatar(String filename) {
        if (filename == null || filename.isBlank()) {
            throw new AvatarNotFoundException();
        }
        Path file = getFilePath(filename);
        if (!Files.exists(file)) {
            throw new AvatarNotFoundException();
        }
        try {
            return Files.readAllBytes(file);
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de lire l'avatar", e);
        }
    }


    public String saveUploadedFile(MultipartFile file) {
        if (file.getSize() > maxSize.toBytes()) {
        throw new MaxUploadSizeExceededException(maxSize.toBytes());
        }

        if (file.isEmpty()) {
        throw new InvalidFileException("Vous devez sélectionner un fichier.");
        }

        String extension = getFileFormat(file);
        String fileName = UUID.randomUUID() + "." + extension;
        Path filePath = storagePath.resolve(fileName);

        try (InputStream content = file.getInputStream()) {
                Files.createDirectories(storagePath);
                Files.copy(content, filePath);
            } catch(IOException e) {
                throw new IllegalStateException("Impossible d'enregistrer l'avatar", e);
            }

        return fileName;
    }

    private String getFileFormat(MultipartFile file) {
        ImageReader reader = null;  
        try (ImageInputStream imageData = ImageIO.createImageInputStream(file.getInputStream())) {
            if (imageData == null) {
                throw new InvalidFileException("Vous devez sélectionner un fichier.");
            }

            Iterator<ImageReader> readers = ImageIO.getImageReaders(imageData);

            if (!readers.hasNext()) {
                throw new InvalidFileException();
            } 

            reader = readers.next();
            String extension = reader.getFormatName();

            if (!extension.equalsIgnoreCase("JPEG") && !extension.equalsIgnoreCase("PNG") && !extension.equalsIgnoreCase("GIF")) {
                throw new InvalidFileException();
            }

            if (extension.equalsIgnoreCase("JPEG")) {
                extension = "JPG";
            }

            return extension.toLowerCase();
             
        } catch(IOException e) {
            throw new InvalidFileException("Impossible de lire le fichier.");
        } finally {
            if (reader != null) {
                reader.dispose();
            }
        }

    }
    
}
