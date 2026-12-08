package com.buy.user_service.service;

import com.buy.user_service.exception.AvatarNotFoundException;
import com.buy.user_service.exception.InvalidFileException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.util.unit.DataSize;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class AvatarServiceTest {

    @TempDir
    Path tempDir;

    private AvatarService service;

    @BeforeEach
    void setUp() {
        service = new AvatarService();
        ReflectionTestUtils.setField(service, "maxSize", DataSize.ofMegabytes(1));
        ReflectionTestUtils.setField(service, "storagePath", tempDir);
    }

    private byte[] createImage(String format) throws IOException {
        BufferedImage image = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(image, format, out);
        return out.toByteArray();
    }

    // --- saveUploadedFile ---

    @Test
    @DisplayName("Sauvegarde d'une image PNG valide - fichier cree avec extension png")
    void saveUploadedPngTest() throws IOException {
        MockMultipartFile file = new MockMultipartFile("file", "a.png", "image/png", createImage("png"));

        String name = service.saveUploadedFile(file);

        Assertions.assertTrue(name.endsWith(".png"));
        Assertions.assertTrue(Files.exists(tempDir.resolve(name)));
    }

    @Test
    @DisplayName("Sauvegarde d'une image JPEG valide - extension jpg")
    void saveUploadedJpegTest() throws IOException {
        MockMultipartFile file = new MockMultipartFile("file", "a.jpeg", "image/jpeg", createImage("jpg"));

        String name = service.saveUploadedFile(file);

        Assertions.assertTrue(name.endsWith(".jpg"));
        Assertions.assertTrue(Files.exists(tempDir.resolve(name)));
    }

    @Test
    @DisplayName("Sauvegarde d'une image GIF valide - extension gif")
    void saveUploadedGifTest() throws IOException {
        MockMultipartFile file = new MockMultipartFile("file", "a.gif", "image/gif", createImage("gif"));

        String name = service.saveUploadedFile(file);

        Assertions.assertTrue(name.endsWith(".gif"));
    }

    @Test
    @DisplayName("Sauvegarde - l'extension depend du contenu et non du nom du fichier")
    void saveUploadedExtensionFromContentTest() throws IOException {
        MockMultipartFile file = new MockMultipartFile("file", "menteur.png", "image/png", createImage("jpg"));

        String name = service.saveUploadedFile(file);

        Assertions.assertTrue(name.endsWith(".jpg"));
    }

    @Test
    @DisplayName("Sauvegarde d'un format non autorise (BMP) - leve InvalidFileException")
    void saveUploadedBmpTest() throws IOException {
        MockMultipartFile file = new MockMultipartFile("file", "a.bmp", "image/bmp", createImage("bmp"));

        Assertions.assertThrows(InvalidFileException.class, () -> service.saveUploadedFile(file));
        try (var files = Files.list(tempDir)) {
            Assertions.assertEquals(0, files.count());
        }
    }

    @Test
    @DisplayName("Sauvegarde d'un fichier qui n'est pas une image - leve InvalidFileException")
    void saveUploadedNotAnImageTest() {
        MockMultipartFile file = new MockMultipartFile("file", "a.png", "image/png",
                "pas une image".getBytes(StandardCharsets.UTF_8));

        Assertions.assertThrows(InvalidFileException.class, () -> service.saveUploadedFile(file));
    }

    @Test
    @DisplayName("Sauvegarde d'un fichier vide - leve InvalidFileException")
    void saveUploadedEmptyFileTest() {
        MockMultipartFile file = new MockMultipartFile("file", "a.png", "image/png", new byte[0]);

        Assertions.assertThrows(InvalidFileException.class, () -> service.saveUploadedFile(file));
    }

    @Test
    @DisplayName("Sauvegarde d'un fichier trop volumineux - leve MaxUploadSizeExceededException")
    void saveUploadedTooBigTest() {
        ReflectionTestUtils.setField(service, "maxSize", DataSize.ofBytes(5));
        MockMultipartFile file = new MockMultipartFile("file", "a.png", "image/png", new byte[10]);

        Assertions.assertThrows(MaxUploadSizeExceededException.class, () -> service.saveUploadedFile(file));
    }

    // --- loadAvatar ---

    @Test
    @DisplayName("Chargement d'un avatar existant - renvoie les octets")
    void loadAvatarExistingTest() throws IOException {
        byte[] bytes = new byte[]{1, 2, 3};
        Files.write(tempDir.resolve("photo.png"), bytes);

        Assertions.assertArrayEquals(bytes, service.loadAvatar("photo.png"));
    }

    @Test
    @DisplayName("Chargement d'un avatar null ou vide - leve AvatarNotFoundException")
    void loadAvatarNullOrBlankTest() {
        Assertions.assertThrows(AvatarNotFoundException.class, () -> service.loadAvatar(null));
        Assertions.assertThrows(AvatarNotFoundException.class, () -> service.loadAvatar("   "));
    }

    @Test
    @DisplayName("Chargement d'un avatar inexistant - leve AvatarNotFoundException")
    void loadAvatarMissingFileTest() {
        Assertions.assertThrows(AvatarNotFoundException.class, () -> service.loadAvatar("absent.png"));
    }

    @Test
    @DisplayName("Chargement avec un chemin hors du dossier (path traversal) - leve IllegalArgumentException")
    void loadAvatarPathTraversalTest() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> service.loadAvatar("../secret.txt"));
    }

    // --- deleteAvatar ---

    @Test
    @DisplayName("Suppression d'un avatar existant - le fichier disparait")
    void deleteAvatarExistingTest() throws IOException {
        Path file = Files.write(tempDir.resolve("photo.png"), new byte[]{1});

        service.deleteAvatar("photo.png");

        Assertions.assertFalse(Files.exists(file));
    }

    @Test
    @DisplayName("Suppression d'un avatar null, vide ou inexistant - ne fait rien")
    void deleteAvatarNothingToDeleteTest() {
        Assertions.assertDoesNotThrow(() -> service.deleteAvatar(null));
        Assertions.assertDoesNotThrow(() -> service.deleteAvatar(" "));
        Assertions.assertDoesNotThrow(() -> service.deleteAvatar("absent.png"));
    }

    @Test
    @DisplayName("Suppression avec un chemin hors du dossier (path traversal) - leve IllegalArgumentException")
    void deleteAvatarPathTraversalTest() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> service.deleteAvatar("../secret.txt"));
    }
}
