package juego.entidades;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Random;

// Pez kawaii que reemplaza la moneda basica.
public class Moneda extends EntidadJuego {
    private final Random aleatorio = new Random();
    protected double faseFlotacion;

    public Moneda(int anchoPanel, int altoPanel, int tamano) {
        super(0, 0, tamano, tamano);
        this.faseFlotacion = Math.random() * Math.PI * 2;
        reposicionar(anchoPanel, altoPanel);
    }

    @Override
    public void dibujar(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        faseFlotacion += 0.07;
        dibujarPez(g2, x, y + (int)(Math.sin(faseFlotacion) * 3.0), ancho, alto,
                   new Color(255, 175, 55), new Color(255, 140, 60));
        g2.dispose();
    }

    protected void dibujarPez(Graphics2D g2, int px, int py, int w, int h,
                               Color colorCuerpo, Color colorCola) {
        // Sombra
        g2.setColor(new Color(0, 0, 0, 35));
        g2.fillOval(px + w / 6, py + h - 3, w * 2 / 3, 5);

        // Cola triangular
        int[] colaX = { px, px + w / 5, px + w / 5 };
        int[] colaY = { py + h / 2, py + 2, py + h - 2 };
        g2.setColor(colorCola);
        g2.fillPolygon(colaX, colaY, 3);
        g2.setColor(colorCola.darker());
        g2.setStroke(new BasicStroke(1f));
        g2.drawPolygon(colaX, colaY, 3);

        // Cuerpo oval
        g2.setColor(colorCuerpo);
        g2.fillOval(px + w / 6, py + h / 6, w * 4 / 5, h * 2 / 3);

        // Escama decorativa
        g2.setColor(new Color(255, 230, 130, 150));
        g2.fillArc(px + w / 3, py + h / 4, w / 3, h / 3, 0, 180);

        // Aleta dorsal
        int[] aletaX = { px + w / 2, px + w * 2 / 3, px + w * 3 / 4 };
        int[] aletaY = { py + h / 6, py - h / 8, py + h / 6 };
        g2.setColor(colorCola);
        g2.fillPolygon(aletaX, aletaY, 3);

        // Borde cuerpo
        g2.setColor(colorCola.darker());
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawOval(px + w / 6, py + h / 6, w * 4 / 5, h * 2 / 3);

        // Ojo kawaii
        int ojoX = px + w * 4 / 5 - 3;
        int ojoY = py + h / 3;
        g2.setColor(new Color(25, 15, 8));
        g2.fillOval(ojoX, ojoY, 7, 7);
        g2.setColor(Color.WHITE);
        g2.fillOval(ojoX + 1, ojoY + 1, 3, 3);
        // Reflejo extra kawaii
        g2.setColor(new Color(255, 255, 255, 180));
        g2.fillOval(ojoX + 4, ojoY + 4, 2, 2);

        // Burbujas
        g2.setColor(new Color(190, 235, 255, 170));
        g2.fillOval(px + w - 2, py, 5, 5);
        g2.setColor(new Color(210, 245, 255, 110));
        g2.fillOval(px + w + 2, py + 7, 3, 3);

        // Destello
        double brillo = Math.abs(Math.sin(faseFlotacion * 1.3));
        if (brillo > 0.75) {
            g2.setColor(new Color(255, 255, 200, (int)(brillo * 180)));
            g2.setStroke(new BasicStroke(1.2f));
            int sx = px + w - 5; int sy = py + 3;
            g2.drawLine(sx, sy - 4, sx, sy + 4);
            g2.drawLine(sx - 4, sy, sx + 4, sy);
        }
    }

    public void reposicionar(int anchoPanel, int altoPanel) {
        int maxX = Math.max(0, anchoPanel - ancho);
        int maxY = Math.max(0, altoPanel - alto);
        x = aleatorio.nextInt(maxX + 1);
        y = aleatorio.nextInt(maxY + 1);
    }

    @Override
    public int getPuntos() { return 1; }
    public void aplicarEfecto(Jugador jugador) {}
}
