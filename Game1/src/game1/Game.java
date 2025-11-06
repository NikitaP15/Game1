package game1;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

/**
 *
 * @author Поляков Никита Алексеевич.
 */
public class Game extends JFrame {
    private static Game game_game;
    private static long last_frame_time;
    private static Image gift_box;
    private static Image shop_logo;
    private static Image sale;
    private static float drop_left = 200;
    private static float drop_top = -100;
    private static float drop_v = 200;
    private static int score = 0;
    private static boolean game_finished = false;
    
    public static void main(String[] args) throws IOException {
        gift_box = ImageIO.read(Game.class.getResourceAsStream("gift_box.png"));
        shop_logo = ImageIO.read(Game.class.getResourceAsStream("shop_logo.png"));
        sale = ImageIO.read(Game.class.getResourceAsStream("sale.png"));
        
        game_game = new Game();
        game_game.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        game_game.setLocation(200, 50);
        game_game.setSize(1000, 700);
        game_game.setResizable(false);
        game_game.setTitle("Новогодние скидки! Счет: 0/5");
        last_frame_time = System.nanoTime();
        
        GameField game_field = new GameField();
        game_field.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (game_finished) return;
                
                int x = e.getX();
                int y = e.getY();
                float drop_right = drop_left + 100;
                float drop_bottom = drop_top + 100;
                boolean is_drop = x >= drop_left && x <= drop_right && y >= drop_top && y <= drop_bottom;
                
                if (is_drop) {
                    drop_top = -100;
                    drop_left = (int) (Math.random() * (game_field.getWidth() - 100));
                    drop_v = drop_v + 10;
                    score++;
                    game_game.setTitle("Новогодние скидки! Счет: " + score + "/5");
                    
                    // После 5 кликов завершаем игру
                    if (score >= 5) {
                        game_finished = true;
                    }
                }
            }
        });
        
        game_game.add(game_field);
        game_game.setVisible(true);
    }
    
    public static void onRepaint(Graphics g) {
        long current_time = System.nanoTime();
        float delt_time = (current_time - last_frame_time) * 0.000000001f;
        last_frame_time = current_time;
        
        // Фон магазина на весь экран
        g.drawImage(shop_logo, 0, 0, 1000, 700, null);
        
        if (!game_finished) {
            // Двигаем подарок только если игра не завершена
            drop_top = drop_top + drop_v * delt_time;
            
            // Если подарок упал - создаем новый
            if (drop_top > game_game.getHeight()) {
                drop_top = -100;
                drop_left = (int) (Math.random() * (game_game.getWidth() - 100));
            }
            
            // Отрисовываем падающий подарок
            g.drawImage(gift_box, (int) drop_left, (int) drop_top, 100, 100, null);
        } else {
            // После 5 кликов показываем поздравление
            g.drawImage(sale, 350, 200, 300, 200, null);
            g.setColor(Color.WHITE);
            g.fillRect(350, 410, 300, 30);
            g.setColor(Color.RED);
            g.drawString("Вы выиграли промокод: NEWYEAR50", 360, 430);
        }
    }
    
    public static class GameField extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            onRepaint(g);
            repaint();
        }
    }
}