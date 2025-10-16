package com.jadecross.jademeter;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class JadeMeterConfigSplitAgtDat extends JPanel {
    // Data Divide UI
    private final JTextField dataFilePathField;
    private final JButton browseButton;
    private final JButton divideButton;

    // Controller IP 입력 필드
    private final JTextField controllerIpField;

    // Agent IP 목록을 담을 동적 패널
    private final JPanel agentListPanel;
    private final List<JTextField> agentIpFields = new ArrayList<>(); // 동적 IP 필드 목록

    // JMeter 경로 출력 전용 필드
    private final JTextField jmeterPathOutputField;
    private final JButton copyButton;

    // Log Area
    private final JTextArea logArea;

    public JadeMeterConfigSplitAgtDat() {
        setLayout(new BorderLayout(5, 5));

        // ------------------ Data Split Input Panel (North) ------------------
        JPanel mainInputPanel = new JPanel(new BorderLayout(5, 5));
        mainInputPanel.setBorder(BorderFactory.createTitledBorder("Data Splitter for Agent (Requires a Header Row/Line)"));

        JPanel inputFieldsPanel = new JPanel();
        inputFieldsPanel.setLayout(new BoxLayout(inputFieldsPanel, BoxLayout.Y_AXIS));

        // --- 1. File Path Input & Browse Button ---
        JPanel fileInputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        fileInputPanel.add(new JLabel("Data File Path:"));
        dataFilePathField = new JTextField(30);
        fileInputPanel.add(dataFilePathField);
        browseButton = new JButton("Browse...");
        fileInputPanel.add(browseButton);
        inputFieldsPanel.add(fileInputPanel);

        // --- 2. Controller IP Input ---
        JPanel controllerInputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controllerInputPanel.add(new JLabel("Controller IP:"));
        controllerIpField = new JTextField("", 20); // 기본값 없음
        controllerInputPanel.add(controllerIpField);
        inputFieldsPanel.add(controllerInputPanel);

        // --- 3. Dynamic Agent List Panel ---
        JPanel agentMasterPanel = new JPanel(new BorderLayout());
        agentMasterPanel.setBorder(BorderFactory.createTitledBorder("Remote Agent IPs"));

        agentListPanel = new JPanel();
        agentListPanel.setLayout(new BoxLayout(agentListPanel, BoxLayout.Y_AXIS));
        JScrollPane agentScrollPane = new JScrollPane(agentListPanel);
        agentScrollPane.setPreferredSize(new Dimension(400, 150));
        agentMasterPanel.add(agentScrollPane, BorderLayout.CENTER);

        // --- 4. Add Agent Button ---
        JButton addAgentButton = new JButton("Add Agent");
        JPanel agentButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        agentButtonPanel.add(addAgentButton);
        agentMasterPanel.add(agentButtonPanel, BorderLayout.SOUTH);

        mainInputPanel.add(inputFieldsPanel, BorderLayout.NORTH);
        mainInputPanel.add(agentMasterPanel, BorderLayout.CENTER);

        // --- 5. Divide Button and JMeter Path Output ---
        JPanel divideControlPanel = new JPanel(new BorderLayout());

        // Divide Button
        divideButton = new JButton("Split Data");

        // Copy Button
        copyButton = new JButton("Copy");
        copyButton.setEnabled(false);

        // JMeter Path Output Field
        jmeterPathOutputField = new JTextField("Path to the split JMeter data will appear here.", 45);
        jmeterPathOutputField.setEditable(false);
        jmeterPathOutputField.setBackground(Color.LIGHT_GRAY);
        // 💡 초기 텍스트 색상을 파란색으로 설정
        jmeterPathOutputField.setForeground(Color.BLUE);


        // 버튼과 출력 필드를 동일한 평행 라인에 배치
        JPanel outputAndButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        outputAndButtonPanel.add(divideButton);
        outputAndButtonPanel.add(jmeterPathOutputField);
        outputAndButtonPanel.add(copyButton); // Copy 버튼 추가

        divideControlPanel.add(new JLabel("JMeter Filename (Copy Below):"), BorderLayout.NORTH);
        divideControlPanel.add(outputAndButtonPanel, BorderLayout.CENTER);

        mainInputPanel.add(divideControlPanel, BorderLayout.SOUTH);

        add(mainInputPanel, BorderLayout.NORTH);

        // ------------------ Log Panel (Center) ------------------
        logArea = new JTextArea(10, 40);
        logArea.setEditable(false);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);

        JScrollPane logScrollPane = new JScrollPane(logArea);
        add(logScrollPane, BorderLayout.CENTER);

        // ------------------ Listeners ------------------
        divideButton.addActionListener(e -> {
            divideButton.setText("Splitting...");
            divideButton.setEnabled(false);
            copyButton.setEnabled(false);
            logArea.setText("");
            jmeterPathOutputField.setText("Calculating...");
            // 💡 작업 시작 시 텍스트 색상을 검은색으로 리셋
            jmeterPathOutputField.setForeground(Color.BLACK);

            new Thread(() -> performDivide()).start();
        });

        browseButton.addActionListener(e -> showFileChooser());

        addAgentButton.addActionListener(e -> addAgentField(""));

        // Copy 버튼 리스너
        copyButton.addActionListener(e -> copyToClipboard());

        // ------------------ Initial Log Message (스크롤 및 최종 메시지 설정) ------------------

        // 1. 최종 합의된 메시지를 String Builder로 구성
        StringBuilder initialLog = new StringBuilder();
        initialLog.append("###CORE FUNCTIONALITY OVERVIEW###\n");
        initialLog.append("This plugin uses the JMeter ${__machineIP()} variable to automatically split data files. By doing so, each machine reads only the portion of data corresponding to its own IP address, maximizing the efficiency of distributed load testing. After executing the Split Data button, you can directly use the generated file path.\n");
        initialLog.append("\n\n\n\n###핵심 기능 개요###\n");
        initialLog.append("이 플러그인은 JMeter의 ${__machineIP()} 변수를 사용하여 데이터 파일을 자동으로 분할합니다. ");
        initialLog.append("이를 통해 각 머신이 자신의 IP 주소에 해당하는 데이터 부분만 읽도록 하여, 분산 부하 테스트의 효율성을 극대화합니다. Split Data 버튼을 수행한 후 생성되는 File Path를 바로 사용할 수 있습니다.\n");

        // 2. JTextArea에 전체 텍스트 설정
        logArea.setText(initialLog.toString());

        // 3. 스크롤 위치를 강제로 맨 위로 이동 (가장 중요한 수정)
        logArea.setCaretPosition(0);
    }

    /**
     * 동적으로 Agent IP 입력 필드를 추가합니다.
     */
    private void addAgentField(String defaultText) {
        JTextField ipField = new JTextField(defaultText, 20);
        ipField.setMaximumSize(ipField.getPreferredSize());
        agentIpFields.add(ipField);

        JPanel agentRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        agentRow.add(new JLabel("Agent IP:"));
        agentRow.add(ipField);

        // 제거 버튼 추가
        JButton removeButton = new JButton("Remove");
        removeButton.addActionListener(e -> {
            agentIpFields.remove(ipField);
            agentListPanel.remove(agentRow);

            agentListPanel.revalidate();
            agentListPanel.repaint();
        });
        agentRow.add(removeButton);

        agentListPanel.add(agentRow);

        agentListPanel.revalidate();
        agentListPanel.repaint();
    }


    // =========================================================================
    //                            FILE CHOOSER LOGIC
    // =========================================================================

    private void showFileChooser() {
        JFileChooser fileChooser = new JFileChooser();

        String currentPath = dataFilePathField.getText().trim();
        if (!currentPath.isEmpty()) {
            File currentFile = new File(currentPath);
            if (currentFile.exists()) {
                fileChooser.setSelectedFile(currentFile);
            } else if (currentFile.getParentFile() != null && currentFile.getParentFile().exists()) {
                fileChooser.setCurrentDirectory(currentFile.getParentFile());
            }
        }

        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);

        int result = fileChooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            dataFilePathField.setText(selectedFile.getAbsolutePath());
        }
    }


    // =========================================================================
    //                         CLIPBOARD COPY LOGIC
    // =========================================================================

    private void copyToClipboard() {
        String path = jmeterPathOutputField.getText();
        if (path.isEmpty() || path.equals("JMeter Data Filename will appear here") || path.equals("Calculating...")) {
            appendLog("[Copy] ERROR: The path to copy is invalid.");
            return;
        }

        try {
            StringSelection stringSelection = new StringSelection(path);
            Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
            clipboard.setContents(stringSelection, null);
            appendLog("[Copy] SUCCESS: JMeter path has been copied to the clipboard.");
        } catch (HeadlessException e) {
            appendLog("[Copy] ERROR: Unable to access clipboard functionality.");
        }
    }


    // =========================================================================
    //                         DATA SPLIT LOGIC
    // =========================================================================

    private void performDivide() {
        String dataFilePath = dataFilePathField.getText().trim();
        String standaAgentStr = controllerIpField.getText().trim();

        if (dataFilePath.isEmpty()) {
            appendLog("[Data Split] ERROR: Please enter the Data File Path.");
            resetDivideButton();
            return;
        }
        if (standaAgentStr.isEmpty()) {
            appendLog("[Data Split] ERROR: Please enter the Controller IP.");
            resetDivideButton();
            return;
        }

        // 1. Remote Agent IP 목록 추출 및 포트/공백 제거
        List<String> remoteAgentList = agentIpFields.stream()
                .map(JTextField::getText)
                .map(String::trim)
                .map(s -> s.contains(":") ? s.substring(0, s.indexOf(':')) : s)
                .filter(s -> !s.isEmpty())
                .filter(s -> !s.startsWith("127.0.0.1"))
                .collect(Collectors.toList());

        // 2. Controller IP (Standalone) 정리 및 포트 제거
        String cleanStandaAgentStr = standaAgentStr.contains(":") ?
                standaAgentStr.substring(0, standaAgentStr.indexOf(':')) :
                standaAgentStr;

        appendLog("[Data Split] Start splitting file: " + dataFilePath);
        appendLog("[Data Split] Controller IP (Standalone): " + cleanStandaAgentStr);
        appendLog("[Data Split] Remote Agents to split: " + remoteAgentList.size());

        try {
            splitCsvFile(new File(dataFilePath), remoteAgentList, cleanStandaAgentStr);
            appendLog("[Data Split] Data split completed successfully.");

            // ======================================================================
            // JMeter CSV Data Set Config 활용 경로 출력 로직 (전용 필드에만 출력)
            // ======================================================================
            String[] fileParts = extractFileInfo(dataFilePath);
            String inDir = fileParts[0];
            String inFileBase = fileParts[1];
            String inFileExt = fileParts[2];
            String ext = inFileExt.isEmpty() ? "" : "." + inFileExt;

            // 최종 JMeter 활용 경로 구성
            String jmeterPath = inDir + inFileBase + "@${__machineIP()}" + ext;

            // 전용 필드에 출력 및 복사 버튼 활성화
            SwingUtilities.invokeLater(() -> {
                jmeterPathOutputField.setText(jmeterPath);
                copyButton.setEnabled(true);
                // 💡 최종 경로 색상을 파란색으로 설정
                jmeterPathOutputField.setForeground(Color.BLUE);
            });
            // ======================================================================

        } catch (IOException e) {
            appendLog("[Data Split] FATAL ERROR during split: " + e.getMessage());
            e.printStackTrace();
        }

        resetDivideButton();
    }

    private void resetDivideButton() {
        SwingUtilities.invokeLater(() -> {
            divideButton.setText("Split Data");
            divideButton.setEnabled(true);
        });
    }

    // =========================================================================
    //                        LOGGING & SPLITTER CORE LOGIC
    // =========================================================================

    private void appendLog(String message) {
        // 기존 appendLog는 그대로 유지하되, 맨 아래로 스크롤되지 않도록 수정 (logArea.append 사용)
        SwingUtilities.invokeLater(() -> {
            logArea.append(message + "\n");
            // logArea.setCaretPosition(logArea.getDocument().getLength()); // 맨 아래로 이동 로직 제거
        });
    }

    /**
     * CSV 파일을 N개의 파일로 분할합니다. (순수 Java 구현)
     */
    private void splitCsvFile(File inFile, List<String> remoteAgentList, String standaAgentStr) throws IOException {

        if (!inFile.exists() || inFile.isDirectory()) {
            appendLog("\t[ERROR] The file to split does not exist or is a directory: " + inFile.getName());
            return;
        }

        // 파일 정보 추출
        String[] fileParts = extractFileInfo(inFile.getAbsolutePath());
        String inDir = fileParts[0];
        String inFileBase = fileParts[1];
        String inFileExt = fileParts[2];
        String ext = inFileExt.isEmpty() ? "" : "." + inFileExt;


        // 1. 출력 파일명 리스트 생성 (원격 에이전트용) - IP만 사용
        List<String> outFilenameList = remoteAgentList.stream()
                .map(rAgentIp -> inDir + inFileBase + "@" + rAgentIp + ext)
                .collect(Collectors.toList());

        // 2. 출력 파일명 생성 (Controller IP = Standalone 에이전트용) - IP만 사용
        String outStandaFileStr = inDir + inFileBase + "@" + standaAgentStr + ext;


        // 3. 파일 라인 수 계산 및 블록 크기 정의
        long totLinesInt;
        try (Stream<String> lines = Files.lines(inFile.toPath())) {
            totLinesInt = lines.count() - 1; // -1: 헤더 라인 제외
        }

        int noOfOutfilesInt = remoteAgentList.size();
        int blkSizeInt = noOfOutfilesInt == 0 ? 0 : (int) (totLinesInt / noOfOutfilesInt);

        appendLog("\t - Total Data Rows: " + totLinesInt);
        appendLog("\t - Number of Agent Files: " + noOfOutfilesInt);
        appendLog("\t - Rows per Agent File: " + blkSizeInt);


        // 4. Writer 생성 및 헤더 쓰기
        try (BufferedReader inBufReader = Files.newBufferedReader(inFile.toPath());
             // Java 8 호환: Paths.get() 사용
             BufferedWriter outStandaBufWriter = Files.newBufferedWriter(Paths.get(outStandaFileStr))) {

            String headerStr = inBufReader.readLine();
            if (headerStr == null) {
                appendLog("\t- The file is empty: " + inFile.getName());
                return;
            }

            // 원격 에이전트 Writer 생성 및 헤더 쓰기
            List<BufferedWriter> outBufWriterList = new ArrayList<>();
            for (String outFilenameStr : outFilenameList) {
                // Java 8 호환: Paths.get() 사용
                BufferedWriter writer = Files.newBufferedWriter(Paths.get(outFilenameStr));
                writer.write(headerStr);
                writer.newLine();
                outBufWriterList.add(writer);
                appendLog("\t>> generated\t" + outFilenameStr);
            }

            // Standalone (Controller) Writer 헤더 쓰기
            outStandaBufWriter.write(headerStr);
            outStandaBufWriter.newLine();
            appendLog("\t>> generated\t" + outStandaFileStr);


            // 5. 라인별 데이터 분할 쓰기
            String line;
            int currentWriterIndex = 0;
            int linesWritten = 0;

            while ((line = inBufReader.readLine()) != null) {
                // 원격 에이전트 파일로 분할
                if (currentWriterIndex < noOfOutfilesInt) {
                    outBufWriterList.get(currentWriterIndex).write(line);
                    outBufWriterList.get(currentWriterIndex).newLine();
                }

                // Standalone 에이전트 파일로 복사 (모든 데이터 포함)
                outStandaBufWriter.write(line);
                outStandaBufWriter.newLine();

                linesWritten++;

                if (linesWritten == blkSizeInt && noOfOutfilesInt > 0) {
                    currentWriterIndex += 1;
                    linesWritten = 0;
                }
            }

            // 6. 모든 Writer 닫기
            for (BufferedWriter writer : outBufWriterList) {
                writer.close();
            }

        } catch (IOException e) {
            appendLog("[FATAL ERROR] An error occurred while processing the file: " + e.getMessage());
            throw e;
        }
    }


    /**
     * 파일 경로를 디렉토리, 파일 이름, 확장자로 분할합니다.
     */
    private String[] extractFileInfo(String filePath) {
        int lastSlashIndex = filePath.lastIndexOf(File.separator);
        if (lastSlashIndex == -1) {
            lastSlashIndex = filePath.lastIndexOf('/');
        }
        if (lastSlashIndex == -1) {
            lastSlashIndex = filePath.lastIndexOf('\\');
        }

        String directory = lastSlashIndex >= 0 ? filePath.substring(0, lastSlashIndex + 1) : "";
        String fileNameWithExtension = lastSlashIndex >= 0 ? filePath.substring(lastSlashIndex + 1) : filePath;

        int dotIndex = fileNameWithExtension.lastIndexOf('.');

        String fileName = dotIndex >= 0 ? fileNameWithExtension.substring(0, dotIndex) : fileNameWithExtension;
        String fileExtension = dotIndex >= 0 ? fileNameWithExtension.substring(dotIndex + 1) : "";

        return new String[]{directory, fileName, fileExtension};
    }
}