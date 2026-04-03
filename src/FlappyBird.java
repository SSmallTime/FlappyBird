import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import javax.swing.*;




public class FlappyBird extends JPanel implements ActionListener, KeyListener {

    int boardWidth = 360;
    int boardHeight = 640;

    Image backgroundImg;
    Image birdImg;
    Image pipeTopImg;
    Image pipeBottomImg;


    int birdX = boardWidth / 8;
    int birdY = boardHeight / 2;

    int birdWidth = 34;
    int birdHeight = 24;

    class Bird{
        int x = birdX;
        int y = birdY;
        int width = birdWidth;
        int height = birdHeight;
        Image img;

        Bird(Image img){
            this.img = img;
        }
    }

    int pipex = boardWidth;
    int pipey = boardHeight;
    int pipeWidth = 64;
    int pipeHeight = 512;

    class Pipe{
        int x = pipex;
        int y = pipey;
        int width = pipeWidth;
        int height = pipeHeight;
        Image img;
        boolean isTopPipe = false;
        boolean passed;

        Pipe(Image img){
            this.img = img;
        }
    }




    Bird bird;
    int VelocityX = -4;
    int velocityY = 0;
    int gravity = 1;


    ArrayList<Pipe> pipes;
    


    Timer gameLoop;
    Timer placePipestimer;
    boolean gameOver = false;
    double score = 0;


    FlappyBird(){
        setPreferredSize(new Dimension(boardWidth, boardHeight));
        setFocusable(true);
        addKeyListener(this);

        backgroundImg = new ImageIcon(getClass().getResource("/flappybirdbg.png")).getImage();

        birdImg = new ImageIcon(getClass().getResource("/flappybird.png")).getImage();
        pipeTopImg = new ImageIcon(getClass().getResource("/toppipe.png")).getImage();
        pipeBottomImg = new ImageIcon(getClass().getResource("/bottompipe.png")).getImage();

        bird = new Bird(birdImg);
        pipes = new ArrayList<Pipe>();

        placePipestimer = new Timer(1500, new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent e){
                placePipes();
            }
        });

        placePipestimer.start();

        gameLoop = new Timer(1000/60, this);
        gameLoop.start();
    }

    public void placePipes() {
        int randomPipeY = (int)(pipey - pipeHeight/4 - Math.random()*(pipeHeight/2));
        int gap = boardHeight / 4;

        Pipe topPipe = new Pipe(pipeTopImg);
        topPipe.y = -128 - (int)(Math.random() * 256);

        Pipe bottomPipe = new Pipe(pipeBottomImg);
        bottomPipe.y = topPipe.y + pipeHeight + gap;

        pipes.add(topPipe);
        pipes.add(bottomPipe);
    }


    @Override
    public void paintComponent(Graphics g){
        super.paintComponent(g);
        draw(g);
    }
    
    public void draw(Graphics g){
        //System.out.println("Drawing game...");

        g.drawImage(backgroundImg, 0, 0, boardWidth, boardHeight, null);
        g.drawImage(bird.img, bird.x, bird.y, bird.width, bird.height, null);

        for(int i = 0; i < pipes.size(); i++){
            Pipe pipe = pipes.get(i);
            g.drawImage(pipe.img, pipe.x, pipe.y, pipe.width, pipe.height, null);
        }

        g.setColor(Color.white);
        g.setFont(new Font("Arial", Font.PLAIN, 24));
        if(gameOver){
            g.drawString("Game Over! Score: " + String.valueOf((int) score), 10, 35);
        } else {
            g.drawString("Score: " + String.valueOf((int)score), 10, 35);
        }


    }

    public void move(){
        bird.y += velocityY;
        velocityY += gravity;
        bird.y = Math.max(bird.y, 0);

        for(int i = 0; i < pipes.size(); i++){
            Pipe pipe = pipes.get(i);
            pipe.x += VelocityX;

            if(!pipe.passed && pipe.x + pipe.width < bird.x){
                score += 0.5;
                pipe.passed = true;
            }

            if(collision(bird, pipe)){
                gameOver = true;
            }

        }

        if(bird.y > boardHeight){
            gameOver = true;
            
        }


    }

    public boolean collision(Bird a, Pipe b ){
        return a.x < b.x + b.width && 
        a.x + a.width > b.x && 
        a.y < b.y + b.height &&
        a.y + a.height > b.y;

    }


    public void actionPerformed(ActionEvent e){
        // Game logic will go here
        move();
        repaint();
        if(gameOver){
            gameLoop.stop();
            placePipestimer.stop();
            JOptionPane.showMessageDialog(this, "Game Over!");
        }
 

    }
    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            velocityY = -9;
            if(gameOver){
                // Reset game state
                bird.y = birdY;
                velocityY = 0;
                pipes.clear();
                score = 0;
                gameOver = false;
                placePipestimer.start();
                gameLoop.start();

            }

        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

}
