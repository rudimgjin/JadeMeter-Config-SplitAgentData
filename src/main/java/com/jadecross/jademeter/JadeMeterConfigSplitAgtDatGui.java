package com.jadecross.jademeter;

import org.apache.jmeter.config.gui.AbstractConfigGui;
import org.apache.jmeter.testelement.TestElement;
import javax.swing.*;
import java.awt.*;

public class JadeMeterConfigSplitAgtDatGui extends AbstractConfigGui {
    private JadeMeterConfigSplitAgtDat panel;

    public JadeMeterConfigSplitAgtDatGui() {
        init();
    }

    @Override
    public String getStaticLabel() {
        // [수정 완료] JMeter 트리 메뉴에 표시되는 이름
        return "JadeMeter - SplitAgentData";
    }

    @Override
    public String getLabelResource() {
        return "";
    }

    @Override
    public TestElement createTestElement() {
        TestElement el = new org.apache.jmeter.config.ConfigTestElement();
        modifyTestElement(el);
        return el;
    }

    @Override
    public void modifyTestElement(TestElement element) {
        super.configureTestElement(element);
    }

    @Override
    public void configure(TestElement element) {
        super.configure(element);
    }

    private void init() {
        setLayout(new BorderLayout(0, 5));
        setBorder(makeBorder());

        // 상단 패널을 구성합니다. (제목 + 필수 지침)
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));

        // 1. JMeter 표준 Title Panel을 추가합니다.
        topPanel.add(makeTitlePanel());

        // 2. 필수 지침 ("Requires a Header Row/Line")만 포함된 설명 패널을 추가합니다.
        JPanel instructionPanel = new JPanel(new BorderLayout());
        JTextArea instructionArea = new JTextArea(
                "Requires a Header Row/Line)"
        );
        instructionArea.setWrapStyleWord(true);
        instructionArea.setLineWrap(true);
        instructionArea.setEditable(false);
        instructionArea.setBackground(this.getBackground());
        instructionArea.setForeground(Color.BLUE); // 중요 지침 강조
        instructionPanel.add(instructionArea, BorderLayout.CENTER);

        topPanel.add(instructionPanel);

        add(topPanel, BorderLayout.NORTH);

        // 실제 기능 구현 패널을 중앙에 추가합니다.
        panel = new JadeMeterConfigSplitAgtDat();
        add(panel, BorderLayout.CENTER);
    }

    @Override
    public void clearGui() {
        super.clearGui();
    }
}