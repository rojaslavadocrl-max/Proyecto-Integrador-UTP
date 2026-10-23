/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vistas;

/**
 *
 * @author Cristhofer Rojas
 */
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPanel;

public class PanelRedondeado extends JPanel {

    private int radioBorde = 20;
    private Color colorFondo = Color.WHITE;

    public PanelRedondeado(int radio, Color fondo) {
        this.radioBorde = radio;
        this.colorFondo = fondo;
        setOpaque(false);
    }

    public PanelRedondeado() {
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(new Color(0, 0, 0, 10));
        g2.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, radioBorde, radioBorde);
        g2.setColor(new Color(0, 0, 0, 5));
        g2.fillRoundRect(4, 4, getWidth() - 8, getHeight() - 8, radioBorde, radioBorde);

        g2.setColor(colorFondo);
        g2.fillRoundRect(0, 0, getWidth() - 4, getHeight() - 4, radioBorde, radioBorde);
        
        g2.setColor(new Color(226, 232, 240)); 
        g2.drawRoundRect(0, 0, getWidth() - 5, getHeight() - 5, radioBorde, radioBorde);

        g2.dispose();
        super.paintComponent(g);
    }

    public void setColorFondo(Color colorFondo) {
        this.colorFondo = colorFondo;
        repaint();
    }
}