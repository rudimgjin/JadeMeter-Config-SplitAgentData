package com.jadecross.jademeter;

import javax.swing.*;

public class StandaloneApp {

    public static void main(String[] args) {

        // Standalone 실행 시 Data Splitter GUI 실행
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                // 창 제목 변경
                JFrame frame = new JFrame("JadeMeter Data Splitter Standalone");
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                // Split 클래스를 인스턴스화
                frame.getContentPane().add(new JadeMeterConfigSplitAgtDat());
                frame.pack();
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);
            }
        });
    }
}