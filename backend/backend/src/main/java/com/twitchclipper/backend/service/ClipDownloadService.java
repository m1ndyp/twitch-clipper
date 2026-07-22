package com.twitchclipper.backend.service;

import com.twitchclipper.backend.model.Clip;
import com.twitchclipper.backend.repository.ClipRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;

@Service
public class ClipDownloadService {
    @Autowired
    private ClipRepository clipRepository;

    @Value("${app.storage.root-dir}")
    private String rootDir;

    public void generateClip(Clip clip, String vodUrl) {
        try {
            String clipsDir = rootDir + "/clips/";
            new File(clipsDir).mkdirs();
            int startSeconds = Math.max(0, clip.getTimeStampSeconds() - 10);
            int endSeconds = startSeconds + clip.getDurationSeconds();
            String section = "*" + startSeconds + "-" + endSeconds;

            String filename = "clip_" + clip.getId() + ".mp4";
            String outputPath = clipsDir + filename;

            ProcessBuilder pb = new ProcessBuilder(
                    "yt-dlp",
                    "--download-sections", section,
                    "-o", outputPath,
                    vodUrl
            );
            pb.redirectErrorStream(true);
            Process process = pb.start();

            InputStreamReader inputReader = new InputStreamReader(process.getInputStream());
            StringBuilder currentLine = new StringBuilder();
            int ch;

            while((ch = inputReader.read()) != -1){
                char c = (char)ch;
                if(c == '\r' || c == '\n'){
                    String line = currentLine.toString();
                    if(!line.isBlank()) System.out.println(line);
                    currentLine.setLength(0);
                } else {
                    currentLine.append(c);
                }
            }

            int exitCode = process.waitFor();
            if(exitCode != 0) throw new RuntimeException("yt-dlp failed with exit code; " + exitCode);

            File outputFile = new File(outputPath);
            clip.setFileName(filename);
            clip.setFilePath(outputPath);
            clip.setFileSizeBytes(outputFile.length());
            clip.setStatus("Ready");
            clipRepository.save(clip);
        }  catch (Exception e) {
        clip.setStatus("FAILED");
        clipRepository.save(clip);
        throw new RuntimeException("Failed to generate clip: " + e.getMessage());
    }
    }
}
