package juego.ui;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import javax.imageio.ImageIO;

import juego.core.ConfiguracionJuego;
import juego.core.EstadoJuego;
import juego.core.MaquinaEstadosJuego;
import juego.core.MotorJuego;
import juego.entidades.Jugador;

// Renderizador 2D kawaii: cancha, HUD y overlays con estilo felino.
public class RenderJuego {

    // Imagen del gato para el overlay de gol (cargada una sola vez).
    private BufferedImage imgGato;
    private boolean intentoCargaGato = false;

    // Paleta kawaii
    private static final Color ROSA_KAWAII    = new Color(255, 182, 220);
    private static final Color LILA_KAWAII    = new Color(200, 160, 255);
    private static final Color MENTA_KAWAII   = new Color(160, 240, 200);
    private static final Color AMARILLO_KAWAII= new Color(255, 240, 120);
    private static final Color MELON_KAWAII   = new Color(255, 200, 150);

    // Fase de animacion para elementos decorativos
    private double faseDecor = 0;

    public void dibujarEscena(Graphics g, MotorJuego motor,
                               MaquinaEstadosJuego maquinaEstados, int frameAnimacion) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        faseDecor += 0.04;

        dibujarEntornoKawaii(g2, frameAnimacion);
        dibujarCancha(g2, frameAnimacion);
        dibujarDecoracionKawaii(g2, frameAnimacion);
        dibujarAtmosfera(g2, frameAnimacion);

        motor.getBalon().dibujar(g2);
        motor.getMonedaEspecial().dibujar(g2);
        motor.getTurbo().dibujar(g2);

        for (Jugador local : motor.getLocales())  local.dibujar(g2);
        for (Jugador rival : motor.getRivales())  rival.dibujar(g2);

