package com.lensomni.media_service.service;

import com.lensomni.media_service.exception.ValidationException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class ProjectValidationService {

    private static final long MAX_SIZE         = 50L * 1024 * 1024;
    private static final long MIN_PNG_SIZE     = 67;
    private static final long MIN_JPEG_SIZE    = 159;
    private static final int  MAX_IMAGES       = 20;
    private static final int  MAX_TITLE_LENGTH = 255;
    private static final int  MAX_DESC_LENGTH  = 2000;

    public void validateFiles(List<MultipartFile> files) throws IOException {
        List<String> errors = new ArrayList<>();

        if (files == null || files.isEmpty()) {
            errors.add("В проект нужно добавить хотя бы одно изображение");
        } else if (files.size() > MAX_IMAGES) {
            errors.add("В проекте может быть максимум " + MAX_IMAGES + " изображений");
        } else {
            for (MultipartFile file : files) {
                validateFile(file, errors);
            }
        }

        if (!errors.isEmpty()) throw new ValidationException(errors);
    }

    public void validateProjectText(String title, String description) {
        List<String> errors = new ArrayList<>();

        if (title == null || title.isBlank()) {
            errors.add("Название проекта не может быть пустым");
        } else if (title.length() > MAX_TITLE_LENGTH) {
            errors.add("Название не должно превышать " + MAX_TITLE_LENGTH + " символов");
        }

        if (description != null && description.length() > MAX_DESC_LENGTH) {
            errors.add("Описание не должно превышать " + MAX_DESC_LENGTH + " символов");
        }

        if (!errors.isEmpty()) throw new ValidationException(errors);
    }

    private void validateFile(MultipartFile file, List<String> errors) throws IOException {
        String filename = file.getOriginalFilename();
        long size = file.getSize();

        if (filename == null || !filename.contains(".")) {
            errors.add("Файл \"" + filename + "\": недопустимое расширение");
            return;
        }

        String ext = filename.substring(filename.lastIndexOf(".")).toLowerCase();

        if (!ext.equals(".png") && !ext.equals(".jpeg") && !ext.equals(".jpg")) {
            errors.add("Файл \"" + filename + "\": разрешены только .png, .jpg и .jpeg");
            return;
        }

        if (size > MAX_SIZE) {
            errors.add("Файл \"" + filename + "\": превышает 50 МБ");
        } else if (ext.equals(".png") && size < MIN_PNG_SIZE) {
            errors.add("Файл \"" + filename + "\": слишком маленький размер");
        } else if (ext.equals(".jpeg") && size < MIN_JPEG_SIZE) {
            errors.add("Файл \"" + filename + "\": слишком маленький размер");
        }

        byte[] bytes = file.getBytes();
        if (!isValidImage(bytes, ext)) {
            errors.add("Файл \"" + filename + "\": повреждён или не является изображением");
        }
    }

    private boolean isValidImage(byte[] bytes, String ext) {
        if (bytes.length < 4) return false;
        return switch (ext) {
            case ".png" -> bytes[0] == (byte) 0x89 && bytes[1] == (byte) 0x50
                    && bytes[2] == (byte) 0x4E && bytes[3] == (byte) 0x47;
            case ".jpeg" -> bytes[0] == (byte) 0xFF && bytes[1] == (byte) 0xD8
                    && bytes[2] == (byte) 0xFF;
            default -> false;
        };
    }
}