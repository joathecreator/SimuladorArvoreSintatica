package template;

import br.com.davidbuzatto.jsge.core.Camera2D;
import br.com.davidbuzatto.jsge.core.engine.EngineFrame;
import br.com.davidbuzatto.jsge.geom.Rectangle;
import br.com.davidbuzatto.jsge.imgui.GuiButton;
import br.com.davidbuzatto.jsge.imgui.GuiInputDialog;
import br.com.davidbuzatto.jsge.math.Vector2;
import java.awt.Color;

public class Main extends EngineFrame {

    private Rectangle focoBoundary;
    private Zoom foco;
    private Camera2D camera;

    private GuiButton btnInserirExpressao;
    private GuiButton btnLimpar;

    private GuiInputDialog entradaExpressao;
    private String expressao;
    private Node raiz;
    private String creditos;

    private boolean exibirInput;

    private final Color corBotao = new Color(0, 0, 0);

    public Main() {
        super(
            1200,
            800,
            "Simulador de Árvore Sintática",
            60,
            true,
            false,
            false,
            false,
            false,
            false
        );
    }

    @Override
    public void create() {

        useAsDependencyForIMGUI();

        int totalLarguraBotoes = (2 * 200) + 20;
        int startX = (getScreenWidth() / 2) - (totalLarguraBotoes / 2);

        int yAtual = getScreenHeight() - 140;

        btnInserirExpressao = new GuiButton(startX, yAtual, 200, 60, "INSERIR");

        int xLimpar = startX + 200 + 20;
        btnLimpar = new GuiButton(xLimpar, yAtual, 200, 60, "LIMPAR");

        entradaExpressao = new GuiInputDialog(
            "INSERIR UMA EXPRESSÃO",
            "Digite uma expressão numérica:",
            "Cancelar",
            true,
            this
        );
        expressao = "";
        foco = new Zoom(new Vector2((getScreenWidth() - 5) / 2, (getScreenHeight() - 5) / 2),
                new Vector2(10, 10), 400);

        camera = new Camera2D();
        focoBoundary = new Rectangle(0, 0, getScreenWidth(), getScreenHeight());
        exibirInput = false;
        
        creditos = "By: João Davi";
    }

    @Override
    public void update(double delta) {

        btnInserirExpressao.update(delta);
        btnInserirExpressao.setTextColor(WHITE);
        btnInserirExpressao.setBackgroundColor(corBotao);
        btnInserirExpressao.setEnabled(true);
        btnInserirExpressao.setVisible(true);

        btnLimpar.update(delta);
        btnLimpar.setTextColor(WHITE);
        btnLimpar.setBackgroundColor(corBotao);
        btnLimpar.setEnabled(true);
        btnLimpar.setVisible(true);

        entradaExpressao.update(delta);

        if (!exibirInput) {
            foco.update(delta, focoBoundary, this);
            if (isKeyDown(KEY_DELETE)) {
                camera.rotation--;
            } else if (isKeyDown(KEY_PAGE_DOWN)) {
                camera.rotation++;
            }

            if (isKeyDown(KEY_KP_ADD) || isKeyDown(KEY_EQUAL)) {
                camera.zoom += 0.01;
            } else if (isKeyDown(KEY_KP_SUBTRACT) || isKeyDown(KEY_MINUS)) {
                camera.zoom -= 0.01;
                if (camera.zoom < 0.1) {
                    camera.zoom = 0.1;
                }
            }
        }

        if (isKeyPressed(KEY_R)) {
            camera.rotation = 0;
            camera.zoom = 1;
            foco.pos.x = getScreenWidth() / 2;
            foco.pos.y = getScreenHeight() / 2;
        }

        atualizarCamera();

        if (btnInserirExpressao.isMousePressed()) {
            raiz = null;
            entradaExpressao.show();
            exibirInput = true;

        } else if (btnLimpar.isMousePressed()) {
            raiz = null;
            expressao = "";
        }

        if ((entradaExpressao.isOkButtonPressed() || entradaExpressao.isEnterKeyPressed())) {
            expressao = entradaExpressao.getValue();
            entradaExpressao.hide();
            exibirInput = false;
            if (expressao != null && !expressao.isBlank()) {
                try {
                    raiz = construirArvore(expressao.replaceAll("\\s+", ""));
                } catch (Exception e) {
                    raiz = null;
                }
            }
        } else if ((entradaExpressao.isCancelButtonPressed()) || entradaExpressao.isCloseButtonPressed()) {
            entradaExpressao.hide();
            exibirInput = false;
        }
    }