        dibujarEtiquetasJugadores(g2, motor);
        dibujarHUD(g2, motor);
        dibujarOverlayEstado(g2, maquinaEstados.getEstadoActual(),
                             maquinaEstados.getMensajeTemporal(), motor, frameAnimacion);
        g2.dispose();
    }

    // ── Fondo kawaii ──────────────────────────────────────────────────────────

    private void dibujarEntornoKawaii(Graphics2D g, int frameAnimacion) {
        // Gradiente de cielo pastel rosado-lila
        g.setPaint(new GradientPaint(0, 0, new Color(255, 220, 240),
                                     0, ConfiguracionJuego.ALTO_PANEL, new Color(210, 190, 255)));
        g.fillRect(0, 0, ConfiguracionJuego.ANCHO_PANEL, ConfiguracionJuego.ALTO_PANEL);

        // Nubes kawaii suaves
        dibujarNubeKawaii(g, 80  + (frameAnimacion / 4) % 1500, 30, 110, 55);
        dibujarNubeKawaii(g, 450 + (frameAnimacion / 6) % 1500, 18, 90,  45);
        dibujarNubeKawaii(g, 900 + (frameAnimacion / 5) % 1500, 40, 120, 60);
        dibujarNubeKawaii(g, 1200+ (frameAnimacion / 7) % 1500, 22, 80,  40);

        // Estrellas / destellos kawaii en el fondo
        for (int i = 0; i < 12; i++) {
            int sx = (i * 113 + 60) % (ConfiguracionJuego.ANCHO_PANEL - 60);
            int sy = (int)(20 + 30 * Math.sin(faseDecor + i));
            float alpha = (float)(0.3 + 0.3 * Math.abs(Math.sin(faseDecor * 1.3 + i)));
            g.setColor(new Color(255, 230, 80, (int)(alpha * 255)));
            dibujarEstrellita(g, sx, sy, 6);
        }

        // Franjas laterales pastel (reemplaza bordes urbanos)
        g.setColor(new Color(255, 200, 230, 160));
        g.fillRect(0, 0, 36, ConfiguracionJuego.ALTO_PANEL);
        g.fillRect(ConfiguracionJuego.ANCHO_PANEL - 36, 0, 36, ConfiguracionJuego.ALTO_PANEL);
        g.setColor(new Color(230, 180, 255, 130));
        g.fillRect(36, 0, 24, ConfiguracionJuego.ALTO_PANEL);
        g.fillRect(ConfiguracionJuego.ANCHO_PANEL - 60, 0, 24, ConfiguracionJuego.ALTO_PANEL);

        dibujarGradasKawaii(g, frameAnimacion);

        // Bordecito superior e inferior (pompones)
        g.setColor(new Color(255, 180, 220, 80));
        g.fillRect(0, ConfiguracionJuego.CAMPO_Y_MIN - 14, ConfiguracionJuego.ANCHO_PANEL, 10);
        g.fillRect(0, ConfiguracionJuego.CAMPO_Y_MAX + 4, ConfiguracionJuego.ANCHO_PANEL, 10);
    }

    private void dibujarNubeKawaii(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(new Color(255, 255, 255, 200));
        g.fillOval(x,          y + h / 3, w,      h * 2 / 3);
        g.fillOval(x + w / 4,  y,         w / 2,  h);
        g.fillOval(x + w / 2,  y + h / 5, w / 2,  h * 4 / 5);
        // Borde suave
        g.setColor(new Color(255, 220, 240, 80));
        g.setStroke(new BasicStroke(1.5f));
        g.drawOval(x + 2, y + h / 3 + 2, w - 4, h * 2 / 3 - 4);
    }

    private void dibujarEstrellita(Graphics2D g, int cx, int cy, int r) {
        g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(cx, cy - r, cx, cy + r);
        g.drawLine(cx - r, cy, cx + r, cy);
        int d = (int)(r * 0.7);
        g.drawLine(cx - d, cy - d, cx + d, cy + d);
        g.drawLine(cx + d, cy - d, cx - d, cy + d);
    }

    private void dibujarGradasKawaii(Graphics2D g, int frameAnimacion) {
        int gradasAlto = 58;
        g.setColor(new Color(220, 190, 255, 100));
        g.fillRect(60, 0, ConfiguracionJuego.ANCHO_PANEL - 120, gradasAlto);
        g.fillRect(60, ConfiguracionJuego.ALTO_PANEL - gradasAlto,
                   ConfiguracionJuego.ANCHO_PANEL - 120, gradasAlto);

        // Fans: cabezas de gatitos en las gradas
        Color[] coloresFans = {
            new Color(255, 180, 200), new Color(200, 220, 255),
            new Color(255, 230, 150), new Color(180, 255, 210)
        };
        for (int x = 72; x < ConfiguracionJuego.ANCHO_PANEL - 72; x += 34) {
            int pulso = (int)(Math.sin((frameAnimacion + x) * 0.04) * 3.0);
            Color c = coloresFans[(x / 34) % coloresFans.length];
            // Cabeza de gato miniatura en la grada
            g.setColor(c);
            g.fillOval(x, 12 + pulso, 12, 11);
            // Orejas
            int[] ox = { x + 1, x + 4, x + 3 };
            int[] oy = { 14 + pulso, 14 + pulso, 9 + pulso };
            g.fillPolygon(ox, oy, 3);
            int[] ox2 = { x + 7, x + 10, x + 9 };
            g.fillPolygon(ox2, oy, 3);
            // Ojos puntito
            g.setColor(new Color(50, 30, 30));
            g.fillOval(x + 3, 16 + pulso, 2, 2);
            g.fillOval(x + 7, 16 + pulso, 2, 2);

            // Grad abajo
            g.setColor(c.darker());
            g.fillOval(x + 8, ConfiguracionJuego.ALTO_PANEL - 26 - pulso, 12, 11);
            g.setColor(c);
            g.fillOval(x + 8, ConfiguracionJuego.ALTO_PANEL - 26 - pulso, 11, 10);
        }
    }

    // ── Cancha ────────────────────────────────────────────────────────────────

    private void dibujarCancha(Graphics2D g, int frameAnimacion) {
        // Cesped con tono mas suave/kawaii
        g.setColor(new Color(100, 200, 120));
        g.fillRect(ConfiguracionJuego.CAMPO_X_MIN - 6,
                   ConfiguracionJuego.CAMPO_Y_MIN - 6,
                   (ConfiguracionJuego.CAMPO_X_MAX - ConfiguracionJuego.CAMPO_X_MIN) + 12,
                   (ConfiguracionJuego.CAMPO_Y_MAX - ConfiguracionJuego.CAMPO_Y_MIN) + 12);

        int desplazamiento = (frameAnimacion / 2) % 80;
        for (int x = ConfiguracionJuego.CAMPO_X_MIN - desplazamiento;
             x < ConfiguracionJuego.CAMPO_X_MAX; x += 80) {
            if (((x - ConfiguracionJuego.CAMPO_X_MIN) / 80) % 2 == 0) {
                g.setColor(new Color(85, 185, 105));
                g.fillRect(x, ConfiguracionJuego.CAMPO_Y_MIN - 6, 80,
                           (ConfiguracionJuego.CAMPO_Y_MAX - ConfiguracionJuego.CAMPO_Y_MIN) + 12);
            }
        }

        // Overlay de brillo suave
        g.setPaint(new GradientPaint(
            ConfiguracionJuego.CAMPO_X_MIN, ConfiguracionJuego.CAMPO_Y_MIN,
            new Color(255, 255, 255, 30),
            ConfiguracionJuego.CAMPO_X_MAX, ConfiguracionJuego.CAMPO_Y_MAX,
            new Color(255, 255, 255, 5)));
        g.fillRoundRect(ConfiguracionJuego.CAMPO_X_MIN, ConfiguracionJuego.CAMPO_Y_MIN,
                        ConfiguracionJuego.CAMPO_X_MAX - ConfiguracionJuego.CAMPO_X_MIN,
                        ConfiguracionJuego.CAMPO_Y_MAX - ConfiguracionJuego.CAMPO_Y_MIN, 24, 24);

        // Marcas blancas con alpha mayor para verse sobre el verde pastel
        g.setColor(new Color(255, 255, 255, 210));
        g.setStroke(new BasicStroke(3f));
        g.drawRect(ConfiguracionJuego.CAMPO_X_MIN, ConfiguracionJuego.CAMPO_Y_MIN,
                   ConfiguracionJuego.CAMPO_X_MAX - ConfiguracionJuego.CAMPO_X_MIN,
                   ConfiguracionJuego.CAMPO_Y_MAX - ConfiguracionJuego.CAMPO_Y_MIN);
        g.drawLine(ConfiguracionJuego.ANCHO_PANEL / 2, ConfiguracionJuego.CAMPO_Y_MIN,
                   ConfiguracionJuego.ANCHO_PANEL / 2, ConfiguracionJuego.CAMPO_Y_MAX);
        g.drawOval(ConfiguracionJuego.ANCHO_PANEL / 2 - 56,
                   ConfiguracionJuego.ALTO_PANEL / 2 - 56, 112, 112);
        g.drawRect(ConfiguracionJuego.CAMPO_X_MIN, ConfiguracionJuego.Y_PORTERIA + 34,
                   116, ConfiguracionJuego.ALTO_PORTERIA - 68);
        g.drawRect(ConfiguracionJuego.CAMPO_X_MAX - 116, ConfiguracionJuego.Y_PORTERIA + 34,
                   116, ConfiguracionJuego.ALTO_PORTERIA - 68);
        g.drawRect(ConfiguracionJuego.CAMPO_X_MIN, ConfiguracionJuego.Y_PORTERIA + 14,
                   46, ConfiguracionJuego.ALTO_PORTERIA - 28);
        g.drawRect(ConfiguracionJuego.CAMPO_X_MAX - 46, ConfiguracionJuego.Y_PORTERIA + 14,
                   46, ConfiguracionJuego.ALTO_PORTERIA - 28);
        g.fillOval(ConfiguracionJuego.ANCHO_PANEL / 2 - 5,
                   ConfiguracionJuego.ALTO_PANEL / 2 - 5, 10, 10);

        g.setColor(new Color(255, 255, 255, 70));
        for (int y = ConfiguracionJuego.CAMPO_Y_MIN + 48;
             y < ConfiguracionJuego.CAMPO_Y_MAX; y += 72) {
            g.drawLine(ConfiguracionJuego.CAMPO_X_MIN + 18, y,
                       ConfiguracionJuego.CAMPO_X_MAX - 18, y);
        }

        // Puntitos kawaii en campo
        g.setColor(new Color(255, 255, 255, 160));
        g.fillOval(ConfiguracionJuego.ANCHO_PANEL / 2 - 3,
                   ConfiguracionJuego.ALTO_PANEL / 2 - 3, 6, 6);
        g.fillOval(ConfiguracionJuego.CAMPO_X_MIN + 92,
                   ConfiguracionJuego.ALTO_PANEL / 2 - 3, 6, 6);
        g.fillOval(ConfiguracionJuego.CAMPO_X_MAX - 98,
                   ConfiguracionJuego.ALTO_PANEL / 2 - 3, 6, 6);

        g.setColor(new Color(255, 255, 255, 90));
        g.drawArc(ConfiguracionJuego.CAMPO_X_MIN + 84,
                  ConfiguracionJuego.ALTO_PANEL / 2 - 76, 72, 152, 300, 120);
        g.drawArc(ConfiguracionJuego.CAMPO_X_MAX - 156,
                  ConfiguracionJuego.ALTO_PANEL / 2 - 76, 72, 152, 120, 120);

        dibujarPorteria(g, true);
        dibujarPorteria(g, false);
    }

    private void dibujarPorteria(Graphics2D g, boolean local) {
        int xMarco  = local ? ConfiguracionJuego.CAMPO_X_MIN - 16
                            : ConfiguracionJuego.CAMPO_X_MAX - 2;
        int yMarco  = ConfiguracionJuego.Y_PORTERIA + 10;
        int fondo   = 28;
        int anchoM  = 18;
        int altoM   = ConfiguracionJuego.ALTO_PORTERIA - 20;

        // Marco con tono rosa suave
        g.setColor(new Color(255, 230, 240));
        g.fillRect(xMarco, yMarco, anchoM, altoM);
        g.fillRect(local ? xMarco - fondo : xMarco + anchoM, yMarco, fondo, altoM);

        // Red con lineas
        g.setColor(new Color(220, 200, 220, 150));
        for (int i = 0; i < altoM; i += 14) {
            int xRed = local ? xMarco - fondo : xMarco + anchoM;
            g.drawLine(xMarco + (local ? 0 : anchoM), yMarco + i,
                       xRed + (local ? fondo : 0), yMarco + i + 6);
        }
        for (int i = 0; i <= fondo; i += 7) {
            int x2 = local ? xMarco - i : xMarco + anchoM + i;
            g.drawLine(x2, yMarco, x2, yMarco + altoM);
        }
    }

    // ── Decoracion kawaii ─────────────────────────────────────────────────────

    private void dibujarDecoracionKawaii(Graphics2D g, int frameAnimacion) {
        // Nombres de equipo kawaii
        g.setFont(new Font("Dialog", Font.BOLD, 22));
        g.setColor(new Color(220, 80, 140));
        g.drawString("GATO FC \u2665", 42, 46);
        g.setColor(new Color(100, 140, 255));
        g.drawString("LA FELINA \u2665", ConfiguracionJuego.ANCHO_PANEL - 206, 46);

        // Banderitas kawaii en las esquinas de la cancha
        dibujarBanderita(g, ConfiguracionJuego.CAMPO_X_MIN, ConfiguracionJuego.CAMPO_Y_MIN,
                         ROSA_KAWAII, frameAnimacion);
        dibujarBanderita(g, ConfiguracionJuego.CAMPO_X_MAX, ConfiguracionJuego.CAMPO_Y_MIN,
                         LILA_KAWAII, frameAnimacion + 20);
        dibujarBanderita(g, ConfiguracionJuego.CAMPO_X_MIN, ConfiguracionJuego.CAMPO_Y_MAX,
                         MENTA_KAWAII, frameAnimacion + 10);
        dibujarBanderita(g, ConfiguracionJuego.CAMPO_X_MAX, ConfiguracionJuego.CAMPO_Y_MAX,
                         AMARILLO_KAWAII, frameAnimacion + 30);

        // Huellitas de gato decorativas en el cesped
        int[] huellaX = { 200, 400, 700, 1000, 1200 };
        int[] huellaY = { 200, 350, 280, 400, 320 };
        for (int i = 0; i < huellaX.length; i++) {
            dibujarHuella(g, huellaX[i], huellaY[i],
                          new Color(255, 255, 255, 40));
        }

        // Texto decorativo inferior kawaii
        g.setFont(new Font("Dialog", Font.BOLD, 13));
        g.setColor(new Color(255, 160, 200));
        g.drawString("\u2665 Atrapa el pez \u2665", 45, ConfiguracionJuego.ALTO_PANEL - 18);
        g.setColor(new Color(160, 200, 255));
        g.drawString("\u2022 Miau miau \u2022", ConfiguracionJuego.ANCHO_PANEL - 160,
                     ConfiguracionJuego.ALTO_PANEL - 18);
    }

    private void dibujarBanderita(Graphics2D g, int x, int y, Color color, int frame) {
        int ondeo = (int)(Math.sin(frame * 0.08) * 3);
        g.setColor(color);
        g.setStroke(new BasicStroke(2f));
        g.drawLine(x, y, x, y - 18);
        int[] bx = { x, x + 14, x + 10 + ondeo };
        int[] by = { y - 18, y - 14, y - 8 };
        g.fillPolygon(bx, by, 3);
    }

    private void dibujarHuella(Graphics2D g, int cx, int cy, Color color) {
        g.setColor(color);
        // Almohadilla central
        g.fillOval(cx - 7, cy - 5, 14, 12);
        // 4 almohadillas pequeñas
        g.fillOval(cx - 9, cy - 14, 7, 7);
        g.fillOval(cx - 1, cy - 16, 7, 7);
        g.fillOval(cx + 4, cy - 11, 6, 6);
        g.fillOval(cx - 13, cy - 8, 6, 6);
    }

    private void dibujarAtmosfera(Graphics2D g, int frameAnimacion) {
        int pulso = (int)(Math.sin(frameAnimacion * 0.03) * 10.0);
        g.setPaint(new GradientPaint(
            ConfiguracionJuego.CAMPO_X_MIN, ConfiguracionJuego.CAMPO_Y_MIN,
            new Color(255, 240, 255, 0),
            ConfiguracionJuego.CAMPO_X_MIN, ConfiguracionJuego.CAMPO_Y_MAX,
            new Color(200, 180, 255, 20)));
        g.fillRect(ConfiguracionJuego.CAMPO_X_MIN, ConfiguracionJuego.CAMPO_Y_MIN,
                   ConfiguracionJuego.CAMPO_X_MAX - ConfiguracionJuego.CAMPO_X_MIN,
                   ConfiguracionJuego.CAMPO_Y_MAX - ConfiguracionJuego.CAMPO_Y_MIN);

        g.setColor(new Color(255, 240, 255, 20));
        g.fillOval(120 + pulso, 70, 260, 120);
        g.fillOval(ConfiguracionJuego.ANCHO_PANEL - 380 - pulso, 70, 260, 120);
    }

    // ── Etiquetas jugadores ───────────────────────────────────────────────────

    private void dibujarEtiquetasJugadores(Graphics2D g, MotorJuego motor) {
        g.setFont(new Font("SansSerif", Font.BOLD, 12));
        for (Jugador jugador : motor.getTodosJugadores()) {
            String nombre = jugador.getNombre();
            FontMetrics metrics = g.getFontMetrics();
            int anchoTexto = metrics.stringWidth(nombre);
            int x = jugador.getX() + jugador.getAncho() / 2 - anchoTexto / 2;
            int y = jugador.getY() - 10;
            // Pastilla kawaii rosa/lila
            g.setColor(new Color(255, 220, 240, 200));
            g.fillRoundRect(x - 7, y - 12, anchoTexto + 14, 17, 10, 10);
            g.setColor(ROSA_KAWAII);
            g.setStroke(new BasicStroke(1.2f));
            g.drawRoundRect(x - 7, y - 12, anchoTexto + 14, 17, 10, 10);
            g.setColor(new Color(120, 60, 90));
            g.drawString(nombre, x, y);
        }
    }

    // ── HUD kawaii ────────────────────────────────────────────────────────────

    private void dibujarHUD(Graphics2D g, MotorJuego motor) {
        // Panel HUD con estilo kawaii
        g.setPaint(new GradientPaint(24, 22, new Color(255, 230, 245, 230),
                                     494, 254, new Color(230, 215, 255, 220)));
        g.fillRoundRect(24, 22, 470, 240, 22, 22);
        g.setColor(new Color(255, 160, 210, 180));
        g.setStroke(new BasicStroke(2.5f));
        g.drawRoundRect(24, 22, 470, 240, 22, 22);

        // Patita decorativa en esquina del panel HUD
        dibujarHuella(g, 476, 34, new Color(255, 180, 220, 120));

        // Marcador con fuente grande
        g.setFont(new Font("Dialog", Font.BOLD, 22));
        g.setColor(new Color(180, 60, 120));
        g.drawString("\u26BD MARCADOR  " + motor.getGolesLocal()
                     + "  \u2015  " + motor.getGolesRival(), 42, 56);

        // Linea separadora
        g.setColor(new Color(255, 180, 220, 120));
        g.setStroke(new BasicStroke(1f));
        g.drawLine(42, 64, 482, 64);

        g.setFont(new Font("SansSerif", Font.PLAIN, 14));
        g.setColor(new Color(120, 80, 140));
        g.drawString("\u2665 Meta: " + ConfiguracionJuego.META_GOLES + " goles", 42, 86);
        g.drawString("\uD83D\uDC3E Gato: X=" + motor.getJugadorPrincipal().getX()
                     + "  Y=" + motor.getJugadorPrincipal().getY(), 42, 110);
        g.drawString("\uD83D\uDC1F Pez: " + motor.getPoseedorTexto(), 42, 134);
        g.drawString("\u2728 Bonus: " + motor.getPuntosBonus(), 42, 158);

        String resumen = motor.getResumenUltimoGol();
        if (!resumen.isEmpty()) {
            g.setColor(new Color(200, 60, 100));
            g.drawString("\uD83C\uDFC6 Ultimo gol: " + resumen, 42, 182);
        }

        g.setColor(new Color(120, 80, 140));
        g.drawString("Alt. balon: " + String.format("%.1f", motor.getBalon().getAltura()), 42, 206);

        // Aviso saque con burbuja kawaii
        if (motor.getTextoSaque() != null && !motor.getTextoSaque().isEmpty()) {
            g.setColor(new Color(255, 200, 60));
            g.setFont(new Font("Dialog", Font.BOLD, 13));
            g.drawString("\u2665 " + motor.getTextoSaque(), 250, 86);
        }

        // Controles en pequeño
        g.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g.setColor(new Color(160, 120, 180));
        g.drawString("SPACE: pase  \u2503  X: tiro  \u2503  P: pausa  \u2503  R: reiniciar", 42, 254);
    }

    // ── Overlay de estado kawaii ──────────────────────────────────────────────

    private void dibujarOverlayEstado(Graphics2D g, EstadoJuego estado,
                                       String mensaje, MotorJuego motor, int frame) {
        if (estado == EstadoJuego.JUGANDO) return;

        String titulo, subtitulo, detalle;

        if (estado == EstadoJuego.INICIO) {
            titulo    = "\uD83D\uDC3E  Futbol Gatuno  \uD83D\uDC3E";
            subtitulo = "6 gatitos: equipo rosa vs equipo azul";
            detalle   = "ENTER para iniciar \u2665  P pausa  \u2665  R reiniciar";
        } else if (estado == EstadoJuego.PAUSADO) {
            titulo    = "\u23F8  Pausa  \u23F8";
            subtitulo = "Los gatitos toman una siesta...";
            detalle   = "P para continuar  \u2665  R reiniciar";
        } else if (estado == EstadoJuego.GOL) {
            dibujarOverlayGolKawaii(g, mensaje, motor, frame);
            return;
        } else if (estado == EstadoJuego.VICTORIA) {
            titulo    = "\uD83C\uDF89  VICTORIA  \uD83C\uDF89";
            subtitulo = "Marcador final: " + motor.getGolesLocal()
                        + " - " + motor.getGolesRival();
            detalle   = "R para nuevo partido \u2665";
        } else {
            titulo    = "\uD83D\uDE22  Derrota...  \uD83D\uDE22";
            subtitulo = "Los gatos rivales ganaron: "
                        + motor.getGolesLocal() + " - " + motor.getGolesRival();
            detalle   = "R para revancha \uD83D\uDC3E";
        }

        // Fondo oscuro suave
        g.setColor(new Color(80, 50, 100, 170));
        g.fillRect(0, 0, ConfiguracionJuego.ANCHO_PANEL, ConfiguracionJuego.ALTO_PANEL);

        dibujarPanelKawaii(g, titulo, subtitulo, detalle, frame);
    }

    private void dibujarOverlayGolKawaii(Graphics2D g, String mensaje,
                                          MotorJuego motor, int frame) {
        // Fondo semitransparente con particulas
        g.setColor(new Color(60, 30, 80, 150));
        g.fillRect(0, 0, ConfiguracionJuego.ANCHO_PANEL, ConfiguracionJuego.ALTO_PANEL);

        int cx = ConfiguracionJuego.ANCHO_PANEL / 2;
        int cy = ConfiguracionJuego.ALTO_PANEL / 2;

        // Explosion de particulas kawaii alrededor
        dibujarParticulasGol(g, cx, cy, frame);

        // Panel central redondeado con gradiente rosa-dorado
        int panelW = 640;
        int panelH = 220;
        int panelX = cx - panelW / 2;
        int panelY = cy - panelH / 2;

        // Sombra del panel
        g.setColor(new Color(80, 40, 80, 100));
        g.fillRoundRect(panelX + 6, panelY + 6, panelW, panelH, 32, 32);

        g.setPaint(new GradientPaint(panelX, panelY, new Color(255, 220, 240),
                                     panelX + panelW, panelY + panelH,
                                     new Color(255, 200, 100)));
        g.fillRoundRect(panelX, panelY, panelW, panelH, 32, 32);
        g.setColor(new Color(255, 140, 200));
        g.setStroke(new BasicStroke(3f));
        g.drawRoundRect(panelX, panelY, panelW, panelH, 32, 32);

        // Circulo del gato a la izquierda del texto
        int circR    = 70;
        int circX    = panelX + 80;
        int circY    = cy;
        dibujarCirculoGato(g, circX, circY, circR, frame);

        // Texto GOL con animacion de escala/rotacion
        double escala    = 1.0 + 0.12 * Math.sin(frame * 0.18);
        double rotacion  = 8.0  * Math.sin(frame * 0.14);

        AffineTransform at = g.getTransform();
        g.translate(panelX + 330, cy - 30);
        g.rotate(Math.toRadians(rotacion));
        g.scale(escala, escala);

        // Sombra del texto GOL
        g.setFont(new Font("Dialog", Font.BOLD, 68));
        g.setColor(new Color(150, 60, 90, 140));
        dibujarTextoCentrado(g, "\u26BD GOL! \u2665", 3, 3);

        // Gradiente del texto GOL
        g.setPaint(new GradientPaint(-100, -30, new Color(255, 80, 150),
                                     100,  30, new Color(255, 200, 50)));
        dibujarTextoCentrado(g, "\u26BD GOL! \u2665", 0, 0);

        g.setTransform(at);

        // Subtitulo con goleador
        String nombreGol = motor.getResumenUltimoGol().isEmpty()
            ? mensaje : mensaje + " \u2665 " + motor.getUltimoGoleador();
        g.setFont(new Font("Dialog", Font.BOLD, 18));
        g.setColor(new Color(140, 60, 100));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(nombreGol,
                     panelX + 160 + (panelW - 160 - fm.stringWidth(nombreGol)) / 2,
                     cy + 50);

        // Marcador
        g.setFont(new Font("Dialog", Font.BOLD, 22));
        g.setColor(new Color(200, 80, 50));
        String marcador = motor.getGolesLocal() + "  \u2015  " + motor.getGolesRival();
        fm = g.getFontMetrics();
        g.drawString(marcador,
                     panelX + 160 + (panelW - 160 - fm.stringWidth(marcador)) / 2,
                     cy + 82);
    }

    private void dibujarCirculoGato(Graphics2D g, int cx, int cy, int r, int frame) {
        // Aura pulsante alrededor del circulo
        double pulso = 1.0 + 0.08 * Math.sin(frame * 0.15);
        int auraR = (int)(r * pulso) + 10;
        g.setColor(new Color(255, 180, 220, 80));
        g.fillOval(cx - auraR, cy - auraR, auraR * 2, auraR * 2);
        g.setColor(new Color(255, 220, 80, 50));
        g.fillOval(cx - r - 5, cy - r - 5, (r + 5) * 2, (r + 5) * 2);

        // Circulo de fondo blanco
        g.setColor(Color.WHITE);
        g.fillOval(cx - r, cy - r, r * 2, r * 2);

        // Borde rosa kawaii
        g.setColor(new Color(255, 140, 190));
        g.setStroke(new BasicStroke(4f));
        g.drawOval(cx - r, cy - r, r * 2, r * 2);

        // Intentar cargar imagen del gato subida
        if (!intentoCargaGato) {
            intentoCargaGato = true;
            try {
                // Intenta cargar desde uploads si existe
                File f = new File("/mnt/user-data/uploads/1000037958.jpg");
                if (f.exists()) {
                    imgGato = ImageIO.read(f);
                }
            } catch (IOException ignored) {}
        }

        // Clip circular para la imagen o dibujo fallback
        java.awt.Shape clipAnterior = g.getClip();
        g.setClip(new java.awt.geom.Ellipse2D.Float(cx - r + 4, cy - r + 4,
                                                      (r - 4) * 2, (r - 4) * 2));
        if (imgGato != null) {
            g.drawImage(imgGato, cx - r + 4, cy - r + 4, (r - 4) * 2, (r - 4) * 2, null);
        } else {
            dibujarGatoFallback(g, cx, cy, r - 4);
        }
        g.setClip(clipAnterior);

        // Pequeñas estrellas alrededor del circulo
        g.setColor(new Color(255, 230, 80, 200));
        for (int i = 0; i < 6; i++) {
            double ang = Math.toRadians(frame * 2.5 + i * 60.0);
            int sx = cx + (int)((r + 14) * Math.cos(ang));
            int sy = cy + (int)((r + 14) * Math.sin(ang));
            dibujarEstrellita(g, sx, sy, 5);
        }
    }

    private void dibujarGatoFallback(Graphics2D g, int cx, int cy, int r) {
        // Gato vectorial simple para cuando no hay imagen
        g.setColor(new Color(180, 160, 150));
        // Cabeza
        g.fillOval(cx - r + 8, cy - r + 10, r * 2 - 16, r * 2 - 16);
        // Orejas
        int[] ox1 = { cx - r + 10, cx - r + 22, cx - r + 16 };
        int[] oy1 = { cy - r + 16, cy - r + 16, cy - r + 4  };
        g.fillPolygon(ox1, oy1, 3);
        int[] ox2 = { cx + r - 22, cx + r - 10, cx + r - 16 };
        g.fillPolygon(ox2, oy1, 3);
        // Ojos
        g.setColor(new Color(60, 40, 30));
        g.fillOval(cx - 16, cy - 8, 10, 10);
        g.fillOval(cx + 6,  cy - 8, 10, 10);
        g.setColor(Color.WHITE);
        g.fillOval(cx - 13, cy - 6, 4, 4);
        g.fillOval(cx + 9,  cy - 6, 4, 4);
        // Nariz
        g.setColor(new Color(255, 130, 150));
        g.fillOval(cx - 3, cy + 4, 6, 5);
    }

    private void dibujarParticulasGol(Graphics2D g, int cx, int cy, int frame) {
        // Corazones y estrellas volando
        Color[] colores = { ROSA_KAWAII, AMARILLO_KAWAII, LILA_KAWAII,
                            MENTA_KAWAII, MELON_KAWAII };
        for (int i = 0; i < 20; i++) {
            double ang   = Math.toRadians(i * 18.0 + frame * 4.0);
            double radio = 120 + 60 * Math.sin(frame * 0.1 + i);
            int px = cx + (int)(radio * Math.cos(ang));
            int py = cy + (int)(radio * Math.sin(ang));
            Color c = colores[i % colores.length];
            g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 200));
            if (i % 3 == 0) {
                // Corazon
                dibujarCorazonPeq(g, px, py, 10);
            } else if (i % 3 == 1) {
                // Estrellita
                g.setStroke(new BasicStroke(2f));
                dibujarEstrellita(g, px, py, 8);
            } else {
                // Circulito
                g.fillOval(px - 6, py - 6, 12, 12);
            }
        }
    }

    private void dibujarCorazonPeq(Graphics2D g, int cx, int cy, int tam) {
        g.fillOval(cx - tam, cy - tam / 2, tam, tam);
        g.fillOval(cx,       cy - tam / 2, tam, tam);
        int[] hx = { cx - tam, cx + tam, cx };
        int[] hy = { cy, cy, cy + tam };
        g.fillPolygon(hx, hy, 3);
    }

    private void dibujarPanelKawaii(Graphics2D g, String titulo, String subtitulo,
                                     String detalle, int frame) {
        int cx = ConfiguracionJuego.ANCHO_PANEL / 2;
        int cy = ConfiguracionJuego.ALTO_PANEL / 2;
        int panelW = 580; int panelH = 210;
        int panelX = cx - panelW / 2;
        int panelY = cy - panelH / 2;

        // Sombra
        g.setColor(new Color(60, 30, 80, 100));
        g.fillRoundRect(panelX + 5, panelY + 5, panelW, panelH, 28, 28);

        // Panel
        g.setPaint(new GradientPaint(panelX, panelY, new Color(255, 235, 245),
                                     panelX + panelW, panelY + panelH,
                                     new Color(230, 215, 255)));
        g.fillRoundRect(panelX, panelY, panelW, panelH, 28, 28);
        g.setColor(ROSA_KAWAII);
        g.setStroke(new BasicStroke(2.5f));
        g.drawRoundRect(panelX, panelY, panelW, panelH, 28, 28);

        // Titulo
        g.setFont(new Font("Dialog", Font.BOLD, 32));
        g.setColor(new Color(180, 60, 120));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(titulo, cx - fm.stringWidth(titulo) / 2, panelY + 62);

        // Subtitulo
        g.setFont(new Font("SansSerif", Font.PLAIN, 18));
        g.setColor(new Color(110, 70, 130));
        fm = g.getFontMetrics();
        g.drawString(subtitulo, cx - fm.stringWidth(subtitulo) / 2, panelY + 110);

        // Detalle
        g.setFont(new Font("SansSerif", Font.BOLD, 15));
        g.setColor(new Color(160, 100, 180));
        fm = g.getFontMetrics();
        g.drawString(detalle, cx - fm.stringWidth(detalle) / 2, panelY + 158);

        // Particulas decorativas en esquinas del panel
        dibujarCorazonPeq(g, panelX + 22, panelY + 22, 10);
        dibujarCorazonPeq(g, panelX + panelW - 22, panelY + 22, 10);
    }

    private void dibujarTextoCentrado(Graphics2D g, String texto, int ox, int oy) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(texto, -fm.stringWidth(texto) / 2 + ox, oy);
    }
}
