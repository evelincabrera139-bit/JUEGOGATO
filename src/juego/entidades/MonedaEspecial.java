package juego.entidades;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

// Pez especial kawaii (atun dorado con corona) de mayor valor.
public class MonedaEspecial extends Moneda {
    private boolean activa;
    private int framesRestantes;
    private double faseAura;

    public MonedaEspecial(int tamano) {
        super(0, 0, tamano);
        this.activa = false;
        this.framesRestantes = 0;
        this.faseAura = 0;
        desactivar();
    }

    public void activar(int x, int y, int duracionFrames) {
        setX(x); setY(y);
        this.framesRestantes = duracionFrames;
        this.activa = true;
    }

    public void actualizar() {
        if (activa && framesRestantes > 0) {
            framesRestantes--;
            faseAura += 0.12;
            if (framesRestantes <= 0) desactivar();
        }
    }

    public void desactivar() {
        activa = false; framesRestantes = 0;
        setX(-100); setY(-100);
    }

    public boolean estaActiva() { return activa; }

    @Override
    public int getPuntos() { return 3; }

    @Override
    public void dibujar(Graphics g) {
        if (!activa) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        faseFlotacion += 0.09;
        faseAura += 0.10;
        int flotacion = (int)(Math.sin(faseFlotacion) * 4.0);
        int px = x; int py = y + flotacion;
        int w = ancho; int h = alto;

        // Aura pulsante rosada/dorada alrededor del pez
        float pulso = (float)(0.55 + Math.abs(Math.sin(faseAura)) * 0.45);
        int auraSize = (int)(w * 1.6 * pulso);
        int auraOff  = (w - auraSize) / 2;
        g2.setColor(new Color(255, 180, 255, 55));
        g2.fillOval(px + auraOff - 4, py + auraOff - 4, auraSize + 8, auraSize + 8);
        g2.setColor(new Color(255, 220, 80, 40));
        g2.fillOval(px + auraOff, py + auraOff, auraSize, auraSize);

        // Rayos giratorios
        g2.setColor(new Color(255, 230, 80, 120));
        g2.setStroke(new BasicStroke(1.5f));
        int cx = px + w / 2; int cy = py + h / 2;
        for (int i = 0; i < 8; i++) {
            double ang = Math.toRadians(faseAura * 30 + i * 45);
            int r1 = w / 2 + 6; int r2 = w / 2 + 14;
            g2.drawLine(cx + (int)(r1 * Math.cos(ang)), cy + (int)(r1 * Math.sin(ang)),
                        cx + (int)(r2 * Math.cos(ang)), cy + (int)(r2 * Math.sin(ang)));
        }

        // Dibujar el pez base con colores especiales (magenta/rosa)
        dibujarPez(g2, px, py, w, h, new Color(255, 110, 200), new Color(220, 60, 160));

        // Corona kawaii encima del pez
        dibujarCorona(g2, px + w / 2, py - 2, w / 3);

        // Corazoncitos flotantes
        double t = faseFlotacion;
        dibujarCorazon(g2, px + w + 4, py - 2 + (int)(Math.sin(t) * 3), 7,
                       new Color(255, 100, 150, 200));
        dibujarCorazon(g2, px - 8,     py + h/3 + (int)(Math.sin(t + 1) * 3), 5,
                       new Color(255, 160, 200, 160));

        g2.dispose();
    }

    private void dibujarCorona(Graphics2D g2, int cx, int topY, int tam) {
        // Corona dorada de 3 puntas
        int baseY = topY + tam;
        int[] coronaX = { cx - tam, cx - tam/3, cx, cx + tam/3, cx + tam,
                          cx + tam, cx - tam };
        int[] coronaY = { baseY, topY + tam/2, topY, topY + tam/2, baseY,
                          baseY + tam/2, baseY + tam/2 };
        g2.setColor(new Color(255, 215, 0));
        g2.fillPolygon(coronaX, coronaY, 7);
        g2.setColor(new Color(200, 150, 0));
        g2.setStroke(new BasicStroke(1f));
        g2.drawPolygon(coronaX, coronaY, 7);
        // Joya central
        g2.setColor(new Color(255, 80, 120));
        g2.fillOval(cx - 3, topY + 1, 6, 6);
        g2.setColor(Color.WHITE);
        g2.fillOval(cx - 1, topY + 2, 2, 2);
    }

    private void dibujarCorazon(Graphics2D g2, int cx, int cy, int tam, Color color) {
        g2.setColor(color);
        g2.fillOval(cx - tam, cy - tam/2, tam, tam);
        g2.fillOval(cx,       cy - tam/2, tam, tam);
        int[] hx = { cx - tam, cx + tam, cx };
        int[] hy = { cy,       cy,       cy + tam };
        g2.fillPolygon(hx, hy, 3);
    }
}