    @Override
    public void draw() {

        beginMode2D(camera);

        if (raiz != null) {
            drawArvore(raiz, getWidth() / 2.0, 150, getWidth() / 4.0);
        }
        endMode2D();

        drawTextCentered("ÁRVORE SINTÁTICA", new Vector2(getWidth() / 2.0, 30), 45, BLACK);

        btnInserirExpressao.draw();
        btnLimpar.draw();

        drawTextCentered(
            "Expressão: " + (expressao.isEmpty() ? "Nenhuma" : expressao), 
            new Vector2(getWidth() / 2.0, 80), 
            24, 
            BLACK
        );

        entradaExpressao.draw();
        drawText(
            creditos, 
            30, 
            770, 
            18, 
            BLACK
        );
    }

    private static class Node {
        String valor;
        Node esq;
        Node dir;

        Node(String v) {
            valor = v;
        }
    }

    private void drawArvore(Node n, double x, double y, double offsetX) {
        if (n == null) {
            return;
        }

        double yOffset = 80;

        if (n.esq != null) {
            drawLine(new Vector2(x, y), new Vector2(x - offsetX, y + yOffset), BLACK);
        }
        if (n.dir != null) {
            drawLine(new Vector2(x, y), new Vector2(x + offsetX, y + yOffset), BLACK);
        }

        fillCircle(new Vector2(x, y), 25, new Color(200, 230, 255));
        drawCircle(new Vector2(x, y), 25, BLACK);
        drawTextCentered(n.valor, new Vector2(x, y - 8), 20, BLACK);

        drawArvore(n.esq, x - offsetX, y + yOffset, offsetX / 2);
        drawArvore(n.dir, x + offsetX, y + yOffset, offsetX / 2);
    }

    private Node construirArvore(String expr) {
        return parseExpr(expr);
    }

    private Node parseExpr(String expr) {
        expr = removeParentesesExternos(expr);

        int nivel = 0;
        int pos = -1;

        for (int i = expr.length() - 1; i >= 0; i--) {
            char c = expr.charAt(i);
            if (c == ')') {
                nivel++;
            } else if (c == '(') {
                nivel--;
            } else if ((c == '+' || c == '-') && nivel == 0) {
                pos = i;
                break;
            }
        }

        if (pos != -1) {
            Node n = new Node(String.valueOf(expr.charAt(pos)));
            n.esq = parseExpr(expr.substring(0, pos));
            n.dir = parseExpr(expr.substring(pos + 1));
            return n;
        }

        nivel = 0;
        for (int i = expr.length() - 1; i >= 0; i--) {
            char c = expr.charAt(i);
            if (c == ')') {
                nivel++;
            } else if (c == '(') {
                nivel--;
            } else if ((c == '*' || c == '/') && nivel == 0) {
                pos = i;
                break;
            }
        }

        if (pos != -1) {
            Node n = new Node(String.valueOf(expr.charAt(pos)));
            n.esq = parseExpr(expr.substring(0, pos));
            n.dir = parseExpr(expr.substring(pos + 1));
            return n;
        }

        if (expr.startsWith("(") && expr.endsWith(")")) {
            return parseExpr(expr.substring(1, expr.length() - 1));
        }

        return new Node(expr);
    }

    private String removeParentesesExternos(String expressao) {
        while (expressao.startsWith("(") && expressao.endsWith(")") && corresponde(expressao)) {
            expressao = expressao.substring(1, expressao.length() - 1);
        }
        return expressao;
    }

    private boolean corresponde(String expr) {
        int nivel = 0;
        for (int i = 0; i < expr.length(); i++) {
            char c = expr.charAt(i);
            if (c == '(') {
                nivel++;
            } else if (c == ')') {
                nivel--;
            }
            if (nivel == 0 && i < expr.length() - 1) {
                return false;
            }
        }
        return true;
    }

    private void drawTextCentered(String text, Vector2 pos, int size, Color color) {
        double largura = measureText(text, size);
        int tx = (int) (pos.x - largura / 2);
        int ty = (int) (pos.y + size / 3.0);
        drawText(text, tx, ty, size, color);
    }

    private void atualizarCamera() {
        camera.target.x = foco.pos.x;
        camera.target.y = foco.pos.y;
        camera.offset.x = getScreenWidth() / 2;
        camera.offset.y = getScreenHeight() / 2;
    }

    public static void main(String[] args) {
        new Main();
    }
}