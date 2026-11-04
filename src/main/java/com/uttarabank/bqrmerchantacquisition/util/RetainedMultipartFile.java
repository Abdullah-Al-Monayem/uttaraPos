package com.uttarabank.bqrmerchantacquisition.util;

import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class RetainedMultipartFile implements MultipartFile, Serializable {

    private static final long serialVersionUID = 1L;

    private final String name;
    private final String originalFilename;
    private final String contentType;
    private final byte[] content;

    public RetainedMultipartFile(String name, String originalFilename, String contentType, byte[] content) {
        this.name = name != null ? name : "applicationFormFile";
        this.originalFilename = originalFilename != null ? originalFilename : "document.pdf";
        this.contentType = contentType != null ? contentType : "application/pdf";
        this.content = content != null ? content : new byte[0];
    }

    public static RetainedMultipartFile from(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        try {
            return new RetainedMultipartFile(
                    file.getName(),
                    file.getOriginalFilename(),
                    file.getContentType(),
                    file.getBytes()
            );
        } catch (IOException e) {
            return null;
        }
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getOriginalFilename() {
        return originalFilename;
    }

    @Override
    public String getContentType() {
        return contentType;
    }

    @Override
    public boolean isEmpty() {
        return content == null || content.length == 0;
    }

    @Override
    public long getSize() {
        return content != null ? content.length : 0;
    }

    @Override
    public byte[] getBytes() {
        return content != null ? content : new byte[0];
    }

    @Override
    public InputStream getInputStream() {
        return new ByteArrayInputStream(getBytes());
    }

    @Override
    public void transferTo(File dest) throws IOException, IllegalStateException {
        try (FileOutputStream fos = new FileOutputStream(dest)) {
            fos.write(getBytes());
        }
    }

    @Override
    public void transferTo(Path dest) throws IOException, IllegalStateException {
        try (InputStream in = getInputStream()) {
            Files.copy(in, dest, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
