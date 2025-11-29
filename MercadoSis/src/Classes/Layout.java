package Classes;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import net.miginfocom.swing.MigLayout;

public class Layout extends JFrame {  
    public Layout() {
        setTitle("Teste MigLayout");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 300);
        
        JPanel panel = new JPanel(new MigLayout("debug", "", ""));
        
        panel.add(new JLabel("Label 1"));
        panel.add(new JLabel("Label 2"));
        panel.add(new JLabel("Label 3"));
        
        add(panel);
        setVisible(true);
    }
    
    public static void main(String[] args) {
        new Layout();
    }
}