import javax.swing.*;
public class App {
    public static void main(String[] args) throws Exception {
       //window variables
       int tilesize = 32;
       int rows = 16;
       int columns = 16;
       int boardwidth = tilesize * columns; //32*16=512px
       int boardheight= tilesize * rows; 

       JFrame frame = new JFrame("Space Invaders");
       //frame.setVisible(true);

       frame.setSize(boardwidth , boardheight);
       frame.setLocationRelativeTo(null);
       frame.setResizable(false); 
       frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
       
       SpaceInvaders spaceInvaders= new SpaceInvaders();
       frame.add(spaceInvaders);
       frame.pack();
       spaceInvaders.requestFocus();
       frame.setVisible(true);
       
    }
}
