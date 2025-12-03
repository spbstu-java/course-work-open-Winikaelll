package org.CourseWork;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.io.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MainWindowController {
    @FXML
    private TextArea lab1Info, lab2Info, lab3Info, lab4Info;
    @FXML
    private TextArea lab1Output, lab2Output, lab3Output, lab4Output;
    @FXML
    private TextArea lab3DictionariesList, lab3Input;
    @FXML
    private TextField lab1Input, lab4InputAverageOfList, lab4InputTransformedStrings,
            lab4InputUniqueSquares, lab4InputLastElement, lab4InputSumOfEvenNumbers, lab4InputConvertedMap;

    private Process lab1Process;
    private OutputStream lab1Stdin;

    private static final Pattern CYRILLIC = Pattern.compile("\\p{IsCyrillic}");

    @FXML
    public void initialize() {
        lab1Info.setText("Лабораторная 1. Мини-игра с паттерном страртегии.");
        lab2Info.setText("Лабораторная 2. Аннотации.");
        lab3Info.setText("Лабораторная 3 - переводчик.");
        lab4Info.setText("Лабораторная 4 - Stream API.");
    }

    public void startLab1() throws IOException {
        String line = lab1Input.getText().trim() + "\n";

        if (lab1Process != null && lab1Process.isAlive()) {
            lab1Stdin.write(line.getBytes());
            lab1Stdin.flush();
            return;
        }

        startLab1Process(line);
    }

    private void startLab1Process(String firstLine) {
        new Thread(() -> {
            String javaExec = System.getProperty("java.home") + "/bin/java";
            String classpath = System.getProperty("java.class.path");

            ProcessBuilder pb = new ProcessBuilder(javaExec, "-classpath", classpath, "org.example.Main");
            try {
                lab1Process = pb.start();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            lab1Stdin = lab1Process.getOutputStream();

            new Thread(() -> {
                try (InputStream is = lab1Process.getInputStream();
                     ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

                    byte[] buf = new byte[4096];
                    int r;
                    while ((r = is.read(buf)) != -1) {
                        baos.write(buf, 0, r);
                        String decoded = decodeBest(baos.toByteArray());
                        Platform.runLater(() -> lab1Output.setText(decoded));
                    }
                } catch (IOException e) {
                }
            }).start();

            try {
                lab1Stdin.write(firstLine.getBytes(StandardCharsets.UTF_8));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            try {
                lab1Stdin.flush();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }).start();
    }

    public void startLab2() {
        runSimple("org.lab2.Main", new String[]{}, lab2Output);
    }

    public void startLab3() {
        String path = lab3DictionariesList.getText().split("\n")[0].trim();
        String userText = lab3Input.getText().split("\n")[0].trim();
        String[] args = path.isEmpty() ? new String[]{} : new String[]{path, userText};
        runSimple("org.lab3nd.Main", args, lab3Output);
    }

    public void startLab4() {
        String[] args = {
                lab4InputAverageOfList.getText(),
                lab4InputTransformedStrings.getText(),
                lab4InputUniqueSquares.getText(),
                lab4InputLastElement.getText(),
                lab4InputSumOfEvenNumbers.getText(),
                lab4InputConvertedMap.getText()
        };
        runSimple("org.lab4th.Main", args, lab4Output);
    }

    private void runSimple(String className, String[] args, TextArea outputArea) {
        Platform.runLater(() -> outputArea.setText("Запуск " + className + " ...\n"));

        new Thread(() -> {
            String javaExec = System.getProperty("java.home") + "/bin/java";
            String classpath = System.getProperty("java.class.path");

            List<String> command = new ArrayList<>();
            command.add(javaExec);
            command.add("-classpath");
            command.add(classpath);
            command.add(className);
            command.addAll(Arrays.asList(args));

            Process p = null;
            try {
                ProcessBuilder pb = new ProcessBuilder(command);
                pb.redirectErrorStream(true);
                p = pb.start();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

            try (InputStream is = p.getInputStream();
                 ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

                byte[] buf = new byte[4096];
                int r;
                while ((r = is.read(buf)) != -1) {
                    baos.write(buf, 0, r);
                }

                String output = decodeBest(baos.toByteArray());
                Platform.runLater(() -> outputArea.setText(output));
            } catch (IOException e) {
                Platform.runLater(() -> outputArea.setText("Ошибка: " + e.getMessage()));
            }
        }).start();
    }

    private String decodeBest(byte[] bytes) {
        Charset[] candidates = new Charset[]{StandardCharsets.UTF_8, Charset.forName("CP866"), Charset.forName("windows-1251")};
        String best = "";
        int bestCount = -1;
        for (Charset cs : candidates) {
            String s = new String(bytes, cs);
            int c = countCyrillic(s);
            if (c > bestCount) {
                best = s;
                bestCount = c;
            }
        }
        return best == null ? "" : best;
    }

    private int countCyrillic(String s) {
        if (s == null || s.isEmpty()) return 0;
        Matcher m = CYRILLIC.matcher(s);
        int c = 0;
        while (m.find()) c++;
        return c;
    }

    public void clearOutputForLab1() {
        lab1Output.clear();
    }

    public void clearOutputForLab2() {
        lab2Output.clear();
    }

    public void clearOutputForLab3() {
        lab3Output.clear();
    }

    public void clearOutputForLab4() {
        lab4Output.clear();
    }

    private void showError(String msg) {
        Platform.runLater(() -> {
            Alert a = new Alert(Alert.AlertType.ERROR);
            a.setContentText(msg);
            a.show();
        });
    }
}