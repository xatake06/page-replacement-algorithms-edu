package client;

import protocol.ReplacementResult;
import protocol.StepSnapshot;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class FileManager {

    public record InputData(String algorithm, String sequence, String frames, String extra) {}

    public InputData loadInput(File file) throws IOException {
        List<String> lines = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
        if (lines.size() < 3) {
            throw new IllegalArgumentException("Файл должен содержать минимум 3 строки: алгоритм, последовательность, кадры.");
        }

        String algo = lines.get(0).trim();
        if (!"LRU".equalsIgnoreCase(algo) && !"Clock".equalsIgnoreCase(algo)) {
            throw new IllegalArgumentException("Первая строка должна быть LRU или Clock.");
        }
        String normalizedAlgo = "LRU".equalsIgnoreCase(algo) ? "LRU" : "Clock";

        String seq = lines.get(1).trim();
        String frames = lines.get(2).trim();
        String extra = lines.size() >= 4 ? lines.get(3).trim() : "";

        return new InputData(normalizedAlgo, seq, frames, extra);
    }

    public void saveResult(File file, ReplacementResult result) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("Алгоритм: " + result.algorithmName());
        lines.add("Всего страничных прерываний: " + result.totalPageFaults());
        lines.add("");

        for (StepSnapshot step : result.steps()) {
            String status = step.pageFault() ? "Промах (прерывание)" : "Попадание";
            lines.add("Шаг " + step.stepCount() + ": страница " + step.page() + " -> " + step.frames() + " — " + status);
        }

        Files.write(file.toPath(), lines, StandardCharsets.UTF_8);
    }
}
