/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

/**
 *
 * @author loren
 */
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JScrollPane;
import javax.swing.plaf.basic.BasicScrollBarUI;

public class ScrollModerno extends BasicScrollBarUI {

    private static final Color COR_BARRA = new Color(102, 82, 145);
    private static final Color COR_FUNDO = new Color(240, 237, 248);

 public static void aplicar(JScrollPane scrollPane) {
    scrollPane.setBorder(null);
    javax.swing.JScrollBar barra = new javax.swing.JScrollBar(javax.swing.JScrollBar.VERTICAL);
    barra.setUnitIncrement(16);
    barra.setPreferredSize(new Dimension(8, 0));
    barra.setUI(new ScrollModerno());
    scrollPane.setVerticalScrollBar(barra);
}

    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
        g.setColor(COR_FUNDO);
        g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
    }

    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
        if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(COR_BARRA);
        g2.fillRoundRect(thumbBounds.x + 1, thumbBounds.y, thumbBounds.width - 2, thumbBounds.height, 8, 8);
        g2.dispose();
    }

    @Override
    protected JButton createDecreaseButton(int orientation) {
        return botaoZero();
    }

    @Override
    protected JButton createIncreaseButton(int orientation) {
        return botaoZero();
    }

    private JButton botaoZero() {
        JButton btn = new JButton();
        btn.setPreferredSize(new Dimension(0, 0));
        return btn;
    }
}