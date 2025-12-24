package com.ie23s.telegram.botrunner.services;

import org.jetbrains.annotations.NotNull;
import org.springframework.core.io.AbstractResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.telegram.telegrambots.meta.api.methods.GetFile;
import org.telegram.telegrambots.meta.api.objects.File;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import reactor.core.publisher.Mono;

import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

@Service
public class TelegramFileService {

    private final TelegramClient telegramClient;
    private final String botToken;
    private final WebClient webClient;

    public TelegramFileService(TelegramClient telegramClient,
                               com.ie23s.telegram.botrunner.config.BotProperties props,
                               WebClient.Builder webClientBuilder) {
        this.telegramClient = telegramClient;
        this.botToken = props.token();
        this.webClient = webClientBuilder.build();

        if (botToken == null || botToken.isBlank()) {
            throw new IllegalStateException("bot.token is empty");
        }
    }

    private static String extractFilename(String filePath) {
        int idx = filePath.lastIndexOf('/');
        return (idx >= 0 && idx + 1 < filePath.length()) ? filePath.substring(idx + 1) : filePath;
    }

    private static String extractSuffix(String filename) {
        int dot = filename.lastIndexOf('.');
        if (dot >= 0 && dot + 1 < filename.length()) {
            return filename.substring(dot);
        }
        return ".bin";
    }

    public Resource downloadAsResource(String fileId) throws TelegramApiException {
        GetFile method = GetFile.builder().fileId(fileId).build();
        File tgFile = telegramClient.execute(method);

        String filePath = tgFile.getFilePath();
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalStateException("Telegram returned empty file_path for fileId=" + fileId);
        }

        String url = "https://api.telegram.org/file/bot" + botToken + "/" + filePath;

        String filename = extractFilename(filePath);
        String suffix = extractSuffix(filename);

        Path tmp;
        try {
            tmp = Files.createTempFile("tg-", suffix);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to create temp file", e);
        }

        try {
            Mono<Void> writeMono = webClient.get()
                    .uri(url)
                    .accept(MediaType.APPLICATION_OCTET_STREAM)
                    .retrieve()
                    .bodyToFlux(DataBuffer.class)
                    .as(data -> DataBufferUtils.write(
                            data,
                            tmp,
                            StandardOpenOption.WRITE,
                            StandardOpenOption.TRUNCATE_EXISTING
                    ))
                    .then();

            writeMono.block();

            return new DeletingTempFileResource(tmp, filename);
        } catch (Exception e) {
            try {
                Files.deleteIfExists(tmp);
            } catch (IOException ignored) {
                // ignored
            }
            throw e;
        }
    }

    private static final class DeletingTempFileResource extends AbstractResource {

        private final Path path;
        private final String filename;

        private DeletingTempFileResource(Path path, String filename) {
            this.path = path;
            this.filename = filename;
        }

        @Override
        public @NotNull String getDescription() {
            return "Temp file resource: " + path.toAbsolutePath();
        }

        @Override
        public @NotNull InputStream getInputStream() throws IOException {
            InputStream in = Files.newInputStream(path, StandardOpenOption.READ);
            return new FilterInputStream(in) {
                @Override
                public void close() throws IOException {
                    IOException first = null;
                    try {
                        super.close();
                    } catch (IOException e) {
                        first = e;
                    }

                    try {
                        Files.deleteIfExists(path);
                    } catch (IOException e) {
                        if (first == null) first = e;
                    }

                    if (first != null) throw first;
                }
            };
        }

        @Override
        public boolean exists() {
            return Files.exists(path);
        }

        @Override
        public long contentLength() throws IOException {
            return Files.size(path);
        }

        @Override
        public @NotNull String getFilename() {
            return filename;
        }
    }
}
