package juego.entidades;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

// Gato vectorial con orientacion, animacion y estado de turbo.
public class Jugador extends EntidadJuego {
    private String nombre;
    private int velocidad;
    private int velocidadBase;
    private int framesTurboRestantes;
    private Color colorCuerpo;
    private Color colorBorde;
    private Color colorDetalle;
    private double faseAnimacion;
    private int direccionX;
    private int direccionY;

    public Jugador(int x, int y, int ancho, int alto, int velocidad) {
        this("Gato", x, y, ancho, alto, velocidad, Color.CYAN, Color.WHITE, Color.RED);
    }

    public Jugador(int x, int y, int ancho, int alto, int velocidad, Color colorCuerpo, Color colorBorde, Color colorDetalle) {
        this("Gato", x, y, ancho, alto, velocidad, colorCuerpo, colorBorde, colorDetalle);
    }

    public Jugador(String nombre, int x, int y, int ancho, int alto, int velocidad, Color colorCuerpo, Color colorBorde, Color colorDetalle) {
        super(x, y, ancho, alto);
        this.nombre = nombre;
        this.velocidad = velocidad;
        this.velocidadBase = velocidad;
        this.framesTurboRestantes = 0;
        this.colorCuerpo = colorCuerpo;
        this.colorBorde = colorBorde;
        this.colorDetalle = colorDetalle;
        this.faseAnimacion = 0.0;
        this.direccionX = 1;
        this.direccionY = 0;
    }

    public void mover(int dx, int dy) {
        x += dx;
        y += dy;
    }

