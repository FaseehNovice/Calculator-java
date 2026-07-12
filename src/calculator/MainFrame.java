/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package calculator;

import javax.swing.JFrame;

/**
 *
 * @author EDEN COMPUTERS
 */
public class MainFrame extends JFrame{
    
    public final static int F_WIDTH = 428;
    public final static int F_HEIGHT = 635;
    
    public MainFrame(){
        this.setSize(F_WIDTH, F_HEIGHT);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);
        this.setResizable(false);
        this.setTitle("Calculator - Faseeh Ur Rehman");
        CalcPanel panel = new CalcPanel();
        add(panel);
        this.setVisible(true);
        
    }
}
