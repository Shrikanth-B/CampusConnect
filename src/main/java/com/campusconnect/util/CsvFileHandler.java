package com.campusconnect.util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SeekableByteChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class CsvFileHandler {
    private static final Object FILE_OPERATION_LOCK = new Object();

    public static void ensureFileExists(String filePath) throws IOException {
        synchronized (FILE_OPERATION_LOCK) {
            ensureFileExistsInternal(filePath);
        }
    }

    private static void ensureFileExistsInternal(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        Path parent = path.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        if (Files.exists(path)) {
            if (!Files.isRegularFile(path)) {
                throw new IOException("Path is not a regular file: " + path);
            }
            return;
        }

        try {
            Files.createFile(path);
        } catch (FileAlreadyExistsException exception) {
            if (!Files.isRegularFile(path)) {
                throw exception;
            }
        }
    }

    public static List<String[]> readAll(String filePath) throws IOException {
        synchronized (FILE_OPERATION_LOCK) {
            return readAllInternal(filePath);
        }
    }

    private static List<String[]> readAllInternal(String filePath) throws IOException {
        List<String[]> rows = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(
                Paths.get(filePath), StandardCharsets.UTF_8)) {
            List<String> row = new ArrayList<>();
            StringBuilder field = new StringBuilder();
            boolean inQuotes = false;
            boolean afterQuote = false;
            boolean rowStarted = false;
            int value;

            while ((value = reader.read()) != -1) {
                char character = (char) value;

                if (inQuotes) {
                    if (character == '"') {
                        reader.mark(1);
                        int next = reader.read();
                        if (next == '"') {
                            field.append('"');
                        } else {
                            inQuotes = false;
                            afterQuote = true;
                            if (next != -1) {
                                reader.reset();
                            }
                        }
                    } else {
                        field.append(character);
                    }
                    rowStarted = true;
                    continue;
                }

                if (afterQuote) {
                    if (character != ',' && character != '\n' && character != '\r') {
                        throw new IOException("Unexpected character after a quoted CSV field");
                    }
                    afterQuote = false;
                }

                if (character == '"') {
                    if (field.length() != 0) {
                        throw new IOException("Unexpected quote in an unquoted CSV field");
                    }
                    inQuotes = true;
                    rowStarted = true;
                } else if (character == ',') {
                    row.add(field.toString());
                    field.setLength(0);
                    rowStarted = true;
                } else if (character == '\n' || character == '\r') {
                    row.add(field.toString());
                    rows.add(row.toArray(new String[0]));
                    row = new ArrayList<>();
                    field.setLength(0);
                    rowStarted = false;
                    if (character == '\r') {
                        reader.mark(1);
                        int next = reader.read();
                        if (next != '\n' && next != -1) {
                            reader.reset();
                        }
                    }
                } else {
                    field.append(character);
                    rowStarted = true;
                }
            }

            if (inQuotes) {
                throw new IOException("Unterminated quoted CSV field");
            }
            if (rowStarted) {
                row.add(field.toString());
                rows.add(row.toArray(new String[0]));
            }
        }

        return rows;
    }

    public static void appendRow(String filePath, String[] data) throws IOException {
        synchronized (FILE_OPERATION_LOCK) {
            ensureFileExistsInternal(filePath);
            Path path = Paths.get(filePath);
            Path temporaryFile = createTemporaryFile(path);

            try {
                Files.copy(path, temporaryFile, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                try (BufferedWriter writer = Files.newBufferedWriter(
                        temporaryFile, StandardCharsets.UTF_8,
                        StandardOpenOption.WRITE, StandardOpenOption.APPEND)) {
                    if (Files.size(temporaryFile) > 0 && !endsWithLineBreak(temporaryFile)) {
                        writer.newLine();
                    }
                    writeRow(writer, data);
                }
                replaceAtomicallyOrSafely(temporaryFile, path);
                temporaryFile = null;
            } finally {
                if (temporaryFile != null) {
                    Files.deleteIfExists(temporaryFile);
                }
            }
        }
    }

    public static void writeAll(String filePath, List<String[]> rows) throws IOException {
        synchronized (FILE_OPERATION_LOCK) {
            ensureFileExistsInternal(filePath);
            Path path = Paths.get(filePath);
            Path temporaryFile = createTemporaryFile(path);

            try {
                try (BufferedWriter writer = Files.newBufferedWriter(
                        temporaryFile, StandardCharsets.UTF_8,
                        StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING)) {
                    for (String[] row : rows) {
                        writeRow(writer, row);
                    }
                }
                replaceAtomicallyOrSafely(temporaryFile, path);
                temporaryFile = null;
            } finally {
                if (temporaryFile != null) {
                    Files.deleteIfExists(temporaryFile);
                }
            }
        }
    }

    private static Path createTemporaryFile(Path path) throws IOException {
        Path absolutePath = path.toAbsolutePath();
        Path parent = absolutePath.getParent();
        String fileName = absolutePath.getFileName().toString();
        String prefix = "." + fileName + ".";
        if (parent == null) {
            return Files.createTempFile(prefix, ".tmp");
        }
        return Files.createTempFile(parent, prefix, ".tmp");
    }

    private static void replaceAtomicallyOrSafely(Path temporaryFile, Path originalFile)
            throws IOException {
        try {
            Files.move(
                    temporaryFile,
                    originalFile,
                    java.nio.file.StandardCopyOption.ATOMIC_MOVE,
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException exception) {
            Files.move(
                    temporaryFile,
                    originalFile,
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static boolean endsWithLineBreak(Path path) throws IOException {
        long size = Files.size(path);
        if (size == 0) {
            return true;
        }

        try (SeekableByteChannel channel = Files.newByteChannel(path, StandardOpenOption.READ)) {
            channel.position(size - 1);
            ByteBuffer lastByte = ByteBuffer.allocate(1);
            channel.read(lastByte);
            byte value = lastByte.array()[0];
            return value == '\n' || value == '\r';
        }
    }

    private static void writeRow(BufferedWriter writer, String[] data) throws IOException {
        for (int i = 0; i < data.length; i++) {
            if (i > 0) {
                writer.write(',');
            }

            String field = data[i] == null ? "" : data[i];
            boolean needsQuotes = field.indexOf(',') >= 0
                    || field.indexOf('"') >= 0
                    || field.indexOf('\n') >= 0
                    || field.indexOf('\r') >= 0;

            if (needsQuotes) {
                writer.write('"');
                for (int j = 0; j < field.length(); j++) {
                    char character = field.charAt(j);
                    if (character == '"') {
                        writer.write('"');
                    }
                    writer.write(character);
                }
                writer.write('"');
            } else {
                writer.write(field);
            }
        }
        writer.newLine();
    }
}