    @Override
    public void dibujar(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Animacion de rebote al trotar
        int rebote = (int) Math.round(Math.abs(Math.sin(faseAnimacion)) * 2.5);
        int colaOscilacion = (int) Math.round(Math.sin(faseAnimacion * 0.7) * 5.0);
        int inclinacionX = direccionX * Math.max(2, ancho / 10);
        int inclinacionY = direccionY * Math.max(1, alto / 12);

        // Dimensiones base del gato
        int cuerpoAncho = Math.max(18, (int)(ancho * 0.65));
        int cuerpoAlto  = Math.max(14, (int)(alto  * 0.38));
        int cabezaTam   = Math.max(14, (int)(ancho * 0.52));
        int orejaTam    = Math.max(5,  cabezaTam / 4);

        // Posiciones
        int cuerpoX = x + (ancho - cuerpoAncho) / 2 + inclinacionX;
        int cuerpoY = y + alto - cuerpoAlto - 4 - rebote;
        int cabezaX = cuerpoX + cuerpoAncho / 2 - cabezaTam / 2 + direccionX * Math.max(2, cuerpoAncho / 6);
        int cabezaY = cuerpoY - cabezaTam + 4 + inclinacionY;

        // Sombra
        g2.setColor(new Color(0, 0, 0, 50));
        g2.fillOval(x + ancho / 4, y + alto - 4, ancho / 2, 6);

        // Cola que oscila
        int colaBaseX = cuerpoX + (direccionX >= 0 ? 0 : cuerpoAncho);
        int colaBaseY = cuerpoY + cuerpoAlto / 2;
        int colaCtrlX = colaBaseX - direccionX * Math.max(10, cuerpoAncho / 2);
        int colaCtrlY = colaBaseY - Math.max(10, cuerpoAlto) + colaOscilacion;
        int colaTipX  = colaCtrlX - direccionX * Math.max(6, cuerpoAncho / 3);
        int colaTipY  = colaCtrlY - Math.max(8, cuerpoAlto / 2);

        g2.setColor(colorDetalle);
        g2.setStroke(new java.awt.BasicStroke(3f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
        g2.drawLine(colaBaseX, colaBaseY, colaCtrlX, colaCtrlY);
        g2.setStroke(new java.awt.BasicStroke(2.5f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
        g2.drawLine(colaCtrlX, colaCtrlY, colaTipX, colaTipY);
        // Punta de la cola
        g2.setColor(colorCuerpo);
        g2.fillOval(colaTipX - 3, colaTipY - 3, 7, 7);

        // Cuerpo ovalado
        g2.setColor(colorCuerpo);
        g2.fillOval(cuerpoX, cuerpoY, cuerpoAncho, cuerpoAlto + 4);
        // Mancha en el lomo
        g2.setColor(colorDetalle);
        g2.fillOval(cuerpoX + cuerpoAncho / 4, cuerpoY + 2, cuerpoAncho / 2, (int)(cuerpoAlto * 0.55));
        g2.setStroke(new java.awt.BasicStroke(1.5f));
        g2.setColor(colorBorde);
        g2.drawOval(cuerpoX, cuerpoY, cuerpoAncho, cuerpoAlto + 4);

        // Cuatro patas
        int pataAncho = Math.max(4, cuerpoAncho / 6);
        int pataAlto  = Math.max(5, (int)(alto * 0.18));
        int pataY     = cuerpoY + cuerpoAlto + 2;
        int sep = (int)(Math.sin(faseAnimacion) * 2);

        g2.setColor(colorCuerpo);
        g2.fillRoundRect(cuerpoX + cuerpoAncho / 5 - sep, pataY, pataAncho, pataAlto, 4, 4);
        g2.fillRoundRect(cuerpoX + cuerpoAncho * 2 / 5 + sep, pataY, pataAncho, pataAlto, 4, 4);
        g2.fillRoundRect(cuerpoX + cuerpoAncho * 3 / 5 - sep, pataY, pataAncho, pataAlto, 4, 4);
        g2.fillRoundRect(cuerpoX + cuerpoAncho * 4 / 5 + sep, pataY, pataAncho, pataAlto, 4, 4);
        g2.setColor(colorBorde);
        g2.drawRoundRect(cuerpoX + cuerpoAncho / 5 - sep, pataY, pataAncho, pataAlto, 4, 4);
        g2.drawRoundRect(cuerpoX + cuerpoAncho * 2 / 5 + sep, pataY, pataAncho, pataAlto, 4, 4);
        g2.drawRoundRect(cuerpoX + cuerpoAncho * 3 / 5 - sep, pataY, pataAncho, pataAlto, 4, 4);
        g2.drawRoundRect(cuerpoX + cuerpoAncho * 4 / 5 + sep, pataY, pataAncho, pataAlto, 4, 4);

        // Cabeza
        g2.setColor(colorCuerpo);
        g2.fillOval(cabezaX, cabezaY, cabezaTam, cabezaTam);

        // Oreja izquierda
        int[] oxI = { cabezaX + cabezaTam / 6, cabezaX + cabezaTam / 3, cabezaX };
        int[] oyI = { cabezaY, cabezaY - orejaTam * 2, cabezaY - orejaTam };
        g2.setColor(colorCuerpo);
        g2.fillPolygon(oxI, oyI, 3);
        g2.setColor(colorBorde);
        g2.drawPolygon(oxI, oyI, 3);
        g2.setColor(colorDetalle);
        int[] oxIi = { cabezaX + cabezaTam / 6 + 1, cabezaX + cabezaTam / 3 - 1, cabezaX + 2 };
        int[] oyIi = { cabezaY - 1, cabezaY - orejaTam * 2 + 2, cabezaY - orejaTam + 1 };
        g2.fillPolygon(oxIi, oyIi, 3);

        // Oreja derecha
        int[] oxD = { cabezaX + cabezaTam * 2 / 3, cabezaX + cabezaTam * 5 / 6, cabezaX + cabezaTam };
        int[] oyD = { cabezaY - orejaTam * 2, cabezaY, cabezaY - orejaTam };
        g2.setColor(colorCuerpo);
        g2.fillPolygon(oxD, oyD, 3);
        g2.setColor(colorBorde);
        g2.drawPolygon(oxD, oyD, 3);
        g2.setColor(colorDetalle);
        int[] oxDi = { cabezaX + cabezaTam * 2 / 3 + 1, cabezaX + cabezaTam * 5 / 6 - 1, cabezaX + cabezaTam - 2 };
        int[] oyDi = { cabezaY - orejaTam * 2 + 2, cabezaY - 1, cabezaY - orejaTam + 1 };
        g2.fillPolygon(oxDi, oyDi, 3);

        // Borde cabeza
        g2.setColor(colorBorde);
        g2.setStroke(new java.awt.BasicStroke(1.5f));
        g2.drawOval(cabezaX, cabezaY, cabezaTam, cabezaTam);

        // Cara
        int centroCaraX = cabezaX + cabezaTam / 2 + direccionX * Math.max(1, cabezaTam / 5);
        int centroCaraY = cabezaY + cabezaTam / 2 + direccionY * Math.max(1, cabezaTam / 6);

        // Ojos (con parpadeo ocasional)
        boolean parpadeo = ((int)(faseAnimacion * 10) % 600 < 8);
        int ojoDist = Math.max(3, cabezaTam / 5);
        if (parpadeo) {
            g2.setColor(new Color(30, 20, 10));
            g2.setStroke(new java.awt.BasicStroke(2f));
            g2.drawLine(centroCaraX - ojoDist - 2, centroCaraY - 1, centroCaraX - ojoDist + 2, centroCaraY - 1);
            g2.drawLine(centroCaraX + ojoDist - 2, centroCaraY - 1, centroCaraX + ojoDist + 2, centroCaraY - 1);
        } else {
            g2.setColor(new Color(20, 20, 20));
            g2.fillOval(centroCaraX - ojoDist - 2, centroCaraY - 2, 5, 5);
            g2.fillOval(centroCaraX + ojoDist - 2, centroCaraY - 2, 5, 5);
            g2.setColor(Color.WHITE);
            g2.fillOval(centroCaraX - ojoDist, centroCaraY - 2, 2, 2);
            g2.fillOval(centroCaraX + ojoDist, centroCaraY - 2, 2, 2);
        }

        // Nariz
        int nX = centroCaraX;
        int nY = centroCaraY + Math.max(2, cabezaTam / 6);
        g2.setColor(new Color(255, 120, 130));
        int[] nxP = { nX - 2, nX + 2, nX };
        int[] nyP = { nY, nY, nY + 2 };
        g2.fillPolygon(nxP, nyP, 3);

        // Bigotes
        g2.setColor(new Color(255, 255, 255, 200));
        g2.setStroke(new java.awt.BasicStroke(1.0f));
        g2.drawLine(nX - 1, nY + 1, nX - Math.max(8, cabezaTam / 3), nY - 1);
        g2.drawLine(nX - 1, nY + 2, nX - Math.max(8, cabezaTam / 3), nY + 3);
        g2.drawLine(nX + 1, nY + 1, nX + Math.max(8, cabezaTam / 3), nY - 1);
        g2.drawLine(nX + 1, nY + 2, nX + Math.max(8, cabezaTam / 3), nY + 3);

        // Efecto turbo: halo dorado
        if (framesTurboRestantes > 0) {
            int alpha = Math.min(180, framesTurboRestantes * 6);
            g2.setColor(new Color(255, 200, 50, alpha));
            g2.setStroke(new java.awt.BasicStroke(2.5f));
            g2.drawOval(cuerpoX - 4, cuerpoY - 4, cuerpoAncho + 8, cuerpoAlto + 14);
            g2.setColor(new Color(255, 240, 100, alpha / 2));
            for (int i = 0; i < 3; i++) {
                int lx = cuerpoX - 6 - i * 4;
                int ly = cuerpoY + cuerpoAlto / 4 + i * (cuerpoAlto / 4);
                g2.drawLine(lx, ly, lx - Math.max(4, cuerpoAncho / 5), ly);
            }
        }

        g2.dispose();
    }

    public void activarTurbo(int velocidadExtra, int duracionFrames) {
        velocidad = velocidadBase + velocidadExtra;
        framesTurboRestantes = duracionFrames;
    }

    public void actualizarEstado() {
        if (framesTurboRestantes > 0) {
            framesTurboRestantes--;
            if (framesTurboRestantes == 0) {
                velocidad = velocidadBase;
            }
        }
    }

    public boolean tieneTurboActivo() { return framesTurboRestantes > 0; }
    public int getFramesTurboRestantes() { return framesTurboRestantes; }
    public int getVelocidadBase() { return velocidadBase; }
    public int setVelocidadBase(int velocidadBase) { this.velocidadBase = velocidadBase; return velocidadBase; }
    public int getVelocidad() { return velocidad; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setVelocidad(int velocidad) { this.velocidad = velocidad; }

    public void actualizarAnimacion(int dx, int dy) {
        int actividad = Math.abs(dx) + Math.abs(dy);
        if (actividad > 0) {
            faseAnimacion += 0.35;
            if (Math.abs(dx) >= Math.abs(dy)) {
                direccionX = dx > 0 ? 1 : -1;
                direccionY = dy == 0 ? 0 : (dy > 0 ? 1 : -1);
            } else {
                direccionY = dy > 0 ? 1 : -1;
                direccionX = dx == 0 ? 0 : (dx > 0 ? 1 : -1);
            }
        } else {
            faseAnimacion += 0.06;
        }
    }
}
